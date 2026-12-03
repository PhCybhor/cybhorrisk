package com.curso.cybhorrisco.api.mapper;

import com.curso.cybhorrisco.api.dto.ItemPlanoMitigacaoResponse;
import com.curso.cybhorrisco.api.dto.PlanoMitigacaoResponse;
import com.curso.cybhorrisco.api.dto.PlanoMitigacaoResumoResponse;
import com.curso.cybhorrisco.domain.ItemPlanoMitigacao;
import com.curso.cybhorrisco.domain.PlanoMitigacao;
import org.springframework.stereotype.Component;

@Component
public class PlanoMitigacaoMapper {
    public PlanoMitigacaoResponse toResponse(PlanoMitigacao planoMitigacao) {
        return new PlanoMitigacaoResponse(planoMitigacao.getId(), planoMitigacao.getParteInteressada().getId(), planoMitigacao.getParteInteressada().getPessoa().getNome(),
                planoMitigacao.getVendedor().getId(), planoMitigacao.getVendedor().getPessoa().getNome(), planoMitigacao.getDataPlanoMitigacao(),
                planoMitigacao.getStatus(), planoMitigacao.getItens().stream().map(this::toItemResponse).toList(), planoMitigacao.calcularTotal());
    }

    public PlanoMitigacaoResumoResponse toResumo(PlanoMitigacao planoMitigacao) {
        return new PlanoMitigacaoResumoResponse(planoMitigacao.getId(), planoMitigacao.getParteInteressada().getId(),
                planoMitigacao.getParteInteressada().getPessoa().getNome(), planoMitigacao.getVendedor().getId(),
                planoMitigacao.getVendedor().getPessoa().getNome(), planoMitigacao.getDataPlanoMitigacao(), planoMitigacao.getStatus());
    }

    private ItemPlanoMitigacaoResponse toItemResponse(ItemPlanoMitigacao item) {
        return new ItemPlanoMitigacaoResponse(item.getId(), item.getRisco().getId(), item.getRisco().getDescricao(),
                item.getQuantidade(), item.getImpactoFinanceiro(), item.calcularSubtotal());
    }
}
