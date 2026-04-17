---
name: chery-ai-collaboration
description: Follow the Chery AI collaboration workflow and Java microservice standards when Codex needs to create or update requirement specs, architecture documents, detailed design documents, test cases, or Spring Boot and MyBatis-Plus microservice code that must comply with AI协作开发流程指南.md, AI编程助手.md, 编程规范.md, 数据库规范.md, or RESTAPI规约.md.
---

# Chery AI Collaboration

Use this skill to keep Chery project documents, Java code, database design, and REST APIs aligned with the repository standards. Keep `SKILL.md` concise, then load only the reference file that matches the current stage.

## Quick Start

1. Determine the current stage: requirement, architecture, detailed design, test case, code generation, or review.
2. Read [references/workflow.md](references/workflow.md) before producing anything.
3. Load only the detailed references needed for the task:
   - Read [references/code-standards.md](references/code-standards.md) for Java layering, naming, DTO or VO rules, exceptions, tests, and review checks.
   - Read [references/database-standards.md](references/database-standards.md) for schema, field, index, and SQL constraints.
   - Read [references/api-standards.md](references/api-standards.md) for URI, tenant or platform API layout, `@Permission`, and OpenAPI comments.
4. Search the workspace for existing modules, shared utilities, wrappers, mapper XML, and tests before generating new code.
5. Deliver output with a short compliance check and explicitly call out missing upstream documents or assumptions.

## Mandatory Rules

- Treat the repository rule files as the source of truth.
- Preserve the document chain: product requirement -> requirement spec -> architecture -> detailed design -> code and tests.
- Keep cross-document names, field definitions, status values, and API semantics consistent.
- Maintain document version numbers and update records when editing design documents.
- Generate unit tests together with code unless the user explicitly narrows scope.
- Reuse existing utility-engineering classes and workspace implementations before writing new helpers.
- Do not invent framework base classes, utility methods, permission models, or package layouts that should come from shared projects. Search first.
- Read `AI专用微服务工程结构规范.md` and `开发 - 微服务开发命名规范.md` if they exist in the workspace. The source rules reference them, but they are not included in this repository snapshot.

## Working Sequence

1. Confirm the task stage and required output filename.
2. Read only the reference files needed for that stage.
3. Inspect existing workspace code or documents for reuse and naming alignment.
4. Produce or update the deliverable.
5. Run a self-check against workflow, coding, database, and API rules that apply.
6. State any gaps, especially missing upstream documents that were referenced but unavailable.

## Root Sources

Use the bundled references first, then open these repository files when exact wording or deeper examples are needed:

- `../../../AI协作开发流程指南.md`
- `../../../AI编程助手.md`
- `../../../编程规范.md`
- `../../../数据库规范.md`
- `../../../RESTAPI规约.md`
