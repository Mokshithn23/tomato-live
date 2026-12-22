
package com.tomato.tomato_live.common.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class DateTimeUtil {

    public static final ZoneId IST =
            ZoneId.of("Asia/Kolkata");

    private DateTimeUtil() {
    }

    public static Instant now() {
        return Instant.now();
    }

    public static ZonedDateTime nowIST() {
        return ZonedDateTime.now(IST);
    }

    public static LocalDateTime nowLocalIST() {
        return LocalDateTime.now(IST);
    }

    public static OffsetDateTime toIST(Instant instant) {

        if (instant == null) {
            return null;
        }

        return instant.atZone(IST)
                .toOffsetDateTime();
    }

    public static Instant toInstant(
            LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }

        return localDateTime.atZone(IST)
                .toInstant();
    }
}
