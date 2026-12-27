package com.OrderYourFood.AddressService.service;

import com.OrderYourFood.AddressService.dto.*;
import com.OrderYourFood.AddressService.entity.Address;
import com.OrderYourFood.AddressService.entity.EntityType;
import com.OrderYourFood.AddressService.exception.InvalidArgumentException;
import com.OrderYourFood.AddressService.exception.InvalidOperationException;
import com.OrderYourFood.AddressService.exception.ResourceNotFoundException;
import com.OrderYourFood.AddressService.repository.AddressRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
public class AddressService {

    @Value("${addressService.maximumDeliveryDistanceMeters:10000}")
    private double maximumDeliveryDistance;

    private final AddressRepository addressRepository;
    private final GeoapiService geoapiService;

    public AddressService(AddressRepository addressRepository, GeoapiService geoapiService) {
        this.addressRepository = addressRepository;
        this.geoapiService = geoapiService;
    }

    @Transactional
    public Address createAddress(CreateAddressRequest req){
        if(req.longAddress().length() > 2000)
            throw new InvalidArgumentException("long address could be atmost 2000 characters long");

        List<Address> entityAddresses = addressRepository.findAllByEntityId(req.entityId());
        if(req.entityType() != EntityType.CUSTOMER && !entityAddresses.isEmpty()){
            throw new InvalidOperationException("Cannot store multiple address for this entity");
        }
        if(!checkCoordinate(req.latitude(), req.longitude()))
            throw new InvalidArgumentException(" Invalid lat/long , culd not process Coordinate !");
        Address address = new Address(
                req.entityId(),req.entityType(),req.longAddress(),
                req.landmark(),req.pincode(),req.district(),
                req.state(), req.latitude(), req.longitude()
        );
        addressRepository.save(address);
        return address;
    }

    public boolean validateAddress(UUID id){
        Address address = addressRepository.findById(id)
                .orElse(null);
        return address!=null;
    }

    @Transactional
    public Address updateAddress(UpdateAddressRequest req){
        Address address = addressRepository.lockByEntityIdAndId(req.entityId(),req.id())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Address was found to Update")
                );
        if(req.longAddress().length() > 2000)
            throw new InvalidArgumentException("longAddress must be less than 2000 length");

        if(!req.pincode().isEmpty() && req.pincode().length()!=6)
            throw new InvalidArgumentException("Invalid pincode for update");

        if( req.longAddress()!=null && !req.longAddress().isEmpty())
            address.setLongAddress(req.longAddress());
        if(req.landmark()!=null && !req.landmark().isEmpty())
            address.setLandmark(req.landmark());
        if(req.pincode()!=null && !req.pincode().isEmpty())
            address.setPincode(req.pincode());
        if(req.state()!=null && !req.state().isEmpty())
            address.setState(req.state());
        if(req.district()!=null && !req.district().isEmpty())
            address.setDistrict(req.district());
        if(checkCoordinate(req.latitude(), req.longitude())) {
            address.setLatitude(req.latitude());
            address.setLongitude(req.longitude());
        }
        else
            throw new InvalidArgumentException("Invalid lat/long could not process coordinates !");
        //
        return addressRepository.save(address);
    }

    public boolean checkCoordinate(double latitude, double longitude){
        return !(latitude < -90) && !(latitude > 90) && !(longitude < -180) && !(longitude > 180);
    }

    //
    @Transactional
    public void deleteAddress(UUID id){
        Address address = addressRepository.lockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot find the Address mentioned !"));

        if (address.getEntityType()!=EntityType.CUSTOMER)
            throw new InvalidOperationException("Cannot delete address for this entity , try editing instead");

        addressRepository.delete(address);
    }

    //
    public Address getAddressInfo(UUID id){
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find address"));
        return address;
    }
    //
    public List<Address> getAddressInfoEntity(UUID entityId){
        List<Address> addressIterable = addressRepository.findAllByEntityId(entityId);
        if(addressIterable.isEmpty())
            return new ArrayList<>();
        return addressIterable;
    }

    public List<Address> getBatchAddressInfo(List<UUID> ids) {
        return addressRepository.findByIdIn(ids);
    }

    public GeoapifyGeocodeResponse.AddressProperties getReverseGeocode(double latitude, double longitude){
        return geoapiService.reverseGeocode(latitude, longitude)
                .orElseThrow(
                        ()->(new RuntimeException("Reverse geocoding service unavailable"))
                );
    }

    public DeliveryInfo calculateDistanceAndETA(UUID restaurantAddressId, UUID customerAddressId){
        Address rAddr = addressRepository.findById(restaurantAddressId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Restaurant Address not found"))
                );
        Address cAddr = addressRepository.findById(customerAddressId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Customer address not found"))
                );
        GeoapifyRouteResponse.Feature feature = geoapiService.getOptimizedRoute(
                List.of(new GeoapiService.LatLon(rAddr.getLatitude(), rAddr.getLongitude()),
                new GeoapiService.LatLon(cAddr.getLatitude(), cAddr.getLongitude()))
        )
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Geoservice not available"))
                );

        return new DeliveryInfo(
                completeAddress(rAddr),
                rAddr.getLatitude(), rAddr.getLongitude(),
                completeAddress(cAddr),
                cAddr.getLatitude(), cAddr.getLongitude(),
                feature.properties().distance(),
                Math.max(100, feature.properties().distance()/10),
                Duration.ofSeconds((long)feature.properties().time())
                );
    }

    private String completeAddress( Address address){
        return address.getLongAddress() +
                ", near " + address.getLandmark() +
                ", district " + address.getDistrict() +
                ", pincode " + address.getPincode() +
                ", state " + address.getState();
    }
    private String completeAddress(GeoapifyGeocodeResponse.AddressProperties address){
        return address.addressLine1() + ", " + address.addressLine2() +
                ", district " + address.district() +
                ", pincode " + address.postcode() +
                ", state " + address.city();
    }
    public DeliveryInfo calculateDistanceAndETA(UUID restaurantAddressId, double cLat, double cLon){
        Address rAddr = addressRepository.findById(restaurantAddressId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Restaurant Address not found"))
                );
        GeoapifyRouteResponse.Feature feature = geoapiService.getOptimizedRoute(
                        List.of(new GeoapiService.LatLon(rAddr.getLatitude(), rAddr.getLongitude()),
                                new GeoapiService.LatLon(cLat,cLon))
                )
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Geoservice not available"))
                );
        return new DeliveryInfo(
                completeAddress(rAddr),
                rAddr.getLatitude(), rAddr.getLongitude(),
                "your Current Location",
                cLat, cLon,
                feature.properties().distance(),
                Math.max(100, feature.properties().distance()/10),
                Duration.ofSeconds((long)feature.properties().time())
        );
    }

    public boolean isDeliveryAvailable(UUID restaurantAddressId, double customerLat, double customerLon){
        com.OrderYourFood.AddressService.dto.DeliveryInfo deliveryInfo = calculateDistanceAndETA(restaurantAddressId, customerLat, customerLon);
        return deliveryInfo.distance()<=maximumDeliveryDistance;
    }
}
