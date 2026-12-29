package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class PontuacaoScore implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        int score = Integer.parseInt(Dados.cpf(proposta).substring(0, 3));
        if (score < 200) {
            throw new StrategyException("Score de crédito muito baixo");
        }
        if (score <= 400) {
            return 150;
        }
        return score <= 600 ? 180 : 220;
    }
}
