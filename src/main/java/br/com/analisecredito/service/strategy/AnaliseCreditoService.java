package br.com.analisecredito.service.strategy;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.entity.PropostaAnalisada;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.repository.PropostaAnalisadaRepository;
import br.com.analisecredito.service.strategy.impl.Dados;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AnaliseCreditoService {

    static final int PONTUACAO_MINIMA = 400;

    private final List<CalculoPonto> calculoPontoList;
    private final NotificacaoRabbitService notificacaoRabbitService;
    private final PropostaAnalisadaRepository repository;
    private final String exchangePropostaConcluida;

    public AnaliseCreditoService(List<CalculoPonto> calculoPontoList,
                                 NotificacaoRabbitService notificacaoRabbitService,
                                 PropostaAnalisadaRepository repository,
                                 @Value("${rabbitmq.propostaconcluida.exchange}") String exchangePropostaConcluida) {
        this.calculoPontoList = calculoPontoList;
        this.notificacaoRabbitService = notificacaoRabbitService;
        this.repository = repository;
        this.exchangePropostaConcluida = exchangePropostaConcluida;
    }

    public void analisar(Proposta proposta) {
        if (proposta == null) {
            log.warn("Proposta nula recebida; encaminhando para DLQ sem publicar resposta");
            throw new IllegalArgumentException("Proposta não pode ser nula");
        }
        try {
            Dados.validar(proposta);
            int pontos = calculoPontoList.stream()
                    .mapToInt(impl -> impl.calcular(proposta))
                    .sum();
            boolean aprovada = pontos > PONTUACAO_MINIMA;
            proposta.setAprovada(aprovada);
            proposta.setObservacao(aprovada ? null : "Pontuação insuficiente");
            log.info("Proposta analisada id={} pontos={} aprovada={} observacao={}",
                    proposta.getId(), pontos, aprovada, proposta.getObservacao());
        } catch (StrategyException ex) {
            proposta.setAprovada(false);
            proposta.setObservacao(ex.getMessage());
            log.info("Proposta reprovada id={} motivo={}", proposta.getId(), ex.getMessage());
        }
        salvar(proposta);
        notificacaoRabbitService.notificar(exchangePropostaConcluida, proposta);
    }

    private void salvar(Proposta proposta) {
        Long propostaId = proposta.getId();
        PropostaAnalisada analise = propostaId == null
                ? new PropostaAnalisada(null)
                : repository.findByPropostaId(propostaId)
                        .orElseGet(() -> new PropostaAnalisada(propostaId));
        analise.atualizar(proposta);
        repository.save(analise);
    }
}
