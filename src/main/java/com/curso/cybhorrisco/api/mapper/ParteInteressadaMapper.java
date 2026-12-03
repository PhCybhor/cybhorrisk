package com.curso.cybhorrisco.api.mapper;

import com.curso.cybhorrisco.api.dto.ParteInteressadaResponse;
import com.curso.cybhorrisco.domain.ParteInteressada;
import com.curso.cybhorrisco.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class ParteInteressadaMapper {
    public ParteInteressadaResponse toResponse(ParteInteressada parteInteressada) {
        Pessoa pessoa = parteInteressada.getPessoa();
        return new ParteInteressadaResponse(parteInteressada.getId(), pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getCpf(), parteInteressada.getTelefone(), pessoa.getStatus());
    }
}
