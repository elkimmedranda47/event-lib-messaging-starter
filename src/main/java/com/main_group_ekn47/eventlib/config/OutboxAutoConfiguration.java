package com.main_group_ekn47.eventlib.config;

import com.main_group_ekn47.eventlib.core.MessagePublisher;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import com.main_group_ekn47.eventlib.producer.OutboxPublisher;
import com.main_group_ekn47.eventlib.producer.OutboxRepository;
import com.main_group_ekn47.eventlib.producer.aop.PublishEventAspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuración automática para el patron Outbox.
 * Se habilita solo si la propiedad 'messaging.outbox.enabled' esta presente y es true.
 */
@Configuration
@EnableScheduling // Habilita el programador de tareas para el OutboxPublisher
@EnableAspectJAutoProxy // Habilita el soporte para AOP (Aspect-Oriented Programming)
@ConditionalOnProperty(prefix = "messaging.outbox", name = "enabled", havingValue = "true")
public class OutboxAutoConfiguration {

    /**
     * Bean para el aspecto que intercepta metodos con la anotacion @PublishEvent.
     * Este aspecto se encarga de guardar el evento en la tabla Outbox.
     */
    @Bean
    public PublishEventAspect publishEventAspect(OutboxRepository outboxRepository) {
        return new PublishEventAspect(outboxRepository);
    }
    @Bean
    public LoggingHandler loggingHandler() {
        return new LoggingHandler();
    }


    /**
     * Bean para el publicador de la tabla Outbox.
     * Este servicio escanea la tabla periodicamente y publica los eventos pendientes.
     */
    @Bean
    public OutboxPublisher outboxPublisher(OutboxRepository outboxRepository, MessagePublisher messagePublisher, LoggingHandler loggingHandler) {
        return new OutboxPublisher(outboxRepository, messagePublisher,  loggingHandler);
    }
}
