package com.stravarengoefreitas.clinicaodontologica.domain.secretario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SecretarioRepository extends JpaRepository<Secretario, Long> {

    Optional<Secretario> findByEmailIgnoreCase(String email);
}




