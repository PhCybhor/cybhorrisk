package com.curso.cybhorrisco.api.controller;

import com.curso.cybhorrisco.api.dto.AjusteProbabilidadeRequest;
import com.curso.cybhorrisco.api.dto.PaginaResponse;
import com.curso.cybhorrisco.api.dto.RiscoAtualizacaoRequest;
import com.curso.cybhorrisco.api.dto.RiscoRequest;
import com.curso.cybhorrisco.api.dto.RiscoResponse;
import com.curso.cybhorrisco.api.dto.StatusRequest;
import com.curso.cybhorrisco.api.exception.ApiError;
import com.curso.cybhorrisco.api.mapper.RiscoMapper;
import com.curso.cybhorrisco.application.RiscoService;
import com.curso.cybhorrisco.domain.Risco;
import com.curso.cybhorrisco.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Riscos", description = "Cadastro, consulta e ajuste de probabilidade")
@RestController
@RequestMapping("/api/riscos")
public class RiscoController {

    private final RiscoService service;
    private final RiscoMapper mapper;

    public RiscoController(RiscoService service, RiscoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastrar risco")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Risco cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria ou área não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Código já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<RiscoResponse> cadastrar(
            @Valid @RequestBody RiscoRequest request) {
        Risco risco = mapper.toEntity(request);
        Risco cadastrado = service.cadastrar(
                risco,
                request.categoriaId(),
                request.areaId());
        URI location = URI.create("/api/riscos/" + cadastrado.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(cadastrado));
    }

    @Operation(summary = "Consultar risco por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Risco encontrado"),
            @ApiResponse(responseCode = "404", description = "Risco não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public RiscoResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @Operation(summary = "Pesquisar riscos")
    @GetMapping
    public PaginaResponse<RiscoResponse> pesquisar(
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) Boolean acimaLimiteTolerancia,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return PaginaResponse.de(
                service.pesquisar(
                        descricao,
                        status,
                        categoriaId,
                        areaId,
                        acimaLimiteTolerancia,
                        pageable),
                mapper::toResponse);
    }

    @Operation(summary = "Alterar risco")
    @PutMapping("/{id}")
    public RiscoResponse alterar(
            @PathVariable Long id,
            @Valid @RequestBody RiscoAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(
                id,
                request.descricao(),
                request.impactoFinanceiro(),
                request.limiteTolerancia(),
                request.categoriaId(),
                request.areaId()));
    }

    @Operation(summary = "Ativar ou inativar risco")
    @PutMapping("/{id}/status")
    public RiscoResponse alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @Operation(summary = "Aumentar probabilidade")
    @PostMapping("/{id}/probabilidade/aumentos")
    public RiscoResponse aumentarProbabilidade(
            @PathVariable Long id,
            @Valid @RequestBody AjusteProbabilidadeRequest request) {
        return mapper.toResponse(service.registrarOcorrencia(id, request.valor()));
    }

    @Operation(summary = "Reduzir probabilidade")
    @PostMapping("/{id}/probabilidade/reducoes")
    public RiscoResponse reduzirProbabilidade(
            @PathVariable Long id,
            @Valid @RequestBody AjusteProbabilidadeRequest request) {
        return mapper.toResponse(service.mitigar(id, request.valor()));
    }

    @Operation(summary = "Excluir risco")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
