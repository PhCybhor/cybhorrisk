package com.curso.cybhorrisco.api.dto;

import com.curso.cybhorrisco.domain.Status;

public record ParteInteressadaResponse(Long id, Long pessoaId, String nome, String email,
                              String cpf, String telefone, Status status) { }
