package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.auth.AuthUtils;
import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.auth.UsuarioAutenticado;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.Agendamento;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusAgendamento;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto.AgendamentoResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalDtos.*;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClinicalService {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private final PacienteRepository patients;
    private final AgendamentoRepository appointments;
    private final ClinicalRecordRepository records;
    private final TreatmentRepository treatments;
    private final TreatmentReviewRepository reviews;

    public ClinicalService(PacienteRepository patients, AgendamentoRepository appointments,
                           ClinicalRecordRepository records, TreatmentRepository treatments,
                           TreatmentReviewRepository reviews) {
        this.patients = patients;
        this.appointments = appointments;
        this.records = records;
        this.treatments = treatments;
        this.reviews = reviews;
    }

    private UsuarioAutenticado staff() {
        return AuthUtils.currentUser().filter(user -> user.getPerfil() == PerfilUsuario.DENTISTA
                        || user.getPerfil() == PerfilUsuario.SECRETARIO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private Long dentistId(UsuarioAutenticado user) {
        try { return Long.valueOf(user.getId()); }
        catch (NumberFormatException ex) { throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
    }

    private Paciente accessiblePatient(String cpf) {
        UsuarioAutenticado user = staff();
        Paciente patient = patients.findById(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));
        if (user.getPerfil() == PerfilUsuario.DENTISTA && !appointments.existsByPaciente_CpfAndDentistaServico_Dentista_IdAndStatus(
                cpf, dentistId(user), StatusAgendamento.REALIZADA))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O paciente ainda não foi atendido por este dentista.");
        return patient;
    }

    private PatientSummary summary(Paciente patient) {
        return new PatientSummary(patient.getCpf(), patient.getNomeCompleto(), patient.getEmail(),
                patient.getTelefonePrincipal(), patient.getAlergiasConhecidas(), patient.getMedicamentosEmUso(),
                patient.getObservacoesClinicas());
    }

    private List<Agendamento> eligible(String cpf) {
        UsuarioAutenticado user = staff();
        return appointments.findByPaciente_CpfAndStatus(cpf, StatusAgendamento.REALIZADA).stream()
                .filter(item -> user.getPerfil() == PerfilUsuario.SECRETARIO
                        || item.getDentistaServico().getDentista().getId().equals(dentistId(user)))
                .toList();
    }

    private Agendamento eligibleAppointment(String cpf, Long id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma consulta realizada.");
        return eligible(cpf).stream().filter(item -> item.getId().equals(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Consulta não disponível para este usuário."));
    }

    private RecordResponse recordResponse(ClinicalRecord item) {
        return new RecordResponse(item.getId(), item.getConsulta().getId(), item.getDescricao(), item.getConduta(),
                item.getCriadoPor(), item.getAtualizadoPor(), item.getCriadoEm(), item.getAtualizadoEm());
    }

    private ReviewResponse reviewResponse(TreatmentReview item) {
        return new ReviewResponse(item.getId(), item.getDia(), item.getDescricao(), item.getObservacoes(),
                item.getCriadoPor(), item.getAtualizadoPor(), item.getCriadoEm(), item.getAtualizadoEm());
    }

    private TreatmentResponse treatmentResponse(Treatment item) {
        List<ReviewResponse> history = reviews.findByTratamento_IdOrderByDiaDesc(item.getId()).stream().map(this::reviewResponse).toList();
        ReturnVisit next = item.getProximoRetornoDia() == null ? null : new ReturnVisit(item.getProximoRetornoDia(),
                item.getProximoRetornoHorario() == null ? "" : item.getProximoRetornoHorario().format(TIME_FORMAT));
        return new TreatmentResponse(item.getId(), item.getPaciente().getCpf(), item.getPaciente().getNomeCompleto(),
                item.getConsulta().getId(), item.getNome(), item.getDescricao(), item.getStatus(), next,
                item.getDentista(), item.getAtualizadoPor(), history, history.isEmpty() ? null : history.get(0),
                history.size() < 2 ? List.of() : history.subList(1, history.size()));
    }

    @Transactional(readOnly = true)
    public List<PatientSummary> dentistPatients() {
        UsuarioAutenticado user = staff();
        if (user.getPerfil() != PerfilUsuario.DENTISTA) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Map<String, PatientSummary> result = new LinkedHashMap<>();
        for (Agendamento visit : appointments.findByDentistaServico_Dentista_IdAndStatus(dentistId(user), StatusAgendamento.REALIZADA))
            result.putIfAbsent(visit.getPaciente().getCpf(), summary(visit.getPaciente()));
        return new ArrayList<>(result.values());
    }

    @Transactional(readOnly = true)
    public ChartResponse chart(String cpf) {
        Paciente patient = accessiblePatient(cpf);
        return new ChartResponse(summary(patient), records.findByPaciente_CpfOrderByCriadoEmDesc(cpf).stream().map(this::recordResponse).toList(),
                appointments.findByPaciente_CpfAndStatus(cpf, StatusAgendamento.REALIZADA).stream().map(AgendamentoResponse::fromEntity).toList(),
                eligible(cpf).stream().map(AgendamentoResponse::fromEntity).toList(),
                treatments.findByPaciente_CpfOrderByCriadoEmDesc(cpf).stream().map(this::treatmentResponse).toList());
    }

    @Transactional
    public PatientSummary updateClinicalFields(String cpf, ClinicalFields input) {
        Paciente patient = accessiblePatient(cpf);
        patient.setAlergiasConhecidas(clean(input.alergias(), 500));
        patient.setMedicamentosEmUso(clean(input.medicamentos(), 500));
        patient.setObservacoesClinicas(clean(input.obs_clinicas(), 1000));
        return summary(patients.save(patient));
    }

    @Transactional
    public RecordResponse saveRecord(String cpf, String id, RecordRequest input) {
        Paciente patient = accessiblePatient(cpf);
        UsuarioAutenticado user = staff();
        ClinicalRecord item;
        if (id == null) {
            item = new ClinicalRecord();
            item.setId(UUID.randomUUID().toString());
            item.setPaciente(patient);
            item.setConsulta(eligibleAppointment(cpf, input.consultaId()));
            item.setCriadoPor(user.getNome());
            item.setCriadoEm(Instant.now());
        } else {
            item = records.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (!item.getPaciente().getCpf().equals(cpf)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        item.setDescricao(required(input.descricao(), 4000));
        item.setConduta(clean(input.conduta(), 4000));
        item.setAtualizadoPor(user.getNome());
        item.setAtualizadoEm(Instant.now());
        return recordResponse(records.save(item));
    }

    @Transactional(readOnly = true)
    public List<TreatmentResponse> staffTreatments() {
        UsuarioAutenticado user = staff();
        if (user.getPerfil() == PerfilUsuario.SECRETARIO) {
            return treatments.findAll().stream().map(this::treatmentResponse).toList();
        }
        // Pacientes já atendidos por este dentista, buscados uma vez só (antes era uma consulta por tratamento)
        Set<String> atendidos = new HashSet<>();
        for (Agendamento visit : appointments.findByDentistaServico_Dentista_IdAndStatus(dentistId(user), StatusAgendamento.REALIZADA))
            atendidos.add(visit.getPaciente().getCpf());
        return treatments.findAll().stream()
                .filter(item -> atendidos.contains(item.getPaciente().getCpf()))
                .map(this::treatmentResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TreatmentResponse> patientTreatments() {
        String cpf = AuthUtils.pacienteCpfLogado();
        if (cpf == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return treatments.findByPaciente_CpfOrderByCriadoEmDesc(cpf).stream().map(this::treatmentResponse).toList();
    }

    private Treatment accessibleTreatment(String id) {
        Treatment item = treatments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        accessiblePatient(item.getPaciente().getCpf());
        return item;
    }

    private String required(String value, int limit) {
        String text = clean(value, limit);
        if (text.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preencha os campos obrigatórios.");
        return text;
    }

    private String clean(String value, int limit) {
        String text = value == null ? "" : value.trim();
        if (text.length() > limit) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto muito longo.");
        return text;
    }

    private void applyReturn(Treatment item, TreatmentStatus status, ReturnVisit next) {
        if (status == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Situação obrigatória.");
        item.setStatus(status);
        if (status == TreatmentStatus.CONCLUIDO) {
            item.setProximoRetornoDia(null);
            item.setProximoRetornoHorario(null);
        } else {
            if (next == null || next.dia() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Próximo retorno obrigatório.");
            item.setProximoRetornoDia(next.dia());
            try { item.setProximoRetornoHorario(next.horario() == null || next.horario().isBlank() ? null : LocalTime.parse(next.horario())); }
            catch (Exception ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário do retorno inválido."); }
        }
    }

    @Transactional
    public TreatmentResponse createTreatment(TreatmentRequest input) {
        Paciente patient = accessiblePatient(input.pacienteCpf());
        Agendamento visit = eligibleAppointment(patient.getCpf(), input.consultaId());
        Treatment item = new Treatment();
        item.setId(UUID.randomUUID().toString());
        item.setPaciente(patient);
        item.setConsulta(visit);
        item.setDentista(visit.getDentistaServico().getDentista().getNome());
        item.setCriadoEm(Instant.now());
        item.setNome(required(input.nome(), 150));
        item.setDescricao(required(input.descricao(), 2000));
        applyReturn(item, input.status(), input.proximoRetorno());
        item.setAtualizadoPor(staff().getNome());
        return treatmentResponse(treatments.save(item));
    }

    @Transactional
    public TreatmentResponse updateTreatment(String id, TreatmentRequest input) {
        Treatment item = accessibleTreatment(id);
        item.setNome(required(input.nome(), 150));
        item.setDescricao(required(input.descricao(), 2000));
        applyReturn(item, input.status(), input.proximoRetorno());
        item.setAtualizadoPor(staff().getNome());
        return treatmentResponse(treatments.save(item));
    }

    @Transactional
    public TreatmentResponse saveReview(String treatmentId, String reviewId, ReviewRequest input) {
        Treatment item = accessibleTreatment(treatmentId);
        if (input.dia() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data da revisão obrigatória.");
        UsuarioAutenticado user = staff();
        TreatmentReview review;
        if (reviewId == null) {
            review = new TreatmentReview();
            review.setId(UUID.randomUUID().toString());
            review.setTratamento(item);
            review.setCriadoPor(user.getNome());
            review.setCriadoEm(Instant.now());
        } else {
            review = reviews.findById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (!review.getTratamento().getId().equals(treatmentId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        review.setDia(input.dia());
        review.setDescricao(required(input.descricao(), 2000));
        review.setObservacoes(clean(input.observacoes(), 2000));
        review.setAtualizadoPor(user.getNome());
        review.setAtualizadoEm(Instant.now());
        applyReturn(item, input.status(), input.proximoRetorno());
        item.setAtualizadoPor(user.getNome());
        reviews.save(review);
        treatments.save(item);
        return treatmentResponse(item);
    }
}
