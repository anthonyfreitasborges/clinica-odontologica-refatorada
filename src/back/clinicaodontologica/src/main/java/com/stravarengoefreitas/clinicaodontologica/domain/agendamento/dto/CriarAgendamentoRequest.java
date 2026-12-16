package com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto;

public record CriarAgendamentoRequest(
        Long dentistaServicoId,
        String disponibilidadeId,
        String horario,
        Long servicoId,
        String dia
) {
}