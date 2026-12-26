
package com.tomato.tomato_live.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String ORDER_EXCHANGE =
            "tomato.order.exchange";

    public static final String DISPATCH_QUEUE =
            "tomato.dispatch.queue";

    public static final String ORDER_READY_ROUTING_KEY =
            "order.ready";


    public static final String DISPATCH_DLX =
        "tomato.dispatch.dlx";

    public static final String DISPATCH_DLQ =
        "tomato.dispatch.dlq";

    public static final String DISPATCH_FAILED_ROUTING_KEY =
        "dispatch.failed";


    @Bean
    public ConnectionFactory rabbitConnectionFactory(

            @Value("${spring.rabbitmq.host:localhost}")
            String host,

            @Value("${spring.rabbitmq.port:5672}")
            int port,

            @Value("${spring.rabbitmq.username:username}")
            String username,

            @Value("${spring.rabbitmq.password:password}")
            String password

    ) {

        CachingConnectionFactory factory =
                new CachingConnectionFactory(host, port);

        factory.setUsername(username);

        factory.setPassword(password);

        factory.setVirtualHost("/");

        factory.setConnectionTimeout(5000);

        factory.setPublisherConfirmType(
                CachingConnectionFactory
                        .ConfirmType.CORRELATED
        );

        factory.setPublisherReturns(true);

        return factory;
    }


    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory
    ) {

        RabbitTemplate template =
                new RabbitTemplate(connectionFactory);

        template.setMandatory(true);

        return template;
    }


    @Bean
    public RabbitAdmin rabbitAdmin(
            ConnectionFactory connectionFactory
    ) {

        RabbitAdmin admin =
                new RabbitAdmin(connectionFactory);

        admin.setAutoStartup(true);

        return admin;
    }


    @Bean
    public DirectExchange orderExchange() {

        return new DirectExchange(
                ORDER_EXCHANGE,
                true,
                false
        );
    }


    @Bean
    public Queue dispatchQueue() {

        return QueueBuilder
                .durable(DISPATCH_QUEUE)
                .build();
    }



    @Bean
    public Binding dispatchBinding(

                @Qualifier("dispatchQueue")
                Queue dispatchQueue,

                @Qualifier("orderExchange")
                DirectExchange orderExchange
    ) {

        return BindingBuilder

                .bind(dispatchQueue)

                .to(orderExchange)

                .with(ORDER_READY_ROUTING_KEY);
    }

    
    @Bean
    public DirectExchange dispatchDeadLetterExchange() {

        return new DirectExchange(
                DISPATCH_DLX,
                true,
                false
        );
    }


    @Bean
    public Queue dispatchDeadLetterQueue() {

        return QueueBuilder
                .durable(DISPATCH_DLQ)
                .build();
    }


    @Bean
    public Binding dispatchDeadLetterBinding(

                @Qualifier("dispatchDeadLetterQueue")
                Queue queue,

                @Qualifier("dispatchDeadLetterExchange")
                DirectExchange exchange
    ) {

        return BindingBuilder

                .bind(queue)

                .to(exchange)

                .with(DISPATCH_FAILED_ROUTING_KEY);
    }

}
