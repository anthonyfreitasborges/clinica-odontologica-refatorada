package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicalRecordRepository extends JpaRepository<ClinicalRecord, String> {
    List<ClinicalRecord> findByPaciente_CpfOrderByCriadoEmDesc(String cpf);
    boolean existsByPaciente_Cpf(String cpf);
}
