package com.stravarengoefreitas.clinicaodontologica.domain.agendamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.auth.UsuarioAutenticado;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServico;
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
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository repository;

    @InjectMocks
    private AgendamentoService service;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void naoPermiteRecusarConsultaJaAprovada() {
        var usuario = new UsuarioAutenticado("2", "dentista@test.com", "Dentista", PerfilUsuario.DENTISTA);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));

        var dentista = new Dentista();
        dentista.setId(2L);
        var dentistaServico = new DentistaServico();
        dentistaServico.setDentista(dentista);
        var agendamento = new Agendamento();
        agendamento.setDentistaServico(dentistaServico);
        agendamento.setStatus(StatusAgendamento.APROVADO);
        when(repository.findById(1L)).thenReturn(Optional.of(agendamento));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.alterarStatus(1L, StatusAgendamento.REJEITADO));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(agendamento);
    }
}
