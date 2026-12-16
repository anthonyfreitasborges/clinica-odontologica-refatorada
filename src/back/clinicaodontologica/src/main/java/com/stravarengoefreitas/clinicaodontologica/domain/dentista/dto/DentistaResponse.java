package com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;

public record DentistaResponse(
        Long id,
        String nome,
        String cro,
        String especialidade
) {

    public static DentistaResponse fromEntity(Dentista dentista) {
        return new DentistaResponse(
                dentista.getId(),
                dentista.getNome(),
                dentista.getCro(),
                dentista.getEspecialidade()
        );
    }
}