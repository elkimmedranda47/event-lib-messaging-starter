package com.main_group_ekn47.eventlib.broker.rabbitmq;

import com.fasterxml.jackson.databind.JsonNode;
import com.main_group_ekn47.eventlib.core.MessagePublisher;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Adaptador de RabbitMQ para la interfaz MessagePublisher.
 * Utiliza RabbitTemplate para enviar mensajes al broker.
 */
@Component
public class RabbitMQPublisher implements MessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final LoggingHandler loggingHandler;
    private final String eventExchange;

    public RabbitMQPublisher(RabbitTemplate rabbitTemplate, LoggingHandler loggingHandler, String eventExchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.loggingHandler = loggingHandler;
        this.eventExchange = eventExchange;
    }

    @Override
    public void publish(String topic, String eventName, JsonNode payload) {
        try {
            String routingKey = topic + "." + eventName;
            rabbitTemplate.convertAndSend(eventExchange, routingKey, payload.toString());
            loggingHandler.logInfo("Evento publicado en RabbitMQ. Exchange: " + eventExchange + ", RoutingKey: " + routingKey);
        } catch (Exception e) {
            loggingHandler.logError("Error al publicar evento en RabbitMQ", e);
            throw new RuntimeException("Error al publicar evento", e);
        }
    }
}