package br.com.analisecredito;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RABBITMQ_IT", matches = "true")
class RabbitMQIntegrationTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Value("${rabbitmq.queue.proposta.pendente}")
    private String filaPendente;

    @Value("${rabbitmq.propostaconcluida.exchange}")
    private String exchangeConcluida;

    private String filaSaida;
    private String dlq;

    @BeforeEach
    void prepararFilas() {
        dlq = filaPendente + ".dlq";
        amqpAdmin.purgeQueue(filaPendente, true);
        amqpAdmin.purgeQueue(dlq, true);

        filaSaida = "proposta-concluida.it." + UUID.randomUUID();
        Queue temp = new Queue(filaSaida, false, true, true);
        amqpAdmin.declareQueue(temp);
        amqpAdmin.declareBinding(BindingBuilder.bind(temp).to(new FanoutExchange(exchangeConcluida)));
    }

    @AfterEach
    void limparFilaSaida() {
        if (filaSaida != null) {
            amqpAdmin.deleteQueue(filaSaida);
        }
    }

    private static Proposta proposta(long id, String cpf, double renda, double valor, int prazo) {
        Usuario usuario = new Usuario();
        usuario.setNome("Maria");
        usuario.setCpf(cpf);
        usuario.setRenda(renda);
        Proposta proposta = new Proposta();
        proposta.setId(id);
        proposta.setUsuario(usuario);
        proposta.setValorSolicitado(valor);
        proposta.setPrazoPagamento(prazo);
        return proposta;
    }

    @Test
    void aprovaPropostaValidaEPublicaNoExchange() {
        rabbitTemplate.convertAndSend(filaPendente, proposta(1L, "700.000.000-01", 10_000, 5_000, 24));

        Proposta resultado = (Proposta) rabbitTemplate.receiveAndConvert(filaSaida, 5_000);
        assertNotNull(resultado);
        assertTrue(resultado.getAprovada());
        assertNull(resultado.getObservacao());
        assertNull(rabbitTemplate.receive(dlq, 500));
    }

    @Test
    void reprovaDadoInvalidoEPublicaNoExchangeSemIrParaDlq() {
        rabbitTemplate.convertAndSend(filaPendente, proposta(2L, "700.000.000-01", 10_000, 5_000, 0));

        Proposta resultado = (Proposta) rabbitTemplate.receiveAndConvert(filaSaida, 5_000);
        assertNotNull(resultado);
        assertFalse(resultado.getAprovada());
        assertEquals("Prazo de pagamento inválido", resultado.getObservacao());
        assertNull(rabbitTemplate.receive(dlq, 500));
    }

    @Test
    void enviaJsonMalformadoParaDlqSemPublicarNoExchange() {
        Message invalida = MessageBuilder
                .withBody("{json-invalido".getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .build();
        rabbitTemplate.send(filaPendente, invalida);

        Message naDlq = rabbitTemplate.receive(dlq, 10_000);
        assertNotNull(naDlq);
        assertNull(rabbitTemplate.receive(filaSaida, 500));
    }
}
