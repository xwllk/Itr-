---
name: chery-module-detailed-design
description: Create or update Chery module detailed design documents (`xxx模块 - 详细设计.md`) from requirement and architecture documents. Use when Codex needs to define APIs, service methods, algorithms, E-R relationships, SQL strategy, code file lists, and code-generation-ready design details under the repository standards.
---

# Chery Module Detailed Design

Draft module detailed design documents that are specific enough for code generation and test design.

## Read First

- Read `../chery-ai-collaboration/references/workflow.md`.
- Read `../chery-ai-collaboration/references/code-standards.md`.
- Read `../chery-ai-collaboration/references/database-standards.md`.
- Read `../chery-ai-collaboration/references/api-standards.md`.
- Read `../../../AI协作开发流程指南.md`.

## Output Contract

- Write `xxx模块 - 详细设计.md`.
- Base the design on the matching requirement spec and service architecture document.
- Keep names, APIs, and data definitions aligned with upstream documents.

## Required Content

- Define the module API list with input and output semantics.
- Distinguish tenant-level and platform-level APIs when applicable.
- Define Service responsibilities and important method behavior.
- Describe key algorithms, process branches, and exception paths.
- Provide E-R or data relationship explanations.
- Describe SQL strategy, query objects, result objects, and main table access.
- List code files to be generated, including tests.

## Rules

- Make the document code-generation-ready. Avoid leaving critical request, response, field, or flow details undefined.
- Apply the repository naming, DTO or VO, Query or Result, Wrapper, database, and API rules.
- Keep implementation guidance concrete enough for later coding, but do not paste full production code into the design unless the user asks.
- Maintain document versioning and update records.

## Completion Check

- A code generator can produce Controller, Service, Mapper, Entity, DTO, VO, Wrapper, and tests directly from the design.
- API, data, and algorithm sections agree with each other.
- The filename matches `xxx模块 - 详细设计.md`.
