package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalDtos.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clinica")
public class ClinicalController {
    private final ClinicalService service;
    public ClinicalController(ClinicalService service) { this.service = service; }

    @GetMapping("/pacientes/dentista")
    public List<PatientSummary> dentistPatients() { return service.dentistPatients(); }

    @GetMapping("/pacientes/{cpf}/prontuario")
    public ChartResponse chart(@PathVariable String cpf) { return service.chart(cpf); }

    @PutMapping("/pacientes/{cpf}/dados-clinicos")
    public PatientSummary updateClinicalFields(@PathVariable String cpf, @RequestBody ClinicalFields input) {
        return service.updateClinicalFields(cpf, input);
    }

    @PostMapping("/pacientes/{cpf}/registros")
    @ResponseStatus(HttpStatus.CREATED)
    public RecordResponse createRecord(@PathVariable String cpf, @RequestBody RecordRequest input) {
        return service.saveRecord(cpf, null, input);
    }

    @PutMapping("/pacientes/{cpf}/registros/{id}")
    public RecordResponse updateRecord(@PathVariable String cpf, @PathVariable String id, @RequestBody RecordRequest input) {
        return service.saveRecord(cpf, id, input);
    }

    @GetMapping("/tratamentos")
    public List<TreatmentResponse> treatments() { return service.staffTreatments(); }

    @PostMapping("/tratamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public TreatmentResponse createTreatment(@RequestBody TreatmentRequest input) { return service.createTreatment(input); }

    @PutMapping("/tratamentos/{id}")
    public TreatmentResponse updateTreatment(@PathVariable String id, @RequestBody TreatmentRequest input) {
        return service.updateTreatment(id, input);
    }

    @PostMapping("/tratamentos/{id}/revisoes")
    @ResponseStatus(HttpStatus.CREATED)
    public TreatmentResponse createReview(@PathVariable String id, @RequestBody ReviewRequest input) {
        return service.saveReview(id, null, input);
    }

    @PutMapping("/tratamentos/{id}/revisoes/{reviewId}")
    public TreatmentResponse updateReview(@PathVariable String id, @PathVariable String reviewId, @RequestBody ReviewRequest input) {
        return service.saveReview(id, reviewId, input);
    }
}
