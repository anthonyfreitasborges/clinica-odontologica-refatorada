package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentRepository extends JpaRepository<Treatment, String> {
    List<Treatment> findByPaciente_CpfOrderByCriadoEmDesc(String cpf);
    boolean existsByPaciente_Cpf(String cpf);
}
