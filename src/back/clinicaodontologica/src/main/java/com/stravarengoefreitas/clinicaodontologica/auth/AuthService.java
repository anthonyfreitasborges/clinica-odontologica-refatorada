package com.stravarengoefreitas.clinicaodontologica.auth;

import com.stravarengoefreitas.clinicaodontologica.auth.dto.LoginRequest;
import com.stravarengoefreitas.clinicaodontologica.auth.dto.LoginResponse;
import com.stravarengoefreitas.clinicaodontologica.auth.dto.CadastrarContaRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.CpfValidator;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.SecretarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final DentistaRepository dentistaRepository;
    private final SecretarioRepository secretarioRepository;
    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Limite simples contra tentativa de senha por força bruta: 5 erros em 15 minutos bloqueiam o e-mail.
    private static final int MAX_FALHAS = 5;
    private static final long JANELA_MS = 15 * 60 * 1000L;
    private final Map<String, Falhas> falhasDeLogin = new ConcurrentHashMap<>();

    private record Falhas(long inicio, int quantidade) {}

    public AuthService(
            DentistaRepository dentistaRepository,
            SecretarioRepository secretarioRepository,
            PacienteRepository pacienteRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.dentistaRepository = dentistaRepository;
        this.secretarioRepository = secretarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.senha() == null || request.senha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail e senha são obrigatórios");
        }

        String email = request.email().trim();
        String chave = email.toLowerCase(Locale.ROOT);
        verificarBloqueio(chave);
        List<UsuarioAutenticado> matches = new ArrayList<>();
        dentistaRepository.findByEmailIgnoreCase(email).ifPresent(dentista -> {
            if (senhaValida(request.senha(), dentista.getSenha())) {
                matches.add(new UsuarioAutenticado(String.valueOf(dentista.getId()), dentista.getEmail(),
                        dentista.getNome(), PerfilUsuario.DENTISTA));
            }
        });
        secretarioRepository.findByEmailIgnoreCase(email).ifPresent(secretario -> {
            if (senhaValida(request.senha(), secretario.getSenha())) {
                matches.add(new UsuarioAutenticado(String.valueOf(secretario.getId()), secretario.getEmail(),
                        secretario.getNome(), PerfilUsuario.SECRETARIO));
            }
        });
        pacienteRepository.findByEmailIgnoreCaseAndAtivoTrue(email).ifPresent(paciente -> {
            if (senhaValida(request.senha(), paciente.getSenha())) {
                matches.add(new UsuarioAutenticado(paciente.getCpf(), paciente.getEmail(),
                        paciente.getNomeCompleto(), PerfilUsuario.PACIENTE));
            }
        });
        if (matches.size() != 1) {
            registrarFalha(chave);
            throw credenciaisInvalidas();
        }
        falhasDeLogin.remove(chave);
        UsuarioAutenticado user = matches.get(0);
        String token = jwtService.generate(user);
        return new LoginResponse(
                token,
                user.getPerfil().name().toLowerCase(),
                user.getId(),
                user.getNome(),
                user.getEmail());
    }

    @Transactional
    public LoginResponse cadastrarPaciente(CadastrarContaRequest request) {
        if (request.nome() == null || request.nome().isBlank()
                || request.email() == null || request.email().isBlank()
                || request.cpf() == null || request.senha() == null
                || request.senha().isBlank() || request.senha().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe nome, e-mail, CPF e senha de ao menos 8 caracteres");
        }
        String cpf = onlyDigits(request.cpf());
        String email = request.email().trim();
        if (!CpfValidator.isValid(cpf) || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail ou CPF inválido");
        }
        String cpfMascarado = cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        if (pacienteRepository.existsById(cpf) || pacienteRepository.existsById(cpfMascarado)
                || pacienteRepository.existsByEmailIgnoreCase(email)
                || dentistaRepository.findByEmailIgnoreCase(email).isPresent()
                || secretarioRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail ou CPF já cadastrado");
        }
        Paciente paciente = new Paciente();
        paciente.setCpf(cpf);
        paciente.setNomeCompleto(request.nome().trim());
        paciente.setEmail(email);
        paciente.setSenha(passwordEncoder.encode(request.senha()));
        paciente.setAtivo(true);
        pacienteRepository.save(paciente);

        UsuarioAutenticado user = new UsuarioAutenticado(cpf, email, paciente.getNomeCompleto(), PerfilUsuario.PACIENTE);
        return new LoginResponse(jwtService.generate(user), "paciente", cpf, user.getNome(), email);
    }

    private void verificarBloqueio(String chave) {
        Falhas falhas = falhasDeLogin.get(chave);
        if (falhas == null) {
            return;
        }
        if (System.currentTimeMillis() - falhas.inicio() > JANELA_MS) {
            falhasDeLogin.remove(chave);
            return;
        }
        if (falhas.quantidade() >= MAX_FALHAS) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas de login. Aguarde 15 minutos e tente novamente.");
        }
    }

    private void registrarFalha(String chave) {
        long agora = System.currentTimeMillis();
        falhasDeLogin.compute(chave, (k, anterior) -> anterior == null || agora - anterior.inicio() > JANELA_MS
                ? new Falhas(agora, 1)
                : new Falhas(anterior.inicio(), anterior.quantidade() + 1));
    }

    private boolean senhaValida(String raw, String stored) {
        if (stored == null || stored.isBlank()) {
            return false;
        }
        return stored.startsWith("$2") && passwordEncoder.matches(raw, stored);
    }

    private static String onlyDigits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private static ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
    }
}
