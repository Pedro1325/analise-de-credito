package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.service.strategy.CalculoPonto;
import br.com.analisecredito.service.strategy.ConsultaCreditoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@RequiredArgsConstructor
public class PontuacaoScore implements CalculoPonto {

    private final ConsultaCreditoClient consultaCreditoClient;

    @Override
    public int calcular(Proposta proposta) {
        int score = consultaCreditoClient.consultarScore(Dados.cpf(proposta));
        if (score < 200) {
            throw new StrategyException("Score de crédito muito baixo");
        }
        if (score <= 400) {
            return 150;
        }
        return score <= 600 ? 180 : 220;
    }
}
