package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalDtos.TreatmentResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tratamentos")
public class PatientTreatmentController {
    private final ClinicalService service;
    public PatientTreatmentController(ClinicalService service) { this.service = service; }
    @GetMapping("/paciente")
    public List<TreatmentResponse> patientTreatments() { return service.patientTreatments(); }
}
