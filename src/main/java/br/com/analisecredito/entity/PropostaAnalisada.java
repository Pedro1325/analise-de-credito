package br.com.analisecredito.entity;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "propostas_analisadas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PropostaAnalisada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "proposta_id", unique = true)
    private Long propostaId;

    private String nome;
    private String cpf;
    private Double renda;

    @Column(name = "valor_solicitado")
    private Double valorSolicitado;

    @Column(name = "prazo_pagamento")
    private Integer prazoPagamento;

    @Column(nullable = false)
    private Boolean aprovada;

    private String observacao;

    @Column(name = "analisada_em", nullable = false)
    private Instant analisadaEm;

    public PropostaAnalisada(Long propostaId) {
        this.propostaId = propostaId;
    }

    public void atualizar(Proposta proposta) {
        Usuario usuario = proposta.getUsuario();
        if (usuario != null) {
            this.nome = usuario.getNome();
            this.cpf = usuario.getCpf();
            this.renda = usuario.getRenda();
        }
        this.valorSolicitado = proposta.getValorSolicitado();
        this.prazoPagamento = proposta.getPrazoPagamento();
        this.aprovada = proposta.getAprovada();
        this.observacao = proposta.getObservacao();
        this.analisadaEm = Instant.now();
    }
}
