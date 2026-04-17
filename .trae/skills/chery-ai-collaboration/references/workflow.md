# Workflow Reference

Distill the collaboration flow from these repository files:

- `../../../../AI协作开发流程指南.md`
- `../../../../AI编程助手.md`

## Stage Order

Follow this order unless the user explicitly scopes the task to a later stage:

Product requirement -> requirement spec -> architecture design -> detailed design -> code and tests

If an upstream document is missing, say so and continue with explicit assumptions.

## Deliverables

| Stage | Input | Output | Naming | Core contents |
| --- | --- | --- | --- | --- |
| Requirement spec, service level | Product requirement | `xxx服务 - 需求规格.md` | Example: `订单服务 - 需求规格.md` | Business objects, feature list, business flow, state changes |
| Requirement spec, module level | Product requirement or service requirement | `xxx模块 - 需求规格.md` | Example: `订单管理模块 - 需求规格.md` | Module functions, business rules, interfaces, scope |
| Architecture design | Requirement spec | `xxx服务 - 架构设计.md` | Example: `订单服务 - 架构设计.md` | Service boundary, dependencies, technology choices, layering, database design, main flow |
| Detailed design | Requirement spec plus architecture design | `xxx模块 - 详细设计.md` | Example: `订单管理模块 - 详细设计.md` | API list, service methods, algorithm flow, E-R, SQL, code file list |
| Test case document | Detailed design plus code | `xxx模块 - 测试用例.md` | Example: `订单管理模块 - 测试用例.md` | Test scenarios, data, expected results, coverage analysis |
| Code generation | Detailed design | Runnable Java code plus tests | Follow module and class naming rules | Controller, Service, Mapper, Entity, DTO, VO, Wrapper, SQL, tests |

## Phase Expectations

### Requirement

- Extract business objects and rules from the product requirement.
- Make process flow and state changes explicit.
- Confirm that the feature list covers the described scope.

### Architecture

- Define service boundaries and upstream or downstream dependencies.
- Choose the technology stack and middleware within project standards.
- Design database tables and indexes.
- Describe cross-module data flow.

### Detailed Design

- Define every API clearly, including input, output, and tenancy scope.
- Describe service methods and important algorithms.
- Include SQL strategy and the code generation file list.
- Keep names aligned with architecture and database design.

### Code Generation

- Generate files from the detailed design file list instead of improvising a new structure.
- Follow Java, database, and API references in this skill.
- Add unit tests together with the implementation.

### Review And Validation

- Review code quality, business correctness, and test completeness.
- Verify performance and security risks when relevant.
- If tests or integration checks cannot be run, say so explicitly.

## Cross-Document Rules

- Update the document version number correctly, such as `V1.0`, `V1.1`, or `V2.0`.
- Append an entry to the document update record whenever a document is modified.
- Keep naming, field definitions, state values, and API semantics consistent across all documents.
- Require manual review at each major stage even if AI drafted the content.

## Missing Source Files Referenced By The Rules

The repository documents mention these files, but they are not present in this snapshot:

- `AI专用微服务工程结构规范.md`
- `开发 - 微服务开发命名规范.md`

Load them before generating code if they exist elsewhere in the workspace. Otherwise, note that they were unavailable and continue with the bundled standards here.
