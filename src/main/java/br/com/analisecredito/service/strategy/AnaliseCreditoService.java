package br.com.analisecredito.service.strategy;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnaliseCreditoService {

    static final int PONTUACAO_MINIMA = 400;

    private final List<CalculoPonto> calculoPontoList;
    private final NotificacaoRabbitService notificacaoRabbitService;
    private final String exchangePropostaConcluida;

    public AnaliseCreditoService(List<CalculoPonto> calculoPontoList,
                                 NotificacaoRabbitService notificacaoRabbitService,
                                 @Value("${rabbitmq.propostaconcluida.exchange}") String exchangePropostaConcluida) {
        this.calculoPontoList = calculoPontoList;
        this.notificacaoRabbitService = notificacaoRabbitService;
        this.exchangePropostaConcluida = exchangePropostaConcluida;
    }

    public void analisar(Proposta proposta) {
        try {
            int pontos = calculoPontoList.stream()
                    .mapToInt(impl -> impl.calcular(proposta))
                    .sum();
            boolean aprovada = pontos > PONTUACAO_MINIMA;
            proposta.setAprovada(aprovada);
            proposta.setObservacao(aprovada ? null : "Pontuação insuficiente");
        } catch (StrategyException ex) {
            proposta.setAprovada(false);
            proposta.setObservacao(ex.getMessage());
        }
        notificacaoRabbitService.notificar(exchangePropostaConcluida, proposta);
    }
}
