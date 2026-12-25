
package com.tomato.tomato_live.dispatch.consumer;

import java.util.UUID;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.tomato.tomato_live.config.RabbitMqConfig;
import com.tomato.tomato_live.dispatch.dto.DispatchResult;
import com.tomato.tomato_live.dispatch.service.DispatchService;
import com.tomato.tomato_live.outbox.dto.OrderReadyEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderReadyConsumer {

    private final ObjectMapper objectMapper;

    private final DispatchService dispatchService;


    @RabbitListener(

            queues = RabbitMqConfig.DISPATCH_QUEUE,

            containerFactory =
                    "dispatchRabbitListenerContainerFactory"
    )
    public void consume(Message message) {

        String messageId = message
                .getMessageProperties()
                .getMessageId();


        // 1. Validate and deserialize the message

        OrderReadyEvent event =
                parseEvent(message);


        UUID orderId = event.orderId();


        log.info(
                "Received ORDER_READY event: " +
                "messageId={}, orderId={}",

                messageId,

                orderId
        );


        // 2. Execute dispatch

        DispatchResult result =
                dispatchService.dispatchOrder(orderId);


        // 3. Handle the dispatch outcome

        switch (result.outcome()) {

            case OFFER_CREATED -> log.info(

                    "Rider offer created: " +
                    "orderId={}, riderId={}, offerId={}",

                    orderId,

                    result.riderId(),

                    result.offerId()
            );


            case PENDING_OFFER_EXISTS,
                 ALREADY_ASSIGNED -> log.debug(

                    "Dispatch already processed: " +
                    "orderId={}, outcome={}",

                    orderId,

                    result.outcome()
            );


            case ORDER_NOT_READY,
                 ORDER_NOT_FOUND -> log.warn(

                    "Ignoring stale dispatch event: " +
                    "orderId={}, outcome={}",

                    orderId,

                    result.outcome()
            );


            case NO_AVAILABLE_RIDERS,
                 RIDER_UNAVAILABLE -> log.info(

                    "No rider currently available: " +
                    "orderId={}. Awaiting redispatch.",

                    orderId
            );
        }
    }


    private OrderReadyEvent parseEvent(Message message) {

        String eventType = message

                .getMessageProperties()

                .getHeader("event_type");


        if (!"ORDER_READY".equals(eventType)) {

            throw new AmqpRejectAndDontRequeueException(
                    "Unsupported dispatch event type"
            );
        }


        OrderReadyEvent event;

        try {

            event = objectMapper.readValue(

                    message.getBody(),

                    OrderReadyEvent.class
            );

        } catch (Exception exception) {

            throw new AmqpRejectAndDontRequeueException(

                    "Invalid ORDER_READY message payload",

                    exception
            );
        }


        if (event == null || event.orderId() == null) {

            throw new AmqpRejectAndDontRequeueException(
                    "ORDER_READY event is missing order_id"
            );
        }

        return event;
    }
}
