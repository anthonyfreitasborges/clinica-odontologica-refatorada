package com.stravarengoefreitas.clinicaodontologica.domain.clinica;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.Agendamento;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "tratamentos")
public class Treatment {
    @Id
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_cpf", nullable = false)
    private Paciente paciente;
    @ManyToOne(optional = false)
    @JoinColumn(name = "agendamento_id", nullable = false)
    private Agendamento consulta;
    @Column(nullable = false, length = 150)
    private String nome;
    @Lob
    private String descricao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TreatmentStatus status;
    private LocalDate proximoRetornoDia;
    private LocalTime proximoRetornoHorario;
    private String dentista;
    private String atualizadoPor;
    private Instant criadoEm;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Agendamento getConsulta() { return consulta; }
    public void setConsulta(Agendamento consulta) { this.consulta = consulta; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public TreatmentStatus getStatus() { return status; }
    public void setStatus(TreatmentStatus status) { this.status = status; }
    public LocalDate getProximoRetornoDia() { return proximoRetornoDia; }
    public void setProximoRetornoDia(LocalDate proximoRetornoDia) { this.proximoRetornoDia = proximoRetornoDia; }
    public LocalTime getProximoRetornoHorario() { return proximoRetornoHorario; }
    public void setProximoRetornoHorario(LocalTime proximoRetornoHorario) { this.proximoRetornoHorario = proximoRetornoHorario; }
    public String getDentista() { return dentista; }
    public void setDentista(String dentista) { this.dentista = dentista; }
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    public Instant getCriadoEm() { return criadoEm; }
    public void setCriadoEm(Instant criadoEm) { this.criadoEm = criadoEm; }
}
