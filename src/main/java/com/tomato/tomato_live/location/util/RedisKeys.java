
package com.tomato.tomato_live.location.util;

import java.util.UUID;

public final class RedisKeys {

    private RedisKeys() {
    }


    public static final String RIDERS_GEO =
            "tomato:{riders}:geo";


    public static final String RIDERS_LAST_SEEN =
            "tomato:{riders}:last_seen";


    private static final String RIDER_LOCATION_PREFIX =
            "tomato:{riders}:location:";


    public static String riderLocation(UUID riderId) {

        return RIDER_LOCATION_PREFIX + riderId;
    }
}
