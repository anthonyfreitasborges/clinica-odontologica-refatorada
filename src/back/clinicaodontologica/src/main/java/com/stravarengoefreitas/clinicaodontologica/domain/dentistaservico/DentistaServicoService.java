package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto.DentistaResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto.AssociarServicoDentistasRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto.DentistaComServicoResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.ServicoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DentistaServicoService {

    private final DentistaServicoRepository repository;
    private final DentistaRepository dentistaRepository;
    private final ServicoRepository servicoRepository;

    public DentistaServicoService(
            DentistaServicoRepository repository,
            DentistaRepository dentistaRepository,
            ServicoRepository servicoRepository) {

        this.repository = repository;
        this.dentistaRepository = dentistaRepository;
        this.servicoRepository = servicoRepository;
    }

    @Transactional
    public void associar(AssociarServicoDentistasRequest request) {

        if (request == null || request.servicoId() == null) {
            throw new IllegalArgumentException("Informe o serviço");
        }
        Servico servico = servicoRepository.findById(request.servicoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Serviço não encontrado"));

        if (request.dentistasIds() == null || request.dentistasIds().isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos um dentista");
        }

        for (Long dentistaId : request.dentistasIds()) {

            // Vínculo já existente: não cria de novo (evita erro de chave única)
            if (dentistaId == null
                    || repository.findByDentistaIdAndServicoId(dentistaId, servico.getId()).isPresent()) {
                continue;
            }

            Dentista dentista = dentistaRepository.findById(dentistaId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Dentista não encontrado: " + dentistaId));

            DentistaServico associacao = new DentistaServico();

            associacao.setDentista(dentista);
            associacao.setServico(servico);

            repository.save(associacao);
        }
    }

    @Transactional(readOnly = true)
    public List<DentistaComServicoResponse> buscarDentistasPorServico(Long servicoId) {
        return repository.listarPorServico(servicoId).stream()
                .map(DentistaComServicoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public DentistaComServicoResponse buscarAssociacao(Long dentistaId, Long servicoId) {
        return repository
                .findByDentistaIdAndServicoId(dentistaId, servicoId)
                .map(DentistaComServicoResponse::fromEntity)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Dentista não realiza este serviço"));
    }
}
