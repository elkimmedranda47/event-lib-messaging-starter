package com.main_group_ekn47.eventlib.consumer;

import com.main_group_ekn47.eventlib.core.RetryPolicy;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

/**
 * Manejador de reintentos para los consumidores de eventos.
 * Aplica una política de reintentos con backoff exponencial para
 * manejar fallos temporales en el procesamiento.
 */
public class RetryHandler {

    private final RetryPolicy retryPolicy;
    private final LoggingHandler loggingHandler;

    public RetryHandler(RetryPolicy retryPolicy, LoggingHandler loggingHandler) {
        this.retryPolicy = retryPolicy;
        this.loggingHandler = loggingHandler;
    }

    /**
     * Aplica la política de reintentos a una operación reactiva.
     * @param operation La operación Mono que se va a ejecutar.
     * @param description Una descripción de la operación para el logging.
     * @return Mono<T> El resultado de la operación con la política de reintentos aplicada.
     */
    public <T> Mono<T> handleRetries(Mono<T> operation, String description) {
        return operation.retryWhen(
                Retry.backoff(
                        retryPolicy.getMaxRetries(),
                        Duration.ofMillis(retryPolicy.getInitialDelayMillis())
                )
        ).doOnError(e -> loggingHandler.logError(
                "Fallo definitivo en la operación: " + description, e
        ));
    }
}
