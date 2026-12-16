package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.auth.UsuarioAutenticado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class DisponibilidadeServiceTest {

    @Mock
    private DisponibilidadeRepository repository;

    @Mock
    private com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository agendamentoRepository;

    @Mock
    private com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository dentistas;

    @InjectMocks
    private DisponibilidadeService service;

    @BeforeEach
    void autenticarDentista() {
        var user = new UsuarioAutenticado("123", "d@test.com", "Dentista", PerfilUsuario.DENTISTA);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveDeletarDisponibilidadeQuandoExistir() {
        String id = "123";
        Disponibilidade d = new Disponibilidade();
        d.setId(id);
        d.setDentistaId("123");
        when(repository.findByIdForUpdate(id)).thenReturn(java.util.Optional.of(d));

        service.deletar(id);

        verify(repository, times(1)).deleteById(id);
    }

    @Test
    void deveLancarExceptionQuandoDeletarInexistente() {
        String id = "invalid";
        when(repository.findByIdForUpdate(id)).thenReturn(java.util.Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.deletar(id));
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void pacienteVeNomeRealEHorarioNaoReservado() {
        var paciente = new UsuarioAutenticado("52998224725", "paciente@test.com", "Paciente", PerfilUsuario.PACIENTE);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(paciente, null, paciente.getAuthorities()));
        Disponibilidade disponibilidade = new Disponibilidade();
        disponibilidade.setId("disp-1");
        disponibilidade.setDentistaId("1");
        disponibilidade.setData(java.time.LocalDate.now().plusDays(1));
        disponibilidade.setManha(java.util.List.of("09:00", "10:00"));
        var dentista = new com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista();
        dentista.setId(1L);
        dentista.setNome("Dra. Ana");
        when(repository.findByDentistaIdOrderByDataAsc("1")).thenReturn(java.util.List.of(disponibilidade));
        when(dentistas.findAllById(java.util.List.of(1L))).thenReturn(java.util.List.of(dentista));
        when(agendamentoRepository.horariosReservados("disp-1")).thenReturn(java.util.List.of("09:00"));

        var horarios = service.listar("1");

        assertEquals("Dra. Ana", horarios.get(0).dentistaNome());
        assertEquals(java.util.List.of("10:00"), horarios.get(0).manha());
    }

    @Test
    void pacienteNaoVeDiasQueJaPassaram() {
        var paciente = new UsuarioAutenticado("52998224725", "paciente@test.com", "Paciente", PerfilUsuario.PACIENTE);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(paciente, null, paciente.getAuthorities()));
        Disponibilidade ontem = new Disponibilidade();
        ontem.setId("disp-ontem");
        ontem.setDentistaId("1");
        ontem.setData(java.time.LocalDate.now().minusDays(1));
        ontem.setManha(java.util.List.of("09:00"));
        when(repository.findByDentistaIdOrderByDataAsc("1")).thenReturn(java.util.List.of(ontem));

        assertEquals(0, service.listar("1").size());
    }

    @Test
    void naoAtualizaParaDiaQueODentistaJaTem() {
        Disponibilidade atual = new Disponibilidade();
        atual.setId("disp-a");
        atual.setDentistaId("123");
        Disponibilidade outra = new Disponibilidade();
        outra.setId("disp-b");
        outra.setDentistaId("123");
        var dia = java.time.LocalDate.now().plusDays(3);
        when(repository.findByIdForUpdate("disp-a")).thenReturn(java.util.Optional.of(atual));
        when(repository.findByDentistaIdAndData("123", dia)).thenReturn(java.util.Optional.of(outra));

        var erro = assertThrows(ResponseStatusException.class, () -> service.atualizar("disp-a",
                new com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.AtualizarDisponibilidadeRequest(
                        dia, java.util.List.of("09:00"), java.util.List.of())));
        assertEquals(409, erro.getStatusCode().value());
    }
}
