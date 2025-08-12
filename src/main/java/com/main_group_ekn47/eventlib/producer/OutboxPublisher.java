
package com.main_group_ekn47.eventlib.producer;

import com.main_group_ekn47.eventlib.core.MessagePublisher;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Servicio encargado de escanear la tabla Outbox y publicar los eventos pendientes.
 * Es una parte clave del patron Outbox para garantizar la entrega de eventos.
 */
@Service
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final MessagePublisher messagePublisher;
    private final LoggingHandler loggingHandler;

    public OutboxPublisher(OutboxRepository outboxRepository, MessagePublisher messagePublisher, LoggingHandler loggingHandler) {
        this.outboxRepository = outboxRepository;
        this.messagePublisher = messagePublisher;
        this.loggingHandler = loggingHandler;
    }

    /**
     * Tarea programada que se ejecuta periodicamente para publicar eventos pendientes.
     * @Scheduled es la anotación de Spring para tareas programadas.
     * Se configura con un intervalo de 5 segundos.
     */
    @Scheduled(fixedRate = 5000)
    public void publishPendingEvents() {
        loggingHandler.logInfo("Buscando eventos pendientes en la tabla Outbox...");

        outboxRepository.findUnpublishedEvents()
            .flatMap(event -> {
                try {
                    messagePublisher.publish(event.getTopic(), event.getEventName(), null); // Asume que el payload ya es un JSON
                    return outboxRepository.markAsPublished(event.getId())
                        .doOnSuccess(v -> loggingHandler.logInfo("Evento publicado con exito: " + event.getId()))
                        .onErrorResume(e -> {
                            loggingHandler.logError("Error al marcar evento como publicado: " + event.getId(), e);
                            return Mono.empty();
                        });
                } catch (Exception e) {
                    loggingHandler.logError("Error al publicar evento: " + event.getId(), e);
                    return Mono.empty();
                }
            })
            .then()
            .subscribe();
    }
}
