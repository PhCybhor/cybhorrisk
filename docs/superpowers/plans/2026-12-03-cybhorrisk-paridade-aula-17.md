# Cybhor Risk — paridade Aula 08→17 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Evoluir `cybhorrisk` do estado atual (~aulas 03–07) até paridade pedagógica da **aula 17** do `suporteos2026`, com domínio de risco e tags `aula-NN-*` por marco.

**Architecture:** Port incremental por aula. Em cada marco, usar o suporteos (tag Git ou `docs/NNaula`) como oráculo, adaptar pacote `com.curso.suporteos` → `com.curso.cybhorrisco` e o vocabulário da tabela de mapeamento do spec. Camadas: `domain` → `repository` → `application` → `api` (+ `config`/`security` a partir da 12). Liquibase versiona o schema; Hibernate só valida.

**Tech Stack:** Java 21, Spring Boot 4.0.7, Spring Data JPA, Liquibase 5.0.3, PostgreSQL, springdoc-openapi 3.x (aula 09+), Spring Security + OAuth2 Resource Server (aula 12+), JaCoCo (aula 15+), Maven Wrapper.

**Spec:** `docs/superpowers/specs/2026-12-03-cybhorrisk-paridade-aula-17-design.md`

## Global Constraints

- Pacote base: `com.curso.cybhorrisco` (nunca `com.curso.suporteos` no código alvo).
- Domínio: `CategoriaRisco` / `Risco` / `AreaResponsavel` / `Pessoa` / `ParteInteressada` / `Analista` / `PlanoMitigacao` / `ItemPlanoMitigacao`.
- Mapeamento estoque→risco: `receberEstoque`/`retirarEstoque` → `registrarOcorrencia`/`mitigar` (já existem em `Risco`); endpoints `POST .../probabilidade/aumentos` e `POST .../probabilidade/reducoes` (ou nomes equivalentes documentados no README).
- Sem H2; profiles `dev`/`test`/`prod` com PostgreSQL.
- Não copiar `docs/NNaula` do suporteos; atualizar `README.md` e `docs/tema-do-projeto.md`.
- Workspaces: alvo `/home/pedro/Desktop/Estudos/cybhorrisk`; referência `/home/pedro/Desktop/Estudos/suporteos2026-ref`.
- Após cada task: `./mvnw test` (a partir da Task 8 / aula 15: `./mvnw clean verify`) verde + commit + tag local.
- Git: não alterar `git config`; se commit falhar por identidade, parar e pedir ao usuário.

### Tabela de renomeação (usar em TODAS as tasks)

| suporteos | cybhorrisk |
|---|---|
| `GrupoProduto` | `CategoriaRisco` |
| `Produto` | `Risco` |
| `Fornecedor` | `AreaResponsavel` |
| `grupos-produtos` | `categorias-risco` |
| `produtos` | `riscos` |
| `fornecedores` | `areas-responsaveis` |
| `codigoBarras` | `codigo` |
| `estoque` / `saldo` | `probabilidade` |
| `estoqueMinimo` | `limiteTolerancia` |
| `valorUnitario` | `impactoFinanceiro` |
| `Cliente` | `ParteInteressada` |
| `Colaborador` | `Analista` |
| `Venda` / `ItemVenda` | `PlanoMitigacao` / `ItemPlanoMitigacao` |
| `StatusVenda` | `StatusPlanoMitigacao` |
| `FuncaoColaborador` | `FuncaoAnalista` |
| `clientes` / `colaboradores` / `vendas` | `partes-interessadas` / `analistas` / `planos-mitigacao` |

### Algoritmo de port (repetir em cada task)

1. No repo referência, `git checkout <tag>` (ou ler `docs/NNaula` se não houver tag).
2. Listar arquivos novos/alterados vs tag anterior.
3. Escrever testes Cybhor espelhando os testes do suporteos (pacote/nomes adaptados) — TDD: falhar primeiro.
4. Portar implementação aplicando a tabela de renomeação; preservar regras, HTTP semantics e mensagens de erro equivalentes.
5. Atualizar Liquibase master + `.env.example` / README quando a aula introduzir config.
6. Rodar testes; commit; `git tag aula-NN-<slug>`.

---

### Task 1: Aula 08 — CRUD completo, filtros, paginação e ajuste de probabilidade

**Referência:** `suporteos2026` → `docs/08aula/08aula.md` + código em tag `aula-09-openapi` **excluindo** OpenAPI/swagger (isso é Task 2). Diff útil: controllers/services/DTOs de Grupo/Produto/Fornecedor sem anotações `io.swagger`.

**Files:**
- Create: `src/main/java/com/curso/cybhorrisco/api/dto/PaginaResponse.java`
- Create: `src/main/java/com/curso/cybhorrisco/api/dto/CategoriaRiscoAtualizacaoRequest.java`
- Create: `src/main/java/com/curso/cybhorrisco/api/dto/RiscoAtualizacaoRequest.java`
- Create: `src/main/java/com/curso/cybhorrisco/api/dto/StatusRequest.java`
- Create: `src/main/java/com/curso/cybhorrisco/api/dto/AjusteProbabilidadeRequest.java`
- Create: `src/main/java/com/curso/cybhorrisco/application/RecursoEmUsoException.java`
- Create: `src/main/resources/db/changelog/changes/004-unique-nome-categoria-risco.yaml` (espelho de `004-unique-nome-grupo-produto.yaml`)
- Modify: `db.changelog-master.yaml` (incluir 004)
- Modify: `CategoriaRisco.java`, `Risco.java`, `AreaResponsavel.java` (métodos de alteração faltantes, espelhando Grupo/Produto/Fornecedor)
- Modify: `CategoriaRiscoRepository.java`, `RiscoRepository.java`, `AreaResponsavelRepository.java` — `JpaSpecificationExecutor` + queries de existência/uso
- Modify: `CategoriaRiscoService.java`, `RiscoService.java`, `AreaResponsavelService.java`
- Modify: `CategoriaRiscoController.java`, `RiscoController.java`, `AreaResponsavelController.java`
- Modify: `ApiExceptionHandler.java` — mapear `RecursoEmUsoException` → 409
- Modify: Postman collection + README (listagens passam a `PaginaResponse`)
- Test: expandir `RiscoApiTest`, `RiscoServiceTest`, `RiscoTest`, `CategoriaRiscoTest`; criar testes de API de categoria/área se ausentes

**Interfaces:**
- Consumes: `Risco.registrarOcorrencia(BigDecimal)`, `Risco.mitigar(BigDecimal)`, `ativar()`/`inativar()` já existentes
- Produces:
  - `PaginaResponse.de(Page<S>, Function<S,T>)`
  - `CategoriaRiscoService.alterar(Long id, String nome)`
  - `CategoriaRiscoService.alterarStatus(Long id, Status status)`
  - `CategoriaRiscoService.excluir(Long id)` → 409 se houver riscos
  - `CategoriaRiscoService.pesquisar(String nome, Status status, Pageable pageable): Page<CategoriaRisco>`
  - `RiscoService.alterar(Long id, String descricao, BigDecimal impactoFinanceiro, BigDecimal limiteTolerancia, Long categoriaId, Long areaId)`
  - `RiscoService.alterarStatus(Long id, Status status)`
  - `RiscoService.excluir(Long id)`
  - `RiscoService.pesquisar(String descricao, Status status, Long categoriaId, Long areaId, Boolean acimaLimiteTolerancia, Pageable pageable): Page<Risco>`
  - `RiscoService.registrarOcorrencia` / `mitigar` já parciais — expor via API

**Contrato HTTP alvo:**

| Recurso | Métodos |
|---|---|
| `/api/categorias-risco` | POST, GET `{id}`, GET página, PUT `{id}`, PUT `{id}/status`, DELETE `{id}` |
| `/api/riscos` | POST, GET `{id}`, GET página, PUT `{id}`, PUT `{id}/status`, DELETE `{id}`, POST `{id}/probabilidade/aumentos`, POST `{id}/probabilidade/reducoes` |
| `/api/areas-responsaveis` | espelhar Fornecedor na tag `aula-09` (CRUD + status se o referência tiver; senão manter listagem e adicionar o que o doc 08 exigir para fornecedor) |

- [ ] **Step 1: Extrair oráculo da aula 08**

No referência:

```bash
cd /home/pedro/Desktop/Estudos/suporteos2026-ref
git checkout aula-09-openapi
# Ler docs do clone completo se necessário:
# gh api .../docs/08aula/08aula.md
```

Copiar para o buffer de trabalho as assinaturas de `GrupoProdutoService`, `ProdutoService`, `PaginaResponse`, DTOs de atualização/status/estoque e trechos de Specification.

- [ ] **Step 2: Escrever testes de domínio que falham para alteração de categoria e exclusão com uso**

Em `src/test/java/com/curso/cybhorrisco/domain/CategoriaRiscoTest.java`, adicionar:

```java
@Test
void deveAlterarNome() {
    CategoriaRisco categoria = new CategoriaRisco("Tecnológico");
    categoria.alterarNome("Operacional");
    assertEquals("Operacional", categoria.getNome());
}

@Test
void deveRecusarNomeEmBrancoNaAlteracao() {
    CategoriaRisco categoria = new CategoriaRisco("Tecnológico");
    assertThrows(IllegalArgumentException.class, () -> categoria.alterarNome("  "));
}
```

Em `RiscoTest`, cobrir `alterar` de descrição/impacto/limite e troca de categoria conforme padrão do `Produto` na referência.

- [ ] **Step 3: Rodar testes de domínio e confirmar falha**

```bash
cd /home/pedro/Desktop/Estudos/cybhorrisk
./mvnw -q -Dtest=CategoriaRiscoTest,RiscoTest test
```

Expected: FAIL (métodos ausentes ou asserts quebrados).

- [ ] **Step 4: Implementar métodos de domínio faltantes**

Em `CategoriaRisco`, adicionar `alterarNome(String)` espelhando `GrupoProduto.alterarNome`.  
Em `Risco`, garantir métodos de alteração de campos editáveis (descrição, impacto, limite, categoria, área) **sem** alterar `codigo`, `probabilidade`, `dataIdentificacao` ou `status` pelo PUT genérico — status só via `ativar`/`inativar`; probabilidade só via `registrarOcorrencia`/`mitigar`.

- [ ] **Step 5: Escrever `PaginaResponse` e DTOs**

Criar `PaginaResponse` idêntico ao suporteos (sem dependência swagger se ainda não houver springdoc; pode omitir `@Schema` até Task 2):

```java
public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean primeira,
        boolean ultima) {

    public static <S, T> PaginaResponse<T> de(Page<S> pagina, Function<S, T> conversor) {
        return new PaginaResponse<>(
                pagina.getContent().stream().map(conversor).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast());
    }
}
```

Records de request:

```java
public record CategoriaRiscoAtualizacaoRequest(
        @NotBlank String nome) {}

public record StatusRequest(
        @NotNull Status status) {}

public record AjusteProbabilidadeRequest(
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal valor) {}

public record RiscoAtualizacaoRequest(
        @NotBlank String descricao,
        @NotNull @DecimalMin("0.0") BigDecimal impactoFinanceiro,
        @NotNull @DecimalMin("0.0") BigDecimal limiteTolerancia,
        @NotNull Long categoriaId,
        Long areaId) {}
```

- [ ] **Step 6: Repositories + Liquibase 004**

- Estender repos com `JpaSpecificationExecutor<...>`.
- Em `RiscoRepository`: `existsByCategoriaId`, `existsByAreaResponsavelId`, `findAll(Specification, Pageable)` com `@EntityGraph` se o suporteos usar para evitar lazy.
- Changelog 004: unique case-insensitive em nome de categoria (copiar SQL/padrão de `004-unique-nome-grupo-produto.yaml`).
- Registrar no master YAML.

- [ ] **Step 7: Services + `RecursoEmUsoException`**

Portar lógica de `GrupoProdutoService`/`ProdutoService` (alterar, status, excluir, pesquisar com Specification).  
`excluir` categoria: se `riscoRepository.existsByCategoriaId(id)` → `RecursoEmUsoException`.  
Handler: 409 com corpo `ApiError`.

- [ ] **Step 8: Controllers — quebrar contrato de listagem array → página**

Trocar `listar(): List` por `pesquisar(...): PaginaResponse`.  
Adicionar PUT/DELETE/status e POSTs de probabilidade. Exemplo mínimo para aumentos:

```java
@PostMapping("/{id}/probabilidade/aumentos")
public RiscoResponse aumentarProbabilidade(
        @PathVariable Long id,
        @Valid @RequestBody AjusteProbabilidadeRequest request) {
    return mapper.toResponse(service.registrarOcorrencia(id, request.valor()));
}

@PostMapping("/{id}/probabilidade/reducoes")
public RiscoResponse reduzirProbabilidade(
        @PathVariable Long id,
        @Valid @RequestBody AjusteProbabilidadeRequest request) {
    return mapper.toResponse(service.mitigar(id, request.valor()));
}
```

Garantir `RiscoService.mitigar(Long, BigDecimal)` público (hoje só `registrarOcorrencia` pode estar exposto).

- [ ] **Step 9: Testes de API/serviço espelhando `ProdutoApiTest` / `GrupoProdutoApiTest`**

Adaptar casos: página vazia, filtro por status, PUT idempotente, DELETE 204, DELETE categoria com risco → 409, mitigação com probabilidade insuficiente → 400.

- [ ] **Step 10: Verificar**

```bash
./mvnw test
```

Expected: BUILD SUCCESS.

- [ ] **Step 11: Docs + Postman + commit + tag**

Atualizar README (listagens paginadas; endpoints novos). Atualizar collection Postman. Commit e tag:

```bash
git add -A
git commit -m "$(cat <<'EOF'
Completa CRUD, filtros, paginação e ajuste de probabilidade (aula 08).

EOF
)"
git tag aula-08-crud-paginacao-probabilidade
```

---

### Task 2: Aula 09 — OpenAPI

**Referência:** tag `aula-09-openapi`.

**Files:**
- Create: `src/main/java/com/curso/cybhorrisco/config/OpenApiConfig.java` (port de `com.curso.suporteos.config.OpenApiConfig`)
- Modify: `pom.xml` — dependência `springdoc-openapi-starter-webmvc-ui` **3.1.1** (mesma do suporteos)
- Modify: controllers — anotações `@Tag`, `@Operation`, `@ApiResponses` como na tag
- Modify: DTOs — `@Schema` onde a referência tiver
- Modify: `application-prod.properties` — desabilitar swagger UI em prod (copiar chaves da referência)
- Test: Create `src/test/java/com/curso/cybhorrisco/api/OpenApiDocumentationTest.java` (port de `OpenApiDocumentationTest`)

**Interfaces:**
- Consumes: controllers/DTOs da Task 1
- Produces: `/v3/api-docs`, `/v3/api-docs.yaml`, `/swagger-ui.html` em não-prod

- [ ] **Step 1: Adicionar dependência e config**

Copiar bloco springdoc do `pom.xml` da tag `aula-09-openapi` e portar `OpenApiConfig` trocando título/descrição para “Cybhor Risk”.

- [ ] **Step 2: Teste OpenAPI que falha**

Portar `OpenApiDocumentationTest` esperando paths `/api/riscos`, `/api/categorias-risco`, etc.

- [ ] **Step 3: Anotar controllers/DTOs + properties prod**

- [ ] **Step 4: `./mvnw test` → SUCCESS**

- [ ] **Step 5: Commit + tag `aula-09-openapi`**

---

### Task 3: Aula 10 — Pessoas, partes interessadas, analistas e planos de mitigação

**Referência:** tag `aula-10-vendas` + changelog `005-pessoas-clientes-vendas.yaml`.

**Files (criar, renomeando do suporteos):**
- Domain: `Pessoa`, `ParteInteressada`, `Analista`, `FuncaoAnalista`, `PlanoMitigacao`, `ItemPlanoMitigacao`, `StatusPlanoMitigacao`, `DocumentoFiscal` (CPF/validações — manter; CNPJ só se ainda usado por área — área usa sigla, então CPF validators sim)
- API validation: `CpfValido`, `CpfValidator` (e CNPJ só se necessário)
- Repositories / Services / Controllers / DTOs / Mappers para Pessoa, ParteInteressada, Analista, PlanoMitigacao
- Changelog: `005-pessoas-partes-planos.yaml` (adaptar tabelas/colunas ao domínio)
- Modify: `Risco` se a finalização do plano ajustar probabilidade (espelho da baixa de estoque na venda)
- Tests: port `PessoaTest`, `VendaTest` → `PlanoMitigacaoTest`, `DocumentoFiscalTest`, `VendaServiceTest` → `PlanoMitigacaoServiceTest`, API tests equivalentes

**Interfaces:**
- `PlanoMitigacaoService.finalizar(Long id)` — transacional; para cada item chama `risco.mitigar(...)` (ou regra equivalente documentada: redução de probabilidade proporcional ao item)
- Controllers:
  - `/api/pessoas`
  - `/api/partes-interessadas`
  - `/api/analistas`
  - `/api/planos-mitigacao`

**Regra explícita de negócio (fixar ambiguidade estoque→risco):**  
No suporteos, finalizar venda **retira saldo**. No Cybhor, finalizar `PlanoMitigacao` **reduz probabilidade** de cada `Risco` item (`mitigar`), com valores históricos no item. Quantidade/preço do itemvenda mapeiam para campos do item de plano que a referência usa para calcular a baixa — renomear campos no domínio Cybhor de forma legível (`quantidadeAcao`, `fatorReducao` ou manter a mesma estrutura numérica com nomes de mitigação) e documentar em `tema-do-projeto.md`.

- [ ] **Step 1: Checkout `aula-10-vendas` e listar arquivos novos vs `aula-09-openapi`**

```bash
cd /home/pedro/Desktop/Estudos/suporteos2026-ref
git diff --name-only aula-09-openapi aula-10-vendas
```

- [ ] **Step 2: Escrever testes de domínio `PessoaTest` / `PlanoMitigacaoTest` (falhar)**

- [ ] **Step 3: Domain + DocumentoFiscal/CPF + Liquibase 005**

- [ ] **Step 4: Services/controllers/DTOs/mappers**

- [ ] **Step 5: Testes de serviço/API de finalização de plano**

- [ ] **Step 6: `./mvnw test` → SUCCESS; atualizar tema/README**

- [ ] **Step 7: Commit + tag `aula-10-planos-mitigacao`**

---

### Task 4: Aula 11 — Concorrência (lock pessimista em Risco)

**Referência:** tag `aula-11-concorrencia`.

**Files:**
- Modify: `RiscoRepository` — métodos `findByIdForUpdate` / `@Lock(PESSIMISTIC_WRITE)` como em `ProdutoRepository` na tag
- Modify: `PlanoMitigacaoService` / `RiscoService` — adquirir locks em ordem crescente de `risco.id`
- Test: portar testes de concorrência/venda da tag → planos/riscos

**Interfaces:**
- Produz: finalização de plano e ajustes de probabilidade sob lock pessimista; ordem de lock estável

- [ ] **Step 1: Diff `aula-10-vendas`..`aula-11-concorrencia` e portar locks**

- [ ] **Step 2: Teste de concorrência que falha sem lock (ou valida presença de `@Lock` via comportamento)**

- [ ] **Step 3: Implementar ordenação de ids + lock**

- [ ] **Step 4: `./mvnw test` → SUCCESS**

- [ ] **Step 5: Commit + tag `aula-11-concorrencia`**

---

### Task 5: Aula 12 — ContaAcesso + HTTP Basic

**Referência:** tag `aula-12-autenticacao-http-basic`.

**Files:**
- Create (port): `domain/ContaAcesso`, `PerfilAcesso`, `StatusContaAcesso`, repos, `ContaAcessoService`, `ContaAcessoController`, DTOs/mapper, `SecurityConfig`, `ContaAcessoUserDetailsService`, changelog `006-contas-acesso.yaml`
- Modify: `pom.xml` — `spring-boot-starter-security` + `spring-security-test`
- Modify: demais controllers permanecem; security filter chain define públicos (health, docs, bootstrap pessoa/conta)
- Tests: port security tests da tag

**Interfaces:**
- `ContaAcesso` 0..1 com `Pessoa`
- HTTP Basic stateless; BCrypt

- [ ] **Step 1: Diff tags 11→12; escrever testes de segurança que falham**

- [ ] **Step 2: Domain/changelog/service/controller/security**

- [ ] **Step 3: Ajustar testes existentes com `@WithMockUser` / `httpBasic` conforme referência**

- [ ] **Step 4: `./mvnw test` → SUCCESS; atualizar `.env.example` se necessário**

- [ ] **Step 5: Commit + tag `aula-12-autenticacao-http-basic`**

---

### Task 6: Aula 13 — JWT Bearer

**Referência:** tag `aula-13-jwt`.

**Files:**
- Create/Modify: `AutenticacaoController`, `AutenticacaoService`, `TokenService`, `TokenAcesso`, `JwtConfig`, `JwtProperties`, `SecurityConfig` (Resource Server), DTOs `LoginRequest`/`TokenResponse`
- Modify: `pom.xml` — `spring-boot-starter-oauth2-resource-server`
- Modify: `.env.example` — `JWT_SECRET`
- Tests: port testes JWT da tag

**Interfaces:**
- `POST /api/autenticacao/login` → access token HS256 ~30 min
- Rotas protegidas exigem `Authorization: Bearer`

- [ ] **Step 1: Diff 12→13; testes login/JWT falhando**

- [ ] **Step 2: Implementar emissão/validação JWT e trocar Basic→Bearer**

- [ ] **Step 3: `./mvnw test` → SUCCESS**

- [ ] **Step 4: Commit + tag `aula-13-jwt`**

---

### Task 7: Aula 14 — Autorização e admin inicial

**Referência:** tag `aula-14-autorizacao`.

**Files:**
- Create: `AdministradorInicialProperties`, `AdministradorInicialRunner`, `AdministradorInicialService`
- Modify: `SecurityConfig` — `hasRole`/`hasAuthority` para OPERADOR vs ADMINISTRADOR; 401 vs 403
- Modify: controllers (exclusões, contas) — pre-authorize como na referência
- Modify: `.env.example` — `INITIAL_ADMIN_*`
- Tests: port `ContaAcessoSecurityTest` / admin tests

**Interfaces:**
- Claim `perfis` → authorities
- Admin inicial só com flag env; default desligado após bootstrap

- [ ] **Step 1: Diff 13→14; testes 403/admin falhando**

- [ ] **Step 2: Implementar autorização + provisionamento**

- [ ] **Step 3: `./mvnw test` → SUCCESS**

- [ ] **Step 4: Commit + tag `aula-14-autorizacao`**

---

### Task 8: Aula 15 — Estratégia de testes + JaCoCo

**Referência:** tag `aula-15-testes-cobertura`.

**Files:**
- Modify: `pom.xml` — plugin JaCoCo com `jacoco.minimum.line.coverage=0.70` e `branch=0.40`
- Modify/Create: testes faltantes para atingir pisos (espelhar suíte da tag, adaptada)
- Docs: mencionar `clean verify` e path do relatório no README

**Interfaces:**
- `./mvnw clean verify` falha se cobertura < pisos

- [ ] **Step 1: Portar bloco JaCoCo do pom da tag**

- [ ] **Step 2: Rodar `./mvnw clean verify` e listar gaps**

- [ ] **Step 3: Adicionar testes até passar gates**

- [ ] **Step 4: Commit + tag `aula-15-testes-cobertura`**

---

### Task 9: Aula 16 — Refresh tokens

**Referência:** tag `aula-16-refresh-token`.

**Files:**
- Create: `SessaoRefreshToken`, `MotivoRevogacaoRefreshToken`, repo, `SessaoAutenticacaoService`, `RefreshTokenProperties`, DTOs refresh/logout, changelog `007-sessoes-refresh-token.yaml`
- Modify: `AutenticacaoController`/`AutenticacaoService`/`TokenService` — emitir par access+refresh; rotacionar; revogar família
- Tests: port `CicloTokenApiTest` (ou equivalente na tag)

**Interfaces:**
- Refresh opaco só como hash; rotação one-time; logout local/global
- Access token continua stateless até `exp`

- [ ] **Step 1: Diff 15→16; testes de ciclo de token falhando**

- [ ] **Step 2: Domain + services + endpoints**

- [ ] **Step 3: `./mvnw clean verify` → SUCCESS**

- [ ] **Step 4: Commit + tag `aula-16-refresh-token`**

---

### Task 10: Aula 17 — Proteção de login + auditoria

**Referência:** tag `aula-17-auditoria-seguranca`.

**Files:**
- Create: `ProtecaoAutenticacao`, `EventoSeguranca`, `TipoEventoSeguranca`, repos, `ProtecaoAutenticacaoService`, `AuditoriaSegurancaService`, `AuditoriaSegurancaController`, `ProtecaoAutenticacaoProperties`, changelog `008-auditoria-protecao-autenticacao.yaml`, DTO `EventoSegurancaResponse`
- Modify: fluxo de login para resposta genérica + bloqueio
- Tests: port `ProtecaoAutenticacaoApiTest`, domain tests
- Postman: coleção completa (admin → operador → 403 → refresh → auditoria)
- README: estado final aula 17

**Interfaces:**
- `GET /api/auditoria-seguranca` paginado, só `ADMINISTRADOR`
- Login não distingue conta inexistente / senha / bloqueio

- [ ] **Step 1: Diff 16→17; testes de proteção/auditoria falhando**

- [ ] **Step 2: Implementar proteção + eventos + consulta admin**

- [ ] **Step 3: Atualizar Postman + README + tema**

- [ ] **Step 4: `./mvnw clean verify` → SUCCESS**

- [ ] **Step 5: Commit + tag `aula-17-auditoria-seguranca`**

- [ ] **Step 6: Verificação final**

```bash
cd /home/pedro/Desktop/Estudos/cybhorrisk
git tag --list 'aula-*'
./mvnw clean verify
```

Expected: tags `aula-08` … `aula-17` presentes; BUILD SUCCESS com JaCoCo.

---

## Self-review do plano (cobertura do spec)

| Requisito do spec | Task |
|---|---|
| Aula 08 CRUD/filtros/paginação/ajuste | Task 1 |
| Aula 09 OpenAPI | Task 2 |
| Aula 10 Pessoa/Parte/Analista/Plano | Task 3 |
| Aula 11 locks | Task 4 |
| Aulas 12–17 segurança/JWT/authz/JaCoCo/refresh/auditoria | Tasks 5–10 |
| Vocabulário de domínio | Global Constraints + tabela |
| Tags por aula | Step final de cada task |
| Não copiar docs/NNaula | Global Constraints |
| Postman final | Task 10 |

**Nota de escopo:** um único plano encadeado (aulas dependem uma da outra). Executar **em ordem** Task 1→10; não paralelizar.
