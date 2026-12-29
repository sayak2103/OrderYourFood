package com.OrderYourFood.NotificationService.service;

import com.OrderYourFood.NotificationService.dto.DeliveryWrapper;
import com.OrderYourFood.NotificationService.dto.DriverLocationResponse;
import com.OrderYourFood.NotificationService.dto.NotificationEventDto;
import com.OrderYourFood.NotificationService.repository.DeliveryConnection;
import com.OrderYourFood.NotificationService.repository.DriverGeoRedisRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DriverLiveLocaionUpdate {

    private static final Logger log = LoggerFactory.getLogger(DriverLiveLocaionUpdate.class);

    private final SseEmitterService emitterService;
    private final DriverGeoRedisRepository driverGeoRedisRepository;
    private final DeliveryConnection deliveryConnection;

    // maps driver --> List<customer>
    private final Map<String, List<String>> driverCustomerLink= new ConcurrentHashMap<>();

    public DriverLiveLocaionUpdate(SseEmitterService emitterService, DriverGeoRedisRepository driverGeoRedisRepository, DeliveryConnection deliveryConnection) {
        this.emitterService = emitterService;
        this.driverGeoRedisRepository = driverGeoRedisRepository;
        this.deliveryConnection = deliveryConnection;
    }

    public SseEmitter subscribeForLocation(String customerId, String orderId){
        DeliveryWrapper delivery = deliveryConnection.getDeliveryDetails(UUID.fromString(orderId));
        if(delivery==null){
            throw new RuntimeException("Delivery not assigned yet, for this order.");
        }
        if(!delivery.customerId().toString().equals(customerId)){
            throw new RuntimeException(" Sbuscription access denied !");
        }
        String driverId = delivery.driverId().toString();
        driverCustomerLink.computeIfAbsent(driverId, key -> new CopyOnWriteArrayList<>());
        List<String> subscribedCustomers = driverCustomerLink.get(driverId);
        if(!subscribedCustomers.contains(customerId)) {
            subscribedCustomers.add(customerId);
            log.info("Registered customer :{} for live location of driver : {}", customerId, driverId);
        }
        SseEmitter emitter = emitterService.createEmitter(customerId);
        return emitter;
    }

    public void unSubscribeForLocation(String customerId, String orderId){
        if(orderId==null)
            return;
        DeliveryWrapper delivery = deliveryConnection.getDeliveryDetails(UUID.fromString(orderId));
        if(delivery==null){
            throw new RuntimeException("cannot find the delivery details");
        }
        if(delivery.driverId()==null)
            return;
        String driverId = delivery.driverId().toString();
        List<String> customersSubscribed = driverCustomerLink.get(driverId);
        //
        if(customersSubscribed==null)
            return;
        if(!customersSubscribed.isEmpty()){
            customersSubscribed.remove(customerId);
        }
        if(customersSubscribed.isEmpty())
            driverCustomerLink.remove(driverId);
    }

    @Scheduled(fixedRate = 2000L)
    public void sendDriverLocationToUsers(){
        driverCustomerLink.forEach((driverId, customersSubscribed) ->{
            DriverLocationResponse location = driverGeoRedisRepository.getDriverLocation(driverId)
                    .orElse(null);
            if(location!=null){
                Map<String, Object> payload = Map.of(
                        "driverId", location.driverId(),
                        "latitude", location.latitude(),
                        "longitude", location.longitude(),
                        "updatedAt", location.updatedAt()
                );
                for(String customer : customersSubscribed){
                    boolean isAlive = emitterService.sendToUser(customer,
                            new NotificationEventDto(
                                    null, customer, "CUSTOMER",
                                    "LOCATION_UPDATE", driverId, null,
                                    payload, Instant.now()
                            )
                    );
                    if(!isAlive)
                        customersSubscribed.remove(customer);
                }
            }
        });
    }

}
