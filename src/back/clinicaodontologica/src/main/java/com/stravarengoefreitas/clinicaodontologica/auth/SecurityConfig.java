package com.stravarengoefreitas.clinicaodontologica.auth;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Garante o funcionamento de @PreAuthorize ou @Secured nos Controllers/Services
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/cadastro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        
                        // --- CONFIGURAÇÃO CORRIGIDA DOS AGENDAMENTOS ---
                        // 1. Regras específicas do Dentista primeiro
                        .requestMatchers(HttpMethod.GET, "/api/agendamentos/dentista").hasRole("DENTISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/aprovar").hasRole("DENTISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/recusar").hasRole("DENTISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/realizar").hasRole("DENTISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/pagamento").hasRole("SECRETARIO")
                        .requestMatchers("/api/clinica/**").hasAnyRole("DENTISTA", "SECRETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/tratamentos/paciente").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.POST, "/api/assistente/mensagem").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.POST, "/api/assistente/imagem").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/agendamentos").hasRole("SECRETARIO")
                        // 2. Regras específicas do Paciente
                        .requestMatchers(HttpMethod.POST, "/api/agendamentos").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/agendamentos/paciente").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/cancelar").hasRole("PACIENTE")
                        // 3. Regra genérica (Exige apenas autenticação para os demais endpoints de agendamento)
                        .requestMatchers("/api/agendamentos/**").authenticated()
                        // ------------------------------------------------

                        .requestMatchers(HttpMethod.POST, "/api/dentistas", "/api/secretarios").hasRole("SECRETARIO")
                        .requestMatchers("/api/pacientes/**").hasRole("SECRETARIO")
                        .requestMatchers("/api/indicadores/**").hasRole("SECRETARIO")
                        .requestMatchers("/api/equipamentos/**").hasRole("SECRETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/paciente/**").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/servicos/**").authenticated()
                        .requestMatchers("/api/servicos/**").hasRole("SECRETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/dentista-servico/**").hasAnyRole("PACIENTE", "SECRETARIO")
                        .requestMatchers("/api/dentista-servico/**").hasRole("SECRETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/dentistas/**").hasAnyRole("PACIENTE", "DENTISTA", "SECRETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/disponibilidades/**").hasAnyRole("DENTISTA", "PACIENTE")
                        .requestMatchers("/api/disponibilidades/**").hasRole("DENTISTA")
                        .anyRequest().denyAll())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
