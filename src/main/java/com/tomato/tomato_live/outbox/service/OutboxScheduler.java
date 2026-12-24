
package com.tomato.tomato_live.outbox.service;

import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tomato.tomato_live.config.OutboxProperties;
import com.tomato.tomato_live.outbox.dto.ClaimedOutboxEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxScheduler {

    private final OutboxProperties properties;

    private final OutboxClaimService outboxClaimService;

    private final OutboxResultService outboxResultService;

    private final RabbitEventPublisher rabbitEventPublisher;


    @Scheduled(
            fixedDelayString =
                    "${app.outbox.poll-interval-ms}"
    )
    public void publishPendingEvents() {

        int recovered =
                outboxClaimService.recoverStaleEvents();


        if (recovered > 0) {

            log.warn(
                    "Recovered {} stale outbox events",
                    recovered
            );
        }


        for (int i = 0; i < properties.batchSize(); i++) {

            Optional<ClaimedOutboxEvent> claimed =
                    outboxClaimService.claimNextEvent();


            if (claimed.isEmpty()) {

                break;
            }


            boolean continuePublishing =
                    publishEvent(claimed.get());


            if (!continuePublishing) {

                break;
            }
        }
    }


    private boolean publishEvent(
            ClaimedOutboxEvent event
    ) {

        try {

            rabbitEventPublisher.publish(event);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            log.warn(
                    "Outbox publishing interrupted: {}",
                    event.id()
            );

            // Stale recovery will reclaim this event.

            return false;

        } catch (Exception exception) {

            log.warn(
                    "Outbox publication failed: {}",
                    event.id(),
                    exception
            );


            outboxResultService.markFailedAttempt(

                    event,

                    exception.getMessage()
            );


            return false;
        }


        boolean updated =
                outboxResultService.markPublished(event);


        if (updated) {

            log.info(
                    "Outbox event published: {}",
                    event.id()
            );

        } else {

            log.warn(
                    "Published event has an expired claim: {}",
                    event.id()
            );
        }


        return true;
    }
}
