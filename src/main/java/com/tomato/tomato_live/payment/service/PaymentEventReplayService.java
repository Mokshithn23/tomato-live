
package com.tomato.tomato_live.payment.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.payment.dto.PaymentWebhookResponse;
import com.tomato.tomato_live.payment.entity.PaymentEvent;
import com.tomato.tomato_live.payment.repository.PaymentEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentEventReplayService {

    private final PaymentEventRepository
            paymentEventRepository;


    @Transactional(
            readOnly = true,
            propagation = Propagation.REQUIRES_NEW
    )
    public Optional<PaymentWebhookResponse> findProcessedEvent(
            String eventId,
            String payloadHash
    ) {

        return paymentEventRepository
                .findByProviderEventId(eventId)

                .map(event ->
                        toReplayResponse(event, payloadHash)
                );
    }


    public PaymentWebhookResponse toReplayResponse(
            PaymentEvent event,
            String payloadHash
    ) {

        if (!event.getPayloadHash().equals(payloadHash)) {

            throw new ConflictException(
                    "Payment event ID has already been used " +
                    "with a different payload"
            );
        }


        return new PaymentWebhookResponse(

                event.getProviderEventId(),

                event.getOrder().getId(),

                event.getPayment().getStatus(),

                true,

                true
        );
    }
}
