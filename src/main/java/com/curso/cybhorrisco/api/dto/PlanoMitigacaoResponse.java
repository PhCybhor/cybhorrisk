package com.curso.cybhorrisco.api.dto;

import com.curso.cybhorrisco.domain.StatusPlanoMitigacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PlanoMitigacaoResponse(Long id, Long parteInteressadaId, String parteInteressadaNome,
                            Long vendedorId, String vendedorNome,
                            LocalDateTime dataPlanoMitigacao, StatusPlanoMitigacao status,
                            List<ItemPlanoMitigacaoResponse> itens, BigDecimal total) { }
