package com.stravarengoefreitas.clinicaodontologica.domain.dentista;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DentistaRepository extends JpaRepository<Dentista, Long> {

    Optional<Dentista> findByEmailIgnoreCase(String email);
}