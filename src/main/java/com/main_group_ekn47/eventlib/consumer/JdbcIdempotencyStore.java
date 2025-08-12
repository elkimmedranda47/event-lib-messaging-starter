
package com.main_group_ekn47.eventlib.consumer;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.util.UUID;

/**
 * Implementacion de IdempotencyStore que utiliza una base de datos relacional
 * para almacenar los IDs de eventos procesados.
 */
@Component
public class JdbcIdempotencyStore implements IdempotencyStore {

    private final DatabaseClient databaseClient;

    public JdbcIdempotencyStore(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Boolean> isProcessed(String eventId) {
        return databaseClient.sql("SELECT COUNT(*) FROM processed_events WHERE event_id = :eventId")
                .bind("eventId", UUID.fromString(eventId))
                .map(row -> row.get(0, Long.class))
                .one()
                .map(count -> count > 0);
    }

    @Override
    public Mono<Void> markProcessed(String eventId) {
        return databaseClient.sql("INSERT INTO processed_events (event_id, processed_at) VALUES (:eventId, :processedAt)")
                .bind("eventId", UUID.fromString(eventId))
                .bind("processedAt", Instant.now())
                .fetch()
                .rowsUpdated()
                .then();
    }
}
