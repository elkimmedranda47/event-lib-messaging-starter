
package com.main_group_ekn47.eventlib.producer.aop;

import com.fasterxml.jackson.databind.JsonNode;
import com.main_group_ekn47.eventlib.core.MessageSerializer;
import com.main_group_ekn47.eventlib.core.PublishEvent;
import com.main_group_ekn47.eventlib.producer.OutboxEvent;
import com.main_group_ekn47.eventlib.producer.OutboxRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Aspecto que intercepta metodos anotados con @PublishEvent para implementar el patron Outbox.
 * Guarda el evento en la tabla Outbox dentro de la misma transaccion de la logica de negocio,
 * y luego permite que la logica de negocio se complete.
 */
@Aspect
@Component
public class PublishEventAspect {

    private final OutboxRepository outboxRepository;
    private final MessageSerializer serializer;

    public PublishEventAspect(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
        this.serializer = new MessageSerializer();
    }

    @Around("@annotation(com.tuempresa.eventlib.core.PublishEvent)")
    public Object handlePublishEvent(ProceedingJoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        PublishEvent annotation = methodSignature.getMethod().getAnnotation(PublishEvent.class);

        return Mono.defer(() -> {
            try {
                // 1. Ejecutar el metodo original, que debe devolver el evento a publicar
                Object result = joinPoint.proceed();
                if (result instanceof Mono) {
                    return ((Mono<?>) result).flatMap(eventObject -> {
                        JsonNode payload = serializer.serialize(eventObject);
                        OutboxEvent outboxEvent = OutboxEvent.builder()
                            .id(UUID.randomUUID())
                            .eventName(annotation.eventName())
                            .topic(annotation.topic())
                            .payload(payload.toString())
                            .build();

                        // 2. Guardar el evento en la tabla Outbox
                        return outboxRepository.save(outboxEvent)
                            .then(Mono.just(eventObject)); // Retornar el evento original
                    });
                }
                return Mono.just(result);
            } catch (Throwable e) {
                return Mono.error(new RuntimeException("Error al procesar el evento Outbox", e));
            }
        });
    }
}
