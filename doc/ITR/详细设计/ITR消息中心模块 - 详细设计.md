# ITR消息中心模块 - 详细设计说明书

## 1. 文档基础信息

| 项目 | 内容 |
| --- | --- |
| 文档名称 | ITR消息中心模块 - 详细设计说明书 |
| 文档版本 | V1.0 |
| 所属服务 | ITR机器人服务 |
| 模块名称 | ITR消息中心 |
| 编写人 | Codex |
| 编写日期 | 2026-04-23 |
| 审核人 | 待定 |
| 审核状态 | 待审核 |

## 2. 文档更新记录

| 版本号 | 修改日期 | 修改人 | 修改类型 | 修改章节 | 修改描述 | 审核状态 |
| --- | --- | --- | --- | --- | --- | --- |
| V1.0 | 2026-04-23 | Codex | 新增 | 全文 | 基于 ITR 需求规格与架构设计创建初版详细设计 | 待审核 |

## 3. 编写说明

### 3.1 文档定位

- 本文档细化服务级需求规格“9.9 ITR消息中心”。
- 模块负责待办生成、消息列表、消息详情和处置入口，是用户侧统一承接入口。

### 3.2 主要依据

- `doc/ITR/ITR机器人服务 - 需求规格.md` 第 9.9 节
- `doc/ITR/ITR机器人服务 - 架构设计.md` 第 10 节、第 13.1 节
- `doc/specification/RESTAPI规约.md`

### 3.3 强制约束

- 闭环类消息必须生成与工单一一关联的待办。
- 打开消息详情时要更新已读状态和已读时间。
- 消息中心只负责查看和跳转，不负责直接处理业务。
- 门户待办接口失败时不得影响消息记录保留，需补偿重试。

## 4. 模块概述

| 项目 | 内容 |
| --- | --- |
| 模块名称 | ITR消息中心 |
| 所属服务 | ITR机器人服务 |
| 模块定位 | 提供消息列表、详情、待办映射和业务处置入口 |
| 目标用户/角色 | 业务人员、运维人员 |
| 业务边界 | 不做异常判定和消息发送，仅承接展示、阅读和跳转 |

## 5. 业务对象设计

### 5.1 业务对象清单

| 序号 | 业务对象 | 说明 | 映射主表 |
| --- | --- | --- | --- |
| 1 | 待办映射 | 工单与门户待办关联对象 | `itr_todo_rel` |
| 2 | 消息记录视图 | 面向用户展示的消息数据 | `itr_message_record` |

### 5.2 业务对象属性

| 属性名 | 英文名 | 映射表字段 | Java 类型 | 依赖模块/服务 | 依赖业务对象 | 依赖属性 | 规则说明 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 待办映射ID | id | `itr_todo_rel.id` | Long | - | - | - | 主键 |
| 工单ID | ticketId | `itr_todo_rel.ticket_id` | Long | 消息触达中心 | ITR工单 | id | 关联工单 |
| 门户待办ID | portalTodoId | `itr_todo_rel.portal_todo_id` | String | 门户待办中心 | 待办项 | id | 外部待办主键 |
| 待办状态 | todoStatus | `itr_todo_rel.todo_status` | Integer | ITR消息中心 | 待办项 | status | `0-未创建`、`1-已创建`、`2-已完成` |
| 阅读状态 | readStatus | `itr_message_record.read_status` | String | ITR消息中心 | 消息记录 | readStatus | `unread/read` |
| 阅读时间 | readTime | `itr_message_record.read_time` | LocalDateTime | ITR消息中心 | 消息记录 | readTime | 首次阅读写入 |

## 6. 功能与接口映射

| 序号 | 业务功能 | Controller 方法 | 接口路径 | 请求方式 | 说明 |
| --- | --- | --- | --- | --- | --- |
| 1 | 生成待办 | createTodo | `/v1/{organizationId}/inbox/tickets/{ticketId}/todo` | POST | 为闭环工单生成待办 |
| 2 | 消息列表 | listMessages | `/v1/{organizationId}/inbox/messages` | GET | 查询用户消息列表 |
| 3 | 消息详情 | detail | `/v1/{organizationId}/inbox/messages/{id}` | GET | 查看消息详情 |
| 4 | 标记已读 | read | `/v1/{organizationId}/inbox/messages/{id}/read` | POST | 更新已读状态 |

## 7. API 详细设计

### 7.1 Web API 列表

| 序号 | 接口名称 | 接口路径 | 请求方式 | 输入参数类 | 输出参数类 | 权限/租户级别 | 说明 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | createTodo | `/v1/{organizationId}/inbox/tickets/{ticketId}/todo` | POST | `InboxTodoCreateReq` | `R<Boolean>` | 租户级，系统内部权限 | 闭环工单生成待办 |
| 2 | listMessages | `/v1/{organizationId}/inbox/messages` | GET | `InboxMessageQuery` | `R<IPage<InboxMessageVO>>` | 租户级，登录即可 | 查询当前用户消息列表 |
| 3 | detail | `/v1/{organizationId}/inbox/messages/{id}` | GET | 路径参数 `id` | `R<InboxMessageVO>` | 租户级，登录即可 | 查看消息详情 |
| 4 | read | `/v1/{organizationId}/inbox/messages/{id}/read` | POST | 路径参数 `id` | `R<Boolean>` | 租户级，登录即可 | 标记已读 |

### 7.2 输入参数定义

#### 7.2.1 `InboxTodoCreateReq`

| 字段名 | Java 类型 | 必填 | 校验规则 | 说明 | 示例值 |
| --- | --- | --- | --- | --- | --- |
| ticketId | Long | 是 | `>0` | 工单 ID | 70001 |
| portalUrl | String | 是 | URL 格式 | 门户处置跳转地址 | `https://portal/...` |
| todoTitle | String | 是 | 长度 `1-128` | 待办标题 | `生产异常闭环处理` |

#### 7.2.2 `InboxMessageQuery`

| 字段名 | Java 类型 | 必填 | 校验规则 | 说明 | 示例值 |
| --- | --- | --- | --- | --- | --- |
| current | Long | 是 | `>=1` | 页码 | 1 |
| size | Long | 是 | `1-100` | 每页条数 | 20 |
| readStatus | String | 否 | 枚举：`unread/read` | 阅读状态 | `unread` |
| keyword | String | 否 | 长度 `<=64` | 标题关键字 | `异常` |

### 7.3 输出参数定义

#### 7.3.1 `InboxMessageVO`

| 字段名 | Java 类型 | 说明 | 数据来源 |
| --- | --- | --- | --- |
| id | Long | 消息记录 ID | `itr_message_record.id` |
| ticketId | Long | 关联工单 ID | `itr_message_record.ticket_id` |
| title | String | 消息标题 | 消息内容快照解析 |
| summary | String | 消息摘要 | 消息内容快照解析 |
| readStatus | String | 阅读状态 | `itr_message_record.read_status` |
| readTime | LocalDateTime | 阅读时间 | `itr_message_record.read_time` |
| portalTodoId | String | 门户待办 ID | `itr_todo_rel.portal_todo_id` |
| actionUrl | String | 处置跳转链接 | 待办映射或消息快照 |

### 7.4 Feign 接口设计

| 序号 | 方法名 | 请求路径 | 请求方式 | 输入 DTO | 输出 DTO | 使用方 | 说明 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | createPortalTodo | `UShareCustomConstant.FEIGN_PREFIX + /portal/todos` | POST | `PortalTodoCreateReqDTO` | `R<PortalTodoRespDTO>` | ITR消息中心 | 调用门户生成待办 |
| 2 | completePortalTodo | `UShareCustomConstant.FEIGN_PREFIX + /portal/todos/{id}/complete` | POST | 路径参数 `id` | `R<Boolean>` | ITR消息中心 | 业务闭环后同步完成待办 |

## 8. 业务流程与状态设计

### 8.1 业务流程图

```mermaid
flowchart TB
    A[接收消息记录] --> B{是否闭环类任务}
    B -->|否| C[沉淀消息列表]
    B -->|是| D[生成待办映射]
    D --> E[消息中心展示]
    C --> E
    E --> F[用户查看详情]
    F --> G[标记已读并跳转处置]
```

### 8.2 流程步骤说明

| 步骤 | 输入 | 处理逻辑 | 输出 | 异常/回退 |
| --- | --- | --- | --- | --- |
| 1 | 工单与消息记录 | 判断是否闭环类任务 | 待办生成决策 | 非闭环任务跳过待办 |
| 2 | `InboxTodoCreateReq` | 调用门户创建待办并落映射表 | `itr_todo_rel` | 门户失败记录补偿任务 |
| 3 | 消息详情查询 | 首次访问写入已读状态 | `InboxMessageVO` | 更新失败不影响详情返回，但需重试 |

### 8.3 状态流转设计

```mermaid
stateDiagram-v2
    [*] --> 未读
    未读 --> 已读: 查看消息
    已读 --> 处理中: 跳转处置
    处理中 --> 已处理: 提交处理结果
```

| 当前状态 | 目标状态 | 触发操作 | 校验条件 | 操作角色 | 异常提示 |
| --- | --- | --- | --- | --- | --- |
| 未读 | 已读 | 打开消息详情 | 消息属于当前用户可见范围 | 业务人员、运维人员 | 无权查看该消息 |
| 已读 | 处理中 | 跳转处置 | 消息关联闭环工单 | 业务人员、运维人员 | 当前消息无处置入口 |
| 处理中 | 已处理 | 提交处理结果 | 外部业务页返回处理完成 | 业务人员、运维人员 | 待办完成回调失败 |

## 9. 数据库与 SQL 设计

### 9.1 表关系说明

| 表名 | 中文名 | 作用 | 与本模块关系 |
| --- | --- | --- | --- |
| `itr_todo_rel` | 待办关联表 | 存储工单与门户待办映射 | 主表 |
| `itr_message_record` | 消息记录表 | 存储消息列表和阅读状态 | 主表 |
| `itr_ticket` | ITR工单表 | 提供闭环任务上下文 | 关联表 |

### 9.2 E-R 图

```mermaid
erDiagram
    itr_ticket {
        bigint id
    }
    itr_todo_rel {
        bigint id
        bigint ticket_id
    }
    itr_message_record {
        bigint id
        bigint ticket_id
    }
    itr_ticket ||--o{ itr_todo_rel : "ticket_id"
    itr_ticket ||--o{ itr_message_record : "ticket_id"
```

### 9.3 核心 SQL 策略

| 场景 | SQL 类型 | 涉及表 | 条件说明 | 排序/分页 | 备注 |
| --- | --- | --- | --- | --- | --- |
| 创建待办映射 | INSERT | `itr_todo_rel` | 保存工单和门户待办关系 | - | 工单一对一待办 |
| 消息列表查询 | SELECT | `itr_message_record`、`itr_todo_rel` | 按当前用户、阅读状态过滤 | `create_time desc`，分页 | 返回跳转链接 |
| 标记已读 | UPDATE | `itr_message_record` | 首次打开写入已读状态和时间 | - | 幂等更新 |

### 9.4 关键 SQL 示例

```sql
SELECT m.id,
       m.ticket_id,
       m.read_status,
       m.read_time,
       r.portal_todo_id
FROM itr_message_record m
LEFT JOIN itr_todo_rel r ON r.ticket_id = m.ticket_id
WHERE m.is_deleted = 0
  AND m.tenant_id = #{tenantId}
  AND m.receiver_key = #{currentUserKey}
ORDER BY m.create_time DESC
```

## 10. 程序结构设计

### 10.1 类清单

| 类型 | 类名 | 目标路径 | 说明 |
| --- | --- | --- | --- |
| Controller | `InboxController` | `...controller` | 消息中心接口层 |
| Service 接口 | `IInboxService` | `...inbox.service` | 消息中心业务接口 |
| Service 实现 | `InboxServiceImpl` | `...inbox.service.impl` | 消息中心业务实现 |
| Mapper | `InboxMapper` | `...mapper` | 待办和消息数据访问 |
| Entity | `TodoRelEntity` | `...model.entity` | 待办映射实体 |
| Request | `InboxTodoCreateReq` | `...model.request` | 待办生成请求 |
| VO | `InboxMessageVO` | `...model.vo` | 消息展示对象 |
| Query | `InboxMessageQuery` | `...model.query` | 消息查询条件 |
| Result | `InboxMessageResult` | `...model.result` | 列表查询结果 |
| Wrapper | `InboxWrapper` | `...wrapper` | 对象转换 |

### 10.2 Controller 设计

| 方法名 | 路径 | 请求方式 | 输入 | 输出 | 说明 |
| --- | --- | --- | --- | --- | --- |
| createTodo | `/v1/{organizationId}/inbox/tickets/{ticketId}/todo` | POST | `InboxTodoCreateReq` | `R<Boolean>` | 生成待办 |
| listMessages | `/v1/{organizationId}/inbox/messages` | GET | `InboxMessageQuery` | `R<IPage<InboxMessageVO>>` | 查询消息列表 |
| detail | `/v1/{organizationId}/inbox/messages/{id}` | GET | `Long id` | `R<InboxMessageVO>` | 查看消息详情 |
| read | `/v1/{organizationId}/inbox/messages/{id}/read` | POST | `Long id` | `R<Boolean>` | 标记已读 |

### 10.3 Service 设计

| 方法名 | 输入 | 输出 | 事务要求 | 说明 |
| --- | --- | --- | --- | --- |
| createTodo | `InboxTodoCreateReq` | `boolean` | 是 | 生成待办并落映射 |
| pageQueryMessages | `InboxMessageQuery` | `IPage<InboxMessageVO>` | 否 | 查询消息列表 |
| getMessageDetail | `Long id` | `InboxMessageVO` | 是 | 查询详情并写已读 |
| markRead | `Long id` | `boolean` | 是 | 显式标记已读 |

### 10.4 Mapper 设计

| Mapper 方法 | 输入 | 输出 | 对应 SQL 场景 | 说明 |
| --- | --- | --- | --- | --- |
| insertTodoRel | `TodoRelEntity` | `int` | 创建待办映射 | 保存门户待办 ID |
| selectPageByQuery | `InboxMessageQuery` | `IPage<InboxMessageResult>` | 消息列表查询 | 当前用户过滤 |
| updateReadStatus | `Long messageId, LocalDateTime readTime` | `int` | 标记已读 | 幂等更新 |
| selectDetailById | `Long id` | `InboxMessageResult` | 详情查询 | 联表待办映射 |

### 10.5 Wrapper 设计

| 方法名 | 输入 | 输出 | 用途 |
| --- | --- | --- | --- |
| todoReqToEntity | `InboxTodoCreateReq` | `TodoRelEntity` | 待办请求转实体 |
| resultToVo | `InboxMessageResult` | `InboxMessageVO` | 查询结果转 VO |
| entityToVo | `MessageRecordEntity` | `InboxMessageVO` | 消息实体转 VO |

## 11. 异常与校验设计

### 11.1 参数校验

| 参数/字段 | 校验规则 | 校验失败提示 |
| --- | --- | --- |
| ticketId | 必填且大于 0 | 工单 ID 非法 |
| portalUrl | 必填且为合法 URL | 处置地址不合法 |
| id | 必填且大于 0 | 消息 ID 非法 |

### 11.2 业务异常

| 场景 | 异常码 | 异常提示 | 抛出层 |
| --- | --- | --- | --- |
| 工单不存在或非闭环任务 | 404 | 当前工单不支持生成待办 | Service |
| 消息不属于当前用户 | 403 | 无权限查看当前消息 | Service |
| 门户待办创建失败 | 500 | 待办生成失败，请稍后重试 | Service |

## 12. 单元测试设计输入

| 测试对象 | 核心测试点 | 依赖 Mock | 备注 |
| --- | --- | --- | --- |
| Controller | 待办生成、消息查询、详情查看、已读更新 | `IInboxService` | 覆盖当前用户上下文 |
| Service | 闭环任务生成待办、首次阅读更新、无权访问拒绝 | `InboxMapper`、门户待办客户端 | 覆盖幂等更新 |
| Mapper | 列表联表查询、详情查询、已读更新时间写入 | MyBatis-Plus | 校验用户过滤条件 |

## 13. AI 代码生成清单

- [ ] `TodoRelEntity.java`
- [ ] `InboxMessageQuery.java`
- [ ] `InboxMessageResult.java`
- [ ] `InboxTodoCreateReq.java`
- [ ] `InboxMessageVO.java`
- [ ] `IInboxService.java`
- [ ] `InboxServiceImpl.java`
- [ ] `InboxController.java`
- [ ] `InboxMapper.java`
- [ ] `InboxMapper.xml`
- [ ] `InboxWrapper.java`
- [ ] 门户待办客户端及补偿任务类
- [ ] 对应单元测试类

## 14. 风险与待确认事项

| 序号 | 问题/风险 | 影响范围 | 当前假设 | 需要确认人 | 处理方案 |
| --- | --- | --- | --- | --- | --- |
| 1 | 门户待办的完成回调协议未明确 | 已处理状态回写 | 当前按外部业务页回调 ITR 完成待办设计 | 门户负责人、产品经理 | 联调前确认回调协议 |
| 2 | 消息标题与摘要的生成规则未在上游文档中细化 | 列表展示一致性 | 当前按模板渲染结果中的标题区和正文摘要生成 | 产品经理 | 在 UI 联调前补充展示规则 |

## 15. 交付检查清单

- [x] API、数据对象、状态流转与上游需求保持一致
- [x] Controller、Service、Mapper、Wrapper 设计完整
- [x] Query/Result/DTO/VO 命名清晰且适用
- [x] 核心 SQL 策略和表关系明确
- [x] 异常设计、校验设计、事务要求明确
- [x] 代码生成清单完整，包含测试类
- [x] 风险与待确认事项已列出
- [x] 文档更新记录已维护

## 16. 符合性检查

- 已覆盖待办生成、消息列表、消息详情和已读轨迹四类核心能力。
- 已与需求规格 9.9 节及表 `itr_todo_rel`、`itr_message_record` 对齐。
- 已将用户侧与发送侧边界拆清，避免设计交叉。
