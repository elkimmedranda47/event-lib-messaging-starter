package com.main_group_ekn47.eventlib.broker.rabbitmq;

import com.main_group_ekn47.eventlib.consumer.IdempotencyStore;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor base para RabbitMQ. Usa la anotacion @RabbitListener para
 * recibir mensajes de una cola especifica y maneja la idempotencia.
 */
@Component
public class RabbitMQConsumer {

    private final IdempotencyStore idempotencyStore;
    private final LoggingHandler loggingHandler;

    public RabbitMQConsumer(IdempotencyStore idempotencyStore, LoggingHandler loggingHandler) {
        this.idempotencyStore = idempotencyStore;
        this.loggingHandler = loggingHandler;
    }
    
    // Este metodo es solo un placeholder, la logica real estara en el microservicio.
    @RabbitListener(queues = "${messaging.rabbitmq.queue}")
    public void consume(String message) {
        loggingHandler.logInfo("Mensaje recibido de RabbitMQ: " + message);
        // La logica de idempotencia y procesamiento real se implementa en la capa de aplicacion.
    }
}