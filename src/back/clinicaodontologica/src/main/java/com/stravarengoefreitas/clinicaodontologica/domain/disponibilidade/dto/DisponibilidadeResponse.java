package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.Disponibilidade;
import java.util.ArrayList;
import java.util.List;

public record DisponibilidadeResponse(
        String id,
        String dentistaId,
        String dentistaNome,
        String data,
        List<String> manha,
        List<String> tarde) {

    public static DisponibilidadeResponse fromEntity(Disponibilidade e, String nome) {
        return new DisponibilidadeResponse(
                e.getId(),
                e.getDentistaId(),
                nome,
                e.getData() != null ? e.getData().toString() : null,
                e.getManha() != null ? new ArrayList<>(e.getManha()) : List.of(),
                e.getTarde() != null ? new ArrayList<>(e.getTarde()) : List.of()
        );
    }
}
