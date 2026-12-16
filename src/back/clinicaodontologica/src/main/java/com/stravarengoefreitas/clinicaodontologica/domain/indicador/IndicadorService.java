package com.stravarengoefreitas.clinicaodontologica.domain.indicador;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class IndicadorService {
    private AgendamentoRepository agendamentoRepository;
    private PacienteRepository pacienteRepository;

    public IndicadorService(AgendamentoRepository agendamentoRepository,
                                 PacienteRepository pacienteRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    public List<ServicoRankingDTO> getServicosMaisSolicitados() {
        List<Object[]> rows = agendamentoRepository.findServicosMaisSolicitadosRaw();
        long total = rows.stream().mapToLong(row -> (Long) row[1]).sum();
        return rows.stream().map(row -> {
            String nome = (String) row[0];
            long count = (Long) row[1];
            double percentual = (count * 100.0) / total;
            return new ServicoRankingDTO(nome, count, percentual);
        }).toList();
    }

    public List<ReceitaPotencialDTO> getReceitaPotencial() {
        List<Object[]> rows = agendamentoRepository.findReceitaPotencialRaw();
        return rows.stream().map(row -> {
            String nome = (String) row[0];
            long quantidade = (Long) row[1];
            BigDecimal receita = row[2] == null ? BigDecimal.ZERO : (BigDecimal) row[2];
            return new ReceitaPotencialDTO(nome, quantidade, receita);
        }).toList();
    }

    public Double getPercentualPacientesComRiscoClinico() {
        long comRisco = pacienteRepository.countPacientesComRisco();
        long total = pacienteRepository.count();
        if (total == 0) return 0.0;
        return (comRisco * 100.0) / total;
    }

}
