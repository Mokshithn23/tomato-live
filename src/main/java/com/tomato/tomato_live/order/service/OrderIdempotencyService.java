
package com.tomato.tomato_live.order.service;

import com.tomato.tomato_live.common.exception.BadRequestException;

import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.OrderCreationResult;
import com.tomato.tomato_live.order.dto.OrderResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderIdempotencyService {

    private final OrderRequestHashService
            orderRequestHashService;

    private final OrderReplayService
            orderReplayService;

    private final OrderCreationService
            orderCreationService;


    public OrderCreationResult createOrder(
            CreateOrderRequest request,
            String idempotencyKey
    ) {

        // Step 1: Validate key

        validateKey(idempotencyKey);


        // Step 2: Generate request hash

        String requestHash =
                orderRequestHashService.generateHash(request);


        // Step 3: Check existing order

        Optional<OrderResponse> existingOrder =
                orderReplayService.findExistingOrder(
                        idempotencyKey,
                        requestHash
                );

        if (existingOrder.isPresent()) {

            return new OrderCreationResult(
                    existingOrder.get(),
                    true
            );
        }


        // Step 4: Attempt new order creation

        try {

            OrderResponse response =
                    orderCreationService.createOrder(
                            request,
                            idempotencyKey,
                            requestHash
                    );

            return new OrderCreationResult(
                    response,
                    false
            );

        } catch (DataIntegrityViolationException exception) {

            // Step 5: Recover after transaction rollback

            Optional<OrderResponse> concurrentOrder =
                    orderReplayService.findExistingOrder(
                            idempotencyKey,
                            requestHash
                    );

            if (concurrentOrder.isPresent()) {

                return new OrderCreationResult(
                        concurrentOrder.get(),
                        true
                );
            }

            // Not a recoverable duplicate request

            throw exception;
        }
    }


    private void validateKey(String key) {

        if (key == null || key.isBlank()) {

            throw new BadRequestException(
                    "Idempotency-Key header is required"
            );
        }

        if (key.length() > 255) {

            throw new BadRequestException(
                    "Idempotency-Key cannot exceed 255 characters"
            );
        }

        if (!key.matches("[A-Za-z0-9._:-]+")) {

            throw new BadRequestException(
                    "Idempotency-Key contains invalid characters"
            );
        }
    }
}
