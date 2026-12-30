package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.service.strategy.CalculoPonto;
import br.com.analisecredito.service.strategy.ConsultaCreditoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
@RequiredArgsConstructor
public class OutrosEmprestimos implements CalculoPonto {

    private final ConsultaCreditoClient consultaCreditoClient;

    @Override
    public int calcular(Proposta proposta) {
        return consultaCreditoClient.possuiOutrosEmprestimos(Dados.cpf(proposta)) ? 0 : 80;
    }
}
