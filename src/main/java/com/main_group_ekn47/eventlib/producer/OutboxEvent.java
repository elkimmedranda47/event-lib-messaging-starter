
package com.main_group_ekn47.eventlib.producer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad que representa un evento en la tabla 'outbox_events'.
 * Se utiliza para implementar el patron Outbox, garantizando la
 * publicación de eventos de forma transaccional.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("outbox_events")
public class OutboxEvent {

    @Id
    private UUID id;
    private String eventName;
    private String topic;
    private String payload;
    private Instant createdAt;
    private Instant publishedAt;
}
