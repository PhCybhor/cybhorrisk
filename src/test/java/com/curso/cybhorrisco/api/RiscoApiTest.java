package com.curso.cybhorrisco.api;

import com.curso.cybhorrisco.domain.AreaResponsavel;
import com.curso.cybhorrisco.domain.CategoriaRisco;
import com.curso.cybhorrisco.domain.Risco;
import com.curso.cybhorrisco.repository.AreaResponsavelRepository;
import com.curso.cybhorrisco.repository.CategoriaRiscoRepository;
import com.curso.cybhorrisco.repository.RiscoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class RiscoApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRiscoRepository categoriaRepository;

    @Autowired
    private AreaResponsavelRepository areaRepository;

    @Autowired
    private RiscoRepository riscoRepository;

    @Test
    void deveCadastrarRiscoERetornar201() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria API"));
        AreaResponsavel area = areaRepository.save(new AreaResponsavel(
                "Área API",
                "API"));

        String json = """
                {
                  "codigo": "API-001",
                  "descricao": "Risco criado pela API",
                  "probabilidade": 10.000,
                  "impactoFinanceiro": 49.90,
                  "limiteTolerancia": 2.000,
                  "categoriaId": %d,
                  "areaId": %d
                }
                """.formatted(categoria.getId(), area.getId());

        mockMvc.perform(post("/api/riscos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigo").value("API-001"))
                .andExpect(jsonPath("$.categoriaNome").value("Categoria API"))
                .andExpect(jsonPath("$.areaNome").value("Área API"));
    }

    @Test
    void deveRetornar400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/riscos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.fields.codigo").exists())
                .andExpect(jsonPath("$.fields.categoriaId").exists());
    }

    @Test
    void deveRetornar404ParaRiscoInexistente() throws Exception {
        mockMvc.perform(get("/api/riscos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Risco não encontrado"))
                .andExpect(jsonPath("$.path").value("/api/riscos/" + Long.MAX_VALUE));
    }

    @Test
    void devePesquisarRiscosPaginados() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria Página"));
        categoria.adicionarRisco(novoRisco("PAGE-001"));
        riscoRepository.save(categoria.getRiscos().getFirst());

        mockMvc.perform(get("/api/riscos")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo").isArray())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10));
    }

    @Test
    void deveAlterarStatusDoRisco() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria Status"));
        Risco risco = novoRisco("STATUS-001");
        categoria.adicionarRisco(risco);
        risco = riscoRepository.save(risco);

        mockMvc.perform(put("/api/riscos/{id}/status", risco.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "INATIVO" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void deveRecusarMitigacaoAcimaDaProbabilidade() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria Mitigação"));
        Risco risco = novoRisco("MIT-001");
        categoria.adicionarRisco(risco);
        risco = riscoRepository.save(risco);

        mockMvc.perform(post("/api/riscos/{id}/probabilidade/reducoes", risco.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "valor": 999.000 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Probabilidade insuficiente para mitigação"));
    }

    @Test
    void deveExcluirRisco() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria Delete"));
        Risco risco = novoRisco("DEL-001");
        categoria.adicionarRisco(risco);
        risco = riscoRepository.save(risco);

        mockMvc.perform(delete("/api/riscos/{id}", risco.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRecusarExclusaoDeCategoriaComRiscos() throws Exception {
        CategoriaRisco categoria = categoriaRepository.save(new CategoriaRisco("Categoria Em Uso"));
        Risco risco = novoRisco("USO-001");
        categoria.adicionarRisco(risco);
        riscoRepository.save(risco);

        mockMvc.perform(delete("/api/categorias-risco/{id}", categoria.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Categoria de risco não pode ser excluída porque possui riscos"));
    }

    private Risco novoRisco(String codigo) {
        return new Risco(
                codigo,
                "Risco de teste API",
                new BigDecimal("10.000"),
                new BigDecimal("25.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 8, 27));
    }
}
