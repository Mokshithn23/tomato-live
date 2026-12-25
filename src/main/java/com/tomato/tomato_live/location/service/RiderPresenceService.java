
package com.tomato.tomato_live.location.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.tomato.tomato_live.config.LocationProperties;
import com.tomato.tomato_live.location.dto.NearbyRider;
import com.tomato.tomato_live.location.repository.RiderLocationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RiderPresenceService {

    private final RiderLocationRepository
            riderLocationRepository;

    private final LocationProperties
            locationProperties;


    public boolean isRiderOnline(UUID riderId) {

        return riderLocationRepository.isOnline(riderId);
    }


    public List<NearbyRider> findNearbyOnlineRiders(

            double latitude,

            double longitude,

            double radiusKm

    ) {

        return riderLocationRepository

                .findNearbyRiders(
                        latitude,
                        longitude,
                        radiusKm
                )

                .stream()

                .filter(rider ->
                        isRiderOnline(rider.riderId())
                )

                .toList();
    }


    public long cleanupOfflineRiders() {

        Instant cutoff = Instant.now()

                .minusSeconds(
                        locationProperties.offlineThresholdSeconds()
                );


        return riderLocationRepository.removeStaleRiders(

                cutoff,

                locationProperties.cleanupBatchSize()
        );
    }
}
