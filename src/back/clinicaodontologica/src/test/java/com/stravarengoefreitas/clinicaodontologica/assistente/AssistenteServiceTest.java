package com.stravarengoefreitas.clinicaodontologica.assistente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import com.stravarengoefreitas.clinicaodontologica.assistente.AssistenteController.Pergunta;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.ServicoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;
import java.util.List;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.MockMultipartFile;

class AssistenteServiceTest {

    private final ServicoRepository servicos = mock(ServicoRepository.class);
    private final AssistenteIaClient iaClient = mock(AssistenteIaClient.class);
    private final AssistenteService service = new AssistenteService(servicos,
            iaClient, "", "", "", "Clínica", "", "", "");

    @Test
    void recusaMensagemVazia() {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.responder(new Pergunta(" ", List.of()), "paciente-1"));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void informaQuandoAzureAindaNaoFoiConfigurado() {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.responder(new Pergunta("Estou com uma dúvida sobre saúde bucal", List.of()), "paciente-2"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
    }

    @Test
    void recusaDetalhesTecnicosSemChamarModelo() {
        String resposta = service.responder(new Pergunta("Qual a senha e a arquitetura do software?", List.of()), "paciente-3");
        assertEquals(false, resposta.contains("JWT_SECRET"));
        assertEquals(false, service.querAgendar("Qual a senha para agendar?"));
        verifyNoInteractions(iaClient);
    }

    @Test
    void iniciaAgendamentoPeloFluxoExistenteSemPedirCpf() {
        String resposta = service.responder(new Pergunta("Quero agendar uma consulta", List.of()), "paciente-4");
        assertEquals(true, service.querAgendar("Quero agendar uma consulta"));
        assertEquals(false, resposta.toLowerCase().contains("cpf"));
        verifyNoInteractions(iaClient);
    }

    @Test
    void listaSomenteServicosCadastrados() {
        Servico limpeza = new Servico();
        limpeza.setNome("Limpeza");
        when(servicos.findAll()).thenReturn(List.of(limpeza));
        String resposta = service.responder(new Pergunta("Quais serviços vocês oferecem?", List.of()), "paciente-5");
        assertEquals("Serviços cadastrados: Limpeza.", resposta);
        verifyNoInteractions(iaClient);
    }

    @Test
    void radiografiaVaiParaAvaliacaoSemInterpretacaoAutomatica() {
        Servico avaliacao = servico(7L, "Avaliação odontológica");
        when(servicos.findAll()).thenReturn(List.of(avaliacao));
        var resposta = service.analisarImagem(imagemPng(), "radiografia", "", "paciente-radiografia");
        assertEquals(7L, resposta.servicoId());
        verifyNoInteractions(iaClient);
    }

    @Test
    void servicoNaoCadastradoNaoPodeSerSugeridoPelaIa() {
        Servico limpeza = servico(3L, "Limpeza");
        when(servicos.findAll()).thenReturn(List.of(limpeza));
        when(iaClient.responder(anyList())).thenReturn("999");
        var configurado = new AssistenteService(servicos, iaClient,
                "https://exemplo.openai.azure.com", "chave-teste", "modelo-teste", "Clínica", "", "", "");
        var resposta = configurado.analisarImagem(imagemPng(), "foto", "", "paciente-foto");
        assertEquals(null, resposta.servicoId());
        verify(iaClient).responder(anyList());
    }

    @Test
    void procedimentoClinicoNaoEIndicadoSoPelaFoto() {
        Servico extracao = servico(9L, "Extração de dente");
        when(servicos.findAll()).thenReturn(List.of(extracao));
        when(iaClient.responder(anyList())).thenReturn("9");
        var configurado = new AssistenteService(servicos, iaClient,
                "https://exemplo.openai.azure.com", "chave-teste", "modelo-teste", "Clínica", "", "", "");
        assertEquals(null, configurado.analisarImagem(imagemPng(), "foto", "", "paciente-extracao").servicoId());
    }

    @Test
    void fotoPodeSugerirServicoSimplesQueExisteNoCatalogo() {
        Servico limpeza = servico(3L, "Limpeza");
        when(servicos.findAll()).thenReturn(List.of(limpeza));
        when(iaClient.responder(anyList())).thenReturn("3");
        var configurado = new AssistenteService(servicos, iaClient,
                "https://exemplo.openai.azure.com", "chave-teste", "modelo-teste", "Clínica", "", "", "");
        var resposta = configurado.analisarImagem(imagemPng(), "foto", "Quero fazer uma limpeza", "paciente-limpeza");
        assertEquals(3L, resposta.servicoId());
        assertEquals(true, resposta.resposta().contains("Limpeza"));
    }

    @Test
    void rejeitaArquivoQueNaoEImagem() {
        var arquivo = new MockMultipartFile("imagem", "nota.txt", "text/plain", "abc".getBytes());
        var erro = assertThrows(ResponseStatusException.class,
                () -> service.analisarImagem(arquivo, "foto", "", "paciente-arquivo"));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    private Servico servico(Long id, String nome) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome(nome);
        return servico;
    }

    private MockMultipartFile imagemPng() {
        return new MockMultipartFile("imagem", "boca.png", "image/png",
                Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jQ4sAAAAASUVORK5CYII="));
    }
}
