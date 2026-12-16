package com.stravarengoefreitas.clinicaodontologica.auth;

import com.stravarengoefreitas.clinicaodontologica.auth.dto.CadastrarContaRequest;
import com.stravarengoefreitas.clinicaodontologica.auth.dto.LoginRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.SecretarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock DentistaRepository dentistas;
    @Mock SecretarioRepository secretarios;
    @Mock PacienteRepository pacientes;
    @Mock PasswordEncoder passwordEncoder;
    private AuthService service;

    @BeforeEach
    void setup() {
        service = new AuthService(dentistas, secretarios, pacientes, passwordEncoder,
                new JwtService("test-secret-key-long-enough-for-hmac-sha-256-2026", 60000L));
    }

    @Test
    void identificaPerfilPeloEmailESenha() {
        Dentista dentista = new Dentista();
        dentista.setId(7L);
        dentista.setNome("Dra. Ana");
        dentista.setEmail("ana@clinica.com");
        dentista.setSenha("$2a$hash-de-exemplo");
        when(dentistas.findByEmailIgnoreCase("ana@clinica.com")).thenReturn(Optional.of(dentista));
        when(passwordEncoder.matches("senha-teste", dentista.getSenha())).thenReturn(true);

        var result = service.login(new LoginRequest("ana@clinica.com", "senha-teste"));

        assertEquals("dentista", result.perfil());
        assertNotNull(result.token());
    }

    @Test
    void recusaCpfComoSenhaParaPacienteLegadoSemSenhaCadastrada() {
        Paciente paciente = new Paciente();
        paciente.setCpf("123.456.789-01");
        paciente.setNomeCompleto("Paciente antigo");
        paciente.setEmail("antigo@example.com");
        when(pacientes.findByEmailIgnoreCaseAndAtivoTrue("antigo@example.com"))
                .thenReturn(Optional.of(paciente));

        assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("antigo@example.com", "12345678901")));
    }

    @Test
    void pacienteComSenhaCadastradaNaoPodeUsarCpfParaEntrar() {
        Paciente paciente = new Paciente();
        paciente.setCpf("12345678901");
        paciente.setNomeCompleto("Paciente novo");
        paciente.setEmail("novo@example.com");
        paciente.setSenha("$2a$hash-de-exemplo");
        when(pacientes.findByEmailIgnoreCaseAndAtivoTrue("novo@example.com"))
                .thenReturn(Optional.of(paciente));
        when(passwordEncoder.matches("senha12345", paciente.getSenha())).thenReturn(true);

        assertEquals("paciente", service.login(new LoginRequest("novo@example.com", "senha12345")).perfil());
        assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("novo@example.com", "12345678901")));
    }

    @Test
    void cadastroArmazenaSenhaCodificadaERetornaAcessoDePaciente() {
        when(passwordEncoder.encode("senha12345")).thenReturn("hash-da-senha");

        var result = service.cadastrarPaciente(new CadastrarContaRequest(
                "Joana Teste", "joana@example.com", "529.982.247-25", "senha12345"));

        ArgumentCaptor<Paciente> captor = ArgumentCaptor.forClass(Paciente.class);
        verify(pacientes).save(captor.capture());
        assertEquals("52998224725", captor.getValue().getCpf());
        assertEquals("hash-da-senha", captor.getValue().getSenha());
        assertEquals("paciente", result.perfil());
        assertNotNull(result.token());
    }

    @Test
    void cadastroRecusaEmailJaUsadoPorOutroPerfil() {
        Dentista dentista = new Dentista();
        when(dentistas.findByEmailIgnoreCase("usado@example.com")).thenReturn(Optional.of(dentista));

        assertThrows(ResponseStatusException.class, () -> service.cadastrarPaciente(
                new CadastrarContaRequest("Joana", "usado@example.com", "52998224725", "senha12345")));

        verify(pacientes, never()).save(any());
    }

    @Test
    void bloqueiaEmailDepoisDeCincoSenhasErradas() {
        for (int i = 0; i < 5; i++) {
            var erro = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                    () -> service.login(new LoginRequest("alguem@clinica.com", "senha-errada")));
            assertEquals(401, erro.getStatusCode().value());
        }
        var bloqueio = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service.login(new LoginRequest("alguem@clinica.com", "senha-errada")));
        assertEquals(429, bloqueio.getStatusCode().value());
    }
}
