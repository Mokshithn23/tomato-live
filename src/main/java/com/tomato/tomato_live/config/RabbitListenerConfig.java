
package com.tomato.tomato_live.config;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitListenerConfig {

    @Bean
    public SimpleRabbitListenerContainerFactory
    dispatchRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory
    ) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(
                connectionFactory
        );

        factory.setConcurrentConsumers(2);

        factory.setMaxConcurrentConsumers(5);

        factory.setPrefetchCount(10);

        factory.setAcknowledgeMode(
                AcknowledgeMode.AUTO
        );

        factory.setDefaultRequeueRejected(false);

        return factory;
    }
}
