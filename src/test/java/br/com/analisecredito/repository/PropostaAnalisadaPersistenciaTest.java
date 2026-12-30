package br.com.analisecredito.repository;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.domain.Usuario;
import br.com.analisecredito.entity.PropostaAnalisada;
import br.com.analisecredito.service.strategy.AnaliseCreditoService;
import br.com.analisecredito.service.strategy.NotificacaoRabbitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
class PropostaAnalisadaPersistenciaTest {

    @Autowired
    private AnaliseCreditoService service;

    @Autowired
    private PropostaAnalisadaRepository repository;

    @MockitoBean
    private NotificacaoRabbitService notificacao;

    @BeforeEach
    void limparTabela() {
        repository.deleteAll();
    }

    private static Proposta proposta(Long id, int prazo) {
        Usuario usuario = new Usuario();
        usuario.setNome("Maria");
        usuario.setCpf("70000000001");
        usuario.setRenda(10_000.0);
        Proposta proposta = new Proposta();
        proposta.setId(id);
        proposta.setUsuario(usuario);
        proposta.setValorSolicitado(5_000.0);
        proposta.setPrazoPagamento(prazo);
        return proposta;
    }

    @Test
    void salvaPropostaAprovadaComTodosOsDados() {
        service.analisar(proposta(1L, 24));

        PropostaAnalisada salva = repository.findByPropostaId(1L).orElseThrow();
        assertEquals("Maria", salva.getNome());
        assertEquals("70000000001", salva.getCpf());
        assertEquals(10_000.0, salva.getRenda());
        assertEquals(5_000.0, salva.getValorSolicitado());
        assertEquals(24, salva.getPrazoPagamento());
        assertTrue(salva.getAprovada());
        assertNull(salva.getObservacao());
        assertNotNull(salva.getAnalisadaEm());
    }

    @Test
    void salvaPropostaReprovadaComMotivo() {
        Proposta semUsuario = new Proposta();
        semUsuario.setId(2L);

        service.analisar(semUsuario);

        PropostaAnalisada salva = repository.findByPropostaId(2L).orElseThrow();
        assertFalse(salva.getAprovada());
        assertEquals("Dado obrigatório ausente: usuario", salva.getObservacao());
    }

    @Test
    void atualizaMesmaLinhaQuandoPropostaChegaDeNovo() {
        service.analisar(proposta(3L, 24));
        service.analisar(proposta(3L, 0));

        assertEquals(1, repository.count());
        PropostaAnalisada salva = repository.findByPropostaId(3L).orElseThrow();
        assertFalse(salva.getAprovada());
        assertEquals("Prazo de pagamento inválido", salva.getObservacao());
    }
}
