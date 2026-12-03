# Cybhor Risk

API didática de **gerenciadora de risco**, desenvolvida no padrão da disciplina de Programação (Spring Boot 2026), a partir do projeto de referência [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026).

## Domínio

- Categoria de risco: classificação dos eventos (tecnológico, operacional, conformidade).
- Risco: evento identificado por código único, com probabilidade e impacto financeiro.
- Área responsável: setor opcional que acompanha o risco.
- Pessoa, parte interessada, analista e plano de mitigação: papéis e fluxos equivalentes a cliente/colaborador/venda.
- Conta de acesso, JWT, refresh token e auditoria de segurança: autenticação e autorização das aulas 12–17.

## Requisitos

- Java 21
- Git
- IntelliJ IDEA (Ultimate é o caminho principal do curso; o Spring Initializr também funciona)
- Docker Desktop, utilizado nas aulas de PostgreSQL e containerização

## Correspondência com o curso

O `suporteos2026` demonstra controle de produtos por grupos. Este projeto mantém a mesma estrutura conceitual, trocando o tema:

```text
GrupoProduto  -> CategoriaRisco
Produto       -> Risco
Fornecedor    -> AreaResponsavel
Cliente       -> ParteInteressada
Colaborador   -> Analista
Venda         -> PlanoMitigacao
```

- [Consultar o tema do projeto](docs/tema-do-projeto.md)

## Executando o projeto

Na primeira execução, copie `.env.example` para `.env`, preencha as senhas dos bancos, gere `JWT_SECRET` e mantenha esse arquivo fora do Git. Em banco vazio, configure o administrador inicial (`INITIAL_ADMIN_*`), execute uma vez com `INITIAL_ADMIN_ENABLED=true` e depois volte a variável para `false`.

Com Docker Desktop:

```powershell
Copy-Item .env.example .env
docker compose up -d
```

O `docker-compose.yml` sobe o PostgreSQL e cria os bancos `cybhorrisco_dev`, `cybhorrisco_test`, `cybhorrisco_diff` e `cybhorrisco_reference`, com o usuário `cybhor_app`. Sem Docker, crie esses bancos manualmente.

No Windows:

```powershell
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

No macOS ou Linux:

```bash
cp .env.example .env
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Com a aplicação iniciada, acesse <http://localhost:8080/api/health>. A resposta esperada é `OK`.

A documentação OpenAPI fica em `/v3/api-docs` e `/swagger-ui.html` (desabilitada no profile `prod`).

## Modelo de domínio

```text
CategoriaRisco 1 ─────── N Risco
AreaResponsavel  1 ─────── N Risco
Pessoa 1 ───── 0..1 ParteInteressada
Pessoa 1 ───── 0..1 Analista
Pessoa 1 ───── 0..1 ContaAcesso 1 ───── N PerfilAcesso
ContaAcesso  1 ─────── N SessaoRefreshToken
login (hash) 1 ───── 0..1 ProtecaoAutenticacao
Conta/evento 1 ─────── N EventoSeguranca
ParteInteressada 1 ── N PlanoMitigacao
Analista 1 ── N PlanoMitigacao
PlanoMitigacao 1 ── N ItemPlanoMitigacao N ── 1 Risco
```

A área responsável de um risco é opcional. `ContaAcesso` mantém credenciais e perfis separados da função profissional do analista. Os IDs de ator e alvo de `EventoSeguranca` são valores históricos, sem FK JPA. As classes estão no pacote `com.curso.cybhorrisco.domain`, mapeadas com JPA. O Liquibase cria e versiona o esquema; o Hibernate apenas o valida. Os profiles `dev`, `test` e `prod` usam PostgreSQL, sem H2.

## API

Após iniciar a aplicação, estão disponíveis:

- `http://localhost:8080/api/categorias-risco`
- `http://localhost:8080/api/areas-responsaveis`
- `http://localhost:8080/api/riscos`
- `http://localhost:8080/api/pessoas`
- `http://localhost:8080/api/parteInteressadas`
- `http://localhost:8080/api/analistaes`
- `http://localhost:8080/api/planoMitigacaos`
- `http://localhost:8080/api/contas-acesso`
- `http://localhost:8080/api/autenticacao`
- `http://localhost:8080/api/auditoria-seguranca` (somente `ADMINISTRADOR`)

As listagens de categorias e riscos devolvem `PaginaResponse` (`conteudo`, `pagina`, `tamanho`, …). Também há `PUT`/`DELETE`, alteração de status e ajuste de probabilidade:

- `PUT /api/riscos/{id}` — altera descrição, impacto, limite, categoria e área (não altera código, probabilidade nem status)
- `PUT /api/riscos/{id}/status` — ativa ou inativa
- `POST /api/riscos/{id}/probabilidade/aumentos` e `.../reducoes` — reavaliação (análogo a entrada/saída de estoque)
- `DELETE /api/categorias-risco/{id}` — `409` se a categoria ainda tiver riscos

### Segurança (aulas 12–17)

Rotas de negócio exigem `Authorization: Bearer <accessToken>`. Públicos: `/api/health`, OpenAPI/Swagger e `POST` em `/api/autenticacao/login`, `/refresh` e `/logout`.

- Login emite JWT HS256 (~30 min) + refresh opaco; a chave vem de `JWT_SECRET`.
- Perfis `OPERADOR` e `ADMINISTRADOR`: criação/gestão de contas, exclusões e auditoria exigem administrador.
- Refresh com rotação de uso único, expiração idle/absoluta e logout local/global.
- Proteção de login com janela de falhas e bloqueio temporário; resposta genérica em falha.
- JaCoCo no `verify`: mínimo 70% de linhas e 40% de branches.

### Exemplo de cadastro de categoria

```json
POST /api/categorias-risco
{
  "nome": "Tecnológico"
}
```

### Exemplo de cadastro de área

```json
POST /api/areas-responsaveis
{
  "nome": "Tecnologia da Informação",
  "sigla": "TI"
}
```

### Exemplo de cadastro de risco

```json
POST /api/riscos
{
  "codigo": "RSK-0001",
  "descricao": "Indisponibilidade do sistema de autenticação",
  "probabilidade": 20.000,
  "impactoFinanceiro": 15000.00,
  "limiteTolerancia": 5000.00,
  "categoriaId": 1,
  "areaId": 1
}
```

A exposição devolvida na resposta é `probabilidade × impactoFinanceiro`.

### Postman

Importe [postman/Cybhor-Risk-API-completa.postman_collection.json](postman/Cybhor-Risk-API-completa.postman_collection.json). A coleção autentica o administrador inicial, cria um `OPERADOR`, demonstra `403`, renova/revoga tokens, cobre cadastros do domínio de risco e consulta a auditoria. A coleção da Aula 07 permanece em [postman/Cybhor-Risk-Aula-07.postman_collection.json](postman/Cybhor-Risk-Aula-07.postman_collection.json) para o laboratório anterior à segurança.

## Executando os testes

Os testes de persistência acessam `cybhorrisco_test` e leem `DB_TEST_PASSWORD` do `.env` local. Os testes unitários e da camada web não dependem de uma porta HTTP aberta.

No Windows:

```powershell
.\mvnw.cmd test
```

No macOS ou Linux:

```bash
./mvnw test
```

Para a suíte com relatório JaCoCo e gates de cobertura:

```bash
./mvnw clean verify
```

O relatório HTML fica em `target/site/jacoco/index.html`.

## Organização das camadas

O projeto segue o recorte das aulas 03 a 17 do curso:

- `domain`: regras de negócio em Java, com JPA
- `repository`: Spring Data JPA
- `application`: serviços transacionais (incluindo autenticação, refresh e auditoria)
- `api`: controllers REST, DTOs, mapeadores e tratamento de erros
- `security` / `config`: Resource Server JWT, filtro de segurança e propriedades
- `db/changelog`: evolução do esquema com Liquibase

## Marcos (tags)

```text
aula-08-crud-paginacao-probabilidade
aula-09-openapi
aula-10-planos-mitigacao
aula-11-concorrencia
aula-12-autenticacao-http-basic
aula-13-jwt
aula-14-autorizacao
aula-15-testes-cobertura
aula-16-refresh-token
aula-17-auditoria-seguranca
```
