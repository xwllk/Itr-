# API Standards Reference

Distill the API rules from:

- `../../../../RESTAPI规约.md`
- `../../../../AI编程助手.md`
- `../../../../编程规范.md`

## URI Rules

- Do not add a trailing slash.
- Use lowercase only.
- Do not use underscores in URI paths. Prefer hyphens when words must be joined inside one segment.
- Do not include file extensions in URI paths.
- Prefer nouns instead of verbs.
- Prefer plural resource names for REST-style collections.
- Use HTTP methods to express CRUD behavior: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`.

## Controller Mapping Rules In This Project

- Put only the module path on class-level `@RequestMapping`, optionally with a version segment such as `/v1/user`.
- Keep paths short and readable. The source rules expect roughly `30-35` characters as an upper bound for a full URL path.
- Do not build URL strings dynamically in Java.
- Use `@PathVariable` and `@RequestParam` for path and query parameters.

## Tenant And Platform API Layout

- Put tenant ID in tenant-level URIs.
- If a version segment exists, place tenant ID after the version segment.
- Do not encode tenant ID in platform-level URIs. Pass tenant ID as a parameter instead.

Examples:

- Tenant-level: `/v1/{organizationId}/users`
- Platform-level: `/v1/users?tenantId=...`

Controller naming:

- Tenant-level controller: `UserController`
- Platform-level controller: `UserSiteController`

## Permission Annotation

Use `@Permission` on external APIs.

Key parameters:

- `code`: permission code, defaulting to method name
- `level`: `ResourceLevel.SITE` or `ResourceLevel.ORGANIZATION`
- `permissionLogin`: login-only access
- `permissionPublic`: public access
- `permissionWithin`: internal-only access
- `tags`: permission tags

Before choosing flags, ask:

- Which APIs can be public?
- Which APIs require only login?
- Which tenant queries also need a platform variant?

## OpenAPI Comment Rules

- Use `模块或菜单 - 说明` for `@Tag`.
- Use `[使用端]-接口说明` for `@Operation`.
- Keep `@Schema` descriptions aligned with database field meaning.

Length guidance from the standards:

- Keep `@Tag` text within about `30` characters.
- Keep `@Operation` text within about `50` characters.
- Keep `@Schema` text within about `30` characters.

## Common Pitfalls

- Do not use action verbs such as `/getUserInfo`.
- Do not duplicate tenant context in both URI and query params unless the design truly needs both.
- Do not expose current-user identity through request parameters when it should come from `AuthUtil`.
- Do not return Entity objects directly from controllers.
