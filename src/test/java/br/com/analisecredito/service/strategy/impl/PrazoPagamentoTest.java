package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.exceptions.StrategyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PrazoPagamentoTest {

    private final PrazoPagamento prazoPagamento = new PrazoPagamento();

    private static Proposta propostaComPrazo(int prazo) {
        Proposta proposta = new Proposta();
        proposta.setPrazoPagamento(prazo);
        return proposta;
    }

    @Test
    void prazoZeroReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> prazoPagamento.calcular(propostaComPrazo(0)));
        assertEquals("Prazo de pagamento inválido", ex.getMessage());
    }

    @Test
    void prazoNegativoReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> prazoPagamento.calcular(propostaComPrazo(-1)));
        assertEquals("Prazo de pagamento inválido", ex.getMessage());
    }

    @Test
    void prazo1Pontua80() {
        assertEquals(80, prazoPagamento.calcular(propostaComPrazo(1)));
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
