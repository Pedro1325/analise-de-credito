package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
public class PrazoPagamento implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        int prazo = Dados.obrigatorio(proposta.getPrazoPagamento(), "prazoPagamento");
        return prazo > 0 && prazo < 120 ? 80 : 0;
    }
}
