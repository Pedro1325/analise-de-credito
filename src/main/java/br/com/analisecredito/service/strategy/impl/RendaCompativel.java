package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
public class RendaCompativel implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        double renda = Dados.obrigatorio(Dados.usuario(proposta).getRenda(), "renda");
        double valor = Dados.obrigatorio(proposta.getValorSolicitado(), "valorSolicitado");
        if (!Double.isFinite(renda) || renda < 0) {
            throw new StrategyException("Renda inválida");
        }
        if (!Double.isFinite(valor) || valor < 0) {
            throw new StrategyException("Valor solicitado inválido");
        }
        return renda > valor ? 100 : 0;
    }
}
