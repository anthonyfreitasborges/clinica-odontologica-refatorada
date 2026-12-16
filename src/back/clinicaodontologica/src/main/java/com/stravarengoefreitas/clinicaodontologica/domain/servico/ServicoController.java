package com.stravarengoefreitas.clinicaodontologica.domain.servico;

import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.CadastrarServicoRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.ServicoResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Os erros (validação, não encontrado, conflito) são tratados em TratamentoDeErros.
@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ServicoResponse> cadastrar(@RequestBody CadastrarServicoRequest request) {
        return ResponseEntity.ok(service.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ServicoResponse>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponse> atualizar(@PathVariable Long id, @RequestBody CadastrarServicoRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
