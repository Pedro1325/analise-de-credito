package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PontuacaoScoreTest {

    private final PontuacaoScore pontuacaoScore = new PontuacaoScore(new ConsultaCreditoSimuladoClient());

    private static Proposta propostaComScore(String prefixo) {
        Usuario usuario = new Usuario();
        usuario.setCpf(prefixo + "00000001");
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        return proposta;
    }

    @Test
    void score199Reprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> pontuacaoScore.calcular(propostaComScore("199")));
        assertEquals("Score de crédito muito baixo", ex.getMessage());
    }

    @Test
    void score200Pontua150() {
        assertEquals(150, pontuacaoScore.calcular(propostaComScore("200")));
    }

    @Test
    void score400Pontua150() {
        assertEquals(150, pontuacaoScore.calcular(propostaComScore("400")));
    }

    @Test
    void score401Pontua180() {
        assertEquals(180, pontuacaoScore.calcular(propostaComScore("401")));
    }

    @Test
    void score600Pontua180() {
        assertEquals(180, pontuacaoScore.calcular(propostaComScore("600")));
    }

    @Test
    void score601Pontua220() {
        assertEquals(220, pontuacaoScore.calcular(propostaComScore("601")));
    }
}
