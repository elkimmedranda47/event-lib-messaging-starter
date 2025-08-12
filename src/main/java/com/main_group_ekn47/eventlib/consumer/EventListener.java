package com.main_group_ekn47.eventlib.consumer;

import com.main_group_ekn47.eventlib.core.DomainEvent;
import com.main_group_ekn47.eventlib.core.MessageSerializer;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import reactor.core.publisher.Mono;

/**
 * Clase base abstracta para los consumidores de eventos.
 * Proporciona una estructura para manejar eventos de forma idempotente,
 * con logica de deserializacion y manejo de errores.
 */
public abstract class EventListener<T extends DomainEvent> {

    private final IdempotencyStore idempotencyStore;
    private final MessageSerializer serializer;
    private final RetryHandler retryHandler;
    private final LoggingHandler loggingHandler;
    private final Class<T> eventType;

    protected EventListener(IdempotencyStore idempotencyStore, RetryHandler retryHandler, LoggingHandler loggingHandler, Class<T> eventType) {
        this.idempotencyStore = idempotencyStore;
        this.retryHandler = retryHandler;
        this.loggingHandler = loggingHandler;
        this.eventType = eventType;
        this.serializer = new MessageSerializer();
    }

    /**
     * Metodo principal para procesar un mensaje raw (en formato String).
     * Se encarga de la deserializacion, la comprobacion de idempotencia
     * y el manejo de reintentos.
     * @param rawMessage El mensaje en formato String recibido del broker.
     */
    public void processMessage(String rawMessage) {
        Mono.just(rawMessage)
            .flatMap(message -> {
                // Deserializar el mensaje a un objeto de evento
                T event = serializer.deserialize(message, eventType);
                String eventId = event.getMetadata().getEventId();
                
                // Comprobar la idempotencia
                return idempotencyStore.isProcessed(eventId)
                    .flatMap(isProcessed -> {
                        if (Boolean.TRUE.equals(isProcessed)) {
                            loggingHandler.logInfo("Evento ya procesado: " + eventId);
                            return Mono.empty();
                        }
                        
                        // Si no se ha procesado, ejecutar el manejador con reintentos
                        return retryHandler.handleRetries(handleEvent(event), "Procesando evento " + eventId)
                            .flatMap(result -> idempotencyStore.markProcessed(eventId).then(Mono.just(result)))
                            .doOnError(e -> loggingHandler.logError("Fallo definitivo en el evento " + eventId, e));
                    });
            })
            .subscribe();
    }

    /**
     * Metodo abstracto que debe ser implementado por las clases hijas con la logica
     * de negocio especifica para cada evento.
     * @param event El objeto de evento ya deserializado.
     * @return Mono<Void> que indica la finalizacion de la logica de negocio.
     */
    protected abstract Mono<Void> handleEvent(T event);
}