package com.stravarengoefreitas.clinicaodontologica.domain.indicador;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/indicadores")
public class IndicadorController {

    private final IndicadorService indicadorService;
    public IndicadorController(IndicadorService indicadorService) {
        this.indicadorService = indicadorService;
    }

    @GetMapping("/servicos-mais-solicitados")
    public ResponseEntity<List<ServicoRankingDTO>> getServicosMaisSolicitados() {
        return ResponseEntity.ok(indicadorService.getServicosMaisSolicitados());
    }

    @GetMapping("/receita-potencial")
    public ResponseEntity<List<ReceitaPotencialDTO>> getReceitaPotencial() {
        return ResponseEntity.ok(indicadorService.getReceitaPotencial());
    }

    @GetMapping("/risco-clinico")
    public ResponseEntity<Double> getRiscoClinico() {
        return ResponseEntity.ok(indicadorService.getPercentualPacientesComRiscoClinico());
    }

}
