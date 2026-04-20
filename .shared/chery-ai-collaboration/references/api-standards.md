# API Standards Reference

提炼自以下仓库文档：

- `../../../doc/specification/RESTAPI规约.md`
- `../../../doc/specification/AI编程助手.md`
- `../../../doc/specification/编程规范.md`

## URI 规则

- 末尾不要加 `/`
- 全部小写
- 不用下划线 `_`，必要时用 `-`
- URI 中不要带文件扩展名
- 路径优先名词，不用动词
- 集合资源优先复数
- 用 HTTP 方法表达 CRUD：`GET`、`POST`、`PUT`、`PATCH`、`DELETE`

## 本项目 Controller 映射规则

- 类级别 `@RequestMapping` 只写模块路径，必要时带版本号，例如 `/v1/users`
- URL 保持简洁，总长度尽量不超过 `30-35` 字符
- URL 不能用 Java 变量或运行时拼接
- 参数通过 `@PathVariable` 与 `@RequestParam` 传递

## 平台级与租户级 API

- 租户级 URI 中要带租户 ID
- 如果带版本段，租户 ID 放在版本段后
- 平台级 URI 不嵌租户 ID，改为参数传递

示例：

- 租户级：`/v1/{organizationId}/users`
- 平台级：`/v1/users?tenantId=...`

命名建议：

- 租户级 Controller：`UserController`
- 平台级 Controller：`UserSiteController`

## `@Permission` 使用要求

对外提供接口时加 `@Permission`，重点关注：

- `code`
- `level`
- `permissionLogin`
- `permissionPublic`
- `permissionWithin`
- `tags`

设计前先判断：

- 哪些接口可以公开访问
- 哪些接口只要登录即可
- 哪些租户查询需要平台级镜像接口

## OpenAPI 注释

- `@Tag`：`模块或菜单 - 说明`
- `@Operation`：`[使用端]-接口说明`
- `@Schema`：与字段业务含义一致

长度建议：

- `@Tag` 约 `30` 字符内
- `@Operation` 约 `50` 字符内
- `@Schema` 约 `30` 字符内

## 常见禁忌

- 不要使用 `/getUserInfo` 这类动词路径
- 不要在 URI 和参数里重复表达同一租户上下文
- 不要通过请求参数透出当前登录用户，而应走 `AuthUtil`
- 不要从 Controller 直接返回 Entity
