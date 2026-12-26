
package com.tomato.tomato_live.tracking.util;

public final class DistanceUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private static final double AVERAGE_RIDER_SPEED_KMH = 25.0;


    private DistanceUtil() {
    }


    public static double calculateDistanceKm(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2
    ) {

        validateCoordinates(latitude1, longitude1);

        validateCoordinates(latitude2, longitude2);


        // Convert coordinate differences into radians

        double latitudeDifference =
                Math.toRadians(latitude2 - latitude1);

        double longitudeDifference =
                Math.toRadians(longitude2 - longitude1);


        // Convert latitudes into radians

        double latitude1Radians =
                Math.toRadians(latitude1);

        double latitude2Radians =
                Math.toRadians(latitude2);


        // Haversine formula

        double a =
                Math.pow(
                        Math.sin(latitudeDifference / 2),
                        2
                )
                +
                Math.cos(latitude1Radians)
                *
                Math.cos(latitude2Radians)
                *
                Math.pow(
                        Math.sin(longitudeDifference / 2),
                        2
                );


        // Prevent floating-point precision errors

        a = Math.max(0.0, Math.min(1.0, a));


        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );


        return EARTH_RADIUS_KM * c;
    }


    public static long calculateEtaMinutes(
            double distanceKm
    ) {

        if (!Double.isFinite(distanceKm)
                || distanceKm < 0) {

            throw new IllegalArgumentException(
                    "Distance must be finite and non-negative"
            );
        }


        double minutes =
                (distanceKm / AVERAGE_RIDER_SPEED_KMH)
                        * 60;


        return (long) Math.ceil(minutes);
    }


    private static void validateCoordinates(
            double latitude,
            double longitude
    ) {

        if (!Double.isFinite(latitude)
                || latitude < -90
                || latitude > 90) {

            throw new IllegalArgumentException(
                    "Invalid latitude"
            );
        }


        if (!Double.isFinite(longitude)
                || longitude < -180
                || longitude > 180) {

            throw new IllegalArgumentException(
                    "Invalid longitude"
            );
        }
    }
}
