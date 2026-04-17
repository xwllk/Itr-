---
name: chery-code-review
description: Review Chery Java microservice code and related design artifacts against the collaboration flow and repository standards. Use when Codex needs to find compliance issues, behavioral regressions, missing tests, API or database rule violations, and release-readiness risks before delivery.
---

# Chery Code Review

Review Chery project outputs with a bug-first and regression-first mindset, using the repository workflow and standards as the review baseline.

## Read First

- Read `../chery-ai-collaboration/references/code-standards.md`.
- Read `../chery-ai-collaboration/references/database-standards.md` if tables, entities, or SQL changed.
- Read `../chery-ai-collaboration/references/api-standards.md` if APIs changed.
- Read the matching requirement, architecture, detailed design, and test case docs when they exist.

## Review Priorities

- Find logic bugs, rule violations, behavioral regressions, and risky assumptions first.
- Check whether generated code still matches the detailed design and naming model.
- Check missing or weak tests.
- Check tenant, permission, status-transition, and data-integrity risks.
- Check API and database compliance against the repository rules.

## Reporting Rules

- Present findings first, ordered by severity.
- Cite concrete file and line references when possible.
- Keep summaries short and secondary to findings.
- State explicitly when no findings are discovered and call out residual risk or coverage gaps.

## Completion Check

- The review output identifies the highest-risk issues first.
- The review makes clear whether the change is ready, risky, or blocked.
- Missing tests or unclear assumptions are called out directly.
