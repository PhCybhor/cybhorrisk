package com.curso.cybhorrisco.api.dto;

import com.curso.cybhorrisco.domain.StatusPlanoMitigacao;

import java.time.LocalDateTime;

public record PlanoMitigacaoResumoResponse(Long id, Long parteInteressadaId, String parteInteressadaNome,
                                  Long vendedorId, String vendedorNome,
                                  LocalDateTime dataPlanoMitigacao, StatusPlanoMitigacao status) { }
