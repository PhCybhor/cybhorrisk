# Design: Cybhor Risk — paridade com suporteos2026 até a Aula 17

**Data:** 2026-12-03  
**Repositório alvo:** [PhCybhor/cybhorrisk](https://github.com/PhCybhor/cybhorrisk)  
**Referência:** [jeffersonarpasserini/suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026)  
**Escopo:** evoluir o cybhorrisk do estado atual (~aulas 03–07) até o marco da **aula 17**, de forma **incremental por aula**, preservando o domínio de gerenciadora de risco.

## 1. Objetivo e critérios de sucesso

Alinhar arquitetura, camadas, práticas e capacidades didáticas do cybhorrisk às do suporteos2026 na tag/estado da aula 17, com **equivalentes de domínio** (não copiar Produto/Venda literalmente).

**Sucesso por aula (08–17):**

1. Comportamento equivalente ao da tag correspondente do suporteos (mesmo tipo de endpoint/regra).
2. Domínio expresso em vocabulário Cybhor Risk.
3. Commit + tag Git no estilo do curso: `aula-NN-*`.
4. Suíte de testes daquele marco passando (`./mvnw test`; a partir da 15, `./mvnw clean verify` com JaCoCo).

**Fora de escopo:**

- Frontend.
- Trocar o tema de risco por produtos/OS.
- Copiar o material pedagógico completo (`docs/NNaula`) do suporteos para o cybhorrisk.
- Big-bang a partir do HEAD do suporteos sem marcos intermediários.

## 2. Arquitetura e método de trabalho

**Workspaces locais (sugeridos):**

- `/home/pedro/Desktop/Estudos/cybhorrisk` — código alvo
- `/home/pedro/Desktop/Estudos/suporteos2026-ref` — referência (consulta por tag)

**Camadas (inalteradas em espírito):**

```text
domain → repository → application → api
(+ config / security a partir da aula 12)
```

**Stack:**

- Java 21, Spring Boot 4.0.7
- PostgreSQL + Liquibase (Hibernate apenas valida o schema)
- Profiles `dev`, `test`, `prod` — sem H2
- Pacote base: `com.curso.cybhorrisco`

**Método incremental:** para cada marco `aula-08` … `aula-17`:

1. Consultar a tag correspondente no suporteos (diff vs tag anterior). Quando a tag não existir, usar o material em `docs/NNaula/` do suporteos e o diff entre as tags vizinhas disponíveis.
2. Portar o mesmo salto no cybhorrisk com vocabulário de risco.
3. Rodar testes e corrigir.
4. Commit + tag `aula-NN-*` no cybhorrisk.

**Tags disponíveis no suporteos (referência):** `aula-02` … `aula-04`, depois `aula-09` … `aula-17`. Não há tags `aula-05`–`aula-08` publicadas; a aula 08 será portada a partir de `docs/08aula/08aula.md` e do estado pré-OpenAPI inferido antes de `aula-09-openapi`.

## 3. Vocabulário de domínio

### Já existente (base ≈ aulas 03–07)

| suporteos2026 | Cybhor Risk |
|---|---|
| `GrupoProduto` | `CategoriaRisco` |
| `Produto` | `Risco` |
| `Fornecedor` | `AreaResponsavel` |
| Código de barras | Código do risco |
| Saldo / estoque | Probabilidade (e exposição derivada) |
| Valor unitário | Impacto financeiro |
| Estoque mínimo | Limite de tolerância |
| CNPJ | Sigla da área |

Relacionamentos atuais:

```text
CategoriaRisco 1 ─────── N Risco
AreaResponsavel  1 ─────── N Risco   (área opcional)
```

### Novos (aulas 10+)

| suporteos2026 | Cybhor Risk |
|---|---|
| `Pessoa` | `Pessoa` |
| `Cliente` | `ParteInteressada` |
| `Colaborador` | `Analista` |
| `Venda` | `PlanoMitigacao` |
| `ItemVenda` | `ItemPlanoMitigacao` |
| Baixa de estoque / lock pessimista | Ajuste de exposição/probabilidade + lock em `Risco` |
| `ContaAcesso`, JWT, refresh, auditoria, perfis | Mesmo desenho técnico |

Modelo alvo após aula 10 (+ ContaAcesso a partir da 12):

```text
Pessoa 1 ───── 0..1 ParteInteressada
Pessoa 1 ───── 0..1 Analista
Pessoa 1 ───── 0..1 ContaAcesso 1 ───── N PerfilAcesso

ParteInteressada 1 ─────── N PlanoMitigacao
Analista         1 ─────── N PlanoMitigacao
PlanoMitigacao   1 ─────── N ItemPlanoMitigacao N ─────── 1 Risco
```

Regras estruturais espelhadas do suporteos:

- CPF em `Pessoa`; papéis por **composição**, sem herança.
- `ItemPlanoMitigacao` preserva valores históricos (análogo a preço/quantidade da venda).
- Finalizar plano aplica ajuste **transacional** em `Risco`.
- IDs de ator/alvo em `EventoSeguranca` são históricos, **sem FK JPA**.

## 4. Evolução por aula

### Aula 08 — CRUD completo, filtros e paginação

- Alteração, exclusão, status em categorias, áreas e riscos.
- Filtros, ordenação e paginação alinhados ao padrão do suporteos.
- Movimentação análoga a estoque: **ajuste de probabilidade/exposição (reavaliação)** via serviço de domínio em `Risco` (não endpoint órfão).

### Aula 09 — OpenAPI

- `springdoc` com `/v3/api-docs` e `/v3/api-docs.yaml`.
- Swagger UI em desenvolvimento; desabilitado em `prod`.

### Aula 10 — Pessoas, papéis e planos de mitigação

- Introduzir `Pessoa`, `ParteInteressada`, `Analista`, `PlanoMitigacao`, `ItemPlanoMitigacao`.
- Validação de CPF (e padrões de documento do curso, quando couber).
- Finalização de plano com baixa/ajuste transacional da exposição/probabilidade.

### Aula 11 — Concorrência

- `PESSIMISTIC_WRITE` em `Risco`.
- Planos com vários itens adquirem locks em **ordem de id** do risco.

### Aula 12 — Autenticação HTTP Basic

- `ContaAcesso` vinculada a `Pessoa`, hash BCrypt, HTTP Basic stateless.
- Rotas públicas didáticas: health, docs, bootstrap inicial pessoa/conta.
- Demais rotas autenticadas.

### Aula 13 — JWT

- Login em `/api/autenticacao/login`, access token HS256 (~30 min).
- Resource Server + `Authorization: Bearer`.
- `JWT_SECRET` obrigatório via ambiente.

### Aula 14 — Autorização

- Claims `perfis` → authorities; distinguir `401` e `403`.
- Perfis `OPERADOR` e `ADMINISTRADOR`.
- Gestão de contas e exclusões exigem admin.
- Provisionamento de admin inicial por env (`INITIAL_ADMIN_*`), desligado por padrão após uso.

### Aula 15 — Testes e JaCoCo

- Estratégia de testes alinhada ao curso.
- JaCoCo com piso **70% linhas** e **40% branches** no `verify`.

### Aula 16 — Refresh tokens

- Refresh opaco (só hash), expiração, rotação, reutilização, revogação por família, logout local/global.
- Access token permanece stateless até `exp`.

### Aula 17 — Auditoria e proteção do login

- Janela de falhas + bloqueio temporário persistente.
- Resposta de login genérica (sem enumerar causa).
- `EventoSeguranca` estruturado; consulta paginada de auditoria só para `ADMINISTRADOR`.

## 5. API (estado final após aula 17)

| Área | Endpoints |
|---|---|
| Saúde | `/api/health` |
| Domínio base | `/api/categorias-risco`, `/api/areas-responsaveis`, `/api/riscos` |
| Domínio estendido | `/api/pessoas`, `/api/partes-interessadas`, `/api/analistas`, `/api/planos-mitigacao` |
| Segurança | `/api/autenticacao/*`, `/api/contas-acesso`, `/api/auditoria-seguranca` |

Contratos: DTOs, mappers, Bean Validation, `ApiError` / `ApiExceptionHandler` no padrão do suporteos.

**Postman:** evoluir a coleção Cybhor ao final para cobrir admin → operador → 403 → refresh → auditoria.

## 6. Persistência e configuração

- Novos changelogs Liquibase na sequência didática (`004+`…), nomes no domínio Cybhor (pessoas/partes/planos, contas, refresh, auditoria).
- Bancos e usuário Docker/`.env` permanecem no namespace `cybhorrisco_*` / `cybhor_app`.
- Documentar no README e em `docs/tema-do-projeto.md` o mapeamento atualizado a cada bloco relevante.
- Não versionar `.env`; manter `.env.example` sincronizado (incluindo `JWT_SECRET`, admin inicial, etc., quando entrarem).

## 7. Testes e verificação

- Expandir testes unitários de domínio/application a cada aula.
- Testes de API, segurança e concorrência análogos aos do suporteos, com nomes Cybhor.
- Aula 15+: `./mvnw clean verify` com gates JaCoCo.
- Critério de fechamento de cada aula: testes verdes + tag publicada localmente (push sob demanda do autor).

## 8. Documentação do repositório

- Atualizar `README.md` e `docs/tema-do-projeto.md` com o modelo e a tabela de correspondência à medida que o domínio cresce.
- Não é obrigatório portar `docs/00aula`–`17aula` do suporteos.

## 9. Riscos e decisões explícitas

| Risco | Mitigação |
|---|---|
| “Estoque” do suporteos não é 1:1 com probabilidade | Tratar reavaliação/ajuste de exposição como o análogo pedagógico; documentar no tema |
| Escopo aula 10 grande | Uma tag por aula; não misturar 10+12 no mesmo commit |
| Drift de Security vs referência | Portar a partir das tags do suporteos, não reinventar claims/fluxos |
| Cobertura JaCoCo abaixo do piso | Incluir testes junto com a feature, não no fim |

**Decisões fechadas com o autor:**

- Marco alvo: **aula 17** (opção C).
- Domínio avançado: **equivalentes inventados** (opção 1), não omitir planos nem espelhar Venda literal.
- Método: **incremental por aula** (abordagem A).

## 10. Próximo passo

Após aprovação deste spec pelo autor: invocar o skill **writing-plans** e gerar o plano de implementação em `docs/superpowers/plans/`, com uma tarefa testável por salto de aula (08→17).
