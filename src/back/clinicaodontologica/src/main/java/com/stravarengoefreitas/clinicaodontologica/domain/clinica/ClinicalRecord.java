package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.Agendamento;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "registros_clinicos")
public class ClinicalRecord {
    @Id
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_cpf", nullable = false)
    private Paciente paciente;
    @ManyToOne(optional = false)
    @JoinColumn(name = "agendamento_id", nullable = false)
    private Agendamento consulta;
    @Lob
    @Column(nullable = false)
    private String descricao;
    @Lob
    private String conduta;
    private String criadoPor;
    private String atualizadoPor;
    private Instant criadoEm;
    private Instant atualizadoEm;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Agendamento getConsulta() { return consulta; }
    public void setConsulta(Agendamento consulta) { this.consulta = consulta; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getConduta() { return conduta; }
    public void setConduta(String conduta) { this.conduta = conduta; }
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    public Instant getCriadoEm() { return criadoEm; }
    public void setCriadoEm(Instant criadoEm) { this.criadoEm = criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(Instant atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}
