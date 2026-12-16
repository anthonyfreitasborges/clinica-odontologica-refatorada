package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.auth.UsuarioAutenticado;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalDtos.TreatmentRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ClinicalServiceTest {
    @Mock PacienteRepository patients;
    @Mock AgendamentoRepository appointments;
    @Mock ClinicalRecordRepository records;
    @Mock TreatmentRepository treatments;
    @Mock TreatmentReviewRepository reviews;
    @InjectMocks ClinicalService service;

    private void login(String id, PerfilUsuario role) {
        var user = new UsuarioAutenticado(id, "test@example.com", "Profissional " + id, role);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @AfterEach void clear() { SecurityContextHolder.clearContext(); }

    @Test
    void prontuarioCompartilhadoApenasComDentistasQueAtenderamPaciente() {
        String cpf = "52998224725";
        var patient = new Paciente();
        patient.setCpf(cpf);
        patient.setNomeCompleto("Ana Paula");
        when(patients.findById(cpf)).thenReturn(Optional.of(patient));
        when(appointments.existsByPaciente_CpfAndDentistaServico_Dentista_IdAndStatus(cpf, 1L, StatusAgendamento.REALIZADA)).thenReturn(true);
        when(appointments.existsByPaciente_CpfAndDentistaServico_Dentista_IdAndStatus(cpf, 2L, StatusAgendamento.REALIZADA)).thenReturn(true);
        when(records.findByPaciente_CpfOrderByCriadoEmDesc(cpf)).thenReturn(List.of());
        when(appointments.findByPaciente_CpfAndStatus(cpf, StatusAgendamento.REALIZADA)).thenReturn(List.of());
        when(treatments.findByPaciente_CpfOrderByCriadoEmDesc(cpf)).thenReturn(List.of());

        login("1", PerfilUsuario.DENTISTA);
        assertEquals(cpf, service.chart(cpf).paciente().cpf());
        login("2", PerfilUsuario.DENTISTA);
        assertEquals(cpf, service.chart(cpf).paciente().cpf());
        login("3", PerfilUsuario.DENTISTA);
        var error = assertThrows(ResponseStatusException.class, () -> service.chart(cpf));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void naoCriaTratamentoSemConsultaRealizadaElegivel() {
        String cpf = "52998224725";
        var patient = new Paciente();
        patient.setCpf(cpf);
        when(patients.findById(cpf)).thenReturn(Optional.of(patient));
        when(appointments.existsByPaciente_CpfAndDentistaServico_Dentista_IdAndStatus(cpf, 1L, StatusAgendamento.REALIZADA)).thenReturn(true);
        when(appointments.findByPaciente_CpfAndStatus(cpf, StatusAgendamento.REALIZADA)).thenReturn(List.of());
        login("1", PerfilUsuario.DENTISTA);

        var request = new TreatmentRequest(10L, cpf, "Ortodontia", "Descrição", TreatmentStatus.INICIADO, null);
        var error = assertThrows(ResponseStatusException.class, () -> service.createTreatment(request));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(treatments, never()).save(any());
    }
}
