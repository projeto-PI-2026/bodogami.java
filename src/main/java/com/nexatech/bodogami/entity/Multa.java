package com.nexatech.bodogami.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "multa")
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_multa")
    private Integer id;

    @Transient
    private Integer idCliente;

    @Column(name = "id_aluguel", nullable = false)
    private Integer idAluguel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluguel", insertable = false, updatable = false)
    private Aluguel aluguel;

    @Transient
    private String codigoRetirada;

    @Column(nullable = false, length = 10)
    private String tipo;

    @Column(length = 200)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Column(nullable = false, length = 10)
    private String status;

    @Column(name = "id_aluguel_item")
    private Integer idAluguelItem;

    @Column(name = "id_pagamento")
    private Integer idPagamento;

    public boolean estaVencida(LocalDate hoje) {
        return dataVencimento != null && dataVencimento.isBefore(hoje);
    }

    public BigDecimal getSaldo() {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public Integer getIdAluguel() { return idAluguel; }
    public void setIdAluguel(Integer idAluguel) { this.idAluguel = idAluguel; }
    public Aluguel getAluguel() { return aluguel; }
    public String getCodigoRetirada() { return codigoRetirada; }
    public void setCodigoRetirada(String codigoRetirada) { this.codigoRetirada = codigoRetirada; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getIdAluguelItem() { return idAluguelItem; }
    public void setIdAluguelItem(Integer idAluguelItem) { this.idAluguelItem = idAluguelItem; }
    public Integer getIdPagamento() { return idPagamento; }
    public void setIdPagamento(Integer idPagamento) { this.idPagamento = idPagamento; }
}
