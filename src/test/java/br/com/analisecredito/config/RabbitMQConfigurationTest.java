package br.com.analisecredito.config;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RabbitMQConfigurationTest {

    private final RabbitMQConfiguration config = new RabbitMQConfiguration();

    @Test
    void configuraFilaPrincipalDuravelComDlq() {
        Queue fila = config.filaPropostaPendente("proposta-pendente.ms-analise");
        assertEquals("proposta-pendente.ms-analise", fila.getName());
        assertTrue(fila.isDurable());
        assertEquals("", fila.getArguments().get("x-dead-letter-exchange"));
        assertEquals("proposta-pendente.ms-analise.dlq", fila.getArguments().get("x-dead-letter-routing-key"));
    }

    @Test
    void configuraDlqDuravelEExchangeFanout() {
        Queue dlq = config.filaPropostaPendenteDlq("proposta-pendente.ms-analise");
        assertEquals("proposta-pendente.ms-analise.dlq", dlq.getName());
        assertTrue(dlq.isDurable());

        FanoutExchange exchange = config.exchangePropostaConcluida("proposta-concluida.ex");
        assertEquals("proposta-concluida.ex", exchange.getName());
        assertEquals("fanout", exchange.getType());
    }

    @Test
    void serializaEDesserializaPropostaEmJson() {
        MessageConverter converter = config.jsonMessageConverter();
        Usuario usuario = new Usuario();
        usuario.setNome("Maria");
        usuario.setCpf("700.000.000-01");
        usuario.setRenda(10_000.0);

        Proposta proposta = new Proposta();
        proposta.setId(1L);
        proposta.setValorSolicitado(5_000.0);
        proposta.setPrazoPagamento(24);
        proposta.setAprovada(true);
        proposta.setUsuario(usuario);

        Message mensagem = converter.toMessage(proposta, new MessageProperties());
        assertNotNull(mensagem.getBody());

        Proposta lida = (Proposta) converter.fromMessage(mensagem);
        assertEquals(1L, lida.getId());
        assertEquals(5_000.0, lida.getValorSolicitado());
        assertEquals(24, lida.getPrazoPagamento());
        assertEquals(true, lida.getAprovada());
        assertNotNull(lida.getUsuario());
        assertEquals("700.000.000-01", lida.getUsuario().getCpf());
        assertEquals(10_000.0, lida.getUsuario().getRenda());
    }

    @Test
    void desserializaJsonSemHeaderTypeIdQuandoTipoInferido() {
        MessageConverter converter = config.jsonMessageConverter();
        String json = "{\"id\":2,\"valorSolicitado\":5000,\"prazoPagamento\":24,"
                + "\"usuario\":{\"nome\":\"Maria\",\"cpf\":\"700.000.000-01\",\"renda\":10000}}";
        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        props.setInferredArgumentType(Proposta.class);
        Message mensagem = MessageBuilder
                .withBody(json.getBytes(StandardCharsets.UTF_8))
                .andProperties(props)
                .build();

        Proposta lida = (Proposta) converter.fromMessage(mensagem);
        assertEquals(2L, lida.getId());
        assertEquals(5_000.0, lida.getValorSolicitado());
        assertEquals(24, lida.getPrazoPagamento());
        assertEquals("700.000.000-01", lida.getUsuario().getCpf());
    }
}
