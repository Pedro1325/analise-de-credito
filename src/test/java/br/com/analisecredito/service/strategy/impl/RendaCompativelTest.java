package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RendaCompativelTest {

    private final RendaCompativel rendaCompativel = new RendaCompativel();

    private static Proposta propostaComValores(double renda, double valor) {
        Usuario usuario = new Usuario();
        usuario.setRenda(renda);
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        proposta.setValorSolicitado(valor);
        return proposta;
    }

    @Test
    void rendaZeroReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(0, 5_000)));
        assertEquals("Renda inválida", ex.getMessage());
    }

    @Test
    void rendaNegativaReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(-1, 5_000)));
        assertEquals("Renda inválida", ex.getMessage());
    }

    @Test
    void rendaNaNReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(Double.NaN, 5_000)));
        assertEquals("Renda inválida", ex.getMessage());
    }

    @Test
    void rendaInfinitaReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(Double.POSITIVE_INFINITY, 5_000)));
        assertEquals("Renda inválida", ex.getMessage());
    }

    @Test
    void valorSolicitadoZeroReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(5_000, 0)));
        assertEquals("Valor solicitado inválido", ex.getMessage());
    }

    @Test
    void valorSolicitadoNegativoReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(5_000, -1)));
        assertEquals("Valor solicitado inválido", ex.getMessage());
    }

    @Test
    void valorSolicitadoNaNReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(5_000, Double.NaN)));
        assertEquals("Valor solicitado inválido", ex.getMessage());
    }

    @Test
    void valorSolicitadoInfinitoReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> rendaCompativel.calcular(propostaComValores(5_000, Double.NEGATIVE_INFINITY)));
        assertEquals("Valor solicitado inválido", ex.getMessage());
    }

    @Test
    void rendaMaiorQueValorPontua100() {
        assertEquals(100, rendaCompativel.calcular(propostaComValores(5_001, 5_000)));
    }

    @Test
    void rendaIgualAoValorNaoPontua() {
        assertEquals(0, rendaCompativel.calcular(propostaComValores(5_000, 5_000)));
    }
}
