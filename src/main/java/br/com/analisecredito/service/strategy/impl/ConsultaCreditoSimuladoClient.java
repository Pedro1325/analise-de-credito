package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.service.strategy.ConsultaCreditoClient;
import org.springframework.stereotype.Component;

@Component
public class ConsultaCreditoSimuladoClient implements ConsultaCreditoClient {

    @Override
    public boolean nomeNegativado(String cpf) {
        return cpf.endsWith("0");
    }

    @Override
    public int consultarScore(String cpf) {
        return Integer.parseInt(cpf.substring(0, 3));
    }

    @Override
    public boolean possuiOutrosEmprestimos(String cpf) {
        int penultimo = Character.digit(cpf.charAt(9), 10);
        return penultimo % 2 != 0;
    }
}
