package com.curso.cybhorrisco.api.dto;

import java.math.BigDecimal;

public record ItemPlanoMitigacaoResponse(Long id, Long riscoId, String riscoDescricao,
                                BigDecimal quantidade, BigDecimal impactoFinanceiro,
                                BigDecimal subtotal) { }
