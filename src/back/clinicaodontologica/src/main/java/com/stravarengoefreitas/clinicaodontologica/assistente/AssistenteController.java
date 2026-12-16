package com.stravarengoefreitas.clinicaodontologica.assistente;

import com.stravarengoefreitas.clinicaodontologica.auth.AuthUtils;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assistente")
public class AssistenteController {
    private final AssistenteService service;

    public AssistenteController(AssistenteService service) { this.service = service; }

    public record Mensagem(String papel, String texto) {}
    public record Pergunta(String mensagem, List<Mensagem> historico) {}
    public record Resposta(String resposta, boolean iniciarAgendamento) {}
    public record RespostaImagem(String resposta, Long servicoId) {}

    @PostMapping("/mensagem")
    public Resposta conversar(@RequestBody Pergunta pergunta) {
        if (AuthUtils.pacienteCpfLogado() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return new Resposta(service.responder(pergunta, AuthUtils.pacienteCpfLogado()),
                service.querAgendar(pergunta.mensagem()));
    }

    @PostMapping(value = "/imagem", consumes = "multipart/form-data")
    public RespostaImagem analisarImagem(@RequestPart("imagem") MultipartFile imagem,
            @RequestParam("tipo") String tipo,
            @RequestParam(value = "mensagem", defaultValue = "") String mensagem) {
        String paciente = AuthUtils.pacienteCpfLogado();
        if (paciente == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return service.analisarImagem(imagem, tipo, mensagem, paciente);
    }
}
