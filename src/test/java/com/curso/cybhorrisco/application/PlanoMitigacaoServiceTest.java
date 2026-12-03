package com.curso.cybhorrisco.application;

import com.curso.cybhorrisco.domain.Analista;
import com.curso.cybhorrisco.domain.CategoriaRisco;
import com.curso.cybhorrisco.domain.FuncaoAnalista;
import com.curso.cybhorrisco.domain.ParteInteressada;
import com.curso.cybhorrisco.domain.Pessoa;
import com.curso.cybhorrisco.domain.PlanoMitigacao;
import com.curso.cybhorrisco.domain.Risco;
import com.curso.cybhorrisco.domain.StatusPlanoMitigacao;
import com.curso.cybhorrisco.repository.AnalistaRepository;
import com.curso.cybhorrisco.repository.CategoriaRiscoRepository;
import com.curso.cybhorrisco.repository.ParteInteressadaRepository;
import com.curso.cybhorrisco.repository.PessoaRepository;
import com.curso.cybhorrisco.repository.RiscoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PlanoMitigacaoServiceTest {
    @Autowired PlanoMitigacaoService planoMitigacaoService;
    @Autowired PessoaRepository pessoaRepository;
    @Autowired ParteInteressadaRepository parteInteressadaRepository;
    @Autowired AnalistaRepository analistaRepository;
    @Autowired CategoriaRiscoRepository categoriaRepository;
    @Autowired RiscoRepository riscoRepository;
    @Autowired JdbcTemplate jdbcTemplate;

    @AfterEach
    void limparDadosDoCenario() {
        jdbcTemplate.update("DELETE FROM item_plano_mitigacao");
        jdbcTemplate.update("DELETE FROM plano_mitigacao");
        jdbcTemplate.update("DELETE FROM parte_interessada");
        jdbcTemplate.update("DELETE FROM analista");
        jdbcTemplate.update("DELETE FROM pessoa");
        jdbcTemplate.update("DELETE FROM risco WHERE codigo LIKE 'PLANO-%'");
        jdbcTemplate.update("DELETE FROM categoria_risco WHERE nome LIKE 'Categoria PLANO-%'");
    }

    @Test
    void deveFinalizarPlanoMitigacaoEReduzirProbabilidade() {
        Participantes participantes = criarParticipantes();
        Risco risco = criarRisco("PLANO-OK-" + System.nanoTime(), "5.000");
        PlanoMitigacao planoMitigacao = planoMitigacaoService.cadastrar(
                participantes.parteInteressada().getId(),
                participantes.vendedor().getId());
        planoMitigacaoService.adicionarItem(planoMitigacao.getId(), risco.getId(), new BigDecimal("2.000"));

        PlanoMitigacao finalizada = planoMitigacaoService.finalizar(planoMitigacao.getId());

        assertEquals(StatusPlanoMitigacao.FINALIZADA, finalizada.getStatus());
        assertEquals(
                new BigDecimal("3.000"),
                riscoRepository.findById(risco.getId()).orElseThrow().getProbabilidade());
    }

    @Test
    void deveDesfazerTodasAsBaixasQuandoUmItemNaoTemProbabilidade() {
        Participantes participantes = criarParticipantes();
        Risco primeiro = criarRisco("PLANO-ROLLBACK-A-" + System.nanoTime(), "5.000");
        Risco segundo = criarRisco("PLANO-ROLLBACK-B-" + System.nanoTime(), "1.000");
        PlanoMitigacao planoMitigacao = planoMitigacaoService.cadastrar(
                participantes.parteInteressada().getId(),
                participantes.vendedor().getId());
        planoMitigacaoService.adicionarItem(planoMitigacao.getId(), primeiro.getId(), new BigDecimal("2.000"));
        planoMitigacaoService.adicionarItem(planoMitigacao.getId(), segundo.getId(), new BigDecimal("2.000"));

        assertThrows(IllegalArgumentException.class, () -> planoMitigacaoService.finalizar(planoMitigacao.getId()));

        assertEquals(
                new BigDecimal("5.000"),
                riscoRepository.findById(primeiro.getId()).orElseThrow().getProbabilidade());
        assertEquals(
                StatusPlanoMitigacao.ABERTA,
                planoMitigacaoService.buscarPorId(planoMitigacao.getId()).getStatus());
    }

    private Participantes criarParticipantes() {
        long semente = System.nanoTime();
        String sufixo = String.valueOf(semente);
        String cpfParteInteressada = gerarCpf(semente);
        String cpfVendedor = gerarCpf(semente + 7919);
        Pessoa pc = pessoaRepository.save(new Pessoa(
                "ParteInteressada",
                "parteInteressada" + sufixo + "@example.com",
                cpfParteInteressada,
                LocalDate.now()));
        Pessoa pv = pessoaRepository.save(new Pessoa(
                "Vendedor",
                "vendedor" + sufixo + "@example.com",
                cpfVendedor,
                LocalDate.now()));
        ParteInteressada parteInteressada = parteInteressadaRepository.save(new ParteInteressada(pc, null));
        Analista vendedor = analistaRepository.save(new Analista(
                pv,
                "M-" + sufixo,
                FuncaoAnalista.VENDEDOR,
                LocalDate.now()));
        return new Participantes(parteInteressada, vendedor);
    }

    private String gerarCpf(long semente) {
        String base = "%09d".formatted(Math.floorMod(semente, 1_000_000_000L));
        if (digitosRepetidos(base)) {
            base = "123456789";
        }
        int primeiro = digitoCpf(base, 10);
        return base + primeiro + digitoCpf(base + primeiro, 11);
    }

    private int digitoCpf(String base, int peso) {
        int soma = 0;
        for (char c : base.toCharArray()) {
            soma += Character.getNumericValue(c) * peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private boolean digitosRepetidos(String valor) {
        for (int i = 1; i < valor.length(); i++) {
            if (valor.charAt(i) != valor.charAt(0)) {
                return false;
            }
        }
        return true;
    }

    private Risco criarRisco(String codigo, String probabilidade) {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria " + codigo));
        Risco risco = new Risco(
                codigo,
                "Risco de teste",
                new BigDecimal(probabilidade),
                new BigDecimal("10.00"),
                LocalDate.now());
        categoria.adicionarRisco(risco);
        return riscoRepository.save(risco);
    }

    private record Participantes(ParteInteressada parteInteressada, Analista vendedor) {
    }
}
