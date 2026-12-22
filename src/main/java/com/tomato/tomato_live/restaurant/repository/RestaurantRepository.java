
package com.tomato.tomato_live.restaurant.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.tomato.tomato_live.auth.entity.Restaurant;

@Repository
public interface RestaurantRepository
        extends JpaRepository<Restaurant, UUID> {

    Optional<Restaurant> findByUser_Id(UUID userId);

    Optional<Restaurant> findByIdAndActiveTrue(UUID id);

    List<Restaurant> findAllByActiveTrue();

}
