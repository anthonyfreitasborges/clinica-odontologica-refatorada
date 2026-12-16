package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade;

import com.stravarengoefreitas.clinicaodontologica.auth.AuthUtils;
import com.stravarengoefreitas.clinicaodontologica.auth.PerfilUsuario;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.AtualizarDisponibilidadeRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.CriarDisponibilidadeRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto.DisponibilidadeResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DisponibilidadeService {

    private final DisponibilidadeRepository repository;
    private final AgendamentoRepository agendamentoRepository;
    private final DentistaRepository dentistas;

    public DisponibilidadeService(DisponibilidadeRepository repository, AgendamentoRepository agendamentoRepository,
            DentistaRepository dentistas) {
        this.repository = repository;
        this.agendamentoRepository = agendamentoRepository;
        this.dentistas = dentistas;
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadeResponse> listar(String dentistaId) {
        String filtro = dentistaId;
        var user = AuthUtils.currentUser().orElse(null);
        if (user != null && user.getPerfil() == PerfilUsuario.DENTISTA) {
            filtro = user.getId();
        }

        List<Disponibilidade> list =
                filtro != null && !filtro.isBlank()
                        ? repository.findByDentistaIdOrderByDataAsc(filtro.trim())
                        : repository.findAllByOrderByDataAsc();
        boolean paciente = user != null && user.getPerfil() == PerfilUsuario.PACIENTE;
        if (paciente) {
            // Paciente não deve ver dias que já passaram
            LocalDate hoje = LocalDate.now();
            list = list.stream().filter(item -> item.getData() != null && !item.getData().isBefore(hoje)).toList();
        }

        // Busca os nomes de todos os dentistas da lista de uma vez (evita uma consulta por item)
        Map<String, String> nomes = nomesDosDentistas(list);
        return list.stream()
                .map(item -> paciente ? respostaParaPaciente(item, nomes) : resposta(item, nomes))
                .toList();
    }

    @Transactional(readOnly = true)
    public DisponibilidadeResponse buscar(String id) {
        Disponibilidade item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Horário não encontrado"));
        Map<String, String> nomes = nomesDosDentistas(List.of(item));
        return AuthUtils.pacienteCpfLogado() != null ? respostaParaPaciente(item, nomes) : resposta(item, nomes);
    }

    @Transactional
    public DisponibilidadeResponse criar(CriarDisponibilidadeRequest request) {
        String dentistaId = AuthUtils.dentistaIdLogado();
        if (dentistaId == null || dentistaId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas dentistas autenticados podem criar horários");
        }
        if (request.data() == null || request.data().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma data a partir de hoje");
        }
        validarHorarios(request.manha(), request.tarde());

        var existente = repository.findByDentistaIdAndData(dentistaId.trim(), request.data());

        if (existente.isPresent()) {
            Disponibilidade d = existente.get();
            d.setManha(mergeHorarios(d.getManha(), request.manha()));
            d.setTarde(mergeHorarios(d.getTarde(), request.tarde()));
            return resposta(repository.save(d));
        }

        Disponibilidade nova = new Disponibilidade();
        nova.setId("disp-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        nova.setDentistaId(dentistaId.trim());
        nova.setData(request.data());
        nova.setManha(request.manha() != null ? new ArrayList<>(request.manha()) : new ArrayList<>());
        nova.setTarde(request.tarde() != null ? new ArrayList<>(request.tarde()) : new ArrayList<>());

        return resposta(repository.save(nova));
    }

    private static List<String> mergeHorarios(List<String> atual, List<String> novos) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        if (atual != null) {
            atual.stream().filter(h -> h != null && !h.isBlank()).map(String::trim).forEach(set::add);
        }
        if (novos != null) {
            novos.stream().filter(h -> h != null && !h.isBlank()).map(String::trim).forEach(set::add);
        }
        return new ArrayList<>(set);
    }

    @Transactional
    public DisponibilidadeResponse atualizar(String id, AtualizarDisponibilidadeRequest request) {
        Disponibilidade disponibilidade = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Horário não encontrado"));

        validarProprietario(disponibilidade);
        // Consultas canceladas ou recusadas não travam mais a edição; só as ativas.
        if (agendamentoRepository.existeConsultaAtivaNaDisponibilidade(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Disponibilidade vinculada a consultas ativas");
        }
        if (request.data() == null || request.data().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data inválida");
        }
        // O banco só permite uma disponibilidade por dentista e dia
        var mesmoDia = repository.findByDentistaIdAndData(disponibilidade.getDentistaId(), request.data());
        if (mesmoDia.isPresent() && !mesmoDia.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já tem horários cadastrados nesse dia");
        }
        validarHorarios(request.manha(), request.tarde());

        disponibilidade.setData(request.data());
        disponibilidade.setManha(request.manha());
        disponibilidade.setTarde(request.tarde());

        Disponibilidade salvo = repository.save(disponibilidade);
        return resposta(salvo);
    }

    @Transactional
    public void deletar(String id) {
        Disponibilidade disponibilidade = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Horário não encontrado"));
        validarProprietario(disponibilidade);
        // Aqui continua valendo qualquer consulta (mesmo cancelada), porque ela referencia esta linha no banco.
        if (agendamentoRepository.existsByDisponibilidade_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Disponibilidade vinculada a consultas");
        }
        repository.deleteById(id);
    }

    private void validarProprietario(Disponibilidade disponibilidade) {
        String dentistaId = AuthUtils.dentistaIdLogado();
        if (dentistaId == null || !dentistaId.equals(disponibilidade.getDentistaId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Horário de outro dentista");
        }
    }

    private Map<String, String> nomesDosDentistas(List<Disponibilidade> disponibilidades) {
        List<Long> ids = new ArrayList<>();
        for (Disponibilidade item : disponibilidades) {
            try {
                Long id = Long.valueOf(item.getDentistaId());
                if (!ids.contains(id)) {
                    ids.add(id);
                }
            } catch (NumberFormatException ignored) {
                // Disponibilidades antigas podem ter um identificador que não corresponde a um dentista.
            }
        }
        Map<String, String> nomes = new HashMap<>();
        if (ids.isEmpty()) {
            return nomes;
        }
        for (Dentista dentista : dentistas.findAllById(ids)) {
            nomes.put(String.valueOf(dentista.getId()), dentista.getNome());
        }
        return nomes;
    }

    private DisponibilidadeResponse resposta(Disponibilidade disponibilidade) {
        return resposta(disponibilidade, nomesDosDentistas(List.of(disponibilidade)));
    }

    private DisponibilidadeResponse resposta(Disponibilidade disponibilidade, Map<String, String> nomes) {
        return DisponibilidadeResponse.fromEntity(disponibilidade, nomes.get(disponibilidade.getDentistaId()));
    }

    // Para o paciente: tira os horários já reservados e, no dia de hoje, os horários que já passaram.
    private DisponibilidadeResponse respostaParaPaciente(Disponibilidade disponibilidade, Map<String, String> nomes) {
        DisponibilidadeResponse original = resposta(disponibilidade, nomes);
        Set<String> reservados = new HashSet<>(agendamentoRepository.horariosReservados(original.id()));
        boolean hoje = LocalDate.now().equals(disponibilidade.getData());
        LocalTime agora = LocalTime.now();
        List<String> manha = original.manha().stream()
                .filter(horario -> !reservados.contains(horario))
                .filter(horario -> !hoje || horarioDepoisDe(horario, agora))
                .toList();
        List<String> tarde = original.tarde().stream()
                .filter(horario -> !reservados.contains(horario))
                .filter(horario -> !hoje || horarioDepoisDe(horario, agora))
                .toList();
        return new DisponibilidadeResponse(original.id(), original.dentistaId(), original.dentistaNome(),
                original.data(), manha, tarde);
    }

    private static boolean horarioDepoisDe(String horario, LocalTime agora) {
        try {
            return LocalTime.parse(horario).isAfter(agora);
        } catch (Exception ex) {
            return false;
        }
    }

    private void validarHorarios(List<String> manha, List<String> tarde) {
        LinkedHashSet<String> horarios = new LinkedHashSet<>();
        for (String horario : manha == null ? List.<String>of() : manha) {
            validarHorario(horario, true, horarios);
        }
        for (String horario : tarde == null ? List.<String>of() : tarde) {
            validarHorario(horario, false, horarios);
        }
    }

    private void validarHorario(String horario, boolean manha, LinkedHashSet<String> horarios) {
        if (horario == null || !horario.matches("(?:[01]\\d|2[0-3]):[0-5]\\d")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário inválido");
        }
        LocalTime hora = LocalTime.parse(horario);
        if ((manha && hora.getHour() >= 12) || (!manha && hora.getHour() < 12)
                || !horarios.add(horario)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário duplicado ou fora do período");
        }
    }
}
