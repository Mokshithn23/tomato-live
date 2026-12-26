
package com.tomato.tomato_live.restaurant.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import com.tomato.tomato_live.restaurant.entity.Restaurant;

import jakarta.persistence.LockModeType;

@Repository
public interface RestaurantRepository
        extends JpaRepository<Restaurant, UUID> {

    Optional<Restaurant> findByUser_Id(UUID userId);

    Optional<Restaurant> findByIdAndActiveTrue(UUID id);

    List<Restaurant> findAllByActiveTrue();

    long countByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Restaurant r WHERE r.id = :id")
    Optional<Restaurant> findByIdForUpdate(
            @Param("id") UUID id
    );
}
