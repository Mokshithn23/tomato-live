
package com.tomato.tomato_live.location.repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Collection;
import java.util.Set;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.config.LocationProperties;
import com.tomato.tomato_live.location.dto.NearbyRider;
import com.tomato.tomato_live.location.dto.RiderLocation;
import com.tomato.tomato_live.location.util.RedisKeys;


@Repository
public class RiderLocationRepository {

    private final StringRedisTemplate redisTemplate;

    private final LocationProperties locationProperties;

    private final DefaultRedisScript<Long>
                riderLocationUpdateScript;

    private final DefaultRedisScript<Long>
                staleRiderCleanupScript;

        
    public RiderLocationRepository(

                StringRedisTemplate redisTemplate,

                LocationProperties locationProperties,

                @Qualifier("riderLocationUpdateScript")
                DefaultRedisScript<Long> riderLocationUpdateScript,

                @Qualifier("staleRiderCleanupScript")
                DefaultRedisScript<Long> staleRiderCleanupScript

        ) {

        this.redisTemplate = redisTemplate;

        this.locationProperties = locationProperties;

        this.riderLocationUpdateScript =
                riderLocationUpdateScript;

        this.staleRiderCleanupScript =
                staleRiderCleanupScript;
    }



    public long removeStaleRiders(

                Instant cutoff,

                int batchSize

        ) {

        List<String> keys = List.of(

                RedisKeys.RIDERS_GEO,

                RedisKeys.RIDERS_LAST_SEEN
        );


        Long removedCount = redisTemplate.execute(

                staleRiderCleanupScript,

                keys,

                Long.toString(cutoff.toEpochMilli()),

                Integer.toString(batchSize)
        );


        if (removedCount == null) {

                throw new IllegalStateException(
                        "Redis stale rider cleanup returned no result"
                );
        }


        return removedCount;
    }


    public boolean saveLocation(RiderLocation location) {

        String riderId = location.riderId().toString();


        List<String> keys = List.of(

                RedisKeys.RIDERS_GEO,

                RedisKeys.riderLocation(location.riderId()),

                RedisKeys.RIDERS_LAST_SEEN
        );


        Long result = redisTemplate.execute(

                riderLocationUpdateScript,

                keys,

                riderId,

                Double.toString(location.longitude()),

                Double.toString(location.latitude()),

                Long.toString(
                        location.updatedAt().toEpochMilli()
                ),

                Long.toString(
                        locationProperties.locationTtlSeconds()
                )
        );


        return Long.valueOf(1L).equals(result);
    }


    public Optional<RiderLocation> findLocation(UUID riderId) {

        Map<Object, Object> location =
                redisTemplate.opsForHash()
                        .entries(
                                RedisKeys.riderLocation(riderId)
                        );


        if (location.isEmpty()) {

            return Optional.empty();
        }


        double latitude = Double.parseDouble(
                location.get("latitude").toString()
        );


        double longitude = Double.parseDouble(
                location.get("longitude").toString()
        );


        long updatedAt = Long.parseLong(
                location.get("updated_at").toString()
        );


        return Optional.of(

                new RiderLocation(

                        riderId,

                        latitude,

                        longitude,

                        Instant.ofEpochMilli(updatedAt)
                )
        );
    }


    public Optional<Instant> findLastSeen(UUID riderId) {

        Double timestamp = redisTemplate.opsForZSet()
                .score(
                        RedisKeys.RIDERS_LAST_SEEN,
                        riderId.toString()
                );


        if (timestamp == null) {

            return Optional.empty();
        }


        return Optional.of(
                Instant.ofEpochMilli(timestamp.longValue())
        );
    }


    public boolean isOnline(UUID riderId) {

        Instant cutoff = Instant.now().minusSeconds(
                locationProperties.offlineThresholdSeconds()
        );


        return findLastSeen(riderId)

                .map(lastSeen ->
                        !lastSeen.isBefore(cutoff)
                )

                .orElse(false);
    }


    public List<NearbyRider> findNearbyRiders(

            double latitude,

            double longitude,

            double radiusKm

    ) {

        Point center = new Point(
                longitude,
                latitude
        );


        Distance radius = new Distance(
                radiusKm,
                Metrics.KILOMETERS
        );


        RedisGeoCommands.GeoSearchCommandArgs arguments =
                RedisGeoCommands.GeoSearchCommandArgs
                        .newGeoSearchArgs()
                        .includeDistance()
                        .sortAscending();


        GeoResults<RedisGeoCommands.GeoLocation<String>>
                results = redisTemplate.opsForGeo()
                .search(

                        RedisKeys.RIDERS_GEO,

                        GeoReference.fromCoordinate(center),

                        radius,

                        arguments
                );


        if (results == null) {

            return List.of();
        }


        List<NearbyRider> nearbyRiders =
                new ArrayList<>();


        for (
                GeoResult<RedisGeoCommands.GeoLocation<String>>
                        result : results
        ) {

            UUID riderId = UUID.fromString(
                    result.getContent().getName()
            );


            double distanceKm =
                    result.getDistance().getValue();


            nearbyRiders.add(

                    new NearbyRider(
                            riderId,
                            distanceKm
                    )
            );
        }


        return nearbyRiders;
    }

    public long countOnlineRiders(
        Collection<UUID> activeRiderIds
        ) {

        Instant cutoff = Instant.now().minusSeconds(
                locationProperties.offlineThresholdSeconds()
        );

        Set<String> onlineRiderIds =
                redisTemplate.opsForZSet().rangeByScore(
                        RedisKeys.RIDERS_LAST_SEEN,
                        cutoff.toEpochMilli(),
                        Double.POSITIVE_INFINITY
                );

        if (onlineRiderIds == null
                || onlineRiderIds.isEmpty()) {

                return 0L;
        }

        return activeRiderIds.stream()
                .map(UUID::toString)
                .filter(onlineRiderIds::contains)
                .count();
    }
}
