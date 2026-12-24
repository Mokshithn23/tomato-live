
package com.tomato.tomato_live.payment.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.payment.dto.PaymentWebhookRequest;
import com.tomato.tomato_live.payment.dto.PaymentWebhookResponse;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.entity.PaymentEvent;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.repository.PaymentEventRepository;
import com.tomato.tomato_live.payment.repository.PaymentRepository;
import com.tomato.tomato_live.payment.security.VerifiedWebhook;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    private final OrderRepository orderRepository;

    private final PaymentRepository paymentRepository;

    private final PaymentEventRepository
            paymentEventRepository;

    private final PaymentEventReplayService
            paymentEventReplayService;


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PaymentWebhookResponse processPayment(
            PaymentWebhookRequest request,
            VerifiedWebhook verifiedWebhook,
            byte[] rawBody,
            String payloadHash
    ) {

        UUID orderId = request.data().orderId();


        // Step 1: Lock the order

        Order order = orderRepository
                .findByIdForUpdate(orderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );


        // Step 2: Lock the payment

        Payment payment = paymentRepository
                .findByOrderIdForUpdate(orderId)

                .orElseThrow(() ->
                        new IllegalStateException(
                                "Payment record missing for order"
                        )
                );


        // Step 3: Recheck event after acquiring locks

        Optional<PaymentEvent> existingEvent =
                paymentEventRepository
                        .findByProviderEventId(request.id());


        if (existingEvent.isPresent()) {

            return paymentEventReplayService
                    .toReplayResponse(
                            existingEvent.get(),
                            payloadHash
                    );
        }


        // Step 4: Validate payment amount

        validateAmount(request, order, payment);


        // Step 5: Validate order and payment state

        validatePaymentState(order, payment);


        // Step 6: Update payment if still pending

        if (payment.getStatus() == PaymentStatus.PENDING) {

            payment.setStatus(PaymentStatus.SUCCEEDED);

            payment.setPaidAt(Instant.now());

            paymentRepository.save(payment);
        }


        // Step 7: Create payment event audit record

        PaymentEvent event = new PaymentEvent();

        event.setProviderEventId(request.id());

        event.setEventType(request.type());

        event.setOrder(order);

        event.setPayment(payment);

        event.setPayload(
                new String(rawBody, StandardCharsets.UTF_8)
        );

        event.setPayloadHash(payloadHash);

        event.setSignatureTimestamp(
                verifiedWebhook.signatureTimestamp()
        );


        // Step 8: Persist event and check constraints

        paymentEventRepository.saveAndFlush(event);


        // Step 9: Return successful response

        return new PaymentWebhookResponse(

                request.id(),

                orderId,

                payment.getStatus(),

                true,

                false
        );
    }


    private void validateAmount(
            PaymentWebhookRequest request,
            Order order,
            Payment payment
    ) {

        if (request.data().amount()
                .compareTo(payment.getAmount()) != 0) {

            throw new BadRequestException(
                    "Payment amount does not match expected amount"
            );
        }


        if (payment.getAmount()
                .compareTo(order.getTotal()) != 0) {

            throw new IllegalStateException(
                    "Order and payment amounts are inconsistent"
            );
        }
    }


    private void validatePaymentState(
            Order order,
            Payment payment
    ) {

        // Additional success events must not
        // overwrite the original payment timestamp

        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {

            return;
        }


        if (order.getStatus() != OrderStatus.PLACED) {

            throw new ConflictException(
                    "Order is not eligible for payment confirmation"
            );
        }


        if (payment.getStatus() != PaymentStatus.PENDING) {

            throw new ConflictException(
                    "Payment cannot transition to SUCCEEDED"
            );
        }
    }
}
