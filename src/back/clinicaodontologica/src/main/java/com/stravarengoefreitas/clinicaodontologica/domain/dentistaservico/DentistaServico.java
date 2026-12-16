package com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.Dentista;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;

import jakarta.persistence.*;

@Entity
@Table(
    name = "dentista_servico",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "dentista_id",
                "servico_id"
            }
        )
    }
)
public class DentistaServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "dentista_id")
    private Dentista dentista;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servico_id")
    private Servico servico;

    public Long getId() {
        return id;
    }

    public Dentista getDentista() {
        return dentista;
    }

    public void setDentista(Dentista dentista) {
        this.dentista = dentista;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }
}