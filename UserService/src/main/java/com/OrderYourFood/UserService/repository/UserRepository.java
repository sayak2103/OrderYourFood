package com.OrderYourFood.UserService.repository;

import com.OrderYourFood.UserService.entity.User;
import com.OrderYourFood.UserService.entity.UserRole;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("select u from User u where u.email = :email and u.userRole = :userRole")
    Optional<User> findByEmailAndUserRole(String email, UserRole userRole);

    @Query("select u from User u where u.email = :email")
    List<User> findAllByEmail(String email);

    @Query("select u from User u where u.userRole = :userRole")
    List<User> findAllByUserRole(UserRole userRole);

    boolean existsByEmailAndUserRole(String email, UserRole userRole);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> lockById(UUID id);

}