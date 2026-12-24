
package com.tomato.tomato_live.payment.security;

import java.time.Instant;

public record VerifiedWebhook(

        Instant signatureTimestamp

) {
}
