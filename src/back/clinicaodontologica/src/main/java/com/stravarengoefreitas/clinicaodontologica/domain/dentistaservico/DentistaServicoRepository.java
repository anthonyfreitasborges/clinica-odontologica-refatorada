package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DentistaServicoRepository
        extends JpaRepository<DentistaServico, Long> {

    @Query("SELECT ds FROM DentistaServico ds WHERE ds.servico.id = :servicoId")
    List<DentistaServico> listarPorServico(@Param("servicoId") Long servicoId);

    @Query("""
            SELECT ds FROM DentistaServico ds
            WHERE ds.dentista.id = :dentistaId AND ds.servico.id = :servicoId
            """)
    Optional<DentistaServico> findByDentistaIdAndServicoId(
            @Param("dentistaId") Long dentistaId, @Param("servicoId") Long servicoId);
}
