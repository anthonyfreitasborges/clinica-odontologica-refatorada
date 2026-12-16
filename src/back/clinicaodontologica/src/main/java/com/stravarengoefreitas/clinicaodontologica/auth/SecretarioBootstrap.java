package com.stravarengoefreitas.clinicaodontologica.auth;

import com.stravarengoefreitas.clinicaodontologica.domain.secretario.Secretario;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.SecretarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecretarioBootstrap {
    @Bean
    ApplicationRunner criarPrimeiroSecretario(
            SecretarioRepository repository, PasswordEncoder encoder, VerificadorDeEmail verificadorDeEmail,
            @Value("${bootstrap.secretario.nome:}") String nome,
            @Value("${bootstrap.secretario.email:}") String email,
            @Value("${bootstrap.secretario.senha:}") String senha) {
        return args -> {
            if (nome.isBlank() && email.isBlank() && senha.isBlank()) return;
            if (nome.isBlank() || email.isBlank() || senha.length() < 12) {
                throw new IllegalStateException("Bootstrap da secretaria requer nome, e-mail e senha de ao menos 12 caracteres");
            }
            if (repository.count() > 0) return;
            if (verificadorDeEmail.emUso(email)) {
                throw new IllegalStateException("O e-mail do bootstrap da secretaria já está em uso por outra conta");
            }
            Secretario secretario = new Secretario();
            secretario.setNome(nome.trim());
            secretario.setEmail(email.trim());
            secretario.setSenha(encoder.encode(senha));
            repository.save(secretario);
        };
    }
}
