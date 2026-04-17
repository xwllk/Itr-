---
name: chery-java-codegen
description: Generate or update Chery Spring Boot 3.2.12 and MyBatis-Plus 3.5.8 microservice code from detailed design. Use when Codex needs to produce Controller, Service, Mapper, Entity, DTO, VO, Query, Result, Wrapper, Feign, SQL, and unit tests that must follow AI编程助手.md, 编程规范.md, 数据库规范.md, and RESTAPI规约.md.
---

# Chery Java Codegen

Generate Chery microservice code that matches the design documents and the repository's Java, database, and API rules.

## Read First

- Read `../chery-ai-collaboration/references/code-standards.md`.
- Read `../chery-ai-collaboration/references/database-standards.md` when schema or SQL is involved.
- Read `../chery-ai-collaboration/references/api-standards.md` when web APIs or Feign APIs are involved.
- Read the matching detailed design document before generating code.
- Search the workspace and shared tool projects for reusable base classes and utilities first.

## Required Output

- Generate files listed by the detailed design.
- Reuse `UShareController`, `R`, `AuthUtil`, `ServiceException`, `UShareService`, `UShareServiceImpl`, `UShareMapper`, `BaseEntity`, `TenantEntity`, and `BaseEntityWrapper` where applicable.
- Follow DTO, VO, Query, Result, Wrapper, and Feign naming rules.
- Keep SQL in mapper XML.
- Add unit tests together with the implementation.

## Rules

- Do not invent existing shared-tool methods without searching first.
- Do not return Entity directly from controllers.
- Do not read current-user identity from request parameters or headers when `AuthUtil` should supply it.
- Do not hardcode database SQL into Java classes.
- Call out missing design inputs before guessing critical behavior.

## Completion Check

- Code structure matches the detailed design.
- API, database, naming, and exception rules are satisfied.
- Unit tests are included or explicitly justified if omitted.
