package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.AgendamentoResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ClinicalDtos {
    private ClinicalDtos() {}

    public record PatientSummary(String cpf, String nome, String email, String tel_principal,
                                 String alergias, String medicamentos, String obs_clinicas) {}
    public record ClinicalFields(String alergias, String medicamentos, String obs_clinicas) {}
    public record ReturnVisit(LocalDate dia, String horario) {}
    public record RecordRequest(Long consultaId, String descricao, String conduta) {}
    public record RecordResponse(String id, Long consultaId, String descricao, String conduta,
                                 String criadoPor, String atualizadoPor, Instant criadoEm, Instant atualizadoEm) {}
    public record TreatmentRequest(Long consultaId, String pacienteCpf, String nome, String descricao,
                                   TreatmentStatus status, ReturnVisit proximoRetorno) {}
    public record ReviewRequest(LocalDate dia, String descricao, String observacoes,
                                TreatmentStatus status, ReturnVisit proximoRetorno) {}
    public record ReviewResponse(String id, LocalDate dia, String descricao, String observacoes,
                                 String criadoPor, String atualizadoPor, Instant criadoEm, Instant atualizadoEm) {}
    public record TreatmentResponse(String id, String pacienteCpf, String paciente, Long consultaId,
                                    String nome, String descricao, TreatmentStatus status, ReturnVisit proximoRetorno,
                                    String dentista, String atualizadoPor, List<ReviewResponse> revisoes,
                                    ReviewResponse ultimaRevisao, List<ReviewResponse> revisoesAnteriores) {}
    public record ChartResponse(PatientSummary paciente, List<RecordResponse> registros,
                                List<AgendamentoResponse> consultas, List<AgendamentoResponse> consultasElegiveis,
                                List<TreatmentResponse> tratamentos) {}
}
