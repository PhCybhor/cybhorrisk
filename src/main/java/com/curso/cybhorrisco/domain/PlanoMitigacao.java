package com.curso.cybhorrisco.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "plano_mitigacao")
public class PlanoMitigacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "parte_interessada_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_plano_mitigacao_parte"))
    private ParteInteressada parteInteressada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "vendedor_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_plano_mitigacao_analista"))
    private Analista vendedor;

    @Column(name = "data_plano_mitigacao", nullable = false)
    private LocalDateTime dataPlanoMitigacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPlanoMitigacao status;

    @OneToMany(
            mappedBy = "planoMitigacao",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemPlanoMitigacao> itens = new ArrayList<>();

    protected PlanoMitigacao() {
    }

    public PlanoMitigacao(ParteInteressada parteInteressada, Analista vendedor, LocalDateTime dataPlanoMitigacao) {
        this.parteInteressada = Objects.requireNonNull(parteInteressada, "ParteInteressada é obrigatório");
        this.vendedor = Objects.requireNonNull(vendedor, "Vendedor é obrigatório");
        this.dataPlanoMitigacao = Objects.requireNonNull(dataPlanoMitigacao, "Data do plano de mitigação é obrigatória");
        this.status = StatusPlanoMitigacao.ABERTA;
    }

    public ItemPlanoMitigacao adicionarItem(Risco risco, BigDecimal quantidade) {
        validarAberta();
        Objects.requireNonNull(risco, "Risco é obrigatório");
        boolean riscoRepetido = itens.stream()
                .anyMatch(item -> Objects.equals(
                        item.getRisco().getId(),
                        risco.getId()));
        if (riscoRepetido) {
            throw new IllegalArgumentException("Risco já incluído no plano de mitigação");
        }

        ItemPlanoMitigacao item = new ItemPlanoMitigacao(
                this,
                risco,
                quantidade,
                risco.getImpactoFinanceiro());
        itens.add(item);
        return item;
    }

    public void removerItem(Long itemId) {
        validarAberta();
        boolean removido = itens.removeIf(item -> Objects.equals(item.getId(), itemId));
        if (!removido) {
            throw new IllegalArgumentException("Item não pertence à planoMitigacao");
        }
    }

    public void finalizar() {
        validarAberta();
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("PlanoMitigacao deve possuir ao menos um item");
        }
        this.status = StatusPlanoMitigacao.FINALIZADA;
    }

    public void cancelar() {
        validarAberta();
        this.status = StatusPlanoMitigacao.CANCELADA;
    }

    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemPlanoMitigacao::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public ParteInteressada getParteInteressada() {
        return parteInteressada;
    }

    public Analista getVendedor() {
        return vendedor;
    }

    public LocalDateTime getDataPlanoMitigacao() {
        return dataPlanoMitigacao;
    }

    public StatusPlanoMitigacao getStatus() {
        return status;
    }

    public List<ItemPlanoMitigacao> getItens() {
        return List.copyOf(itens);
    }

    private void validarAberta() {
        if (status != StatusPlanoMitigacao.ABERTA) {
            throw new IllegalStateException("Somente planos de mitigação abertas podem ser alteradas");
        }
    }
}
