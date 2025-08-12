
package com.main_group_ekn47.eventlib.config;

import com.main_group_ekn47.eventlib.monitoring.MetricsCollector;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración para las métricas y el logging de la libreria.
 * Se activa si la clase MeterRegistry (de Micrometer/Prometheus) esta presente.
 */
@Configuration
@ConditionalOnClass(MeterRegistry.class)
public class MetricsConfig {

    /**
     * Bean para el recolector de métricas de la libreria.
     * Utiliza MeterRegistry para registrar métricas como la latencia y los errores.
     */
    @Bean
    public MetricsCollector metricsCollector(MeterRegistry meterRegistry) {
        return new MetricsCollector(meterRegistry);
    }
    
    /**
     * Bean para el manejador de logging, que se utiliza para registrar eventos importantes
     * de manera consistente.
     */
    @Bean
    public LoggingHandler loggingHandler() {
        return new LoggingHandler();
    }
}
