package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutrosEmprestimosTest {

    private final OutrosEmprestimos outrosEmprestimos = new OutrosEmprestimos(new ConsultaCreditoSimuladoClient());

    private static Proposta propostaComCpf(String cpf) {
        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        return proposta;
    }

    @Test
    void penultimoDigitoParPontua80() {
        assertEquals(80, outrosEmprestimos.calcular(propostaComCpf("700.000.000-01")));
        assertEquals(80, outrosEmprestimos.calcular(propostaComCpf("700.000.000-81")));
    }

    @Test
    void penultimoDigitoImparNaoPontua() {
        assertEquals(0, outrosEmprestimos.calcular(propostaComCpf("700.000.000-11")));
        assertEquals(0, outrosEmprestimos.calcular(propostaComCpf("700.000.000-91")));
    }
}
