
package com.tomato.tomato_live.payment.service;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.payment.dto.PaymentWebhookRequest;
import com.tomato.tomato_live.payment.dto.PaymentWebhookResponse;
import com.tomato.tomato_live.payment.security.VerifiedWebhook;
import com.tomato.tomato_live.payment.security.WebhookSignatureVerifier;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentWebhookService {

    private static final int MAX_PAYLOAD_SIZE =
            64 * 1024;

    private final WebhookSignatureVerifier
            webhookSignatureVerifier;

    private final PaymentWebhookParser
            paymentWebhookParser;

    private final PaymentPayloadHashService
            paymentPayloadHashService;

    private final PaymentEventReplayService
            paymentEventReplayService;

    private final PaymentProcessingService
            paymentProcessingService;


    public PaymentWebhookResponse handleWebhook(
            String signatureHeader,
            byte[] rawBody
    ) {

        // Step 1: Validate payload size

        if (rawBody != null
                && rawBody.length > MAX_PAYLOAD_SIZE) {

            throw new BadRequestException(
                    "Webhook payload exceeds allowed size"
            );
        }


        // Step 2: Authenticate webhook

        VerifiedWebhook verifiedWebhook =
                webhookSignatureVerifier.verify(
                        signatureHeader,
                        rawBody
                );


        // Step 3: Deserialize and validate JSON

        PaymentWebhookRequest request =
                paymentWebhookParser.parse(rawBody);


        // Step 4: Calculate payload hash

        String payloadHash =
                paymentPayloadHashService
                        .generateHash(rawBody);


        // Step 5: Check for existing event

        Optional<PaymentWebhookResponse> existing =
                paymentEventReplayService
                        .findProcessedEvent(
                                request.id(),
                                payloadHash
                        );


        if (existing.isPresent()) {

            return existing.get();
        }


        // Step 6: Process event in a separate transaction

        try {

            return paymentProcessingService
                    .processPayment(
                            request,
                            verifiedWebhook,
                            rawBody,
                            payloadHash
                    );

        } catch (DataIntegrityViolationException exception) {

            // Step 7: Recover from concurrent insertion

            Optional<PaymentWebhookResponse> replay =
                    paymentEventReplayService
                            .findProcessedEvent(
                                    request.id(),
                                    payloadHash
                            );


            if (replay.isPresent()) {

                return replay.get();
            }


            // Not a recoverable duplicate event

            throw exception;
        }
    }
}
