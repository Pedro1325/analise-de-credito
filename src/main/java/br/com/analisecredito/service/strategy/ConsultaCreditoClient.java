package br.com.analisecredito.service.strategy;

public interface ConsultaCreditoClient {

    boolean nomeNegativado(String cpf);

    int consultarScore(String cpf);

    boolean possuiOutrosEmprestimos(String cpf);
}
