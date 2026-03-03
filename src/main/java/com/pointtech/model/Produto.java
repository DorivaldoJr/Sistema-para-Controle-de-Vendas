package com.pointtech.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Produto {

    private Integer id;
    private String nome;
    private String categoria;
    private String descricao;
    private BigDecimal precoCusto;
    private BigDecimal valorFinal;
    private LocalDateTime dataAdicao;
    private JsonNode atributosVariados;
    private Integer estoqueAtual;
    private Integer estoqueMinimo;
    private Boolean ativo;


    public Produto() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public BigDecimal getPrecoCusto() { return precoCusto; }
    public void setPrecoCusto(BigDecimal precoCusto) { this.precoCusto = precoCusto; }

    public BigDecimal getValorFinal() { return valorFinal; }
    public void setValorFinal(BigDecimal valorFinal) { this.valorFinal = valorFinal; }

    public JsonNode getAtributosVariados() { return atributosVariados; }
    public void setAtributosVariados(JsonNode atributosVariados) { this.atributosVariados = atributosVariados;}

    public String getDescricao() {return descricao;}
    public void setDescricao(String descricao) {this.descricao = descricao;}

    public void setCategoria(String categoria) {this.categoria = categoria;}
    public LocalDateTime getDataAdicao() {return dataAdicao;}

    public void setDataAdicao(LocalDateTime dataAdicao) {this.dataAdicao = dataAdicao;}
    public String getCategoria() {return categoria;}

    public Boolean getAtivo() {return ativo;}
    public void setAtivo(Boolean ativo) {this.ativo = ativo;}

    public Integer getEstoqueMinimo() {return estoqueMinimo;}
    public void setEstoqueMinimo(Integer estoqueMinimo) {this.estoqueMinimo = estoqueMinimo;}

    public Integer getEstoqueAtual() {return estoqueAtual;}
    public void setEstoqueAtual(Integer estoqueAtual) {this.estoqueAtual = estoqueAtual;}
}

