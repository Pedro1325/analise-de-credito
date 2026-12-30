package br.com.analisecredito.service.strategy;

import br.com.analisecredito.domain.Proposta;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacaoRabbitService {

    private final RabbitTemplate rabbitTemplate;

    @PostConstruct
    void registrarReturnsCallback() {
        rabbitTemplate.setReturnsCallback(returned -> log.warn(
                "Mensagem retornada pelo broker sem fila ligada exchange={} routingKey={} replyCode={} replyText={}",
                returned.getExchange(),
                returned.getRoutingKey(),
                returned.getReplyCode(),
                returned.getReplyText()));
    }

    public void notificar(String exchange, Proposta proposta) {
        String correlationId = proposta.getId() != null
                ? String.valueOf(proposta.getId())
                : UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(correlationId);
        correlationData.getFuture().whenComplete((confirm, ex) -> {
            if (ex != null) {
                log.error("Falha ao aguardar confirmação de publicação id={} exchange={}",
                        correlationId, exchange, ex);
            } else if (confirm != null && !confirm.ack()) {
                log.error("Publicação rejeitada (NACK) pelo broker id={} exchange={} motivo={}",
                        correlationId, exchange, confirm.reason());
            } else {
                log.debug("Publicação confirmada (ACK) pelo broker id={} exchange={}",
                        correlationId, exchange);
            }
        });
        rabbitTemplate.convertAndSend(exchange, "", proposta, correlationData);
    }
}
