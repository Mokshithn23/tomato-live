
package com.tomato.tomato_live.location.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tomato.tomato_live.location.service.RiderPresenceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RiderLocationCleanupScheduler {

    private final RiderPresenceService riderPresenceService;


    @Scheduled(
            fixedDelayString =
                    "${app.location.cleanup-interval-ms}"
    )
    public void cleanupStaleRiders() {

        try {

            long removedCount =
                    riderPresenceService.cleanupOfflineRiders();


            if (removedCount > 0) {

                log.info(
                        "Removed {} offline riders from Redis indexes",
                        removedCount
                );
            }

        } catch (Exception exception) {

            log.error(
                    "Failed to clean up stale rider locations",
                    exception
            );
        }
    }
}
