package br.com.analisecredito.service;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.repository.PropostaAnalisadaRepository;
import br.com.analisecredito.service.strategy.AnaliseCreditoService;
import br.com.analisecredito.service.strategy.CalculoPonto;
import br.com.analisecredito.service.strategy.ConsultaCreditoClient;
import br.com.analisecredito.service.strategy.NotificacaoRabbitService;
import br.com.analisecredito.service.strategy.impl.ConsultaCreditoSimuladoClient;
import br.com.analisecredito.service.strategy.impl.NomeNegativado;
import br.com.analisecredito.service.strategy.impl.OutrosEmprestimos;
import br.com.analisecredito.service.strategy.impl.PontuacaoScore;
import br.com.analisecredito.service.strategy.impl.PrazoPagamento;
import br.com.analisecredito.service.strategy.impl.RendaCompativel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AnaliseCreditoServiceTest {

    private final ConsultaCreditoClient creditoClient = new ConsultaCreditoSimuladoClient();
    private final NotificacaoRabbitService notificacao = mock(NotificacaoRabbitService.class);
    private final PropostaAnalisadaRepository repository = mock(PropostaAnalisadaRepository.class);
    private final AnaliseCreditoService service = new AnaliseCreditoService(
            List.of(new NomeNegativado(creditoClient), new PontuacaoScore(creditoClient),
                    new OutrosEmprestimos(creditoClient), new PrazoPagamento(), new RendaCompativel()),
            notificacao, repository, "exchange");

    private static Proposta proposta(String cpf, double renda, double valor, int prazo) {
        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        usuario.setRenda(renda);
        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        proposta.setValorSolicitado(valor);
        proposta.setPrazoPagamento(prazo);
        return proposta;
    }

    private Proposta analisar(Proposta proposta) {
        service.analisar(proposta);
        verify(notificacao).notificar("exchange", proposta);
        return proposta;
    }

    @Test
    void aprovaPropostaComPontuacaoAlta() {
        assertTrue(analisar(proposta("700.000.000-01", 10_000, 5_000, 24)).getAprovada());
    }

    @Test
    void reprovaQuandoPontuacaoNaoPassaDe400() {
        Proposta resultado = analisar(proposta("30000000011", 1_000, 5_000, 24));
        assertFalse(resultado.getAprovada());
        assertEquals("Pontuação insuficiente", resultado.getObservacao());
    }

    @Test
    void reprovaQuandoSomaIgualA400() {
        // 100 (nome limpo) + 220 (score 700) + 80 (sem outros empréstimos) + 0 (prazo 120) + 0 (renda == valor)
        Proposta resultado = analisar(proposta("70000000001", 5_000, 5_000, 120));
        assertFalse(resultado.getAprovada());
        assertEquals("Pontuação insuficiente", resultado.getObservacao());
    }

    @Test
    void reprovaNomeNegativado() {
        Proposta resultado = analisar(proposta("70000000000", 10_000, 5_000, 24));
        assertFalse(resultado.getAprovada());
        assertEquals("Nome negativado", resultado.getObservacao());
    }

    @Test
    void reprovaScoreBaixo() {
        assertEquals("Score de crédito muito baixo",
                analisar(proposta("10000000001", 10_000, 5_000, 24)).getObservacao());
    }

    @Test
    void reprovaPropostaSemUsuario() {
        Proposta resultado = analisar(new Proposta());
        assertFalse(resultado.getAprovada());
        assertEquals("Dado obrigatório ausente: usuario", resultado.getObservacao());
    }

    @Test
    void lancaExcecaoParaPropostaNulaSemPublicar() {
        assertThrows(IllegalArgumentException.class, () -> service.analisar(null));
        verifyNoInteractions(notificacao);
    }

    @Test
    void naoNotificaQuandoFalhaAoSalvar() {
        when(repository.save(any())).thenThrow(new IllegalStateException("banco fora do ar"));

        assertThrows(IllegalStateException.class,
                () -> service.analisar(proposta("70000000001", 10_000, 5_000, 24)));
        verifyNoInteractions(notificacao);
    }

    @Test
    void validaAntesDeExecutarEstrategias() {
        CalculoPonto estrategia = mock(CalculoPonto.class);
        NotificacaoRabbitService notifier = mock(NotificacaoRabbitService.class);
        AnaliseCreditoService svc = new AnaliseCreditoService(List.of(estrategia), notifier, repository, "exchange");

        Proposta invalida = proposta("70000000001", 10_000, 5_000, 0);
        svc.analisar(invalida);

        verifyNoInteractions(estrategia);
        verify(notifier).notificar("exchange", invalida);
        assertFalse(invalida.getAprovada());
        assertEquals("Prazo de pagamento inválido", invalida.getObservacao());
    }
}
