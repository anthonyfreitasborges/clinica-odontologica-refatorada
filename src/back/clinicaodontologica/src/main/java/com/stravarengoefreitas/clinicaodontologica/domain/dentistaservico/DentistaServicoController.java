package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico;

import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto.AssociarServicoDentistasRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto.DentistaComServicoResponse;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dentista-servico")
public class DentistaServicoController {

    private final DentistaServicoService service;

    public DentistaServicoController(
            DentistaServicoService service) {

        this.service = service;
    }

    @PostMapping("/associar")
    public ResponseEntity<Void> associar(
            @RequestBody AssociarServicoDentistasRequest request) {

        service.associar(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/servico/{servicoId}")
    public ResponseEntity<List<DentistaComServicoResponse>>
            buscarDentistasPorServico(
                    @PathVariable Long servicoId) {

        return ResponseEntity.ok(
                service.buscarDentistasPorServico(servicoId));
    }

    @GetMapping("/buscar")
    public ResponseEntity<DentistaComServicoResponse> buscarAssociacao(
            @RequestParam Long dentistaId, @RequestParam Long servicoId) {

        return ResponseEntity.ok(service.buscarAssociacao(dentistaId, servicoId));
    }
}
