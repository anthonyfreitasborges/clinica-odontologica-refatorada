package com.stravarengoefreitas.clinicaodontologica.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final PacienteRepository pacienteRepository;

    public JwtAuthFilter(JwtService jwtService, PacienteRepository pacienteRepository) {
        this.jwtService = jwtService;
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                UsuarioAutenticado user = jwtService.parse(header.substring(7));
                // Paciente inativado perde o acesso na hora, mesmo com um token ainda dentro da validade
                if (user.getPerfil() != PerfilUsuario.PACIENTE || pacienteAtivo(user.getId())) {
                    var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }

    private boolean pacienteAtivo(String cpf) {
        return pacienteRepository.findById(cpf).map(Paciente::isAtivo).orElse(false);
    }
}
