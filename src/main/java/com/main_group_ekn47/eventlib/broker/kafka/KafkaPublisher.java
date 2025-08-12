package com.main_group_ekn47.eventlib.broker.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.main_group_ekn47.eventlib.core.MessagePublisher;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Adaptador de Kafka para la interfaz MessagePublisher.
 * Utiliza KafkaTemplate para enviar mensajes a los topicos.
 */
@Component
public class KafkaPublisher implements MessagePublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final LoggingHandler loggingHandler;

    public KafkaPublisher(KafkaTemplate<String, String> kafkaTemplate, LoggingHandler loggingHandler) {
        this.kafkaTemplate = kafkaTemplate;
        this.loggingHandler = loggingHandler;
    }

    @Override
    public void publish(String topic, String eventName, JsonNode payload) {
        try {
            // En Kafka, el 'topic' es el principal medio de enrutamiento
            kafkaTemplate.send(topic, payload.toString());
            loggingHandler.logInfo("Evento publicado en Kafka. Topico: " + topic + ", Evento: " + eventName);
        } catch (Exception e) {
            loggingHandler.logError("Error al publicar evento en Kafka", e);
            throw new RuntimeException("Error al publicar evento", e);
        }
    }
}