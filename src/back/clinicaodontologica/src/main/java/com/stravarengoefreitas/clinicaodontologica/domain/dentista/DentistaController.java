package com.stravarengoefreitas.clinicaodontologica.domain.dentista;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto.CadastrarDentistaRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto.DentistaResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.SecretarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dentistas")
public class DentistaController {
    private final DentistaRepository repository;
    private final PacienteRepository pacientes;
    private final SecretarioRepository secretarios;
    private final PasswordEncoder passwordEncoder;

    public DentistaController(DentistaRepository repository, PacienteRepository pacientes,
            SecretarioRepository secretarios, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.pacientes = pacientes;
        this.secretarios = secretarios;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public DentistaResponse cadastrar(@RequestBody CadastrarDentistaRequest request) {
        if (request.nome() == null || request.nome().isBlank() || request.email() == null
                || request.email().isBlank() || request.senha() == null || request.senha().length() < 8
                || request.cro() == null || request.cro().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome, e-mail, CRO e senha de ao menos 8 caracteres são obrigatórios");
        }
        if (repository.findByEmailIgnoreCase(request.email().trim()).isPresent()
                || pacientes.existsByEmailIgnoreCase(request.email().trim())
                || secretarios.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Dentista dentista = new Dentista();
        dentista.setNome(request.nome().trim());
        dentista.setEmail(request.email().trim());
        dentista.setCro(request.cro().trim());
        dentista.setEspecialidade(request.especialidade());
        dentista.setSenha(passwordEncoder.encode(request.senha()));
        return DentistaResponse.fromEntity(repository.save(dentista));
    }
}
