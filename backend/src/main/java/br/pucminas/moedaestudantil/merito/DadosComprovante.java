package br.pucminas.moedaestudantil.merito;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class DadosComprovante {
    @Column(name = "percentual_beneficio")
    private Integer percentual;

    @Column(name = "valor_beneficio", precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(length = 200)
    private String produto;

    @Column(length = 1000)
    private String instrucoes;

    protected DadosComprovante() {}

    DadosComprovante(Integer percentual, BigDecimal valor, String produto, String instrucoes) {
        this.percentual = percentual;
        this.valor = valor;
        this.produto = produto;
        this.instrucoes = instrucoes;
    }

    Integer percentual() { return percentual; }
    BigDecimal valor() { return valor; }
    String produto() { return produto; }
    String instrucoes() { return instrucoes; }
}
