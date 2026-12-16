package com.stravarengoefreitas.clinicaodontologica.domain.dentista;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto.DentistaResponse;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dentistas")
public class DentistaConsultaController {

    private final DentistaRepository repository;

    public DentistaConsultaController(DentistaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<DentistaResponse> listar() {
        return repository.findAll().stream().map(DentistaResponse::fromEntity).toList();
    }
}
