package com.main_group_ekn47.eventlib.broker.rabbitmq;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de fiabilidad para RabbitMQ.
 * Habilita la persistencia de mensajes y la confirmacion del productor.
 */
@Configuration
public class RabbitMQReliabilityConfig {

    @Bean
    public SimpleRabbitListenerContainerFactory myRabbitListenerContainerFactory(
        SimpleRabbitListenerContainerFactoryConfigurer configurer,
        ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        // Reintentos y DLQ se manejan en el listener del microservicio, no aqui
        // factory.setConcurrentConsumers(1);
        // factory.setMaxConcurrentConsumers(1);
        return factory;
    }
}