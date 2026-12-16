package com.stravarengoefreitas.clinicaodontologica.domain.servico;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServico;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServicoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.CadastrarServicoRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.DentistaVinculoRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.DentistaVinculoResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.dto.ServicoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicoService {

    private final ServicoRepository repository;
    private final DentistaServicoRepository dentistaServicoRepository;
    private final DentistaRepository dentistaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public ServicoService(
            ServicoRepository repository,
            DentistaServicoRepository dentistaServicoRepository,
            DentistaRepository dentistaRepository,
            AgendamentoRepository agendamentoRepository) {
        this.repository = repository;
        this.dentistaServicoRepository = dentistaServicoRepository;
        this.dentistaRepository = dentistaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional
    public ServicoResponse cadastrar(CadastrarServicoRequest request) {
        validarCampos(request);

        Servico servico = new Servico();
        mapearDados(servico, request);

        Servico salvo = repository.save(servico);
        sincronizarDentistas(salvo, request.dentistas());
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listarTodos() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ServicoResponse atualizar(Long id, CadastrarServicoRequest request) {
        Servico servicoExistente = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado."));

        validarCampos(request);
        mapearDados(servicoExistente, request);

        Servico atualizado = repository.save(servicoExistente);
        sincronizarDentistas(atualizado, request.dentistas());
        return toResponse(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado.");
        }
        if (agendamentoRepository.existsByServico_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Serviço vinculado a consultas");
        }
        dentistaServicoRepository.deleteAll(dentistaServicoRepository.listarPorServico(id));
        repository.deleteById(id);
    }

    private ServicoResponse toResponse(Servico servico) {
        List<DentistaVinculoResponse> dentistas = dentistaServicoRepository.listarPorServico(servico.getId())
                .stream()
                .map(ds -> new DentistaVinculoResponse(
                        ds.getDentista().getId(),
                        ds.getDentista().getNome()))
                .toList();
        return ServicoResponse.fromEntity(servico, dentistas);
    }

    private void sincronizarDentistas(Servico servico, List<DentistaVinculoRequest> dentistas) {
        Set<Long> idsSolicitados = dentistas == null ? Set.of() : dentistas.stream()
                .filter(v -> v != null && v.id() != null)
                .map(DentistaVinculoRequest::id)
                .collect(Collectors.toSet());
        for (DentistaServico atual : dentistaServicoRepository.listarPorServico(servico.getId())) {
            if (!idsSolicitados.contains(atual.getDentista().getId())) {
                if (agendamentoRepository.existsByDentistaServico_Id(atual.getId())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Dentista vinculado a consultas existentes");
                }
                dentistaServicoRepository.delete(atual);
            }
        }
        if (dentistas == null) return;
        for (DentistaVinculoRequest vinculo : dentistas) {
            if (vinculo == null || vinculo.id() == null) {
                continue;
            }
            if (dentistaServicoRepository.findByDentistaIdAndServicoId(vinculo.id(), servico.getId()).isPresent()) {
                continue;
            }
            Dentista dentista = dentistaRepository.findById(vinculo.id())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Dentista não encontrado: " + vinculo.id()));
            DentistaServico associacao = new DentistaServico();
            associacao.setDentista(dentista);
            associacao.setServico(servico);
            dentistaServicoRepository.save(associacao);
        }
    }

    private void validarCampos(CadastrarServicoRequest request) {
        if (isBlank(request.nome())) {
            throw new IllegalArgumentException("Nome do serviço é obrigatório.");
        }
        if (request.preco() == null || request.preco().signum() <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero.");
        }
        if (isBlank(request.duracao())) {
            throw new IllegalArgumentException("Duração estimada é obrigatória.");
        }
    }

    private void mapearDados(Servico servico, CadastrarServicoRequest request) {
        servico.setNome(request.nome().trim());
        servico.setPreco(request.preco());
        servico.setDuracao(request.duracao().trim());
        servico.setDescricao(trimToNull(request.descricao()));
        servico.setOrientacoesPaciente(trimToNull(request.orientacoesPaciente()));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
