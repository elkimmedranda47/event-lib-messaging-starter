package com.main_group_ekn47.eventlib.monitoring;


import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Recopila y registra metricas de la libreria.
 * Utiliza Micrometer para exportar metricas a sistemas como Prometheus.
 */
@Component
public class MetricsCollector {

    private final Counter publishedEventsCounter;
    private final Counter consumedEventsCounter;
    private final Counter publishedErrorsCounter;
    private final Counter consumedErrorsCounter;

    public MetricsCollector(MeterRegistry meterRegistry) {
        this.publishedEventsCounter = meterRegistry.counter("eventlib.events.published", "status", "success");
        this.consumedEventsCounter = meterRegistry.counter("eventlib.events.consumed", "status", "success");
        this.publishedErrorsCounter = meterRegistry.counter("eventlib.events.published", "status", "error");
        this.consumedErrorsCounter = meterRegistry.counter("eventlib.events.consumed", "status", "error");
    }

    /**
     * Incrementa el contador de eventos publicados con exito.
     */
    public void recordPublishedEventSuccess() {
        publishedEventsCounter.increment();
    }

    /**
     * Incrementa el contador de eventos consumidos con exito.
     */
    public void recordConsumedEventSuccess() {
        consumedEventsCounter.increment();
    }

    /**
     * Incrementa el contador de errores al publicar eventos.
     */
    public void recordPublishedEventError() {
        publishedErrorsCounter.increment();
    }

    /**
     * Incrementa el contador de errores al consumir eventos.
     */
    public void recordConsumedEventError() {
        consumedErrorsCounter.increment();
    }
}
