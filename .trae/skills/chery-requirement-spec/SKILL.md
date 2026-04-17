---
name: chery-requirement-spec
description: Create or update Chery service-level and module-level requirement specification documents (`xxx服务 - 需求规格.md`, `xxx模块 - 需求规格.md`) from product requirements under the AI collaboration flow. Use when Codex needs to extract business objects, feature lists, business rules, business flows, and state changes before architecture or detailed design.
---

# Chery Requirement Spec

Draft requirement specifications that can be handed downstream to architecture or module design without renaming core objects later.

## Read First

- Read `../chery-ai-collaboration/references/workflow.md`.
- Read `../../../AI协作开发流程指南.md`.
- Read `../../../数据库规范.md` if the requirement already defines important business objects or states.

## Choose The Output

- Use `xxx服务 - 需求规格.md` for service-level scope.
- Use `xxx模块 - 需求规格.md` for module-level scope.
- Keep the filename aligned with the Chinese naming pattern from the workflow guide.

## Required Content

- Define business objects and their meanings.
- List functions and business rules in a way that can be traced later.
- Describe the business flow clearly.
- Describe status or lifecycle changes when the domain has states.
- Record assumptions, open questions, and external dependencies when inputs are incomplete.

## Rules

- Keep names stable so architecture and detailed design can reuse them directly.
- Stay at requirement level. Do not jump into Controller, Service, table, or class details unless the requirement explicitly needs them.
- Maintain document versioning and update records.
- If the product requirement is incomplete, state assumptions explicitly instead of hiding gaps.

## Completion Check

- A downstream architect can continue without re-asking the basic scope.
- Core objects, states, and rules are named consistently.
- The filename matches the service-level or module-level requirement pattern.
