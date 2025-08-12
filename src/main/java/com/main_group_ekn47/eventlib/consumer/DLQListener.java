
package com.main_group_ekn47.eventlib.consumer;

import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener especializado para la Dead Letter Queue (DLQ).
 * Recibe y loguea los mensajes que no pudieron ser procesados
 * despues de los reintentos.
 */
@Component
public class DLQListener {

    private final LoggingHandler loggingHandler;

    public DLQListener(LoggingHandler loggingHandler) {
        this.loggingHandler = loggingHandler;
    }

    @RabbitListener(queues = "${messaging.rabbitmq.dlq}")
    public void handleDeadLetterMessage(String message) {
        loggingHandler.logInfo("Mensaje recibido en la DLQ: " + message);
        // Logica para almacenar el mensaje en una base de datos para su analisis posterior.
        // Aqui puedes implementar un reprocesamiento manual o una alerta.
    }
}
