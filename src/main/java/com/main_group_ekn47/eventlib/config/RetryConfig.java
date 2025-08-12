package com.main_group_ekn47.eventlib.config;

import com.main_group_ekn47.eventlib.core.RetryPolicy;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de las politicas de reintentos para los consumidores.
 * Permite definir el numero maximo de reintentos y el tiempo de espera.
 */
@Configuration
@ConfigurationProperties(prefix = "messaging.consumer.retry")
public class RetryConfig {

    private int maxRetries = 3;
    private long initialDelayMillis = 1000;
    private double backoffMultiplier = 2.0;

    @Bean
    public RetryPolicy retryPolicy() {
        return new RetryPolicy(maxRetries, initialDelayMillis, backoffMultiplier);
    }
}