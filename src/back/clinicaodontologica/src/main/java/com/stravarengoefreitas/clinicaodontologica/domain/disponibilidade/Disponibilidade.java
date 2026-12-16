package com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
        name = "disponibilidades",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_disp_dentista_dia_especialidade",
                        columnNames = {"dentista_id", "dia"})
        })
public class Disponibilidade {

    @Id
    @Column(length = 48)
    private String id;

    @Column(name = "dentista_id", nullable = false, length = 64)
    private String dentistaId;

    /** Dia de atendimento (ISO yyyy-MM-dd no JSON). Coluna física `dia` evita palavra reservada `data`. */
    @Column(name = "dia", nullable = false)
    private LocalDate data;


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<String> manha = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<String> tarde = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDentistaId() {
        return dentistaId;
    }

    public void setDentistaId(String dentistaId) {
        this.dentistaId = dentistaId;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }


    public List<String> getManha() {
        return manha;
    }

    public void setManha(List<String> manha) {
        this.manha = manha != null ? new ArrayList<>(manha) : new ArrayList<>();
    }

    public List<String> getTarde() {
        return tarde;
    }

    public void setTarde(List<String> tarde) {
        this.tarde = tarde != null ? new ArrayList<>(tarde) : new ArrayList<>();
    }
}
