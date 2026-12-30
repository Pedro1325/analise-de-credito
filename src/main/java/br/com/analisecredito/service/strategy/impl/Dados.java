package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;

public final class Dados {

    private Dados() {
    }

    public static void validar(Proposta proposta) {
        usuario(proposta);
        cpf(proposta);
        renda(proposta);
        valorSolicitado(proposta);
        prazoPagamento(proposta);
    }

    static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new StrategyException("Dado obrigatório ausente: " + campo);
        }
        return valor;
    }

    static Usuario usuario(Proposta proposta) {
        return obrigatorio(proposta.getUsuario(), "usuario");
    }

    static String cpf(Proposta proposta) {
        String digitos = obrigatorio(usuario(proposta).getCpf(), "cpf").replaceAll("\\D", "");
        if (digitos.length() != 11) {
            throw new StrategyException("CPF inválido");
        }
        return digitos;
    }

    static double renda(Proposta proposta) {
        double valor = obrigatorio(usuario(proposta).getRenda(), "renda");
        if (!Double.isFinite(valor) || valor <= 0) {
            throw new StrategyException("Renda inválida");
        }
        return valor;
    }

    static double valorSolicitado(Proposta proposta) {
        double valor = obrigatorio(proposta.getValorSolicitado(), "valorSolicitado");
        if (!Double.isFinite(valor) || valor <= 0) {
            throw new StrategyException("Valor solicitado inválido");
        }
        return valor;
    }

    static int prazoPagamento(Proposta proposta) {
        int prazo = obrigatorio(proposta.getPrazoPagamento(), "prazoPagamento");
        if (prazo <= 0) {
            throw new StrategyException("Prazo de pagamento inválido");
        }
        return prazo;
    }
}
