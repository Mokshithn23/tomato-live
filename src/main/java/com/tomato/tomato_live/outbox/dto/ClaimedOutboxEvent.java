
package com.tomato.tomato_live.outbox.dto;

import java.util.UUID;

public record ClaimedOutboxEvent(

        UUID id,

        UUID lockToken,

        String eventType,

        String payload

) {
}
