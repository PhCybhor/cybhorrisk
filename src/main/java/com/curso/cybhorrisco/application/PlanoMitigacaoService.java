package com.curso.cybhorrisco.application;

import com.curso.cybhorrisco.domain.ParteInteressada;
import com.curso.cybhorrisco.domain.Analista;
import com.curso.cybhorrisco.domain.FuncaoAnalista;
import com.curso.cybhorrisco.domain.ItemPlanoMitigacao;
import com.curso.cybhorrisco.domain.Risco;
import com.curso.cybhorrisco.domain.Status;
import com.curso.cybhorrisco.domain.StatusPlanoMitigacao;
import com.curso.cybhorrisco.domain.PlanoMitigacao;
import com.curso.cybhorrisco.repository.ParteInteressadaRepository;
import com.curso.cybhorrisco.repository.AnalistaRepository;
import com.curso.cybhorrisco.repository.RiscoRepository;
import com.curso.cybhorrisco.repository.PlanoMitigacaoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class PlanoMitigacaoService {
    private final PlanoMitigacaoRepository repository;
    private final ParteInteressadaRepository parteInteressadaRepository;
    private final AnalistaRepository analistaRepository;
    private final RiscoRepository riscoRepository;
    private final EntityManager entityManager;

    public PlanoMitigacaoService(PlanoMitigacaoRepository repository, ParteInteressadaRepository parteInteressadaRepository,
                        AnalistaRepository analistaRepository, RiscoRepository riscoRepository,
                        EntityManager entityManager) {
        this.repository = repository;
        this.parteInteressadaRepository = parteInteressadaRepository;
        this.analistaRepository = analistaRepository;
        this.riscoRepository = riscoRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public PlanoMitigacao cadastrar(Long parteInteressadaId, Long vendedorId) {
        ParteInteressada parteInteressada = buscarParteInteressada(parteInteressadaId);
        Analista vendedor = buscarVendedor(vendedorId);
        validarParticipantes(parteInteressada, vendedor);
        return repository.save(new PlanoMitigacao(parteInteressada, vendedor, LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public PlanoMitigacao buscarPorId(Long id) { return buscarEntidade(id); }

    @Transactional
    public PlanoMitigacao adicionarItem(Long planoMitigacaoId, Long riscoId, BigDecimal quantidade) {
        PlanoMitigacao planoMitigacao = buscarEntidade(planoMitigacaoId);
        Risco risco = riscoRepository.buscarPorIdComRelacionamentos(riscoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Risco não encontrado"));
        if (risco.getStatus() != Status.ATIVO) throw new IllegalArgumentException("Risco deve estar ativo");
        planoMitigacao.adicionarItem(risco, quantidade);
        return planoMitigacao;
    }

    @Transactional
    public PlanoMitigacao removerItem(Long planoMitigacaoId, Long itemId) {
        PlanoMitigacao planoMitigacao = buscarEntidade(planoMitigacaoId);
        planoMitigacao.removerItem(itemId);
        return planoMitigacao;
    }

    @Transactional
    public PlanoMitigacao finalizar(Long id) {
        PlanoMitigacao planoMitigacao = buscarEntidade(id);
        validarParticipantes(planoMitigacao.getParteInteressada(), planoMitigacao.getVendedor());

        List<ItemPlanoMitigacao> itensOrdenados = planoMitigacao.getItens().stream()
                .sorted(Comparator.comparing(item -> item.getRisco().getId()))
                .toList();

        for (ItemPlanoMitigacao item : itensOrdenados) {
            Risco risco = item.getRisco();
            entityManager.refresh(risco, LockModeType.PESSIMISTIC_WRITE);

            if (risco.getStatus() != Status.ATIVO) {
                throw new IllegalArgumentException("Todos os riscos do plano de mitigação devem estar ativos");
            }
            risco.mitigar(item.getQuantidade());
        }
        planoMitigacao.finalizar();
        return planoMitigacao;
    }

    @Transactional
    public PlanoMitigacao cancelar(Long id) {
        PlanoMitigacao planoMitigacao = buscarEntidade(id);
        planoMitigacao.cancelar();
        return planoMitigacao;
    }

    @Transactional(readOnly = true)
    public Page<PlanoMitigacao> pesquisar(StatusPlanoMitigacao status, Long parteInteressadaId, Long vendedorId,
                                  LocalDate dataInicial, LocalDate dataFinal, Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "dataPlanoMitigacao", "status"));
        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal))
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final");
        Specification<PlanoMitigacao> filtros = (root, query, cb) -> cb.conjunction();
        if (status != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), status));
        if (parteInteressadaId != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("parteInteressada").get("id"), parteInteressadaId));
        if (vendedorId != null) filtros = filtros.and((root, query, cb) -> cb.equal(root.get("vendedor").get("id"), vendedorId));
        if (dataInicial != null) filtros = filtros.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataPlanoMitigacao"), dataInicial.atStartOfDay()));
        if (dataFinal != null) filtros = filtros.and((root, query, cb) -> cb.lessThan(root.get("dataPlanoMitigacao"), dataFinal.plusDays(1).atStartOfDay()));
        return repository.findAll(filtros, pageable);
    }

    private void validarParticipantes(ParteInteressada parteInteressada, Analista vendedor) {
        if (parteInteressada.getPessoa().getStatus() != Status.ATIVO) throw new IllegalArgumentException("ParteInteressada deve estar ativo");
        if (vendedor.getPessoa().getStatus() != Status.ATIVO) throw new IllegalArgumentException("Vendedor deve estar ativo");
        if (vendedor.getFuncao() != FuncaoAnalista.VENDEDOR && vendedor.getFuncao() != FuncaoAnalista.GERENTE)
            throw new IllegalArgumentException("Analista não possui função habilitada para vender");
    }

    private ParteInteressada buscarParteInteressada(Long id) {
        return parteInteressadaRepository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("ParteInteressada não encontrado"));
    }

    private Analista buscarVendedor(Long id) {
        return analistaRepository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Analista não encontrado"));
    }

    private PlanoMitigacao buscarEntidade(Long id) {
        return repository.findOneById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("PlanoMitigacao não encontrada"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> permitidos) {
        pageable.getSort().forEach(o -> {
            if (!permitidos.contains(o.getProperty())) throw new IllegalArgumentException("Campo de ordenação inválido: " + o.getProperty());
        });
    }
}
