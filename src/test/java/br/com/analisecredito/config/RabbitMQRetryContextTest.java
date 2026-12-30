package br.com.analisecredito.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
class RabbitMQRetryContextTest {

    @Autowired
    private SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory;

    @Autowired
    private Environment environment;

    @Test
    void carregaContextoComRetryConfigurado() {
        assertNotNull(rabbitListenerContainerFactory);
        assertEquals("true", environment.getProperty("spring.rabbitmq.listener.simple.retry.enabled"));
        assertEquals("3", environment.getProperty("spring.rabbitmq.listener.simple.retry.max-retries"));
        assertEquals("1000ms", environment.getProperty("spring.rabbitmq.listener.simple.retry.initial-interval"));
        assertEquals("2.0", environment.getProperty("spring.rabbitmq.listener.simple.retry.multiplier"));
        assertEquals("5000ms", environment.getProperty("spring.rabbitmq.listener.simple.retry.max-interval"));
        assertEquals("true", environment.getProperty("spring.rabbitmq.listener.simple.retry.stateless"));
        assertEquals("false", environment.getProperty("spring.rabbitmq.listener.simple.default-requeue-rejected"));
        assertEquals("correlated", environment.getProperty("spring.rabbitmq.publisher-confirm-type"));
        assertEquals("true", environment.getProperty("spring.rabbitmq.publisher-returns"));
        assertEquals("true", environment.getProperty("spring.rabbitmq.template.mandatory"));
    }
}
