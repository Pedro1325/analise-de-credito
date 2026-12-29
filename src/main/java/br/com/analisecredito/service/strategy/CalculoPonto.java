package br.com.analisecredito.service.strategy;

import br.com.analisecredito.domain.Proposta;

public interface CalculoPonto {

    int calcular(Proposta proposta);

}
