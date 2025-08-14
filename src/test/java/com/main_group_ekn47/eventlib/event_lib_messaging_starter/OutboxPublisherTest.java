package com.main_group_ekn47.eventlib.event_lib_messaging_starter;




import com.main_group_ekn47.eventlib.core.MessagePublisher;
import com.main_group_ekn47.eventlib.monitoring.LoggingHandler;
import com.main_group_ekn47.eventlib.producer.OutboxEvent;
import com.main_group_ekn47.eventlib.producer.OutboxPublisher;
import com.main_group_ekn47.eventlib.producer.OutboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

/**
 * Prueba de integracion para el OutboxPublisher.
 * Utiliza Testcontainers para simular una base de datos real (PostgreSQL).
 * Se enfoca en verificar que los eventos pendientes se publican y se marcan como publicados.
 */
@ExtendWith(SpringExtension.class)
//@DataR2dbcTest
@DataR2dbcTest


@Testcontainers
// Se ha agregado OutboxRepository.class al @Import
@EnableR2dbcRepositories(basePackages = "com.main_group_ekn47.eventlib.producer")

@Import({OutboxPublisher.class, LoggingHandler.class, OutboxRepository.class, EventLibMessagingStarterApplicationTests.TestConfig.class})
class OutboxPublisherTest {

    // Contenedor de PostgreSQL para las pruebas de integracion
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Configura la conexion a la base de datos de prueba
        registry.add("spring.r2dbc.url", () -> "r2dbc:postgresql://" + postgres.getHost() + ":" + postgres.getFirstMappedPort() + "/" + postgres.getDatabaseName());
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);

        System.out.println("llegamos a las pruebas 1");
    }

    // Inyecta el repositorio real para interactuar con la DB de prueba
    @Autowired
    private OutboxRepository outboxRepository;

    // Crea un mock del publicador de mensajes para aislar la prueba del broker
    @MockBean
    private MessagePublisher messagePublisher;

    // Inyecta el componente que vamos a probar
    @Autowired
    private OutboxPublisher outboxPublisher;

    @BeforeEach
    void setUp() {
        // Limpia la tabla y crea la estructura para cada prueba
        Mono.when(
                outboxRepository.deleteAll(),
                outboxRepository.save(OutboxEvent.builder().eventName("TestEvent").topic("test-topic").payload("{\"id\": \"1\"}").build())
        ).block();

        // Configura el mock para que no haga nada cuando se llame al metodo 'publish'
        doNothing().when(messagePublisher).publish(any(), any(), any());
        System.out.println("llegamos a las pruebas 2");
    }

    @Test
    void testPublishPendingEvents_shouldPublishAndMarkAsPublished() {
        // Act: Ejecuta el metodo que publica los eventos pendientes
        outboxPublisher.publishPendingEvents();

        // Espera un momento para que la tarea programada se ejecute
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Assert: Verifica que el evento se marco como publicado en la DB
        StepVerifier.create(outboxRepository.findUnpublishedEvents())
                .expectNextCount(0) // No deberia haber eventos no publicados
                .verifyComplete();

        // Assert: Verifica que el publicador de mensajes fue llamado una vez
        verify(messagePublisher, times(1)).publish(any(), any(), any());

        System.out.println("llegamos a las pruebas 3");
    }
}
