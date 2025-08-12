
package com.main_group_ekn47.eventlib.consumer;

import reactor.core.publisher.Mono;

/**
 * Interfaz para la tienda de idempotencia.
 * Permite a los consumidores verificar si un evento ya ha sido procesado
 * y marcarlo como procesado para evitar duplicados.
 */
public interface IdempotencyStore {

    /**
     * Verifica si un evento con el ID dado ya ha sido procesado.
     * @param eventId El ID unico del evento.
     * @return Mono<Boolean> que es true si el evento ya fue procesado, de lo contrario false.
     */
    Mono<Boolean> isProcessed(String eventId);

    /**
     * Marca un evento con el ID dado como procesado.
     * @param eventId El ID unico del evento.
     * @return Mono<Void> que indica la finalizacion de la operacion.
     */
    Mono<Void> markProcessed(String eventId);
}
