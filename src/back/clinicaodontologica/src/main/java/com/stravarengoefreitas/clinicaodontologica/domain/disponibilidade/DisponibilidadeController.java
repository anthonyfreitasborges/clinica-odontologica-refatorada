package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade;

import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.AtualizarDisponibilidadeRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.CriarDisponibilidadeRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.DisponibilidadeResponse;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/disponibilidades")
public class DisponibilidadeController {

    private final DisponibilidadeService service;

    public DisponibilidadeController(DisponibilidadeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisponibilidadeResponse criar(@RequestBody CriarDisponibilidadeRequest request) {
        return service.criar(request);
    }

    @GetMapping
    public List<DisponibilidadeResponse> listar(@RequestParam(value = "dentistaId", required = false) String dentistaId) {
        return service.listar(dentistaId);
    }

    @GetMapping("/{id}")
    public DisponibilidadeResponse buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisponibilidadeResponse> atualizar(
        @PathVariable String id, 
        @RequestBody AtualizarDisponibilidadeRequest request) {
    
      DisponibilidadeResponse response = service.atualizar(id, request);
      return ResponseEntity.ok(response);
   }
    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.deletar(id);
    }
}
