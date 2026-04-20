# Database Standards Reference

提炼自以下仓库文档：

- `../../../doc/specification/数据库规范.md`
- `../../../doc/specification/编程规范.md`

## 基本原则

- 表结构要清晰、可维护，并兼顾性能
- 统一字符集与排序规则
- 表注释、字段注释使用中文
- 名称使用有业务语义的英文，不用拼音和模糊缩写

## 表命名

- 推荐 `[domain]_[table]`
- 全小写，必要时以下划线分词
- 长度控制在 `30` 字符内
- 补中文表注释

## 字段命名

- 全小写英文 + 下划线
- 长度控制在 `30` 字符内
- 外键统一 `*_id`
- 时间统一 `*_time`
- 日期统一 `*_date`
- 同义字段跨表保持同名
- 枚举、布尔值在注释中写清取值含义

## 数据类型

- 字符串优先 `VARCHAR`
- 布尔语义优先 `TINYINT(1)` / `SMALLINT(1)`
- 金额优先分为单位的整数，不用浮点
- 时间优先 `DATETIME` / `TIMESTAMP`
- 固定值字符串使用英文小写，不用中文值

## 索引命名

- 使用大写字母、数字、下划线
- 长度控制在 `30` 字符内
- 主键 `PK_`
- 唯一索引 `UNI_`
- 普通索引 `IND_`

## SQL 规范

- SQL 关键字大写，表名字段名小写
- 查询禁止 `SELECT *`
- 多表查询字段加表别名
- 方言 SQL 放 mapper XML，不放 Java 代码

## 通用基础字段

除非有明确例外，每张表至少评估这些字段：

- `id`
- `create_user`
- `create_dept`
- `create_time`
- `update_user`
- `update_time`
- `status`
- `is_deleted`
- `version`

多租户表额外考虑 `tenant_id`。

## 脚本管理

数据库脚本必须随项目管理，禁止私下流转。

推荐目录：

- `db/`
- `resources/db/migration/`

基础脚本建议至少包含：

- `1create-table.sql`
- `2init-data.sql`
- `README.md`

后续每次结构变更新增编号脚本，并同步更新 `README.md`。
