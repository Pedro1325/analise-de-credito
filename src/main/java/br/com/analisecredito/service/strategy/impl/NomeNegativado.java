package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.service.strategy.CalculoPonto;
import br.com.analisecredito.service.strategy.ConsultaCreditoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class NomeNegativado implements CalculoPonto {

    private final ConsultaCreditoClient consultaCreditoClient;

    @Override
    public int calcular(Proposta proposta) {
        if (consultaCreditoClient.nomeNegativado(Dados.cpf(proposta))) {
            throw new StrategyException("Nome negativado");
        }
        return 100;
    }
}
