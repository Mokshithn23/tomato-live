
package com.tomato.tomato_live.location.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.security.ActorAccessService;
import com.tomato.tomato_live.config.LocationProperties;
import com.tomato.tomato_live.location.dto.RiderLocation;
import com.tomato.tomato_live.location.dto.RiderLocationRequest;
import com.tomato.tomato_live.location.dto.RiderLocationResponse;
import com.tomato.tomato_live.location.repository.RiderLocationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RiderLocationService {

    private final ActorAccessService actorAccessService;

    private final RiderLocationRepository riderLocationRepository;

    private final LocationProperties locationProperties;


    public RiderLocationResponse updateLocation(

            UUID riderId,

            RiderLocationRequest request

    ) {

        Instant receivedAt = Instant.now();


        actorAccessService.requireRiderOwnership(riderId);


        validateCoordinates(
                request.lat(),
                request.lng()
        );


        RiderLocation location = new RiderLocation(

                riderId,

                request.lat(),

                request.lng(),

                receivedAt
        );


        boolean updated =
                riderLocationRepository.saveLocation(location);


        RiderLocation currentLocation =
                riderLocationRepository.findLocation(riderId)

                        .orElseThrow(() ->
                                new ConflictException(
                                        "Current rider location is unavailable. Retry the update."
                                )
                        );


        boolean online = !currentLocation.updatedAt()
                .isBefore(
                        Instant.now().minusSeconds(
                                locationProperties.offlineThresholdSeconds()
                        )
                );


        return new RiderLocationResponse(

                currentLocation.riderId(),

                currentLocation.latitude(),

                currentLocation.longitude(),

                online,

                updated,

                currentLocation.updatedAt()
        );
    }


    private void validateCoordinates(
            Double latitude,
            Double longitude
    ) {

        if (latitude == null || longitude == null) {

            throw new BadRequestException(
                    "Latitude and longitude are required"
            );
        }


        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)) {

            throw new BadRequestException(
                    "Coordinates must be finite numbers"
            );
        }


        if (latitude < -85.05112878
                || latitude > 85.05112878) {

            throw new BadRequestException(
                    "Latitude is outside the Redis GEO supported range"
            );
        }


        if (longitude < -180.0
                || longitude > 180.0) {

            throw new BadRequestException(
                    "Longitude must be between -180 and 180"
            );
        }
    }
}
