package com.curso.cybhorrisco.api.controller;

import com.curso.cybhorrisco.api.dto.*;
import com.curso.cybhorrisco.api.exception.ApiError;
import com.curso.cybhorrisco.api.mapper.PlanoMitigacaoMapper;
import com.curso.cybhorrisco.application.PlanoMitigacaoService;
import com.curso.cybhorrisco.domain.StatusPlanoMitigacao;
import com.curso.cybhorrisco.domain.PlanoMitigacao;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;

@Tag(name = "PlanoMitigacaos", description = "PlanoMitigacao, itens, total histórico e baixa transacional de estoque")
@RestController @RequestMapping("/api/planoMitigacaos")
public class PlanoMitigacaoController {
    private final PlanoMitigacaoService service; private final PlanoMitigacaoMapper mapper;
    public PlanoMitigacaoController(PlanoMitigacaoService service, PlanoMitigacaoMapper mapper) { this.service = service; this.mapper = mapper; }

    @Operation(summary = "Abrir planoMitigacao", description = "Cria uma planoMitigacao ABERTA para um parteInteressada e um vendedor ativos.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "PlanoMitigacao aberta"),
            @ApiResponse(responseCode = "400", description = "Participante inativo ou função incompatível", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "ParteInteressada ou analista não encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))})
    @PostMapping public ResponseEntity<PlanoMitigacaoResponse> cadastrar(@Valid @RequestBody PlanoMitigacaoRequest request) {
        PlanoMitigacao planoMitigacao = service.cadastrar(request.parteInteressadaId(), request.vendedorId());
        return ResponseEntity.created(URI.create("/api/planoMitigacaos/" + planoMitigacao.getId())).body(mapper.toResponse(planoMitigacao));
    }

    @Operation(summary = "Consultar planoMitigacao por ID", description = "Retorna participantes, itens, preços históricos e total.")
    @GetMapping("/{id}") public PlanoMitigacaoResponse buscar(@PathVariable Long id) { return mapper.toResponse(service.buscarPorId(id)); }

    @Operation(summary = "Pesquisar planoMitigacaos", description = "Filtra por status, participantes e intervalo inclusivo de datas.")
    @GetMapping public PaginaResponse<PlanoMitigacaoResumoResponse> pesquisar(@RequestParam(required = false) StatusPlanoMitigacao status,
            @RequestParam(required = false) Long parteInteressadaId, @RequestParam(required = false) Long vendedorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal,
            @PageableDefault(size = 20, sort = "dataPlanoMitigacao", direction = Sort.Direction.DESC) Pageable pageable) {
        return PaginaResponse.de(service.pesquisar(status, parteInteressadaId, vendedorId, dataInicial, dataFinal, pageable), mapper::toResumo);
    }

    @Operation(summary = "Adicionar item", description = "Captura o preço atual do risco; somente planoMitigacaos abertas aceitam itens.")
    @PostMapping("/{id}/itens") public PlanoMitigacaoResponse adicionarItem(@PathVariable Long id, @Valid @RequestBody ItemPlanoMitigacaoRequest request) {
        return mapper.toResponse(service.adicionarItem(id, request.riscoId(), request.quantidade()));
    }

    @Operation(summary = "Remover item", description = "Remove um item enquanto a planoMitigacao estiver aberta.")
    @DeleteMapping("/{planoMitigacaoId}/itens/{itemId}") public PlanoMitigacaoResponse removerItem(@PathVariable Long planoMitigacaoId, @PathVariable Long itemId) {
        return mapper.toResponse(service.removerItem(planoMitigacaoId, itemId));
    }

    @Operation(summary = "Finalizar planoMitigacao", description = "Valida toda a planoMitigacao e baixa o estoque de todos os itens na mesma transação.")
    @PostMapping("/{id}/finalizacao") public PlanoMitigacaoResponse finalizar(@PathVariable Long id) {
        return mapper.toResponse(service.finalizar(id));
    }

    @Operation(summary = "Cancelar planoMitigacao", description = "Cancela uma planoMitigacao ainda aberta; como não houve baixa, não há estorno de estoque.")
    @PostMapping("/{id}/cancelamento") public PlanoMitigacaoResponse cancelar(@PathVariable Long id) {
        return mapper.toResponse(service.cancelar(id));
    }
}
