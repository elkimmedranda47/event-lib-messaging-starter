
package com.main_group_ekn47.eventlib.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración automática para la Dead Letter Queue (DLQ) en RabbitMQ.
 * Esta configuración se activa solo si el broker es RabbitMQ.
 * Se encarga de crear la cola de mensajes fallidos y el exchange necesario.
 */
@Configuration
@ConditionalOnProperty(name = "messaging.broker", havingValue = "rabbitmq")
public class DLQConfig {

    public static final String DLX_NAME = "eventlib.dlx";

    /**
     * Define el Dead Letter Exchange (DLX). Es el punto de reenvío de mensajes fallidos.
     */
    @Bean
    public Exchange deadLetterExchange() {
        return ExchangeBuilder.topicExchange(DLX_NAME).durable(true).build();
    }

    /**
     * Define la Dead Letter Queue (DLQ) donde se almacenan los mensajes fallidos.
     */
    @Bean
    public Queue deadLetterQueue(MessagingProperties properties) {
        // La DLQ se nombra siguiendo la convención de la propiedad
        String dlqName = properties.getRabbitmq().getDlq();
        return QueueBuilder.durable(dlqName).build();
    }

    /**
     * Vincula la DLQ al DLX. Los mensajes del DLX se enrutarán a esta cola.
     */
    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, Exchange deadLetterExchange) {
        // La clave de enrutamiento se deja vacía para que se adhiera a todo
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with("#").noargs();
    }
}
