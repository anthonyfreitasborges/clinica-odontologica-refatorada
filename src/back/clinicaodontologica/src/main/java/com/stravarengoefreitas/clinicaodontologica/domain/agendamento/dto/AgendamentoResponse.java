package com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.Agendamento;
import java.math.BigDecimal;

public record AgendamentoResponse(
        Long id,
        String pacienteCpf,
        String paciente,
        String servico,
        String dentista,
        String disponibilidadeId,
        String dia, // ATRIBUTO ADICIONADO AQUI
        String horario,
        String status,
        BigDecimal valor,
        String pagamento
) {
    public static AgendamentoResponse fromEntity(
            Agendamento agendamento) {
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getPaciente().getCpf(),
                agendamento.getPaciente().getNomeCompleto(),
                agendamento.getDentistaServico().getServico().getNome(),
                agendamento.getDentistaServico().getDentista().getNome(),
                agendamento.getDisponibilidade().getId(),
                agendamento.getDia() != null ? agendamento.getDia().toString() : null, // MAPEAMENTO ADICIONADO AQUI
                agendamento.getHorario(),
                agendamento.getStatus().name(),
                agendamento.getValorCobrado(),
                agendamento.getPagamento() == null ? null : agendamento.getPagamento().name()
        );
    }
}
