
package com.tomato.tomato_live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "app.location")
public record LocationProperties(

    // @defaultValue("60")
        @Positive
        long offlineThresholdSeconds,

        // @defaultValue("300")
        @Positive
        long locationTtlSeconds,

        // @defaultValue("10000")
        @Positive
        long cleanupIntervalMs,

        // @defaultValue("1000")
        @Positive
        @Max(1000)
        int cleanupBatchSize

) {

    @AssertTrue(
            message = "Location TTL must exceed offline threshold"
    )
    public boolean isTtlValid() {

        return locationTtlSeconds > offlineThresholdSeconds;
    }
}
