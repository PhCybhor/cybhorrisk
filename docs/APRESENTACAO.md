# Como apresentar — Cybhor Risk

Roteiro curto para defesa/demo alinhado ao curso (Spring Boot 2026 / suporteos2026).

## 1. Abertura (1–2 min)

- Projeto: gerenciadora simplificada de **riscos corporativos**.
- Mesma arquitetura do suporteos2026; só o domínio muda.
- Stack: Java 21, Spring Boot, JPA, Liquibase, PostgreSQL (Docker), JWT + refresh + auditoria.

Mostre [tema-do-projeto.md](tema-do-projeto.md) e a tabela de correspondência.

## 2. Mapa com o curso (obrigatório)

| Aula (referência) | No Cybhor Risk |
|---|---|
| 08 — CRUD / paginação | `CategoriaRisco`, `Risco`, probabilidade ↑↓ |
| 09 — OpenAPI | Swagger em `/swagger-ui.html` |
| 10 — composição / venda | `ParteInteressada`, `Analista`, `PlanoMitigacao` + itens |
| 11 — concorrência | `@Version` / conflitos otimistas |
| 12–13 — auth | login → JWT |
| 14 — autorização | `OPERADOR` vs `ADMINISTRADOR` |
| 15 — cobertura | JaCoCo no `verify` |
| 16 — refresh | rotação + logout |
| 17 — auditoria | `/api/auditoria-seguranca` |

## 3. Antes de ligar a câmera

1. `docker compose up -d` (porta **5432**).
2. `.env` preenchido; **nunca** mostre senhas na tela/slide.
3. IntelliJ → **Cybhor Risk (dev)** → Run.
4. Confirme health `OK` e Swagger.

## 4. Demo ao vivo (ordem sugerida, ~8–10 min)

1. **Swagger** — listar tags e contrato OpenAPI.
2. **Login** admin (`POST /api/autenticacao/login`) → copiar `accessToken`.
3. **Authorize** no Swagger com Bearer.
4. **CRUD domínio**: criar categoria → área → risco; mostrar exposição = probabilidade × impacto.
5. **Aula 10**: pessoa → parte interessada / analista → plano de mitigação com itens.
6. **Autorização**: criar conta `OPERADOR`; mostrar `403` em rota de admin.
7. **Refresh / logout** (Postman ou Swagger).
8. **Auditoria** (admin): eventos de segurança.
9. **pgAdmin** (opcional, 30 s): bancos `cybhorrisco_*`, tabelas Liquibase — sem digitar senha em voz alta.

Alternativa: Collection Runner do Postman. Importação rápida (Import → Link):

https://raw.githubusercontent.com/PhCybhor/cybhorrisk/feature/paridade-aula-08-17/postman/Cybhor-Risk-API-completa.postman_collection.json

## 5. O que abrir no código

| Camada | Pacote / pasta |
|---|---|
| Domínio | `com.curso.cybhorrisco.domain` |
| API | `...api.controller` + DTOs |
| Segurança | `...security` / Resource Server JWT |
| Migração | `src/main/resources/db/changelog` |
| Config | `application-dev.properties` + `.env` |

Frase útil: “Liquibase versiona o esquema; Hibernate só valida.”

## 6. Fechamento

- Domínio próprio, mesmo recorte pedagógico do curso.
- Segredos fora do Git (`.env` / `.gitignore`).
- Tags `aula-08` … `aula-17` marcam a progressão.
