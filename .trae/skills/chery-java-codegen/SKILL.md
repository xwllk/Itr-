---
name: chery-java-codegen
description: 根据奇瑞项目的详细设计生成或更新 Spring Boot 3.2.12、MyBatis-Plus 3.5.8 微服务代码。用于产出 Controller、Service、Mapper、Entity、DTO、VO、Query、Result、Wrapper、Feign、SQL 与单元测试，并遵守奇瑞仓库中的编码、数据库和 API 规范。
---

# Chery Java Codegen

## 先读

- [code-standards](../../../.shared/chery-ai-collaboration/references/code-standards.md)
- 涉及库表时读 [database-standards](../../../.shared/chery-ai-collaboration/references/database-standards.md)
- 涉及接口时读 [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
- 涉及依赖或技术版本时读 [tech-stack](../../../.shared/chery-ai-collaboration/references/tech-stack.md)
- 先读对应模块的详细设计文档

## 输出要求

- 按详细设计中的代码清单逐项生成文件
- 优先复用 `UShareController`、`R`、`AuthUtil`、`ServiceException`、`UShareService`、`UShareServiceImpl`、`UShareMapper`、`BaseEntity`、`TenantEntity`、`BaseEntityWrapper`
- 遵守 DTO、VO、Query、Result、Wrapper、Feign 命名约定
- SQL 放在 mapper XML
- 默认同步补齐单元测试

## 强制规则

- 先搜索现有实现和 `doc/specification/JAVA开发工具类.md`，不要发明已有工具方法。
- 新增依赖、调整版本或选择组件前，先核对 `doc/tech-stack/back-end.md`。
- Controller 不能直接返回 Entity。
- 当前登录用户不能从请求参数、Header、Cookie、Session 推导，必须走 `AuthUtil`。
- 不要把 SQL 写死在 Java 代码里。
- 详细设计缺失关键行为时，要先指出缺口再做最小假设。

## 完成检查

- 代码结构与详细设计一致。
- 命名、API、数据库、异常与事务规则都满足。
- 单元测试已补齐，或已明确说明未补原因与风险。
