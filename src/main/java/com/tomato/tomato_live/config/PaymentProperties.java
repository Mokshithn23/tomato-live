
package com.tomato.tomato_live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "app.payment")
public record PaymentProperties(

        @NotBlank
        String webhookSecret,

        @Positive
        long signatureToleranceSeconds

) {

    @Override
    public String toString() {

        return "PaymentProperties[" +
                "webhookSecret=REDACTED, " +
                "signatureToleranceSeconds=" +
                signatureToleranceSeconds + "]";
    }
}
