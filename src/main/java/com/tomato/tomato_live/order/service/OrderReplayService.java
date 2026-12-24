
package com.tomato.tomato_live.order.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.security.ActorAccessService;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.entity.IdempotencyKey;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.mapper.OrderMapper;
import com.tomato.tomato_live.order.repository.IdempotencyKeyRepository;
import com.tomato.tomato_live.order.repository.OrderItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderReplayService {

    private final ActorAccessService actorAccessService;

    private final IdempotencyKeyRepository
            idempotencyKeyRepository;

    private final OrderItemRepository orderItemRepository;

    private final OrderMapper orderMapper;


    @Transactional(
            readOnly = true,
            propagation = Propagation.REQUIRES_NEW
    )
    public Optional<OrderResponse> findExistingOrder(
            String idempotencyKey,
            String requestHash
    ) {

        UUID customerId =
                actorAccessService.getCurrentCustomerId();

        Optional<IdempotencyKey> existingKey =
                idempotencyKeyRepository
                        .findByCustomer_IdAndIdempotencyKey(
                                customerId,
                                idempotencyKey
                        );

        if (existingKey.isEmpty()) {

            return Optional.empty();
        }

        IdempotencyKey record = existingKey.get();

        if (!record.getRequestHash().equals(requestHash)) {

            throw new ConflictException(
                    "Idempotency key has already been used "
                    + "with a different request"
            );
        }

        Order order = record.getOrder();

        List<OrderItem> items =
                orderItemRepository.findByOrder_Id(
                        order.getId()
                );

        OrderResponse response =
                orderMapper.toResponse(
                        order,
                        items,
                        "PENDING"
                );

        return Optional.of(response);
    }
}
