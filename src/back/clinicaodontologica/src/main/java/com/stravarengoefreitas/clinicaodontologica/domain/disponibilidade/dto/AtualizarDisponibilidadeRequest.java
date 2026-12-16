package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.dto;

import java.time.LocalDate;
import java.util.List;

public record AtualizarDisponibilidadeRequest(
        LocalDate data,
        List<String> manha,
        List<String> tarde
       
) {}