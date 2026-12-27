package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.Restaurant;
import feign.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Restaurant r where r.userId = :userId AND r.id = :id")
    public Optional<Restaurant> lockByUserIdAndId(UUID userId, UUID id);

//    @Query("select r from Restaurant r where r.state = :state")
//    List<Restaurant> findAllByState(String state);

    @Query("select r from Restaurant r")
    List<Restaurant> findAllRestaurant();

    @Query("select r from Restaurant r " +
            "where r.isOpen = :openNow " +
            "and r.rating >= :minRating ")
    List<Restaurant> findAllByFilter(boolean openNow, double minRating);

    List<Restaurant> findAllByUserId(UUID id);

    @Query("select r from Restaurant r where r.userId = :userId AND r.id = :id")
    Optional<Restaurant> findByUserIdAndId(UUID id, UUID restaurantId);

    @Query("SELECT DISTINCT r FROM Restaurant r " +
            "LEFT JOIN r.menu m " +
            "WHERE LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(r.subTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Restaurant> searchByKeyword(@Param("keyword") String keyword);

}
