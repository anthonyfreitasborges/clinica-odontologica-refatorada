package com.stravarengoefreitas.clinicaodontologica.auth;

import com.stravarengoefreitas.clinicaodontologica.auth.dto.LoginRequest;
import com.stravarengoefreitas.clinicaodontologica.auth.dto.LoginResponse;
import com.stravarengoefreitas.clinicaodontologica.auth.dto.CadastrarContaRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/cadastro")
    public LoginResponse cadastrar(@RequestBody CadastrarContaRequest request) {
        return authService.cadastrarPaciente(request);
    }

    @GetMapping("/me")
    public LoginResponse me(@AuthenticationPrincipal UsuarioAutenticado user) {
        if (user == null) {
            return null;
        }
        return new LoginResponse(
                null,
                user.getPerfil().name().toLowerCase(),
                user.getId(),
                user.getNome(),
                user.getEmail());
    }
}
