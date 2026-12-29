package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class OutrosEmprestimos implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        int penultimo = Character.digit(Dados.cpf(proposta).charAt(9), 10);
        return penultimo % 2 == 0 ? 80 : 0;
    }
}
