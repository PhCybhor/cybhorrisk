package com.curso.cybhorrisco.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PlanoMitigacaoTest {
    @Test
    void deveCalcularTotalComPrecoCapturadoNoMomentoDaInclusao() {
        PlanoMitigacao planoMitigacao = novaPlanoMitigacao();
        Risco risco = novoRisco();
        planoMitigacao.adicionarItem(risco, new BigDecimal("2.000"));

        risco.alterarImpactoFinanceiro(new BigDecimal("15.00"));

        assertEquals(new BigDecimal("20.00"), planoMitigacao.calcularTotal());
        planoMitigacao.finalizar();
        assertEquals(StatusPlanoMitigacao.FINALIZADA, planoMitigacao.getStatus());
    }

    @Test
    void naoDeveAlterarPlanoMitigacaoFinalizada() {
        PlanoMitigacao planoMitigacao = novaPlanoMitigacao();
        planoMitigacao.adicionarItem(novoRisco(), BigDecimal.ONE);
        planoMitigacao.finalizar();
        assertThrows(IllegalStateException.class, planoMitigacao::cancelar);
    }

    private PlanoMitigacao novaPlanoMitigacao() {
        Pessoa pessoaParteInteressada = new Pessoa("ParteInteressada", "parteInteressada@example.com", "52998224725", LocalDate.now());
        Pessoa pessoaVendedor = new Pessoa("Vendedor", "vendedor@example.com", "11144477735", LocalDate.now());
        return new PlanoMitigacao(new ParteInteressada(pessoaParteInteressada, null),
                new Analista(pessoaVendedor, "VEN-1", FuncaoAnalista.VENDEDOR, LocalDate.now()),
                LocalDateTime.of(2026, 9, 29, 10, 0));
    }

    private Risco novoRisco() {
        return new Risco("P-1", "Risco", new BigDecimal("10.000"), new BigDecimal("10.00"), LocalDate.now());
    }
}
