
package com.tomato.tomato_live.payment.service;

import java.util.Set;

import org.springframework.stereotype.Component;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.payment.dto.PaymentWebhookRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class PaymentWebhookParser {

    private final ObjectMapper objectMapper;

    private final Validator validator;


    public PaymentWebhookRequest parse(byte[] rawBody) {

        PaymentWebhookRequest request;

        try {

            request = objectMapper.readValue(
                    rawBody,
                    PaymentWebhookRequest.class
            );

        } catch (tools.jackson.core.JacksonException exception) {

            throw new BadRequestException(
                    "Invalid payment webhook JSON"
            );
        }


        if (request == null) {

            throw new BadRequestException(
                    "Payment webhook body is required"
            );
        }


        Set<ConstraintViolation<PaymentWebhookRequest>>
                violations = validator.validate(request);


        if (!violations.isEmpty()) {

            String message = violations.stream()

                    .map(violation ->
                            violation.getPropertyPath()
                                    + ": "
                                    + violation.getMessage()
                    )

                    .sorted()

                    .findFirst()

                    .orElse("Invalid webhook request");


            throw new BadRequestException(message);
        }


        if (!"payment.succeeded".equals(request.type())) {

            throw new BadRequestException(
                    "Unsupported payment event type"
            );
        }


        return request;
    }
}
