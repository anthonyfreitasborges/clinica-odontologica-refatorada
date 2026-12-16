package com.stravarengoefreitas.clinicaodontologica.domain.paciente;

import com.stravarengoefreitas.clinicaodontologica.auth.AuthUtils;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto.PacienteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/paciente")
public class PacientePerfilController {

    private final PacienteRepository repository;

    public PacientePerfilController(PacienteRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/me")
    public PacienteResponse me() {
        String cpf = AuthUtils.pacienteCpfLogado();
        if (cpf == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Paciente não autenticado");
        }

        return repository
                .findById(cpf)
                .map(PacienteResponse::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
    }
}
