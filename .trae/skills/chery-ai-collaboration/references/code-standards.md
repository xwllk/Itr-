# Code Standards Reference

Distill the coding rules from:

- `../../../../AI编程助手.md`
- `../../../../编程规范.md`

Open the repository originals only when you need the exact template or example section.

## Read Order Before Writing Code

1. Read `../../../../AI编程助手.md`.
2. Read `../../../../编程规范.md`.
3. Read `../../../../数据库规范.md` if schema or SQL is involved.
4. Read `../../../../RESTAPI规约.md` if web endpoints are involved.
5. Read these files too if they exist in the workspace:
   - `AI专用微服务工程结构规范.md`
   - `开发 - 微服务开发命名规范.md`

## Technical Baseline

- Spring Boot `3.2.12`
- Java `17+`
- MyBatis-Plus `3.5.8`
- Lombok enabled
- Swagger `3.0`

## Mandatory Reuse

Search for reusable classes in shared tool projects before writing business code. Prefer existing implementations over new helpers.

Important shared classes and conventions:

- Controller base: `UShareController`
- Unified response: `R`
- Current user: `AuthUtil`
- Business exception: `ServiceException`
- Service base: `UShareService`, `UShareServiceImpl`
- Mapper base: `UShareMapper`
- Entity base: `BaseEntity` or `TenantEntity`
- Wrapper base: `BaseEntityWrapper`
- Feign prefix constant: `UShareCustomConstant.FEIGN_PREFIX`

If local source for tool projects is available, search it first. Do not invent methods that should come from those shared classes.

## Layering Rules

### Controller

- Extend `UShareController`.
- Return `R<T>` only.
- Do not manually catch exceptions unless there is a specific project reason.
- Use RESTful endpoints and constant literal paths.
- Read current-user information from `AuthUtil` only.
- Use `XxxReq` style request objects for Controller input.

### Service

- Name interfaces as `I[Feature]Service`.
- Name implementations as `[Feature]ServiceImpl`.
- Extend `UShareService` and `UShareServiceImpl`.
- Add `@Transactional(rollbackFor = Exception.class)` on write operations.
- Keep business rules here, not in Controller or Mapper.

### Mapper

- Extend `UShareMapper`.
- Keep SQL in mapper XML, not hardcoded in Java.
- Place XML under `resources/mapper/<db-type>/`.
- Use `Result` for multi-table query outputs and `Query` for multi-table query conditions when a simple wrapper is not enough.

### Entity

- Name classes as `[TableMeaning]Entity`.
- Map to the table with `@TableName`.
- Extend `TenantEntity` when `tenant_id` exists, otherwise `BaseEntity`.

## Naming Quick Rules

- Methods: verb plus noun, such as `getUserById`, `listUsers`, `pageUsers`, `saveUser`, `updateUser`, `deleteUser`.
- Controller request object: `XxxReq`
- Feign request object: `XxxReqDTO`
- Feign response object: `XxxRespDTO`
- View object: `XxxVO`
- Multi-table output: `XxxResult`
- Multi-table condition: `XxxQuery`
- Wrapper: `XxxWrapper`
- Feign client interface: `I[Feature]Client`
- Feign implementation: `[Feature]ClientImpl`

## Object Rules

- Make DTO, VO, Entity, Result, and Query implement `Serializable` and declare `serialVersionUID`.
- Use VO for web responses. Do not return Entity directly from Controller.
- Do not let VO extend Entity.
- Use Wrapper for Entity, VO, and DTO conversions.
- Use `Result` only for multi-table outputs.
- Use `Query` only for multi-table query inputs.

## Exception And Response Rules

- Use `ServiceException` for business errors with error codes.
- Let global exception handling translate errors.
- Use `R.data(...)` or `R.success()` for success responses.
- Use `R.fail(...)` for failure responses.

## Test Rules

- Generate unit tests with the feature work.
- Cover normal and abnormal paths for Controller, Service, Mapper, and Feign work when they are part of the task.
- Aim for complete coverage of key business flows when practical.

## Pre-Delivery Checklist

- Reuse base classes and shared tool classes correctly.
- Return `R<T>` and avoid returning Entity directly from Controller.
- Read current-user information only from `AuthUtil`.
- Follow RESTful URLs and avoid action verbs in paths.
- Keep DTO, VO, Result, Query, and Wrapper naming consistent.
- Add transactions to Service write methods.
- Keep mapper SQL in XML.
- Include unit tests or explicitly call out why they were not added.

## Useful Deep-Dive Markers In Root Documents

Search these markers in the repository originals when you need a deeper section quickly:

- In `../../../../AI编程助手.md`: `SECTION:CONTROLLER`, `SECTION:SERVICE`, `SECTION:MAPPER`, `SECTION:DTO`, `SECTION:VO`, `SECTION:RESULT`, `SECTION:QUERY`, `SECTION:WRAPPER`, `SECTION:UNIT_TEST`, `SECTION:CHECKLIST`
- In `../../../../编程规范.md`: `SECTION:TOOL_ENGINE`, `SECTION:CONTROLLER`, `SECTION:SERVICE`, `SECTION:MAPPER`, `SECTION:FEIGN`, `SECTION:API`, `SECTION:DTO`, `SECTION:VO`, `SECTION:RESULT`, `SECTION:QUERY`, `SECTION:WRAPPER`, `SECTION:ENTITY`, `SECTION:EXCEPTION`, `SECTION:EXAMPLES`, `SECTION:NAMING`
