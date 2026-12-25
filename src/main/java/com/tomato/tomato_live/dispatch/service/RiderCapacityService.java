
package com.tomato.tomato_live.dispatch.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.dispatch.dto.RiderCandidate;
import com.tomato.tomato_live.dispatch.dto.RiderCapacity;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RiderCapacityService {

    private static final Set<RiderAssignmentStatus>
            ACTIVE_ASSIGNMENT_STATUSES = Set.of(

                    RiderAssignmentStatus.ASSIGNED,

                    RiderAssignmentStatus.PICKED_UP
            );


    private final RiderRepository riderRepository;

    private final RiderOfferRepository riderOfferRepository;

    private final RiderAssignmentRepository
            riderAssignmentRepository;


    // 1. Retrieve current capacity information

    @Transactional(readOnly = true)
    public RiderCapacity getCapacity(UUID riderId) {

        Rider rider = riderRepository.findById(riderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found"
                        )
                );

        return calculateCapacity(
                rider,
                Instant.now()
        );
    }


    // 2. Check whether a rider appears available

    @Transactional(readOnly = true)
    public boolean hasAvailableCapacity(UUID riderId) {

        Rider rider = riderRepository
                .findByIdAndActiveTrue(riderId)
                .orElse(null);

        if (rider == null) {

            return false;
        }

        return calculateCapacity(
                rider,
                Instant.now()
        ).hasAvailableCapacity();
    }


    // 3. Filter candidates without changing their ranking

    @Transactional(readOnly = true)
    public List<RiderCandidate> filterAvailableCandidates(
            List<RiderCandidate> candidates
    ) {

        List<RiderCandidate> availableCandidates =
                new ArrayList<>();

        Instant now = Instant.now();

        for (RiderCandidate candidate : candidates) {

            Rider rider = riderRepository
                    .findByIdAndActiveTrue(
                            candidate.riderId()
                    )
                    .orElse(null);

            if (rider == null) {

                continue;
            }

            RiderCapacity capacity =
                    calculateCapacity(rider, now);

            if (capacity.hasAvailableCapacity()) {

                availableCandidates.add(candidate);
            }
        }

        return List.copyOf(availableCandidates);
    }


    // 4. Calculate capacity while holding the rider lock

    @Transactional(propagation = Propagation.MANDATORY)
    public RiderCapacity getCapacityForUpdate(
            UUID riderId
    ) {

        Rider rider = riderRepository
                .findByIdForUpdate(riderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found"
                        )
                );

        return calculateCapacity(
                rider,
                Instant.now()
        );
    }


    // 5. Centralized capacity calculation

    private RiderCapacity calculateCapacity(
            Rider rider,
            Instant now
    ) {

        long activeAssignments =
                riderAssignmentRepository
                        .countByRider_IdAndStatusIn(

                                rider.getId(),

                                ACTIVE_ASSIGNMENT_STATUSES
                        );


        long pendingOffers =
                riderOfferRepository
                        .countByRider_IdAndStatusAndExpiresAtAfter(

                                rider.getId(),

                                RiderOfferStatus.PENDING,

                                now
                        );


        return new RiderCapacity(

                rider.getId(),

                rider.getCapacity(),

                activeAssignments,

                pendingOffers
        );
    }
}
