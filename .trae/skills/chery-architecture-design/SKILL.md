---
name: chery-architecture-design
description: Create or update Chery service architecture design documents (`xxx服务 - 架构设计.md`) from requirement specifications. Use when Codex needs to define service boundaries, dependencies, technical choices, layered architecture, database design, and main business flows under the repository standards.
---

# Chery Architecture Design

Draft service architecture documents that turn requirement scope into service boundaries, module decomposition, dependency relations, and database design.

## Read First

- Read `../chery-ai-collaboration/references/workflow.md`.
- Read `../chery-ai-collaboration/references/database-standards.md`.
- Read `../../../AI协作开发流程指南.md`.
- Read `../../../数据库规范.md` and `../../../RESTAPI规约.md` when the service exposes or consumes APIs.
- Read `AI专用微服务工程结构规范.md` if it exists in the workspace.

## Output Contract

- Write `xxx服务 - 架构设计.md`.
- Base the architecture strictly on the requirement specification.
- Keep terminology aligned with upstream documents.

## Required Content

- Define service positioning, scope, and service boundary.
- List upstream and downstream dependencies.
- Describe module decomposition and layered structure.
- Record technical stack and important middleware choices.
- Design database tables, key fields, and indexes at architecture level.
- Describe main business flow and module interaction.

## Rules

- Keep architecture decisions actionable for later detailed design.
- Avoid hand-wavy statements such as "TBD later" when the current stage should decide the boundary.
- Reflect database and API rules from the repository standards.
- Maintain document versioning and update records.
- Call out missing prerequisite requirement details instead of guessing silently.

## Completion Check

- A module designer can continue without redefining service boundaries.
- Dependencies, database direction, and core flows are explicit.
- The filename matches `xxx服务 - 架构设计.md`.
