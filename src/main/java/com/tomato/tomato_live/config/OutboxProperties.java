
package com.tomato.tomato_live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "app.outbox")
public record OutboxProperties(

        @Positive
        long pollIntervalMs,

        @Positive
        int batchSize,

        @Positive
        int maxRetries,

        @Positive
        long initialRetryDelaySeconds,

        @Positive
        long maxRetryDelaySeconds,

        @Positive
        long processingTimeoutSeconds

) {
}
