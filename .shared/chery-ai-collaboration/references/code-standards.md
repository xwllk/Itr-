# Code Standards Reference

提炼自以下仓库文档：

- `../../../doc/specification/AI编程助手.md`
- `../../../doc/specification/编程规范.md`
- `../../../doc/specification/JAVA开发工具类.md`
- `../../../doc/specification/开发 - 微服务开发命名规范.md`
- `../../../doc/tech-stack/back-end.md`

只有在需要模板原文、完整示例或精确表述时，再回到源文档。

## 代码生成前必读顺序

1. `../../../doc/specification/AI编程助手.md`
2. `../../../doc/specification/编程规范.md`
3. `../../../doc/specification/JAVA开发工具类.md`
4. 涉及库表或 SQL 时补读 `../../../doc/specification/数据库规范.md`
5. 涉及接口时补读 `../../../doc/specification/RESTAPI规约.md`
6. 涉及依赖版本、框架选型、中间件版本时补读 `../../../doc/tech-stack/back-end.md`

## 技术基线

- Spring Boot `3.2.12`
- Java `17+`
- MyBatis-Plus `3.5.8`
- Lombok 开启
- Swagger `3.0`

## 技术栈版本来源

- 代码规范中的技术基线用于保证最低一致性。
- 依赖版本、框架版本、中间件版本、客户端库版本优先以 `doc/tech-stack/back-end.md` 为准。
- 如果设计文档中需要列出技术栈，优先引用 `doc/tech-stack/back-end.md`，不要手工发明版本号。
- 当 `doc/specification` 示例与 `doc/tech-stack` 有差异时，以 `doc/tech-stack` 中更明确的当前版本为准，并在设计或交付中说明依据。

## 强制复用

先搜索工作区与工具工程已有能力，再决定是否新增实现。优先复用：

- `UShareController`
- `R`
- `AuthUtil`
- `ServiceException`
- `UShareService` / `UShareServiceImpl`
- `UShareMapper`
- `BaseEntity` / `TenantEntity`
- `BaseEntityWrapper`
- `UShareCustomConstant.FEIGN_PREFIX`

如果工作区能打开工具工程源码，先搜现有类、方法、包装器、转换器、常量与工具类，禁止重复造轮子。

## 分层要求

### Controller

- 必须继承 `UShareController`
- 统一返回 `R<T>`
- 不要直接返回 Entity
- 不要在 Controller 层手动吞异常
- 当前登录用户只能通过 `AuthUtil` 获取
- URL 必须为常量字面量，不能运行时拼接

### Service

- 接口命名：`I[功能]Service`
- 实现命名：`[功能]ServiceImpl`
- 继承 `UShareService` 与 `UShareServiceImpl`
- 写操作补 `@Transactional(rollbackFor = Exception.class)`
- 业务规则放在 Service，不放在 Controller 或 Mapper

### Mapper

- 继承 `UShareMapper`
- SQL 放到 mapper XML
- XML 放在 `resources/mapper/<db-type>/`
- 多表查询输出优先用 `XxxResult`
- 多表查询条件优先用 `XxxQuery`

### Entity

- 命名为 `XxxEntity`
- 使用 `@TableName`
- 有 `tenant_id` 时继承 `TenantEntity`，否则继承 `BaseEntity`

## 对象命名

- Controller 请求对象：`XxxReq`
- Feign 请求对象：`XxxReqDTO`
- Feign 响应对象：`XxxRespDTO`
- 视图对象：`XxxVO`
- 多表查询结果：`XxxResult`
- 多表查询条件：`XxxQuery`
- 转换器：`XxxWrapper`
- Feign 接口：`IXxxClient`
- Feign 实现：`XxxClientImpl`

## 对象与转换规则

- DTO、VO、Entity、Result、Query 都实现 `Serializable`
- 声明 `serialVersionUID = 1L`
- Controller 返回 VO，不返回 Entity
- VO 不继承 Entity
- 通过 Wrapper 做 Entity、VO、DTO 转换

## 异常与响应

- 业务异常使用 `ServiceException`
- 成功优先 `R.data(...)`、`R.success()`
- 失败使用 `R.fail(...)`
- 让全局异常处理统一兜底

## 测试要求

- 代码变更默认补齐单元测试
- Controller、Service、Mapper、Feign 的正常与异常路径都要覆盖到
- 无法补测试时必须明确说明原因和风险

## 交付前检查

- 是否正确复用了基类与工具类
- Controller 是否统一返回 `R<T>`
- 是否仅通过 `AuthUtil` 获取登录用户
- SQL 是否都在 XML 中
- DTO、VO、Query、Result、Wrapper 是否命名一致
- 写操作是否补事务
- 是否同步补单元测试
