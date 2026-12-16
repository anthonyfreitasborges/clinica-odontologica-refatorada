package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentReviewRepository extends JpaRepository<TreatmentReview, String> {
    List<TreatmentReview> findByTratamento_IdOrderByDiaDesc(String id);
}
