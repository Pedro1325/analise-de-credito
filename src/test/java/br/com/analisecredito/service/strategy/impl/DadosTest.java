package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DadosTest {

    private static Proposta propostaValida() {
        Usuario usuario = new Usuario();
        usuario.setCpf("700.000.000-01");
        usuario.setRenda(0.01);
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        proposta.setValorSolicitado(0.01);
        proposta.setPrazoPagamento(1);
        return proposta;
    }

    @Test
    void aceitaLimitesMinimosValidos() {
        assertDoesNotThrow(() -> Dados.validar(propostaValida()));
    }

    @Test
    void rejeitaUsuarioAusente() {
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(new Proposta()));
        assertEquals("Dado obrigatório ausente: usuario", ex.getMessage());
    }

    @Test
    void rejeitaCpfAusente() {
        Proposta proposta = propostaValida();
        proposta.getUsuario().setCpf(null);
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
        assertEquals("Dado obrigatório ausente: cpf", ex.getMessage());
    }

    @Test
    void rejeitaCpfComTamanhoInvalido() {
        Proposta proposta = propostaValida();
        proposta.getUsuario().setCpf("1234567890");
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
        assertEquals("CPF inválido", ex.getMessage());
    }

    @Test
    void rejeitaRendaAusente() {
        Proposta proposta = propostaValida();
        proposta.getUsuario().setRenda(null);
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
        assertEquals("Dado obrigatório ausente: renda", ex.getMessage());
    }

    @Test
    void rejeitaRendaZeroOuNegativaOuNaoFinita() {
        for (double invalido : new double[]{0.0, -0.01, Double.NaN, Double.POSITIVE_INFINITY}) {
            Proposta proposta = propostaValida();
            proposta.getUsuario().setRenda(invalido);
            StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
            assertEquals("Renda inválida", ex.getMessage());
        }
    }

    @Test
    void rejeitaValorSolicitadoAusente() {
        Proposta proposta = propostaValida();
        proposta.setValorSolicitado(null);
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
        assertEquals("Dado obrigatório ausente: valorSolicitado", ex.getMessage());
    }

    @Test
    void rejeitaValorSolicitadoZeroOuNegativoOuNaoFinito() {
        for (double invalido : new double[]{0.0, -0.01, Double.NaN, Double.NEGATIVE_INFINITY}) {
            Proposta proposta = propostaValida();
            proposta.setValorSolicitado(invalido);
            StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
            assertEquals("Valor solicitado inválido", ex.getMessage());
        }
    }

    @Test
    void rejeitaPrazoPagamentoAusente() {
        Proposta proposta = propostaValida();
        proposta.setPrazoPagamento(null);
        StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
        assertEquals("Dado obrigatório ausente: prazoPagamento", ex.getMessage());
    }

    @Test
    void rejeitaPrazoPagamentoZeroOuNegativo() {
        for (int invalido : new int[]{0, -1}) {
            Proposta proposta = propostaValida();
            proposta.setPrazoPagamento(invalido);
            StrategyException ex = assertThrows(StrategyException.class, () -> Dados.validar(proposta));
            assertEquals("Prazo de pagamento inválido", ex.getMessage());
        }
    }
}
