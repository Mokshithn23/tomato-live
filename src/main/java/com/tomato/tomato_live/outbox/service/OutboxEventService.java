
package com.tomato.tomato_live.outbox.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.outbox.dto.OrderReadyEvent;
import com.tomato.tomato_live.outbox.entity.OutboxEvent;
import com.tomato.tomato_live.outbox.enums.OutboxStatus;
import com.tomato.tomato_live.outbox.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class OutboxEventService {

    private final OutboxEventRepository
            outboxEventRepository;

    private final ObjectMapper objectMapper;


    @Transactional(propagation = Propagation.MANDATORY)
    public void createOrderReadyEvent(UUID orderId) {

        OrderReadyEvent payload =
                new OrderReadyEvent(orderId);


        OutboxEvent event = new OutboxEvent();

        event.setAggregateType("ORDER");

        event.setAggregateId(orderId);

        event.setEventType("ORDER_READY");

        event.setPayload(
                objectMapper.writeValueAsString(payload)
        );

        event.setStatus(OutboxStatus.PENDING);

        event.setRetryCount(0);

        event.setNextAttemptAt(Instant.now());


        outboxEventRepository.save(event);
    }
}
