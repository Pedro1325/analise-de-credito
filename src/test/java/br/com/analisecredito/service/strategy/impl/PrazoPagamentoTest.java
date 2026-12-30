package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrazoPagamentoTest {

    private final PrazoPagamento prazoPagamento = new PrazoPagamento();

    private static Proposta propostaComPrazo(int prazo) {
        Proposta proposta = new Proposta();
        proposta.setPrazoPagamento(prazo);
        return proposta;
    }

    @Test
    void prazoZeroNaoPontua() {
        assertEquals(0, prazoPagamento.calcular(propostaComPrazo(0)));
    }

    @Test
    void prazoNegativoNaoPontua() {
        assertEquals(0, prazoPagamento.calcular(propostaComPrazo(-1)));
    }

    @Test
    void prazo119Pontua80() {
        assertEquals(80, prazoPagamento.calcular(propostaComPrazo(119)));
    }

    @Test
    void prazo120NaoPontua() {
        assertEquals(0, prazoPagamento.calcular(propostaComPrazo(120)));
    }
}
