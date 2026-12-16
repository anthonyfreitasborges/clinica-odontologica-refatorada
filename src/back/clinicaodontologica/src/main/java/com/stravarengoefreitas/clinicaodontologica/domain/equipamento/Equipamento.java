package com.stravarengoefreitas.clinicaodontologica.domain.equipamento;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "equipamentos")
public class Equipamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(name = "valor_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario;
    @Column(nullable = false)
    private Boolean recorrente;
    private Integer quantidadeMensal;
    private Integer diaCompra;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public Boolean getRecorrente() { return recorrente; }
    public void setRecorrente(Boolean recorrente) { this.recorrente = recorrente; }
    public Integer getQuantidadeMensal() { return quantidadeMensal; }
    public void setQuantidadeMensal(Integer quantidadeMensal) { this.quantidadeMensal = quantidadeMensal; }
    public Integer getDiaCompra() { return diaCompra; }
    public void setDiaCompra(Integer diaCompra) { this.diaCompra = diaCompra; }
}
