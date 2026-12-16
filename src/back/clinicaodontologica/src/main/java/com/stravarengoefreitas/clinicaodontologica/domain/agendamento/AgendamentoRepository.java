package com.stravarengoefreitas.clinicaodontologica.domain.agendamento;

import java.util.List;

import com.stravarengoefreitas.clinicaodontologica.domain.indicador.ReceitaPotencialDTO;
import com.stravarengoefreitas.clinicaodontologica.domain.indicador.ServicoRankingDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AgendamentoRepository
        extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByPaciente_Cpf(String cpf);
    boolean existsByPaciente_Cpf(String cpf);
    boolean existsByDisponibilidade_Id(String disponibilidadeId);
    boolean existsByDentistaServico_Id(Long dentistaServicoId);
    boolean existsByServico_Id(Long servicoId);
    List<Agendamento> findByPaciente_CpfAndStatus(String cpf, StatusAgendamento status);
    List<Agendamento> findByDentistaServico_Dentista_IdAndStatus(Long dentistId, StatusAgendamento status);
    boolean existsByPaciente_CpfAndDentistaServico_Dentista_IdAndStatus(String cpf, Long dentistId, StatusAgendamento status);
            boolean existsByDisponibilidade_IdAndHorario(
        String disponibilidadeId,
        String horario);
        @Query("""
       SELECT COUNT(a) > 0
       FROM Agendamento a
       WHERE a.disponibilidade.id = :disponibilidadeId
       AND a.horario = :horario
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.CANCELADO
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.REJEITADO
       """)
boolean horarioJaReservado(
        @Param("disponibilidadeId") String disponibilidadeId,
        @Param("horario") String horario);

    List<Agendamento> findByDentistaServico_Dentista_Id(Long dentistaId);

    // Consulta "ativa" = qualquer status diferente de cancelado ou recusado
    @Query("""
       SELECT COUNT(a) > 0
       FROM Agendamento a
       WHERE a.disponibilidade.id = :disponibilidadeId
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.CANCELADO
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.REJEITADO
       """)
    boolean existeConsultaAtivaNaDisponibilidade(@Param("disponibilidadeId") String disponibilidadeId);

    // Todos os horários ocupados de uma disponibilidade, em uma única consulta
    @Query("""
       SELECT a.horario
       FROM Agendamento a
       WHERE a.disponibilidade.id = :disponibilidadeId
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.CANCELADO
       AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.REJEITADO
       """)
    List<String> horariosReservados(@Param("disponibilidadeId") String disponibilidadeId);

    @Query("""
        SELECT a.servico.nome,
               COUNT(a)
        FROM Agendamento a
        WHERE a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.CANCELADO
          AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.REJEITADO
        GROUP BY a.servico.id, a.servico.nome
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findServicosMaisSolicitadosRaw();

    @Query("""
        SELECT a.servico.nome,
               COUNT(a),
               SUM(a.valorCobrado)
        FROM Agendamento a
        WHERE a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.CANCELADO
          AND a.status <> com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento.REJEITADO
        GROUP BY a.servico.id, a.servico.nome
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findReceitaPotencialRaw();
}
