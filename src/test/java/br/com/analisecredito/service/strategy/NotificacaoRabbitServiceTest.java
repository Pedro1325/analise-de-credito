package br.com.analisecredito.service.strategy;

import br.com.analisecredito.domain.Proposta;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificacaoRabbitServiceTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final NotificacaoRabbitService service = new NotificacaoRabbitService(rabbitTemplate);

    @Test
    void enviaComCorrelationIdIgualAoIdDaProposta() {
        Proposta proposta = new Proposta();
        proposta.setId(42L);

        service.notificar("proposta-concluida.ex", proposta);

        ArgumentCaptor<CorrelationData> captor = ArgumentCaptor.forClass(CorrelationData.class);
        verify(rabbitTemplate).convertAndSend(eq("proposta-concluida.ex"), eq(""), eq(proposta), captor.capture());
        assertEquals("42", captor.getValue().getId());

        captor.getValue().getFuture().complete(new CorrelationData.Confirm(true, null));
    }

    @Test
    void geraCorrelationIdQuandoPropostaSemId() {
        Proposta proposta = new Proposta();

        service.notificar("proposta-concluida.ex", proposta);

        ArgumentCaptor<CorrelationData> captor = ArgumentCaptor.forClass(CorrelationData.class);
        verify(rabbitTemplate).convertAndSend(eq("proposta-concluida.ex"), eq(""), eq(proposta), captor.capture());
        assertNotNull(captor.getValue().getId());
        assertFalse(captor.getValue().getId().isBlank());

        captor.getValue().getFuture().complete(new CorrelationData.Confirm(false, "NO_ROUTE"));
    }

    @Test
    void registraCallbackDeRetornoNoTemplate() {
        service.registrarReturnsCallback();
        verify(rabbitTemplate).setReturnsCallback(any(RabbitTemplate.ReturnsCallback.class));
    }
}
