package com.curso.cybhorrisco.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(
        name = "item_plano_mitigacao",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_item_plano_mitigacao_risco",
                columnNames = {"plano_mitigacao_id", "risco_id"}))
public class ItemPlanoMitigacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "plano_mitigacao_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_plano_mitigacao_plano"))
    private PlanoMitigacao planoMitigacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "risco_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_plano_mitigacao_risco"))
    private Risco risco;

    @Column(nullable = false, precision = 18, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "impacto_financeiro", nullable = false, precision = 18, scale = 2)
    private BigDecimal impactoFinanceiro;

    protected ItemPlanoMitigacao() {
    }

    ItemPlanoMitigacao(
            PlanoMitigacao planoMitigacao,
            Risco risco,
            BigDecimal quantidade,
            BigDecimal impactoFinanceiro) {
        this.planoMitigacao = Objects.requireNonNull(planoMitigacao, "PlanoMitigacao é obrigatória");
        this.risco = Objects.requireNonNull(risco, "Risco é obrigatório");
        this.quantidade = validarPositivo(quantidade, "Quantidade deve ser maior que zero");
        this.impactoFinanceiro = validarNaoNegativo(
                impactoFinanceiro,
                "Valor unitário não pode ser negativo");
    }

    public BigDecimal calcularSubtotal() {
        return quantidade
                .multiply(impactoFinanceiro)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public PlanoMitigacao getPlanoMitigacao() {
        return planoMitigacao;
    }

    public Risco getRisco() {
        return risco;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getImpactoFinanceiro() {
        return impactoFinanceiro;
    }

    private static BigDecimal validarPositivo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    private static BigDecimal validarNaoNegativo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }
}
