package br.com.analisecredito.listener;

import br.com.analisecredito.domain.Proposta;
import br.com.analisecredito.service.strategy.AnaliseCreditoService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PropostaEmAnaliseListenerTest {

    private final AnaliseCreditoService service = mock(AnaliseCreditoService.class);
    private final PropostaEmAnaliseListener listener = new PropostaEmAnaliseListener(service);

    @Test
    void delegaPropostaParaOServico() {
        Proposta proposta = new Proposta();
        listener.propostaEmAnalise(proposta);
        verify(service).analisar(proposta);
    }

    @Test
    void propagaExcecaoParaPermitirEnvioADlq() {
        doThrow(new IllegalArgumentException("Proposta não pode ser nula")).when(service).analisar(null);
        assertThrows(IllegalArgumentException.class, () -> listener.propostaEmAnalise(null));
    }
}
