
package com.tomato.tomato_live.eval.service;

import com.tomato.tomato_live.auth.entity.Role;
import com.tomato.tomato_live.auth.entity.User;
import com.tomato.tomato_live.auth.repository.UserRepository;
import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.auth.service.JwtService;

import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;

import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import com.tomato.tomato_live.eval.dto.EvalActorResponse;
import com.tomato.tomato_live.eval.dto.EvalActorsRequest;
import com.tomato.tomato_live.eval.dto.EvalActorsResponse;
import com.tomato.tomato_live.eval.dto.EvalRiderResponse;
import com.tomato.tomato_live.eval.dto.NearLocation;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.eval",
        name = "enabled",
        havingValue = "true"
)
public class EvalService {

    private final UserRepository userRepository;

    private final CustomerRepository customerRepository;

    private final RestaurantRepository restaurantRepository;

    private final RiderRepository riderRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;


    @Transactional
    public EvalActorsResponse createActors(
            EvalActorsRequest request
    ) {

        List<EvalRiderResponse> riders =
                new ArrayList<>();

        List<EvalActorResponse> restaurants =
                new ArrayList<>();

        List<EvalActorResponse> customers =
                new ArrayList<>();

        // Create an unknown random password for this batch.
        // Evaluation actors authenticate using issued JWTs.

        String passwordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );

        // Create riders

        for (int i = 0; i < request.riders(); i++) {

            riders.add(
                    createRider(
                            request.riderCapacity(),
                            passwordHash
                    )
            );
        }

        // Create restaurants

        for (int i = 0; i < request.restaurants(); i++) {

            restaurants.add(
                    createRestaurant(
                            request.near(),
                            passwordHash
                    )
            );
        }

        // Create customers

        for (int i = 0; i < request.customers(); i++) {

            customers.add(
                    createCustomer(passwordHash)
            );
        }

        return new EvalActorsResponse(
                riders,
                restaurants,
                customers
        );
    }


    private User createUser(
            Role role,
            String passwordHash
    ) {

        String uniqueId = UUID.randomUUID().toString();

        String roleName = role.name()
                .toLowerCase(Locale.ROOT);

        User user = new User();

        user.setEmail(
                roleName + "-" + uniqueId
                        + "@eval.tomato.live"
        );

        user.setFullName(
                "Eval " + role.name()
                        + " " + uniqueId.substring(0, 8)
        );

        user.setPasswordHash(passwordHash);

        user.setRole(role);

        user.setActive(true);

        return userRepository.save(user);
    }


    private EvalRiderResponse createRider(
            int capacity,
            String passwordHash
    ) {

        User user = createUser(
                Role.RIDER,
                passwordHash
        );

        Rider rider = new Rider();

        rider.setUser(user);

        rider.setCapacity(capacity);

        rider.setActive(true);

        Rider savedRider =
                riderRepository.save(rider);

        String token = generateToken(user);

        return new EvalRiderResponse(
                savedRider.getId(),
                token,
                savedRider.getCapacity()
        );
    }


    private EvalActorResponse createRestaurant(
            NearLocation near,
            String passwordHash
    ) {

        User user = createUser(
                Role.RESTAURANT,
                passwordHash
        );

        Restaurant restaurant = new Restaurant();

        restaurant.setUser(user);

        restaurant.setName(
                "Eval Restaurant "
                        + user.getId()
                        .toString()
                        .substring(0, 8)
        );

        restaurant.setAddress(
                "Evaluation Restaurant Address"
        );

        restaurant.setLatitude(
                randomLatitude(near.lat())
        );

        restaurant.setLongitude(
                randomLongitude(near.lng())
        );

        restaurant.setActive(true);

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return new EvalActorResponse(
                savedRestaurant.getId(),
                generateToken(user)
        );
    }


    private EvalActorResponse createCustomer(
            String passwordHash
    ) {

        User user = createUser(
                Role.CUSTOMER,
                passwordHash
        );

        Customer customer = new Customer();

        customer.setUser(user);

        Customer savedCustomer =
                customerRepository.save(customer);

        return new EvalActorResponse(
                savedCustomer.getId(),
                generateToken(user)
        );
    }


    private String generateToken(User user) {

        CustomUserDetails userDetails =
                new CustomUserDetails(user);

        return jwtService.generateToken(userDetails);
    }


    private double randomLatitude(double center) {

        double offset = ThreadLocalRandom.current()
                .nextDouble(-0.005, 0.005);

        return Math.max(
                -90.0,
                Math.min(90.0, center + offset)
        );
    }


    private double randomLongitude(double center) {

        double offset = ThreadLocalRandom.current()
                .nextDouble(-0.005, 0.005);

        double longitude = center + offset;

        if (longitude > 180.0) {
            longitude -= 360.0;
        }

        if (longitude < -180.0) {
            longitude += 360.0;
        }

        return longitude;
    }
}
