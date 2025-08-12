package com.main_group_ekn47.eventlib.core;

import com.main_group_ekn47.eventlib.consumer.IdempotencyStore;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Aspect
@Component
public class IdempotencyAspect {

    private final IdempotencyStore idempotencyStore;

    public IdempotencyAspect(IdempotencyStore idempotencyStore) {
        this.idempotencyStore = idempotencyStore;
    }

    @Around("@annotation(org.springframework.amqp.rabbit.annotation.RabbitListener)")
    public Object handleIdempotency(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();

        if (args.length > 0 && args[0] instanceof IntegrationEvent) {
            IntegrationEvent event = (IntegrationEvent) args[0];
            String eventId = event.getMetadata().getEventId();

            return idempotencyStore.isProcessed(eventId)
                    .flatMap(isProcessed -> {
                        if (Boolean.TRUE.equals(isProcessed)) {
                            return Mono.empty(); // Evento ya procesado, no hacer nada.
                        } else {
                            try {
                                // El joinPoint.proceed() no es reactivo, por lo que lo envolvemos en un Mono.
                                // Esto puede ser problemático si el método del listener es blocking.
                                return Mono.just(joinPoint.proceed())
                                        .flatMap(result -> idempotencyStore.markProcessed(eventId).thenReturn(result));
                            } catch (Throwable e) {
                                return Mono.error(e);
                            }
                        }
                    });
        }

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            return Mono.error(e);
        }
    }
}