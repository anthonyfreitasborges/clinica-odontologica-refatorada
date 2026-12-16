package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServico;

public record DentistaComServicoResponse(
        Long dentistaServicoId,
        Long id,
        String nome,
        String cro,
        String especialidade) {

    public static DentistaComServicoResponse fromEntity(DentistaServico associacao) {
        var dentista = associacao.getDentista();
        return new DentistaComServicoResponse(
                associacao.getId(),
                dentista.getId(),
                dentista.getNome(),
                dentista.getCro(),
                dentista.getEspecialidade());
    }
}
