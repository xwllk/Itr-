# 代码交付规则

- 代码任务优先调用 `chery-java-codegen`，审查任务优先调用 `chery-code-review`。
- 生成 Java 微服务代码前，先查共享工具和现有实现，优先复用 `UShareController`、`R`、`AuthUtil`、`ServiceException`、`UShareService`、`UShareMapper`、`BaseEntity`、`TenantEntity`、`BaseEntityWrapper`。
- Controller 不直接返回 Entity；当前登录用户信息只能通过 `AuthUtil` 获取。
- SQL 放在 mapper XML，不要硬编码进 Java。
- 有代码变更时默认补齐单元测试；如果无法补齐，必须明确说明原因。
