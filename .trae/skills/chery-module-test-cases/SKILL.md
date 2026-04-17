---
name: chery-module-test-cases
description: Create or update Chery module test case documents (`xxx模块 - 测试用例.md`) from detailed design and code. Use when Codex needs to define test scenarios, test data, expected results, abnormal paths, tenant or permission cases, and coverage analysis for a module under the repository standards.
---

# Chery Module Test Cases

Draft module test case documents that trace back to the detailed design and expose both normal and abnormal behavior clearly.

## Read First

- Read `../chery-ai-collaboration/references/workflow.md`.
- Read `../chery-ai-collaboration/references/code-standards.md`.
- Read `../chery-ai-collaboration/references/api-standards.md` when the module exposes web APIs.
- Read the matching detailed design document before writing any test cases.

## Output Contract

- Write `xxx模块 - 测试用例.md`.
- Keep the test case document mapped to the detailed design document for the same module.

## Required Content

- Cover every public API and core service behavior.
- Include positive, negative, boundary, and exception scenarios.
- Include tenant, permission, status-transition, and data-integrity cases when they apply.
- Define test data, preconditions, steps, and expected results clearly.
- Record expected response codes, messages, and key data assertions when relevant.
- Include coverage analysis or explicit uncovered items.

## Rules

- Make the cases executable by engineers or future AI agents without guessing hidden preconditions.
- Keep naming aligned with the detailed design and code.
- Prefer realistic business scenarios over shallow CRUD-only coverage.
- Maintain document versioning and update records.

## Completion Check

- The test case set can verify the module's main success path and critical failure paths.
- Each important API or business rule maps to at least one concrete case.
- The filename matches `xxx模块 - 测试用例.md`.
