package com.main_group_ekn47.eventlib.broker.rabbitmq;

import com.main_group_ekn47.eventlib.config.DLQConfig;
import com.main_group_ekn47.eventlib.config.MessagingProperties;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de RabbitMQ.
 * Define el ConnectionFactory, Exchanges, Queues y Bindings
 * para la comunicacion con el broker.
 */
@Configuration
public class RabbitMQConfig {

    private final MessagingProperties properties;

    public RabbitMQConfig(MessagingProperties properties) {
        this.properties = properties;
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory factory = new CachingConnectionFactory(
            properties.getRabbitmq().getHost(),
            properties.getRabbitmq().getPort()
        );
        factory.setUsername(properties.getRabbitmq().getUsername());
        factory.setPassword(properties.getRabbitmq().getPassword());
        return factory;
    }

    @Bean
    public Exchange eventExchange() {
        return ExchangeBuilder.topicExchange(properties.getRabbitmq().getExchange())
            .durable(true)
            .build();
    }

    @Bean
    public Queue eventQueue() {
        return QueueBuilder.durable(properties.getRabbitmq().getQueue())
            .withArgument("x-dead-letter-exchange", DLQConfig.DLX_NAME)
            .build();
    }

    @Bean
    public Binding eventBinding(Queue eventQueue, Exchange eventExchange) {
        return BindingBuilder.bind(eventQueue)
            .to(eventExchange)
            .with(properties.getRabbitmq().getQueue())
            .noargs();
    }
}