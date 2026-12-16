package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, String> {

    List<Disponibilidade> findByDentistaIdOrderByDataAsc(String dentistaId);

    List<Disponibilidade> findAllByOrderByDataAsc();

    Optional<Disponibilidade> findByDentistaIdAndData(
            String dentistaId, LocalDate data);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Disponibilidade d where d.id = :id")
    Optional<Disponibilidade> findByIdForUpdate(@Param("id") String id);
}
