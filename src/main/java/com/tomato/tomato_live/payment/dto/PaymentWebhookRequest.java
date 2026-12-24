
package com.tomato.tomato_live.payment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentWebhookRequest(

        @NotBlank
        @Size(max = 255)
        String id,

        @NotBlank
        @Size(max = 100)
        String type,

        @Valid
        @NotNull
        PaymentWebhookData data

) {
}
