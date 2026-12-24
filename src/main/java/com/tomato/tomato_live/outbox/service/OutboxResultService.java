
package com.tomato.tomato_live.outbox.service;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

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
public class OutboxResultService {

    private final OutboxEventRepository
            outboxEventRepository;

    private final OutboxProperties properties;


    @Transactional
    public boolean markPublished(
            ClaimedOutboxEvent claimedEvent
    ) {

        Optional<OutboxEvent> existing =
                findCurrentClaim(claimedEvent);


        if (existing.isEmpty()) {

            return false;
        }


        OutboxEvent event = existing.get();


        event.setStatus(OutboxStatus.PUBLISHED);

        event.setPublishedAt(Instant.now());

        event.setLockedAt(null);

        event.setLockToken(null);

        event.setLastError(null);


        return true;
    }


    @Transactional
    public boolean markFailedAttempt(
            ClaimedOutboxEvent claimedEvent,
            String error
    ) {

        Optional<OutboxEvent> existing =
                findCurrentClaim(claimedEvent);


        if (existing.isEmpty()) {

            return false;
        }


        OutboxEvent event = existing.get();


        int retryCount = event.getRetryCount() + 1;

        event.setRetryCount(retryCount);

        event.setLockedAt(null);

        event.setLockToken(null);

        event.setLastError(truncateError(error));


        if (retryCount >= properties.maxRetries()) {

            event.setStatus(OutboxStatus.FAILED);

        } else {

            long delay = calculateRetryDelay(retryCount);

            event.setStatus(OutboxStatus.PENDING);

            event.setNextAttemptAt(
                    Instant.now().plusSeconds(delay)
            );
        }


        return true;
    }


    private Optional<OutboxEvent> findCurrentClaim(
            ClaimedOutboxEvent claimedEvent
    ) {

        return outboxEventRepository

                .findByIdForUpdate(claimedEvent.id())

                .filter(event ->

                        event.getStatus()
                                == OutboxStatus.PROCESSING

                        && Objects.equals(
                                event.getLockToken(),
                                claimedEvent.lockToken()
                        )
                );
    }


    private long calculateRetryDelay(int retryCount) {

        long maxDelay =
                properties.maxRetryDelaySeconds();

        long delay = Math.min(
                properties.initialRetryDelaySeconds(),
                maxDelay
        );


        for (int i = 1; i < retryCount; i++) {

            if (delay > maxDelay / 2) {

                return maxDelay;
            }

            delay = Math.min(delay * 2, maxDelay);
        }


        return delay;
    }


    private String truncateError(String error) {

        if (error == null || error.isBlank()) {

            return "Unknown publishing error";
        }

        return error.substring(
                0,
                Math.min(error.length(), 1000)
        );
    }
}
