package br.com.analisecredito.service.strategy.impl;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.exceptions.StrategyException;

final class Dados {

    private Dados() {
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
}
