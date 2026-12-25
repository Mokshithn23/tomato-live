
package com.tomato.tomato_live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "app.dispatch")
public record DispatchProperties(

        @DefaultValue("30")
        @Positive
        long offerTimeoutSeconds,

        @DefaultValue("5")
        @DecimalMin("0.1")
        @DecimalMax("50.0")
        double searchRadiusKm,

        @DefaultValue("10")
        @Positive
        long retryDelaySeconds,

        @DefaultValue("1000")
        @Positive
        long expiryScanIntervalMs

) {
}
