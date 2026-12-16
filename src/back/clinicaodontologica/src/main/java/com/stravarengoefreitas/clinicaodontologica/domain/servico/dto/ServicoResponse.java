package com.stravarengoefreitas.clinicaodontologica.domain.servico.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;
import java.math.BigDecimal;
import java.util.List;

public record ServicoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        String duracao,
        String descricao,
        String orientacoesPaciente,
        List<DentistaVinculoResponse> dentistas
) {
    public static ServicoResponse fromEntity(Servico servico, List<DentistaVinculoResponse> dentistas) {
        return new ServicoResponse(
                servico.getId(),
                servico.getNome(),
                servico.getPreco(),
                servico.getDuracao(),
                servico.getDescricao(),
                servico.getOrientacoesPaciente(),
                dentistas != null ? dentistas : List.of()
        );
    }
}
