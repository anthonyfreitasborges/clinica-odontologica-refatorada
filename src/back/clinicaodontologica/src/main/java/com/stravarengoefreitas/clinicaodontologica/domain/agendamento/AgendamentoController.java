package com.stravarengoefreitas.clinicaodontologica.domain.agendamento;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.AgendamentoResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.CriarAgendamentoRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.AtualizarPagamentoRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {
    
    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@RequestBody CriarAgendamentoRequest request) {
        return service.criar(request);
    }

    @GetMapping
    public List<AgendamentoResponse> listar() {
        return service.listarTodos();
    }

    // Retorna os agendamentos vinculados ao Dentista Logado
    @GetMapping("/dentista")
    public ResponseEntity<List<AgendamentoResponse>> listarPorDentista() {
        return ResponseEntity.ok(service.listarPorDentistaLogado());
    }

    // Retorna os agendamentos do Paciente Logado (consultar agendamentos)
    @GetMapping("/paciente")
    public ResponseEntity<List<AgendamentoResponse>> listarPorPaciente() {
        return ResponseEntity.ok(service.listarPorPacienteLogado());
    }

    // Endpoint para o Paciente cancelar seu próprio agendamento (status -> CANCELADO)
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<AgendamentoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelarPeloPaciente(id));
    }

    // Endpoint para Confirmar/Aprovar um agendamento pendente
    @PatchMapping("/{id}/aprovar")
    public ResponseEntity<AgendamentoResponse> aprovar(@PathVariable Long id) {
        return ResponseEntity.ok(service.alterarStatus(id, StatusAgendamento.APROVADO));
    }

    // Endpoint para Recusar/Rejeitar um agendamento pendente
    @PatchMapping("/{id}/recusar")
    public ResponseEntity<AgendamentoResponse> recusar(@PathVariable Long id) {
        return ResponseEntity.ok(service.alterarStatus(id, StatusAgendamento.REJEITADO));
    }

    @PatchMapping("/{id}/realizar")
    public ResponseEntity<AgendamentoResponse> realizar(@PathVariable Long id) {
        return ResponseEntity.ok(service.marcarRealizada(id));
    }

    @PatchMapping("/{id}/pagamento")
    public AgendamentoResponse atualizarPagamento(@PathVariable Long id, @RequestBody AtualizarPagamentoRequest request) {
        return service.atualizarPagamento(id, request.pagamento(), request.valor());
    }
}
