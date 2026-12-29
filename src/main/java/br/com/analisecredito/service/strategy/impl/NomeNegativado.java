package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class NomeNegativado implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        if (Dados.cpf(proposta).endsWith("0")) {
            throw new StrategyException("Nome negativado");
        }
        return 100;
    }
}
