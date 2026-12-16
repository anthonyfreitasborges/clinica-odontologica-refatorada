package com.stravarengoefreitas.clinicaodontologica.domain.servico.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.math.BigDecimal;
import java.util.List;

public record CadastrarServicoRequest(
        String nome,
        BigDecimal preco,
        String duracao,
        String descricao,
        @JsonAlias("orientacoes_paciente") String orientacoesPaciente,
        List<DentistaVinculoRequest> dentistas
) {
}
