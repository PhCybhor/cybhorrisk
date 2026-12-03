package com.curso.cybhorrisco.api.mapper;

import com.curso.cybhorrisco.api.dto.AnalistaResponse;
import com.curso.cybhorrisco.domain.Analista;
import com.curso.cybhorrisco.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class AnalistaMapper {
    public AnalistaResponse toResponse(Analista analista) {
        Pessoa pessoa = analista.getPessoa();
        return new AnalistaResponse(analista.getId(), pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getCpf(), pessoa.getStatus(), analista.getMatricula(), analista.getFuncao(),
                analista.getDataAdmissao());
    }
}
