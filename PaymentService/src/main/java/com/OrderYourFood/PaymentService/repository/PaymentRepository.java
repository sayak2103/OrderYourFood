package com.OrderYourFood.PaymentService.repository;

import com.OrderYourFood.PaymentService.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> lockById(UUID id);

    Optional<Payment> findByIdempotenceKey(UUID idempotenceKey);


    @Query("select e from Payment e where e.publishedAt is null and e.triggerAt <= :now")
    List<Payment> findAllToTrigger(Instant now);

    @Query("select e from Payment e where e.expiryPublishedAt is null and e.expiryTriggerAt <= :now")
    List<Payment> findAllExpiryToTrigger(Instant now);

    List<Payment> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
}
