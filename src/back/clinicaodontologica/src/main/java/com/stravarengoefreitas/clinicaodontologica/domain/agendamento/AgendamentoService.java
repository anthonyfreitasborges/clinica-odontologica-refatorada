package com.stravarengoefreitas.clinicaodontologica.domain.agendamento;

import com.stravarengoefreitas.clinicaodontologica.auth.AuthUtils;
import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.AgendamentoResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.CriarAgendamentoRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServico;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServicoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.Disponibilidade;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.DisponibilidadeRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.ServicoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final PacienteRepository pacienteRepository;
    private final DentistaServicoRepository dentistaServicoRepository;
    private final DisponibilidadeRepository disponibilidadeRepository;
    private final ServicoRepository servicoRepository;

    public AgendamentoService(
            AgendamentoRepository repository,
            PacienteRepository pacienteRepository,
            DentistaServicoRepository dentistaServicoRepository,
            DisponibilidadeRepository disponibilidadeRepository,
            ServicoRepository servicoRepository) {
        this.repository = repository;
        this.pacienteRepository = pacienteRepository;
        this.dentistaServicoRepository = dentistaServicoRepository;
        this.disponibilidadeRepository = disponibilidadeRepository;
        this.servicoRepository = servicoRepository;
    }

    /**
     * Cria um novo agendamento com o status PENDENTE (Solicitado pelo Paciente).
     */
    @Transactional
    public AgendamentoResponse criar(CriarAgendamentoRequest request) {
        String cpfPaciente = AuthUtils.pacienteCpfLogado();
        if (cpfPaciente == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Paciente não autenticado");
        }
        
        Paciente paciente = pacienteRepository                 .findById(cpfPaciente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        if (request.dentistaServicoId() == null
                || request.disponibilidadeId() == null
                || request.disponibilidadeId().isBlank()
                || request.horario() == null
                || request.horario().isBlank()
                || request.servicoId() == null
                || request.dia() == null
                || request.dia().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "dentistaServicoId, disponibilidadeId, horario, servicoId e dia são obrigatórios");
        }

        LocalDate dia;
        try {
            dia = LocalDate.parse(request.dia().trim());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dia inválido");
        }

        DentistaServico dentistaServico = dentistaServicoRepository                 .findById(request.dentistaServicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dentista/Serviço não encontrado"));

        Disponibilidade disponibilidade = disponibilidadeRepository.findByIdForUpdate(request.disponibilidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Disponibilidade não encontrada"));

        Servico servico = servicoRepository                 .findById(request.servicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço não encontrado"));

        if (!servico.getId().equals(dentistaServico.getServico().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "servicoId não corresponde ao dentista/serviço informado");
        }

        if (!dia.equals(disponibilidade.getData())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "dia não corresponde à disponibilidade informada");
        }

        String dentistaDaDisponibilidade = disponibilidade.getDentistaId();
        String dentistaDoServico = String.valueOf(dentistaServico.getDentista().getId());
        
        if (dentistaDaDisponibilidade == null || !dentistaDaDisponibilidade.equals(dentistaDoServico)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Disponibilidade não pertence ao dentista selecionado");
        }

        String horario = request.horario().trim();
        if (!horario.matches("(?:[01]\\d|2[0-3]):[0-5]\\d") || dia.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dia ou horário inválido");
        }
        // No dia de hoje, não deixa reservar um horário que já passou
        if (dia.equals(LocalDate.now()) && !LocalTime.parse(horario).isAfter(LocalTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esse horário já passou");
        }
        boolean horarioExiste = disponibilidade.getManha().contains(horario)
                || disponibilidade.getTarde().contains(horario);
        
        if (!horarioExiste) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário indisponível");
        }

        if (repository.horarioJaReservado(request.disponibilidadeId(), horario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário já foi reservado");
        }

        Agendamento agendamento = new Agendamento();
        agendamento.setPaciente(paciente);
        agendamento.setDentistaServico(dentistaServico);
        agendamento.setServico(servico);
        agendamento.setDisponibilidade(disponibilidade);
        agendamento.setDia(dia);
        agendamento.setHorario(horario);
        agendamento.setStatus(StatusAgendamento.PENDENTE);
        agendamento.setValorCobrado(servico.getPreco());
        agendamento.setPagamento(StatusPagamento.PENDENTE);
        
        repository.save(agendamento);
        return AgendamentoResponse.fromEntity(agendamento);
    }

    /**
     * Lista absolutamente todos os agendamentos cadastrados no sistema.
     */
    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarTodos() {
        return repository.findAll().stream()
                .map(AgendamentoResponse::fromEntity)
                .toList();
    }

    /**
     * Lista apenas os agendamentos vinculados ao dentista profissional que está logado no painel.
     */
    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarPorDentistaLogado() {
        String dentistaId = AuthUtils.dentistaIdLogado();
        if (dentistaId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Dentista não autenticado.");
        }

        // Filtra os agendamentos onde o ID do dentista bate com o ID vindo do token do contexto de segurança
        // Busca direto no banco só as consultas desse dentista (antes carregava todas e filtrava em memória)
        return repository.findByDentistaServico_Dentista_Id(Long.valueOf(dentistaId)).stream()
                .map(AgendamentoResponse::fromEntity)
                .toList();
    }

    /**
     * Lista apenas os agendamentos do paciente que está logado.
     */
    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarPorPacienteLogado() {
        String cpf = AuthUtils.pacienteCpfLogado();
        if (cpf == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Paciente não autenticado.");
        }

        return repository.findByPaciente_Cpf(cpf).stream()
                .map(AgendamentoResponse::fromEntity)
                .toList();
    }

    /**
     * Cancela um agendamento do próprio paciente logado (status -> CANCELADO).
     */
    @Transactional
    public AgendamentoResponse cancelarPeloPaciente(Long id) {
        String cpf = AuthUtils.pacienteCpfLogado();
        if (cpf == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ação permitida apenas para pacientes logados.");
        }

        Agendamento agendamento = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));

        if (!agendamento.getPaciente().getCpf().equals(cpf)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para cancelar este agendamento.");
        }
        if (agendamento.getStatus() != StatusAgendamento.PENDENTE
                && agendamento.getStatus() != StatusAgendamento.APROVADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta não pode ser cancelada");
        }
        if (agendamento.getDia().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consulta passada não pode ser cancelada");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        agendamento.setPagamento(StatusPagamento.SEM_COBRANCA);
        repository.save(agendamento);

        return AgendamentoResponse.fromEntity(agendamento);
    }

    /**
     * Modifica o status de um agendamento existente (Aprova, Recusa ou Cancela).
     * Aplica travas de segurança para que um dentista não interfira nas consultas de outro.
     */
    @Transactional
    public AgendamentoResponse alterarStatus(Long id, StatusAgendamento novoStatus) {
        String dentistaId = AuthUtils.dentistaIdLogado();
        if (dentistaId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ação permitida apenas para profissionais logados.");
        }

        Agendamento agendamento = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));

        // Regra de Proteção de Escopo: Valida se o agendamento pertence de fato ao dentista requisitante
        String donoDaConsultaId = String.valueOf(agendamento.getDentistaServico().getDentista().getId());
        if (!donoDaConsultaId.equals(dentistaId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para gerenciar este agendamento.");
        }

        if (agendamento.getStatus() != StatusAgendamento.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Apenas consultas pendentes podem ser aprovadas ou recusadas.");
        }

        agendamento.setStatus(novoStatus);
        if (novoStatus == StatusAgendamento.REJEITADO) {
            agendamento.setPagamento(StatusPagamento.SEM_COBRANCA);
        }
        repository.save(agendamento);
        
        return AgendamentoResponse.fromEntity(agendamento);
    }

    @Transactional
    public AgendamentoResponse marcarRealizada(Long id) {
        String dentistaId = AuthUtils.dentistaIdLogado();
        if (dentistaId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Agendamento agendamento = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (!String.valueOf(agendamento.getDentistaServico().getDentista().getId()).equals(dentistaId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (agendamento.getStatus() != StatusAgendamento.APROVADO || agendamento.getDia().isAfter(LocalDate.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Apenas consultas confirmadas já ocorridas podem ser concluídas.");
        agendamento.setStatus(StatusAgendamento.REALIZADA);
        return AgendamentoResponse.fromEntity(repository.save(agendamento));
    }

    @Transactional
    public AgendamentoResponse atualizarPagamento(Long id, StatusPagamento pagamento, BigDecimal valor) {
        if (pagamento == null || valor == null || valor.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagamento e valor não negativo são obrigatórios");
        }
        Agendamento agendamento = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada"));
        if (pagamento == StatusPagamento.PAGO && agendamento.getStatus() != StatusAgendamento.REALIZADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente consultas realizadas podem ser pagas");
        }
        if ((agendamento.getStatus() == StatusAgendamento.CANCELADO
                || agendamento.getStatus() == StatusAgendamento.REJEITADO)
                && pagamento != StatusPagamento.SEM_COBRANCA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consulta cancelada ou recusada deve ficar sem cobrança");
        }
        if (pagamento == StatusPagamento.SEM_COBRANCA && valor.signum() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Consulta sem cobrança deve ter valor zero");
        }
        agendamento.setPagamento(pagamento);
        agendamento.setValorCobrado(valor);
        return AgendamentoResponse.fromEntity(repository.save(agendamento));
    }
}
