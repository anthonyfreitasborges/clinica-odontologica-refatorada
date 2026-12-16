package com.stravarengoefreitas.clinicaodontologica.domain.agendamento;

import com.stravarengoefreitas.clinicaodontologica.domain.dentistaservico.DentistaServico;
import com.stravarengoefreitas.clinicaodontologica.domain.disponibilidade.Disponibilidade;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import com.stravarengoefreitas.clinicaodontologica.domain.servico.Servico;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "agendamentos")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cpf_paciente")
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "dentista_servico_id")
    private DentistaServico dentistaServico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servico_id")
    private Servico servico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "disponibilidade_id")
    private Disponibilidade disponibilidade;

    @Column(name = "dia", nullable = false)
    private LocalDate dia;

    @Column(nullable = false)
    private String horario;
    @Enumerated(EnumType.STRING)
    private StatusAgendamento status;

    @Column(name = "valor_cobrado", precision = 12, scale = 2)
    private BigDecimal valorCobrado;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", length = 24)
    private StatusPagamento pagamento;

    public BigDecimal getValorCobrado() { return valorCobrado; }
    public void setValorCobrado(BigDecimal valorCobrado) { this.valorCobrado = valorCobrado; }
    public StatusPagamento getPagamento() { return pagamento; }
    public void setPagamento(StatusPagamento pagamento) { this.pagamento = pagamento; }

    public Long getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public DentistaServico getDentistaServico() {
        return dentistaServico;
    }

    public void setDentistaServico(DentistaServico dentistaServico) {
        this.dentistaServico = dentistaServico;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public Disponibilidade getDisponibilidade() {
        return disponibilidade;
    }

    public void setDisponibilidade(Disponibilidade disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    public LocalDate getDia() {
        return dia;
    }

    public void setDia(LocalDate dia) {
        this.dia = dia;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }
    public String getHorario() {
    return horario;
}

public void setHorario(String horario) {
    this.horario = horario;
}
}
