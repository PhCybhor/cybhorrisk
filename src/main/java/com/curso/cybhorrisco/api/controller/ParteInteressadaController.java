package com.curso.cybhorrisco.api.controller;

import com.curso.cybhorrisco.api.dto.*;
import com.curso.cybhorrisco.api.mapper.ParteInteressadaMapper;
import com.curso.cybhorrisco.application.ParteInteressadaService;
import com.curso.cybhorrisco.domain.ParteInteressada;
import com.curso.cybhorrisco.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "ParteInteressadas", description = "Papel comercial associado a uma pessoa")
@RestController @RequestMapping("/api/parteInteressadas")
public class ParteInteressadaController {
    private final ParteInteressadaService service; private final ParteInteressadaMapper mapper;
    public ParteInteressadaController(ParteInteressadaService service, ParteInteressadaMapper mapper) { this.service = service; this.mapper = mapper; }

    @Operation(summary = "Cadastrar parteInteressada", description = "Associa o papel ParteInteressada a uma pessoa ativa já cadastrada.")
    @PostMapping public ResponseEntity<ParteInteressadaResponse> cadastrar(@Valid @RequestBody ParteInteressadaRequest request) {
        ParteInteressada parteInteressada = service.cadastrar(request.pessoaId(), request.telefone());
        return ResponseEntity.created(URI.create("/api/parteInteressadas/" + parteInteressada.getId())).body(mapper.toResponse(parteInteressada));
    }
    @Operation(summary = "Consultar parteInteressada por ID")
    @GetMapping("/{id}") public ParteInteressadaResponse buscar(@PathVariable Long id) { return mapper.toResponse(service.buscarPorId(id)); }
    @Operation(summary = "Pesquisar parteInteressadas")
    @GetMapping public PaginaResponse<ParteInteressadaResponse> pesquisar(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf, @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return PaginaResponse.de(service.pesquisar(nome, cpf, status, pageable), mapper::toResponse);
    }
    @Operation(summary = "Alterar parteInteressada", description = "Altera os dados próprios do papel. Nome, e-mail e CPF são alterados em /api/pessoas/{id}.")
    @PutMapping("/{id}") public ParteInteressadaResponse alterar(@PathVariable Long id, @Valid @RequestBody ParteInteressadaAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(id, request.telefone()));
    }
}
