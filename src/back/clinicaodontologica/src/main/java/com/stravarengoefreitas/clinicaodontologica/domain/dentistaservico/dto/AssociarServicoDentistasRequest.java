package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.dto;

import java.util.List;

public record AssociarServicoDentistasRequest(
        Long servicoId,
        List<Long> dentistasIds
) {
}