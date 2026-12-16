package com.stravarengoefreitas.clinicaodontologica.domain.secretario;

import com.stravarengoefreitas.clinicaodontologica.auth.VerificadorDeEmail;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.dto.CadastrarSecretarioRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.dto.SecretarioResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/secretarios")
public class SecretarioController {

    private final SecretarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final VerificadorDeEmail verificadorDeEmail;

    public SecretarioController(SecretarioRepository repository, PasswordEncoder passwordEncoder,
            VerificadorDeEmail verificadorDeEmail) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.verificadorDeEmail = verificadorDeEmail;
    }

    @PostMapping
    public SecretarioResponse cadastrar(@RequestBody CadastrarSecretarioRequest request) {
        if (request.nome() == null || request.nome().isBlank() || request.email() == null
                || request.email().isBlank() || request.senha() == null || request.senha().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome, e-mail e senha de ao menos 8 caracteres são obrigatórios");
        }
        // Confere as três tabelas de usuários (paciente, dentista e secretário)
        if (verificadorDeEmail.emUso(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Secretario secretario = new Secretario();
        secretario.setNome(request.nome().trim());
        secretario.setEmail(request.email().trim());
        secretario.setSenha(passwordEncoder.encode(request.senha()));
        return SecretarioResponse.fromEntity(repository.save(secretario));
    }
}
