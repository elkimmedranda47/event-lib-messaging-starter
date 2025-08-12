package com.main_group_ekn47.eventlib.producer;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Repositorio para la entidad OutboxEvent.
 * Provee metodos para interactuar con la tabla 'outbox_events',
 * esencial para el funcionamiento del patron Outbox.
 */
public interface OutboxRepository extends ReactiveCrudRepository<OutboxEvent, UUID> {

    /**
     * Busca todos los eventos que aun no han sido publicados.
     * @return Un Flux de OutboxEvent pendientes de publicacion.
     */
    @Query("SELECT * FROM outbox_events WHERE published_at IS NULL")
    Flux<OutboxEvent> findUnpublishedEvents();

    /**
     * Actualiza el estado de un evento a publicado.
     * @param id El ID del evento.
     * @return Un Mono<Void> que indica la finalizacion de la operacion.
     */
    @Query("UPDATE outbox_events SET published_at = NOW() WHERE id = :id")
    Mono<Void> markAsPublished(UUID id);

}