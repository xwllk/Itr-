# 代码交付规则

- 代码生成任务优先启用 `chery-java-codegen`，代码审查任务优先启用 `chery-code-review`。
- 生成 Java 微服务代码前，先搜索可复用的工具类、基类、已有实现和 `doc/specification/JAVA开发工具类.md` 中沉淀的能力。
- 优先复用 `UShareController`、`R`、`AuthUtil`、`ServiceException`、`UShareService`、`UShareServiceImpl`、`UShareMapper`、`BaseEntity`、`TenantEntity`、`BaseEntityWrapper`。
- Controller 不直接返回 Entity；当前登录用户只能通过 `AuthUtil` 获取。
- SQL 放在 mapper XML，不要硬编码进 Java。
- 有代码改动时默认补齐单元测试；若无法补齐，必须明确说明原因与风险。
