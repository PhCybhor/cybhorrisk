# Cybhor Risk

API didática de **gerenciadora de risco**, no padrão da disciplina de Programação (Spring Boot 2026), a partir do [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026).

Paridade das aulas **08–17**. Como apresentar: [docs/APRESENTACAO.md](docs/APRESENTACAO.md). Tema: [docs/tema-do-projeto.md](docs/tema-do-projeto.md).

## Correspondência com o curso

```text
GrupoProduto  -> CategoriaRisco
Produto       -> Risco
Fornecedor    -> AreaResponsavel
Cliente       -> ParteInteressada
Colaborador   -> Analista
Venda         -> PlanoMitigacao
```

## Requisitos

- Java 21, Maven Wrapper, Docker, IntelliJ IDEA
- Segredos apenas no `.env` local (não versionado). Modelo: `.env.example`

## Executar

```bash
cp .env.example .env   # se ainda não existir; preencha senhas e JWT_SECRET
docker compose up -d
```

No IntelliJ: Run → **Cybhor Risk (dev)** (profile `dev`).

- Health: http://localhost:8080/api/health
- Swagger: http://localhost:8080/swagger-ui.html
- Postgres: `localhost:5432`, user `cybhor_app`, DB `cybhorrisco_dev` (senha = `DB_DEV_PASSWORD` do `.env`)

Admin inicial: `INITIAL_ADMIN_ENABLED=true` só na primeira subida; depois `false`. Credenciais = variáveis `INITIAL_ADMIN_*` do `.env`.

## API (visão geral)

- `/api/categorias-risco`, `/api/riscos`, `/api/areas-responsaveis`
- `/api/pessoas`, `/api/parteInteressadas`, `/api/analistaes`, `/api/planoMitigacaos`
- `/api/autenticacao`, `/api/contas-acesso`, `/api/auditoria-seguranca`

Negócio exige `Authorization: Bearer <token>` (exceto health, OpenAPI e login/refresh/logout).

## Postman (importação rápida)

No Postman: **Import → Link** e cole a URL do JSON:

https://raw.githubusercontent.com/PhCybhor/cybhorrisk/feature/paridade-aula-08-17/postman/Cybhor-Risk-API-completa.postman_collection.json

Arquivo local: [postman/Cybhor-Risk-API-completa.postman_collection.json](postman/Cybhor-Risk-API-completa.postman_collection.json) (Import → File). Ajuste `adminPassword` para a senha do `.env`.

## Testes

```bash
./mvnw test
./mvnw clean verify
```

## Tags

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
