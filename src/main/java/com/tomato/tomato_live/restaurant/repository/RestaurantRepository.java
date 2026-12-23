
package com.tomato.tomato_live.restaurant.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.restaurant.entity.Restaurant;

@Repository
public interface RestaurantRepository
        extends JpaRepository<Restaurant, UUID> {

    Optional<Restaurant> findByUser_Id(UUID userId);

    Optional<Restaurant> findByIdAndActiveTrue(UUID id);

    List<Restaurant> findAllByActiveTrue();
}
