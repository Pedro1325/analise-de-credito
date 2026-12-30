package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NomeNegativadoTest {

    private final NomeNegativado nomeNegativado = new NomeNegativado(new ConsultaCreditoSimuladoClient());

    private static Proposta propostaComCpf(String cpf) {
        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        return proposta;
    }

    @Test
    void cpfTerminadoEmZeroReprova() {
        StrategyException ex = assertThrows(StrategyException.class,
                () -> nomeNegativado.calcular(propostaComCpf("700.000.000-00")));
        assertEquals("Nome negativado", ex.getMessage());
    }

    @Test
    void cpfNaoTerminadoEmZeroPontua100() {
        assertEquals(100, nomeNegativado.calcular(propostaComCpf("700.000.000-01")));
    }
}
