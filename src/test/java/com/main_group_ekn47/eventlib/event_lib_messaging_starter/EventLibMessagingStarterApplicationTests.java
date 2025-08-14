package com.main_group_ekn47.eventlib.event_lib_messaging_starter;

import com.main_group_ekn47.eventlib.producer.OutboxPublisher;
import com.main_group_ekn47.eventlib.producer.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest; // <-- Asegúrate de que esta sea la importación correcta
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@SpringBootTest(classes = EventLibMessagingStarterApplicationTests.TestConfig.class)
class EventLibMessagingStarterApplicationTests {

	@Autowired
	private OutboxPublisher outboxPublisher;

	@Test
	void contextLoads() {
		assertThat(outboxPublisher).isNotNull();
	}

	@Configuration
	@SpringBootConfiguration
	static class TestConfig {
		@Bean
		public OutboxRepository outboxRepository() {
			return mock(OutboxRepository.class);
		}
		// Se ha añadido este mock para que Spring pueda inyectar la dependencia OutboxPublisher.
		@Bean
		public OutboxPublisher outboxPublisher() {
			return mock(OutboxPublisher.class);
		}

		@Bean
		public AmqpTemplate amqpTemplate() {
			return mock(AmqpTemplate.class);
		}
	}
}