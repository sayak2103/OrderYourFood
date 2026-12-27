package com.OrderYourFood.PaymentService.repository;

import com.OrderYourFood.PaymentService.entity.Refund;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefundRepository extends JpaRepository<Refund, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Refund p where p.id = :id")
    Optional<Refund> lockById(UUID id);

    Optional<Refund> findByIdempotenceKey(UUID idempotenceKey);
}
