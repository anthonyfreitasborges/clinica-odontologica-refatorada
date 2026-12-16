package com.stravarengoefreitas.clinicaodontologica.domain.paciente;

import com.stravarengoefreitas.clinicaodontologica.auth.VerificadorDeEmail;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto.CadastrarPacienteRequest;
import org.springframework.web.server.ResponseStatusException;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalRecordRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.TreatmentRepository;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PacienteControllerTest {

    @Test
    void cadastroDaSecretariaGuardaSomenteHashDaSenha() {
        var encoder = mock(PasswordEncoder.class);
        var persisted = new AtomicReference<Paciente>();
        var entityManager = (EntityManager) Proxy.newProxyInstance(EntityManager.class.getClassLoader(),
                new Class<?>[] { EntityManager.class }, (proxy, method, args) -> {
                    if (method.getName().equals("persist")) persisted.set((Paciente) args[0]);
                    return null;
                });
        var controller = new PacienteController(encoder, mock(AgendamentoRepository.class),
                mock(ClinicalRecordRepository.class), mock(TreatmentRepository.class), mock(VerificadorDeEmail.class));
        ReflectionTestUtils.setField(controller, "entityManager", entityManager);
        when(encoder.encode("senha12345")).thenReturn("hash-codificado");

        var response = controller.cadastrarPaciente(new CadastrarPacienteRequest(
                "Carlos Teste", LocalDate.of(1995, 4, 12), null, "52998224725", null, null, null,
                "11988887777", "carlos@example.com", "senha12345", null, null, null, null, null,
                null, null, null, null, null, null, null, null));

        assertEquals(200, response.getStatusCode().value());
        assertEquals("hash-codificado", persisted.get().getSenha());
        assertEquals("Carlos Teste", response.getBody().nome());
        assertTrue(Arrays.stream(response.getBody().getClass().getRecordComponents())
                .noneMatch(component -> component.getName().equals("senha")));
    }

    @Test
    void naoExcluiPacienteComConsultaRegistrada() {
        var cpf = "52998224725";
        var patient = new Paciente();
        patient.setCpf(cpf);
        var removed = new AtomicBoolean(false);
        var entityManager = (EntityManager) Proxy.newProxyInstance(EntityManager.class.getClassLoader(),
                new Class<?>[] { EntityManager.class }, (proxy, method, args) -> {
                    if (method.getName().equals("find")) return patient;
                    if (method.getName().equals("remove")) removed.set(true);
                    return null;
                });
        var appointments = mock(AgendamentoRepository.class);
        var controller = new PacienteController(mock(PasswordEncoder.class), appointments,
                mock(ClinicalRecordRepository.class), mock(TreatmentRepository.class), mock(VerificadorDeEmail.class));
        ReflectionTestUtils.setField(controller, "entityManager", entityManager);
        when(appointments.existsByPaciente_Cpf(cpf)).thenReturn(true);

        var erro = assertThrows(ResponseStatusException.class, () -> controller.excluirPaciente(cpf));
        assertEquals(409, erro.getStatusCode().value());
        assertFalse(removed.get());
    }
}
