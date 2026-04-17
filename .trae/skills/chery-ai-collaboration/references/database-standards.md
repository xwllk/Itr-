# Database Standards Reference

Distill the database rules from:

- `../../../../数据库规范.md`
- `../../../../编程规范.md`

## Core Principles

- Prefer clear, maintainable schema design with performance awareness.
- Use UTF-8 consistently.
- Add Chinese comments for tables and fields.
- Keep naming semantic and in English. Do not use Chinese pinyin or unclear abbreviations.

## Database Naming

- Use letters and digits only and do not start with a digit.
- Separate words with underscores when needed.

## Table Naming

- Prefer `[domain]_[table]`, such as `mall_setting`.
- Keep table names lowercase, singular, and underscore-separated.
- Keep the length within `30` characters.
- Add a Chinese table comment.

## Column Naming

- Use lowercase English words with underscores.
- Keep the length within `30` characters.
- Use `_id` for foreign keys, such as `user_id`.
- Use `_time` for time fields, such as `create_time`.
- Use `_date` for date fields, such as `biz_date`.
- Use the same field name for the same meaning across tables.
- Add Chinese comments for every field.
- Explain enum or boolean values in comments, such as `0:启用，1:停用`.

## Data Types And Values

- Prefer `VARCHAR` for strings and avoid arbitrary oversized lengths.
- Use `SMALLINT(1)` or `TINYINT(1)` instead of native boolean types.
- Prefer integer or bigint for fixed-value fields and identifiers.
- Prefer `DATETIME` or `TIMESTAMP` for date-time values.
- Store money in cents by using integer or bigint. Do not use floating-point money fields.
- Use lowercase English words for fixed-value strings, not Chinese.

## Index Naming

- Use uppercase letters, digits, and underscores.
- Keep the length within `30` characters.
- Use prefix + table + fields.
- Use `PK_` for primary keys, `UNI_` for unique indexes, and `IND_` for normal indexes when applicable.

## SQL Rules

- Write SQL keywords in uppercase and table or column names in lowercase.
- Do not use `*` in queries.
- Prefix selected columns with table aliases in multi-table SQL.
- Keep DB-specific SQL in mapper XML instead of Java code.

## Required Base Fields

Include these fields in every table unless a justified exception exists:

- `id`
- `create_user`
- `create_dept`
- `create_time`
- `update_user`
- `update_time`
- `status`
- `is_deleted`
- `version`

Add `tenant_id` when the table participates in multi-tenant isolation.

## Script Placement

Keep database scripts inside the project, not in private transfers.

Recommended locations:

- `db/`
- `resources/db/migration/`

Expected baseline files:

- `1create-table.sql`
- `2init-data.sql`
- `README.md`

Add a numbered change script for each later schema update and update `README.md`.
