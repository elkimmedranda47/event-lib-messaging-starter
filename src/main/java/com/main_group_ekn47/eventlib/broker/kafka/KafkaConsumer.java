package com.main_group_ekn47.eventlib.broker.kafka;

import com.main_group_ekn47.eventlib.consumer.IdempotencyStore;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor base de Kafka. Usa la anotacion @KafkaListener para
 * recibir mensajes de un topico especifico.
 */
@Component
public class KafkaConsumer {

    private final IdempotencyStore idempotencyStore;
    private final LoggingHandler loggingHandler;

    public KafkaConsumer(IdempotencyStore idempotencyStore, LoggingHandler loggingHandler) {
        this.idempotencyStore = idempotencyStore;
        this.loggingHandler = loggingHandler;
    }

    // Este metodo es solo un placeholder, la logica real estara en el microservicio.
    @KafkaListener(topics = "${messaging.kafka.topic}", groupId = "${messaging.kafka.group-id}")
    public void consume(String message) {
        loggingHandler.logInfo("Mensaje recibido de Kafka: " + message);
        // La logica de idempotencia y procesamiento real se implementa en la capa de aplicacion.
    }
}