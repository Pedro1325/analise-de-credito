package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
public class RendaCompativel implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        return Dados.renda(proposta) > Dados.valorSolicitado(proposta) ? 100 : 0;
    }
}
