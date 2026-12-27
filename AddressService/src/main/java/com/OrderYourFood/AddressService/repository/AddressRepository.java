package com.OrderYourFood.AddressService.repository;

import com.OrderYourFood.AddressService.entity.Address;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

//    Optional<Address> findById(UUID id);

//    List<Address> findAllById(Iterable<UUID> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Address a where a.id = :id")
    Optional<Address> lockById(UUID id);

    @Query("select a from Address a where a.entityId = :entityId")
    List<Address> findAllByEntityId(UUID entityId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Address a where a.entityId = :entityId and a.id = :id")
    Optional<Address> lockByEntityIdAndId(UUID entityId, UUID id);

    @Query("select a from Address a where a.entityId = :entityId and a.id = :id")
    Optional<Address> findByEntityIdAndId(UUID entityId, UUID id);

    List<Address> findByIdIn(Collection<UUID> ids);
}
