
package com.tomato.tomato_live.outbox.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.config.OutboxProperties;
import com.tomato.tomato_live.outbox.dto.ClaimedOutboxEvent;
import com.tomato.tomato_live.outbox.entity.OutboxEvent;
import com.tomato.tomato_live.outbox.enums.OutboxStatus;
import com.tomato.tomato_live.outbox.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final OutboxEventRepository
            outboxEventRepository;

    private final OutboxProperties properties;


    @Transactional
    public Optional<ClaimedOutboxEvent> claimNextEvent() {

        Instant now = Instant.now();


        List<OutboxEvent> events =
                outboxEventRepository
                        .findPendingEventsForUpdate(now, 1);


        if (events.isEmpty()) {

            return Optional.empty();
        }


        OutboxEvent event = events.getFirst();

        UUID lockToken = UUID.randomUUID();


        event.setStatus(OutboxStatus.PROCESSING);

        event.setLockedAt(now);

        event.setLockToken(lockToken);


        return Optional.of(

                new ClaimedOutboxEvent(
                        event.getId(),
                        lockToken,
                        event.getEventType(),
                        event.getPayload()
                )
        );
    }


    @Transactional
    public int recoverStaleEvents() {

        Instant now = Instant.now();

        Instant cutoff = now.minusSeconds(
                properties.processingTimeoutSeconds()
        );


        List<OutboxEvent> staleEvents =
                outboxEventRepository
                        .findStaleEventsForUpdate(
                                cutoff,
                                properties.batchSize()
                        );


        for (OutboxEvent event : staleEvents) {

            event.setStatus(OutboxStatus.PENDING);

            event.setLockedAt(null);

            event.setLockToken(null);

            event.setNextAttemptAt(now);

            event.setLastError(
                    "Recovered abandoned processing event"
            );
        }


        return staleEvents.size();
    }
}
