package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "revisoes_tratamento")
public class TreatmentReview {
    @Id
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "tratamento_id", nullable = false)
    private Treatment tratamento;
    @Column(nullable = false)
    private LocalDate dia;
    @Lob
    @Column(nullable = false)
    private String descricao;
    @Lob
    private String observacoes;
    private String criadoPor;
    private String atualizadoPor;
    private Instant criadoEm;
    private Instant atualizadoEm;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Treatment getTratamento() { return tratamento; }
    public void setTratamento(Treatment tratamento) { this.tratamento = tratamento; }
    public LocalDate getDia() { return dia; }
    public void setDia(LocalDate dia) { this.dia = dia; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    public Instant getCriadoEm() { return criadoEm; }
    public void setCriadoEm(Instant criadoEm) { this.criadoEm = criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(Instant atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}
