package com.OrderYourFood.DeliveryService.service;

import com.OrderYourFood.DeliveryService.dto.*;
import com.OrderYourFood.DeliveryService.entity.Delivery;
import com.OrderYourFood.DeliveryService.entity.DeliveryPartner;
import com.OrderYourFood.DeliveryService.entity.DeliveryStatus;
import com.OrderYourFood.DeliveryService.exception.InvalidArgumentException;
import com.OrderYourFood.DeliveryService.exception.ResourceNotFoundException;
import com.OrderYourFood.DeliveryService.kafka.DriverOfferPublisher;
import com.OrderYourFood.DeliveryService.repository.DeliveryPartnerRepository;
import com.OrderYourFood.DeliveryService.repository.DeliveryRepository;
import com.OrderYourFood.DeliveryService.repository.DriverGeoRedisRepository;
import com.OrderYourFood.DeliveryService.repository.OrderConnection;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);
    private static final int OFFER_TTL_SECONDS = 10;
    private static final double SEARCH_RADIUS_KM = 10.0;
    private static final int MAX_CANDIDATES = 10;

    private final DeliveryRepository deliveryRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final DriverGeoRedisRepository geoRedisRepository;
    private final DriverOfferPublisher offerPublisher;
    private final OrderConnection orderConnection;
    private final SecureRandom secureRandom = new SecureRandom();

    public DeliveryService(DeliveryRepository deliveryRepository,
                           DeliveryPartnerRepository partnerRepository,
                           DriverGeoRedisRepository geoRedisRepository,
                           DriverOfferPublisher offerPublisher,
                           OrderConnection orderConnection) {
        this.deliveryRepository = deliveryRepository;
        this.partnerRepository = partnerRepository;
        this.geoRedisRepository = geoRedisRepository;
        this.offerPublisher = offerPublisher;
        this.orderConnection = orderConnection;
    }

    @Transactional
    public DeliveryPartner registerOrGetDriver(UUID driverId, String name, String phoneNumber) {
        return partnerRepository.findById(driverId)
                .orElseGet(() -> partnerRepository.save(new DeliveryPartner(driverId, name, phoneNumber)));
    }

    @Transactional
    public boolean toggleDriverOnlineStatus(UUID driverId, boolean isOnline, Double lat, Double lng) {
        DeliveryPartner partner = partnerRepository.lockByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner profile not found"));

        if (!isOnline && partner.isBusy()) {
            throw new InvalidArgumentException("Cannot go offline while completing an active delivery");
        }

        partner.setOnline(isOnline);
        partner.setLastActiveAt(Instant.now());
        partnerRepository.save(partner);

        if (isOnline) {
            if (lat == null || lng == null) {
                throw new InvalidArgumentException("Initial latitude and longitude are required to go online");
            }
            geoRedisRepository.updateDriverLocation(driverId,
                    new LocationPingRequest(lat, lng, 0, 0, 0, null, 0)
                    );
        } else {
            geoRedisRepository.removeDriverFromGeo(driverId);
        }
        return isOnline;
    }

    public void updateDriverLiveLocation(UUID driverId, LocationPingRequest req) {
        if (req.latitude() < -90 || req.latitude() > 90 || req.longitude() < -180 || req.longitude() > 180) {
            throw new InvalidArgumentException("Invalid GPS coordinates");
        }
        geoRedisRepository.updateDriverLocation(driverId, req);
    }

    public DriverLocationResponse getLiveDriverLocationForOrder(UUID customerId, UUID orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found for order"));

        if (!Objects.equals(delivery.getCustomerId(), customerId)) {
            throw new InvalidArgumentException("Unauthorized to track this order");
        }
        if (delivery.getDriverId() == null) {
            throw new ResourceNotFoundException("No delivery partner assigned yet");
        }
        if (delivery.getStatus() == DeliveryStatus.DELIVERED || delivery.getStatus() == DeliveryStatus.CANCELLED) {
            throw new InvalidArgumentException("Order delivery is no longer active");
        }

        return geoRedisRepository.getDriverLocation(orderId, delivery.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver live location unavailable"));
    }



    @Transactional
    public void initiateDriverSearch(DeliverySearchRequest event){
        // Idempotency guard against duplicate Kafka messages
        if (deliveryRepository.existsByOrderId(event.orderId())) {
            log.info("Delivery already exists for orderId {}, skipping duplicate event", event.orderId());
            return;
        }

        String otp = String.format("%04d", secureRandom.nextInt(10000));
        Delivery delivery = new Delivery(
                event.orderId(),
                event.customerId(),
                event.restaurantId(),
                event.pickupAddress(),
                event.pickupLat(),
                event.pickupLng(),
                event.dropoffAddress(),
                event.dropoffLat(),
                event.dropoffLng(),
                event.deliveryCharge(),
                event.estimatedDeliveryDurationSeconds(),
                otp
        );
        deliveryRepository.save(delivery);

        // Fetch up to 25 nearest drivers from Redis GEO, then filter against DB (online & not busy)
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> geoResults =
                geoRedisRepository.findNearestDrivers(event.pickupLat(), event.pickupLng(), SEARCH_RADIUS_KM, 25);

        List<UUID> geoDriverIds = geoResults.stream()
                .map(r -> UUID.fromString(r.getContent().getName()))
                .filter(geoRedisRepository::isDriverHeartbeatAlive)
                .toList();

        Set<UUID> availableInDb = geoDriverIds.isEmpty()
                ? Set.of()
                : partnerRepository.findAvailableDriverIdsIn(geoDriverIds);

        // Preserve distance-sorted order and cap at top 10
        List<UUID> top10Drivers = geoDriverIds.stream()
                .filter(availableInDb::contains)
                .limit(MAX_CANDIDATES)
                .toList();

        if (top10Drivers.isEmpty()) {
            log.warn("No online available drivers found within {} km for order {}", SEARCH_RADIUS_KM, event.orderId());
            return;
        }

        dispatchOfferToCandidate(delivery, event.restaurantName(), top10Drivers, 0);
    }

    private void dispatchOfferToCandidate(Delivery delivery, String restaurantName, List<UUID> top10Drivers, int index) {
        UUID targetDriverId = top10Drivers.get(index);
        boolean isLastDriver = (index == top10Drivers.size() - 1);

        // If this is the 10th (last) driver in the queue, force-assign immediately
        if (isLastDriver) {
            forceAssignDriver(delivery.getOrderId(), targetDriverId, restaurantName);
            return;
        }

        Instant expiresAt = Instant.now().plus(OFFER_TTL_SECONDS, ChronoUnit.SECONDS);
        DriverCascadeState state = new DriverCascadeState(
                delivery.getOrderId(),
                delivery.getId(),
                top10Drivers,
                index,
                expiresAt
        );
        geoRedisRepository.saveCascadeState(state);

        DriverOfferPayload payload = new DriverOfferPayload(
                delivery.getId(),
                delivery.getOrderId(),
                restaurantName != null ? restaurantName : "Restaurant",
                delivery.getPickupAddress(),
                delivery.getPickupLat(),
                delivery.getPickupLng(),
                delivery.getDropoffAddress(),
                delivery.getDropoffLat(),
                delivery.getDropoffLng(),
                delivery.getDeliveryCharge(),
                0.0,
                OFFER_TTL_SECONDS,
                false
        );
        offerPublisher.sendOfferToDriver(targetDriverId, payload);
    }

    @Transactional
    public DeliveryWrapper acceptDeliveryOffer(UUID driverId, UUID orderId) {
        Delivery delivery = deliveryRepository.lockByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));

        if (delivery.getStatus() != DeliveryStatus.SEARCHING_DRIVER) {
            throw new InvalidArgumentException("Delivery offer is no longer available");
        }

        DriverCascadeState state = geoRedisRepository.getCascadeState(orderId)
                .orElseThrow(() -> new InvalidArgumentException("Offer has expired"));

        UUID currentOfferedDriver = state.top10DriverIds().get(state.currentIndex());
        if (!Objects.equals(currentOfferedDriver, driverId)) {
            throw new InvalidArgumentException("This offer is not assigned to you or has already moved on");
        }
        DeliveryPartner partner = partnerRepository.lockByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        if (partner.isBusy() || !partner.isOnline()) {
            throw new InvalidArgumentException("Driver is currently unavailable");
        }
        partner.setBusy(true);
        partnerRepository.save(partner);
        delivery.setDriverId(driverId);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(Instant.now());
        deliveryRepository.save(delivery);
        geoRedisRepository.clearCascadeState(orderId);
        orderConnection.assignDelivery(orderId, delivery.getId());
        return DeliveryWrapper.from(delivery, true);
    }

    @Transactional
    public void rejectDeliveryOffer(UUID driverId, UUID orderId) {
        DriverCascadeState state = geoRedisRepository.getCascadeState(orderId).orElse(null);
        if (state == null) return;
        UUID currentOfferedDriver = state.top10DriverIds().get(state.currentIndex());
        if (!Objects.equals(currentOfferedDriver, driverId)) {
            throw new InvalidArgumentException("Cannot reject an offer not currently active for you");
        }
        advanceCascadeToNextDriver(orderId);
    }

    @Transactional
    public void advanceCascadeToNextDriver(UUID orderId) {
        Delivery delivery = deliveryRepository.lockByOrderId(orderId).orElse(null);
        if (delivery == null || delivery.getStatus() != DeliveryStatus.SEARCHING_DRIVER) {
            geoRedisRepository.clearCascadeState(orderId);
            return;
        }
        DriverCascadeState state = geoRedisRepository.getCascadeState(orderId).orElse(null);
        if (state == null) return;
        int nextIndex = state.currentIndex() + 1;
        List<UUID> candidates = state.top10DriverIds();
// Loop to skip any driver who went offline or became busy during the cascade
        while (nextIndex < candidates.size()) {
            UUID candidateId = candidates.get(nextIndex);
            DeliveryPartner partner = partnerRepository.findById(candidateId).orElse(null);
            if (partner != null && partner.isOnline() && !partner.isBusy()) {
                dispatchOfferToCandidate(delivery, "Restaurant", candidates, nextIndex);
                return;
            }
            nextIndex++;
        }
// Fallback if all 10 candidates became unavailable
        log.warn("All top-10 drivers became unavailable for order {}", orderId);
        geoRedisRepository.clearCascadeState(orderId);
    }

    @Transactional
    public void forceAssignDriver(UUID orderId, UUID driverId, String restaurantName) {
        Delivery delivery = deliveryRepository.lockByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        if (delivery.getStatus() != DeliveryStatus.SEARCHING_DRIVER) {
            geoRedisRepository.clearCascadeState(orderId);
            return;
        }
        DeliveryPartner partner = partnerRepository.lockByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        partner.setBusy(true);
        partnerRepository.save(partner);
        delivery.setDriverId(driverId);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(Instant.now());
        deliveryRepository.save(delivery);
        geoRedisRepository.clearCascadeState(orderId);
// Notify the 10th driver that the order was inherently assigned to them
        DriverOfferPayload payload = new DriverOfferPayload(
                delivery.getId(),
                delivery.getOrderId(),
                restaurantName != null ? restaurantName : "Restaurant",
                delivery.getPickupAddress(),
                delivery.getPickupLat(),
                delivery.getPickupLng(),
                delivery.getDropoffAddress(),
                delivery.getDropoffLat(),
                delivery.getDropoffLng(),
                delivery.getDeliveryCharge(),
                0.0,
                0,
                true
        );
        offerPublisher.sendOfferToDriver(driverId, payload);
        orderConnection.assignDelivery(orderId, delivery.getId());
    }

    @Transactional
    public void cancelDeliveryByOrderId(UUID orderId) {
        Delivery delivery = deliveryRepository.lockByOrderId(orderId).orElse(null);
        if (delivery == null) {
            log.info("No delivery record found for cancelled orderId {}, nothing to cancel", orderId);
            return;
        }

        if (delivery.getStatus() == DeliveryStatus.CANCELLED) {
            return;
        }

        if (delivery.getStatus() == DeliveryStatus.PICKED_UP || delivery.getStatus() == DeliveryStatus.DELIVERED) {
            throw new InvalidArgumentException("Cannot cancel delivery after food has been picked up");
        }

        geoRedisRepository.clearCascadeState(orderId);

        if (delivery.getDriverId() != null) {
            partnerRepository.lockByDriverId(delivery.getDriverId()).ifPresent(partner -> {
                partner.setBusy(false);
                partnerRepository.save(partner);
            });
        }

        delivery.setStatus(DeliveryStatus.CANCELLED);
        deliveryRepository.save(delivery);
        log.info("Delivery {} for order {} cancelled successfully", delivery.getId(), orderId);
    }


    @Transactional
    public DeliveryWrapper markArrivedAtRestaurant(UUID driverId, UUID deliveryId) {
        Delivery delivery = getLockedDeliveryForDriver(driverId, deliveryId);
        if (delivery.getStatus() == DeliveryStatus.ARRIVED_AT_RESTAURANT) {
            return DeliveryWrapper.from(delivery, false);
        }
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new InvalidArgumentException("Invalid state transition to ARRIVED_AT_RESTAURANT");
        }
        delivery.setStatus(DeliveryStatus.ARRIVED_AT_RESTAURANT);
        deliveryRepository.save(delivery);
        return DeliveryWrapper.from(delivery, true);
    }

    @Transactional
    public DeliveryWrapper confirmOrderPickedUp(UUID driverId, UUID deliveryId, String otp) {
        Delivery delivery = getLockedDeliveryForDriver(driverId, deliveryId);
        if (delivery.getStatus() == DeliveryStatus.PICKED_UP) {
            return DeliveryWrapper.from(delivery, false);
        }
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED && delivery.getStatus() != DeliveryStatus.ARRIVED_AT_RESTAURANT) {
            throw new InvalidArgumentException("Cannot mark picked up from current status: " + delivery.getStatus());
        }
        if(!otp.equalsIgnoreCase(delivery.getPickUpOtp()))
            throw new InvalidArgumentException("Incorrect pick up otp , try again");
        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(Instant.now());
        deliveryRepository.save(delivery);
// Notify OrderService -> transitions OrderStage to OUT_FOR_DELIVERY
        orderConnection.markOrderPickedUp(delivery.getOrderId(), delivery.getEstimatedDeliveryDurationSeconds());
        return DeliveryWrapper.from(delivery, false);
    }

    @Transactional
    public DeliveryWrapper confirmOrderPickedUp(UUID orderId, String otp) {
        Delivery delivery = deliveryRepository.lockByOrderId(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("No delivery found to avail pickup"))
                );
        if (delivery.getStatus() == DeliveryStatus.PICKED_UP) {
            return DeliveryWrapper.from(delivery, false);
        }
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED && delivery.getStatus() != DeliveryStatus.ARRIVED_AT_RESTAURANT) {
            throw new InvalidArgumentException("Cannot mark picked up from current status: " + delivery.getStatus());
        }
        if(!otp.equalsIgnoreCase(delivery.getPickUpOtp()))
            throw new InvalidArgumentException("Incorrect pick up otp , try again");
        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(Instant.now());
        deliveryRepository.save(delivery);
// Notify OrderService -> transitions OrderStage to OUT_FOR_DELIVERY
        orderConnection.markOrderPickedUp(delivery.getOrderId(), delivery.getEstimatedDeliveryDurationSeconds());
        return DeliveryWrapper.from(delivery, false);
    }
    @Transactional
    public DeliveryWrapper confirmOrderDelivered(UUID driverId, UUID deliveryId, String otp) {
        Delivery delivery = getLockedDeliveryForDriver(driverId, deliveryId);
        if (delivery.getStatus() == DeliveryStatus.DELIVERED) {
            return DeliveryWrapper.from(delivery, false);
        }
        if (delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            throw new InvalidArgumentException("Order must be picked up before marking delivered");
        }
        orderConnection.markOrderDelivered(delivery.getOrderId(),
                new VerifyOtpRequest(otp)
        );
        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(Instant.now());
        deliveryRepository.save(delivery);
// Free up the delivery partner for new orders
        DeliveryPartner partner = partnerRepository.lockByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        partner.setBusy(false);
        partner.incrementDeliveries();
        partnerRepository.save(partner);
// Notify OrderService -> transitions OrderStage to DELIVERED
        return DeliveryWrapper.from(delivery, false);
    }

    private Delivery getLockedDeliveryForDriver(UUID driverId, UUID deliveryId) {
        Delivery delivery = deliveryRepository.lockById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        if (!Objects.equals(delivery.getDriverId(), driverId)) {
            throw new InvalidArgumentException("You are not assigned to this delivery");
        }
        return delivery;
    }




    public DeliveryWrapper getDeliveryByOrderIdForCustomer(UUID customerId, UUID orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElse(null);
        if(delivery==null)
            return null;
        if (!Objects.equals(delivery.getCustomerId(), customerId)) {
            throw new InvalidArgumentException("Unauthorized access to delivery");
        }
        return DeliveryWrapper.from(delivery, false); // Include OTP for customer
    }

    public DeliveryWrapper getDriverActiveDelivery(UUID driverId) {
        List<DeliveryStatus> activeStatuses = List.of(
                DeliveryStatus.ASSIGNED,
                DeliveryStatus.ARRIVED_AT_RESTAURANT,
                DeliveryStatus.PICKED_UP
        );
        Delivery delivery = deliveryRepository.findActiveDeliveryByDriverId(driverId, activeStatuses)
                .orElseThrow(() -> new ResourceNotFoundException("No active delivery found"));
        return DeliveryWrapper.from(delivery, true); // Hide OTP from driver
    }

    public Page getDriverDeliveryHistory(UUID driverId, int page, int size) {
        return deliveryRepository
                .findAllByDriverIdAndStatusOrderByDeliveredAtDesc(driverId, DeliveryStatus.DELIVERED, PageRequest.of(page, size))
                .map(d -> DeliveryWrapper.from(d, false));
    }

    public double getDriverEarnings(UUID driverId, Instant start, Instant end) {
        return deliveryRepository.sumDriverEarningsBetween(driverId, start, end);
    }
}