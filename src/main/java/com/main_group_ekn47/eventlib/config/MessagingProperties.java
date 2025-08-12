package com.main_group_ekn47.eventlib.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Clase para mapear las propiedades de configuracion de mensajeria del archivo application.yml.
 * El prefijo 'messaging' asegura que solo se tomen las propiedades que comiencen con ese nombre.
 */
@Data
@ConfigurationProperties(prefix = "messaging")
public class MessagingProperties {

    /**
     * Define el tipo de broker de mensajeria a utilizar (e.g., 'rabbitmq' o 'kafka').
     */
    private String broker;

    /**
     * Propiedades específicas para la configuración de RabbitMQ.
     */
    private Rabbitmq rabbitmq;

    /**
     * Propiedades específicas para la configuración de Kafka.
     */
    private Kafka kafka;

    @Data
    public static class Rabbitmq {
        private String host;
        private int port;
        private String username;
        private String password;
        private String exchange;
        private String queue;
        private String dlq;
    }

    @Data
    public static class Kafka {
        private String bootstrapServers;
        private String topic;
        private String groupId;
    }
}