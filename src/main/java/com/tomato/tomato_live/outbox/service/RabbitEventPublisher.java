
package com.tomato.tomato_live.outbox.service;

import com.tomato.tomato_live.config.RabbitMqConfig;
import com.tomato.tomato_live.outbox.dto.ClaimedOutboxEvent;

import lombok.RequiredArgsConstructor;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;

import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RabbitEventPublisher {

    private final RabbitTemplate rabbitTemplate;


    public void publish(
            ClaimedOutboxEvent event
    ) throws Exception {

        String routingKey = resolveRoutingKey(
                event.eventType()
        );


        Message message = MessageBuilder

                .withBody(
                        event.payload()
                                .getBytes(StandardCharsets.UTF_8)
                )

                .setContentType("application/json")

                .setContentEncoding("UTF-8")

                .setMessageId(event.id().toString())

                .setHeader(
                        "event_type",
                        event.eventType()
                )

                .setDeliveryMode(
                        MessageDeliveryMode.PERSISTENT
                )

                .build();


        CorrelationData correlationData =
                new CorrelationData(
                        event.lockToken().toString()
                );


        rabbitTemplate.send(

                RabbitMqConfig.ORDER_EXCHANGE,

                routingKey,

                message,

                correlationData
        );


        CorrelationData.Confirm confirm =
                correlationData.getFuture()
                        .get(5, TimeUnit.SECONDS);


        if (!confirm.isAck()) {

            throw new IllegalStateException(
                    "RabbitMQ rejected the message"
            );
        }


        if (correlationData.getReturned() != null) {

            throw new IllegalStateException(
                    "RabbitMQ message could not be routed"
            );
        }
    }


    private String resolveRoutingKey(String eventType) {

        return switch (eventType) {

            case "ORDER_READY" ->

                    RabbitMqConfig.ORDER_READY_ROUTING_KEY;

            default ->

                    throw new IllegalArgumentException(
                            "Unsupported outbox event type: "
                                    + eventType
                    );
        };
    }
}
