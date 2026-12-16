package com.stravarengoefreitas.clinicaodontologica.domain.paciente;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PacienteRepository extends JpaRepository<Paciente, String> {

    Optional<Paciente> findByEmailIgnoreCaseAndAtivoTrue(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndCpfNot(String email, String cpf);

    @Query("""
        SELECT COUNT(p)
        FROM Paciente p
        WHERE (
            p.alergiasConhecidas IS NOT NULL
            AND LOWER(TRIM(p.alergiasConhecidas)) NOT IN ('', 'nenhum', 'nenhuma')
        )
        OR (
            p.medicamentosEmUso IS NOT NULL
            AND LOWER(TRIM(p.medicamentosEmUso)) NOT IN ('', 'nenhum', 'nenhuma')
        )
    """)
    Long countPacientesComRisco();
}
