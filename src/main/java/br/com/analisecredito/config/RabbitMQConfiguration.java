package br.com.analisecredito.config;

import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.DefaultJacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {

    @Bean
    Queue filaPropostaPendente(@Value("${rabbitmq.queue.proposta.pendente}") String fila) {
        return QueueBuilder.durable(fila)
                .deadLetterExchange("")
                .deadLetterRoutingKey(fila + ".dlq")
                .build();
    }

    @Bean
    Queue filaPropostaPendenteDlq(@Value("${rabbitmq.queue.proposta.pendente}") String fila) {
        return QueueBuilder.durable(fila + ".dlq").build();
    }

    @Bean
    FanoutExchange exchangePropostaConcluida(@Value("${rabbitmq.propostaconcluida.exchange}") String exchange) {
        return new FanoutExchange(exchange);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.addTrustedPackages("br.com.analisecredito.domain");
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
