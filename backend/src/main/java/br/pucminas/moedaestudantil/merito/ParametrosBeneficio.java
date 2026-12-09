package br.pucminas.moedaestudantil.merito;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class ParametrosBeneficio {
    @Enumerated(EnumType.STRING)
    @Column(name = "politica_beneficio", nullable = false, length = 24)
    private PoliticaBeneficio politica;

    @Column(name = "desconto_moedas")
    private Long descontoMoedas;

    @Column(name = "faixa_saldo")
    private Long faixaSaldo;

    @Column(name = "percentual_por_faixa")
    private Integer percentualPorFaixa;

    protected ParametrosBeneficio() {}

    ParametrosBeneficio(PoliticaBeneficio politica, Long descontoMoedas, Long faixaSaldo, Integer percentualPorFaixa) {
        this.politica = politica;
        this.descontoMoedas = descontoMoedas;
        this.faixaSaldo = faixaSaldo;
        this.percentualPorFaixa = percentualPorFaixa;
    }

    PoliticaBeneficio politica() { return politica; }
    Long descontoMoedas() { return descontoMoedas; }
    Long faixaSaldo() { return faixaSaldo; }
    Integer percentualPorFaixa() { return percentualPorFaixa; }

    long calcular(long custo, long saldo) {
        return politica.calcular(custo, saldo, this);
    }
}
