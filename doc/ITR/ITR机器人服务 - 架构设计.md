# ITR机器人服务 - 架构设计说明书

## 1. 文档基础信息

| 项目 | 内容 |
| --- | --- |
| 文档名称 | ITR机器人服务 - 架构设计说明书 |
| 文档版本 | V1.3 |
| 服务英文名 | itr-robot |
| 服务中文名 | ITR机器人服务 |
| 编写人 | Codex |
| 编写日期 | 2026-04-22 |
| 审核人 | 待补充 |
| 审核状态 | 待审核 |

## 2. 文档更新记录

| 版本号 | 修改日期 | 修改人 | 修改类型 | 修改章节 | 修改描述 | 审核状态 |
| --- | --- | --- | --- | --- | --- | --- |
| V1.0 | 2026-04-22 | Codex | 新增 | 全文 | 结合 `doc/ITR` 下 PRD、需求列表、功能说明、流程图及服务级需求规格初始生成架构设计 | 待审核 |
| V1.1 | 2026-04-23 | Codex | 修改 | 4-15 | 补充数据监控引擎模块及其架构设计 | 待审核 |
| V1.2 | 2026-04-23 | Codex | 修改 | 10、13.1 | 调整数据集管理架构口径：DB 类型通过 SQL 抽样，API/BI 类型直连引用，移除字段/过滤/转换加工设计 | 待审核 |
| V1.3 | 2026-04-24 | Codex | 修改 | 10、13.2 | 明确定时任务调度配置采用 cron 表达式存储与解析 | 待审核 |

## 3. 编写说明

### 3.1 文档定位

- 本文档用于把 ITR 机器人服务需求规格转化为可执行的服务架构设计。
- 本文档是模块详细设计、数据库脚本设计和代码落地的上游输入。
- 架构方案坚持“单一微服务承载 + 内部分域模块化”原则，避免在需求边界未完全稳定前过早拆分多个独立微服务。

### 3.2 主要依据

- `doc/ITR/ITR机器人服务 - 需求规格.md`
- `doc/ITR/PRD.md`
- `doc/ITR/需求列表.md`
- `doc/ITR/功能说明.md`
- `doc/ITR/流程图.md`
- `doc/specification/数据库规范.md`
- `doc/specification/RESTAPI规约.md`
- `doc/specification/AI编程助手.md`
- `doc/specification/开发 - 微服务开发命名规范.md`
- `doc/tech-stack/back-end.md`
- `doc/tech-stack/fore-end.md`

### 3.3 强制约束

- 服务命名遵循 `chery-dmp-itr-robot`。
- 架构决策必须写清原因、范围和约束，不写“后续再定”的空结论。
- 服务边界、模块边界、依赖关系、核心表方向与上游需求规格保持一致。
- 技术栈版本优先以 `doc/tech-stack` 为准。
- 每次修改文档后，必须维护“文档更新记录”。

## 4. 服务基本信息

| 项目 | 内容 |
| --- | --- |
| 服务英文名 | `itr-robot` |
| 服务中文名 | `ITR机器人服务` |
| 完整服务名 | `chery-dmp-itr-robot` |
| 服务定位 | 面向数据运营与智能任务响应场景的配置化任务编排、数据监控、异常检测、多渠道触达、闭环跟踪与智能问数服务 |
| 部署形态 | 微服务 |
| 主要职责 | 统一承载数据接入、模板配置、任务编排、调度执行、数据监控、异常检测、消息触达、消息承接、监控分析和智能问数能力 |

## 5. 服务边界与职责

### 5.1 服务边界

| 类型 | 内容 |
| --- | --- |
| 本服务负责 | 数据源联通性接入、数据集定义、推送渠道配置、内容模板管理、推送任务管理、任务调度、数据监控、异常检测、工单与消息生成、多渠道触达、待办承接、自动闭环、任务监控分析、智能问数 |
| 本服务不负责 | 数据资产底座建设、BI 指标建模、第三方消息渠道底层实现、门户消息中心底层平台能力、业务部门实际处置动作执行 |
| 核心输入 | 数据资产数据源、BI/FinBI 指标与报表、业务系统 API/数据库/MQ 事件、组织与权限信息、第三方渠道参数 |
| 核心输出 | 任务配置、数据监控结果、异常工单、消息推送、待办记录、监控分析结果、问数结果与导出文件 |

### 5.2 服务职责拆解

| 序号 | 职责域 | 职责说明 | 对应模块 |
| --- | --- | --- | --- |
| 1 | 数据接入域 | 接入和校验数据源，定义标准化数据集 | 数据源管理、数据集管理 |
| 2 | 消息编排域 | 定义消息呈现方式和任务触发配置 | 内容模板管理、推送任务管理 |
| 3 | 触达配置域 | 维护飞书、邮件、短信、门户等渠道能力 | 推送渠道管理 |
| 4 | 执行控制域 | 按调度或事件触发拉起任务执行 | 任务调度引擎 |
| 5 | 数据监控域 | 基于规则、统计和 ML 能力对数据进行持续巡检和结果沉淀 | 数据监控引擎 |
| 6 | 异常识别域 | 对监控结果和执行结果进行归因、分级并形成异常事件 | 异常检测引擎 |
| 7 | 消息发送域 | 生成工单、推送消息、催办升级和闭环通知 | 消息触达中心 |
| 8 | 用户承接域 | 提供消息列表、待办承接和处置入口 | ITR消息中心 |
| 9 | 运营分析域 | 展示任务执行结果、异常趋势和运行指标 | 任务监控分析 |
| 10 | 智能交互域 | 提供自然语言问数、历史复用和结果导出 | 智能问数 |

## 6. 依赖关系设计

### 6.1 上下游依赖

| 类型 | 中文名 | 英文名 | 调用方式 | 业务用途 | 可靠性要求 |
| --- | --- | --- | --- | --- | --- |
| 上游服务 | 数据资产/数据源管理平台 | `data-asset` | API / DB 元数据同步 | 获取可用数据源和权限信息 | 高可用，失败可重试 |
| 上游服务 | BI/FinBI 指标报表平台 | `finbi` | API / 嵌入 URL | 模板报表取数、智能问数 | 高可用，查询超时需降级 |
| 上游服务 | 组织权限平台 | `org-auth` | API / Feign | 获取用户、组织、角色、数据权限 | 强一致，登录态依赖明确 |
| 上游服务 | 外部业务系统 | `biz-systems` | API / MQ / DB | 提供事件触发、业务状态和处理结果 | 至少一次投递，需幂等 |
| 下游服务 | 门户消息中心/待办中心 | `portal-center` | API | 生成待办和沉淀消息列表 | 失败需补偿重试 |
| 第三方系统 | 飞书 | `feishu` | API / Webhook | 消息与卡片推送 | 失败需重试与告警 |
| 第三方系统 | 邮件平台 | `mail-gateway` | SMTP / API | 邮件通知 | 失败需重试 |
| 第三方系统 | 短信平台 | `sms-gateway` | API | 短信告警通知 | 失败需重试 |
| 第三方系统 | 门户工作台 | `portal-workbench` | API | 门户消息触达与跳转 | 失败需补偿 |
| 平台能力 | Kafka | `kafka` | MQ | 事件驱动触发、异步解耦、分析沉淀 | 至少一次投递 |
| 平台能力 | XXL-JOB | `xxl-job` | Job | 定时调度任务触发 | 失败可补跑 |

### 6.2 依赖关系图

```mermaid
graph TB
    A[数据资产/数据源平台]
    B[BI/FinBI]
    C[组织权限平台]
    D[业务系统/API/MQ]
    E[chery-dmp-itr-robot]
    F[门户消息中心/待办中心]
    G[飞书/邮件/短信/门户]
    H[(MySQL)]
    I[(Redis)]
    J[Kafka]
    K[XXL-JOB]
    L[(MinIO)]

    A --> E
    B --> E
    C --> E
    D --> E
    K --> E
    E --> F
    E --> G
    E --> H
    E --> I
    E --> J
    E --> L
```

## 7. 技术选型

### 7.1 基础技术栈

技术版本依据 `doc/tech-stack/back-end.md` 与 `doc/tech-stack/fore-end.md`，其中后端服务按后端技术栈选型，涉及管理端和门户端协同能力时引用前端技术栈。

| 类别 | 选型 | 版本 | 用途 |
| --- | --- | --- | --- |
| Java | OpenJDK | 17 | 开发语言与运行时 |
| 应用框架 | Spring Boot | 3.2.12 | 应用基础框架 |
| 微服务框架 | Spring Cloud | 2023.0.3 | 服务治理与配置接入 |
| 微服务扩展 | Spring Cloud Alibaba | 2023.0.1.2 | Nacos 等生态集成 |
| ORM | MyBatis-Plus | 3.5.8 | 数据访问 |
| 持久层 | MyBatis | 3.5.16 | Mapper 与 XML SQL 管理 |
| API 文档 | Knife4j | 4.5.0 | 接口文档与调试 |
| 前端协同 | Vue | 3.5.13 | 管理端/门户前端技术基线 |
| 前端构建 | Vite | 5.4.19 | 管理端构建链路 |

### 7.2 中间件选型

| 中间件 | 选型 | 版本 | 用途 | 备注 |
| --- | --- | --- | --- | --- |
| 注册配置中心 | Nacos | 2.4.3 | 服务注册、配置管理 | 文档存在 2.3.0 示例，按 `tech-stack` 明确版本取 2.4.3 |
| 数据库 | MySQL | 8.x | 核心业务数据存储 | 具体小版本随环境确认 |
| 缓存 | Redis | 5.0.x | 任务幂等、分布式锁、热点缓存、限流 | 用于防重与状态缓存 |
| 消息队列 | Kafka | 3.6.2 | 事件驱动触发、异步解耦、监控明细沉淀 | 优先承载事件流转 |
| 调度中心 | XXL-JOB | 2.1.2 | 定时任务调度和补跑 | 承载周期性巡检与报表推送 |
| 对象存储 | MinIO | RELEASE.2023-09-23T03-47-50Z | 模板素材、导出文件、附件 | 用于文件类内容存储 |

### 7.3 关键架构决策

| 决策项 | 架构决策 | 原因 | 约束 |
| --- | --- | --- | --- |
| 服务拆分 | 当前阶段采用单一微服务 + 内部分域模块化 | 各能力围绕同一 ITR 生命周期紧耦合，过早拆分会增加事务和一致性复杂度 | 当消息量、调度量和问数能力显著放大时再评估独立拆分 |
| 定时调度 | 采用 XXL-JOB 拉起内部任务执行 | 满足周期性推送、巡检和补跑需求 | 任务执行需幂等 |
| 异步解耦 | 采用 Kafka 承载事件触发和分析沉淀 | 解耦调度、检测、触达、监控分析链路 | 需设计消费幂等和重复消息处理 |
| 算法扩展 | ML 检测采用适配器方式接入外部算法能力 | 需求未要求算法平台自研 | 外部算法响应超时需降级 |
| 文件存储 | 模板产物、导出文件和附件采用 MinIO | 文件类数据不宜直接入库 | 元数据仍需落 MySQL |

## 8. 总体架构设计

### 8.1 分层架构

```mermaid
graph TB
    C[管理端/门户端/外部系统] --> G[网关]
    G --> CT[Controller]
    CT --> SV[Application Service]
    SV --> DM[Domain Service]
    DM --> MP[Mapper]
    DM --> IN[Integration Adapter]
    MP --> DB[(MySQL)]
    DM --> RD[(Redis)]
    IN --> MQ[Kafka / XXL-JOB / 第三方API]
    IN --> FS[(MinIO)]
```

### 8.2 分层职责

| 层级 | 主要职责 | 关键约束 |
| --- | --- | --- |
| Controller | 入参校验、权限接入、响应封装、端侧适配 | 返回 `R<T>`，不直接返回 Entity |
| Application Service | 组织用例流程、事务边界、幂等控制、调用编排 | 不承载复杂规则判断 |
| Domain Service | 任务规则、状态流转、检测判定、工单生成、闭环判断 | 领域规则集中管理，避免散落到 Controller/Mapper |
| Mapper | 数据持久化与 SQL 映射 | SQL 放 XML，不写业务逻辑 |
| Integration Adapter | 对接 BI、组织权限、门户、消息渠道、MQ、Job | 隔离第三方差异，统一超时与重试策略 |

### 8.3 内部分域模块架构

```mermaid
graph LR
    A[数据源管理] --> B[数据集管理]
    B --> C[内容模板管理]
    D[推送渠道管理] --> E[推送任务管理]
    C --> E
    E --> F[任务调度引擎]
    B --> G[数据监控引擎]
    F --> G
    G --> H[异常检测引擎]
    C --> I[消息触达中心]
    D --> I
    H --> I
    I --> J[ITR消息中心]
    F --> K[任务监控分析]
    G --> K
    H --> K
    I --> K
    J --> K
    L[智能问数] --> K
```

## 9. 工程结构设计

### 9.1 模块结构

```text
chery-dmp-itr-robot/
├── itr-robot-api/
│   └── src/main/java/com/chery/cherycloud/itrrobot/
│       ├── api/feign/
│       ├── constant/
│       ├── dto/
│       ├── query/
│       └── vo/
├── itr-robot-biz/
│   └── src/main/java/com/chery/cherycloud/itrrobot/
│       ├── controller/
│       ├── datasource/
│       ├── dataset/
│       ├── channel/
│       ├── template/
│       ├── task/
│       ├── dispatch/
│       ├── datamonitor/
│       ├── detect/
│       ├── message/
│       ├── inbox/
│       ├── monitor/
│       ├── chat/
│       ├── mapper/
│       ├── model/
│       ├── wrapper/
│       └── integration/
└── pom.xml
```

### 9.2 包结构约定

| 层级 | 路径示例 | 说明 |
| --- | --- | --- |
| 根包 | `com.chery.cherycloud.itrrobot` | 服务根包 |
| Controller | `...controller` | 接口层 |
| Domain | `...datasource` / `...dataset` / `...task` / `...datamonitor` 等 | 分域业务包 |
| Service | `...service` / `...service.impl` | 应用与领域服务 |
| Mapper | `...mapper` | 数据访问层 |
| Model | `...model.entity/request/vo/query/result` | 数据对象层 |
| Wrapper | `...wrapper` | 对象转换层 |
| Integration | `...integration` | 外部系统适配层 |

## 10. 模块划分设计

| 序号 | 模块名称 | 模块职责 | 上游依赖 | 下游输出 | 备注 |
| --- | --- | --- | --- | --- | --- |
| 1 | 数据源管理 | 维护数据源列表、详情与连通性测试 | 数据资产平台 | 可用数据源元数据 | 是数据集创建前置 |
| 2 | 数据集管理 | 定义标准化数据集、按来源类型执行样本预览并管理生命周期 | 数据源管理 | 数据集定义、取数元数据、列表型样本数据 | DB 类型通过 SQL 抽样，API/BI 类型直连引用，同时服务模板、监控与检测 |
| 3 | 推送渠道管理 | 维护飞书、邮件、短信、门户渠道配置 | 第三方渠道参数 | 可用渠道定义 | 与数据接入域解耦 |
| 4 | 内容模板管理 | 管理模板、模板编辑器、变量绑定、AI 生成 HTML 与模板版本 | 数据集管理 | 模板元数据、模板渲染规则 | 服务消息触达与任务管理 |
| 5 | 推送任务管理 | 维护任务、触发规则、接收对象、SLA 和基于 cron 表达式的调度参数 | 内容模板管理、推送渠道管理 | 已发布任务配置 | 是执行链路入口 |
| 6 | 任务调度引擎 | 负责定时/事件/API 触发、调度编排、重试和补跑 | 推送任务管理、XXL-JOB、Kafka | 调度实例、执行日志 | 不做业务异常判定 |
| 7 | 数据监控引擎 | 负责监控任务取数、阈值巡检、统计检测、ML 监控和监控结果沉淀 | 数据集管理、任务调度引擎、推送任务管理 | 监控结果、监控快照 | 是数据异常感知入口 |
| 8 | 异常检测引擎 | 监控结果归因、异常分级与异常上下文生成 | 数据监控引擎、任务调度引擎 | 异常结果、异常事件 | 服务告警和闭环任务 |
| 9 | 消息触达中心 | 工单生成、消息渲染、多渠道发送、催办升级、闭环通知 | 内容模板管理、推送渠道管理、异常检测引擎 | 消息记录、工单记录 | 负责统一发送口 |
| 10 | ITR消息中心 | 消息列表、待办生成、详情查看、处置入口 | 消息触达中心、门户消息中心 | 阅读记录、待办映射 | 面向用户承接 |
| 11 | 任务监控分析 | 统计分析、监控大盘、任务清单、执行下钻 | 调度、数据监控、检测、消息、待办明细 | 聚合指标、分析视图 | 支撑运营和运维 |
| 12 | 智能问数 | 自然语言问数、历史复用、结果导出 | BI/FinBI、组织权限 | 查询结果、历史记录、导出文件 | 相对独立模块 |

## 11. 主业务流程

说明：

- 从服务级视角描述模块之间、上下游之间的数据流转。
- 重点写清触发条件、决策分支、异步动作、失败补偿。

### 11.1 任务配置与发布流程

```mermaid
flowchart TB
    A[产品经理选择数据源] --> B[创建数据集]
    B --> C[配置内容模板]
    C --> D[配置推送任务]
    D --> E[选择推送渠道]
    E --> F[任务测试]
    F --> G{测试是否通过}
    G -->|否| D
    G -->|是| H[发布任务]
```

| 步骤 | 触发条件 | 处理模块 | 数据流/调用流 | 输出结果 | 补偿说明 |
| --- | --- | --- | --- | --- | --- |
| 1 | 新建 ITR 场景 | 数据源管理、数据集管理 | 读取数据源元数据并创建数据集定义 | 可用数据集 | 数据源不可用时阻断流程 |
| 2 | 配置展示内容 | 内容模板管理 | 绑定数据集与模板变量 | 已保存模板 | 模板预览失败返回编辑 |
| 3 | 配置任务并测试 | 推送任务管理、推送渠道管理 | 保存任务、规则、对象、渠道并模拟执行 | 测试结论 | 测试失败返回任务修改 |
| 4 | 测试通过 | 推送任务管理 | 发布任务并落库 | 运行中任务 | 发布失败不进入调度 |

### 11.2 数据监控、异常检测与闭环流程

```mermaid
flowchart TB
    A[调度或事件触发] --> B[任务调度引擎]
    B --> C[数据监控引擎]
    C --> D{是否命中监控规则}
    D -->|否| E[记录巡检结果]
    D -->|是| F[异常检测引擎]
    F --> G[消息触达中心生成工单/消息]
    G --> H[多渠道发送]
    H --> I{是否闭环类任务}
    I -->|否| J[结束]
    I -->|是| K[ITR消息中心生成待办]
    K --> L[业务处置]
    L --> M[任务调度引擎触发验证]
    M --> N[数据监控引擎复检]
    N --> O{是否恢复正常}
    O -->|否| P[催办升级]
    P --> L
    O -->|是| Q[闭环完成]
```

| 步骤 | 触发条件 | 处理模块 | 数据流/调用流 | 输出结果 | 补偿说明 |
| --- | --- | --- | --- | --- | --- |
| 1 | 到达调度周期或事件到达 | 任务调度引擎 | 创建调度实例并拉起任务 | 执行实例 | 失败按策略补跑 |
| 2 | 开始监控巡检 | 数据监控引擎 | 获取数据集、监控规则和基线窗口并执行阈值/统计/ML 监控 | 监控结果 | 监控超时或取数失败写失败日志 |
| 3 | 监控命中 | 异常检测引擎 | 对监控结果归因、分级并封装异常上下文 | 异常结果 | 未形成异常事件时保留巡检结果 |
| 4 | 命中异常 | 消息触达中心 | 生成工单、渲染模板、匹配渠道 | 工单与消息记录 | 渠道失败重试或补发 |
| 5 | 闭环类任务已发送 | ITR消息中心 | 生成待办并沉淀消息阅读记录 | 待办与阅读记录 | 待办失败生成补偿任务 |
| 6 | 用户完成处置 | 任务调度引擎、数据监控引擎、消息触达中心 | 按规则重新取数、复检并验证结果 | 闭环结果 | 未恢复则催办升级 |

### 11.3 智能问数流程

```mermaid
flowchart TB
    A[用户输入问句] --> B[智能问数]
    B --> C[语义解析]
    C --> D{解析是否成功}
    D -->|否| E[返回提示]
    D -->|是| F[调用BI/指标查询]
    F --> G[生成图表或表格]
    G --> H[展示并导出]
```

| 步骤 | 触发条件 | 处理模块 | 数据流/调用流 | 输出结果 | 补偿说明 |
| --- | --- | --- | --- | --- | --- |
| 1 | 用户发起问数 | 智能问数 | 接收问句并解析语义意图 | 查询意图 | 解析失败直接返回提示 |
| 2 | 语义解析成功 | 智能问数、BI/FinBI | 查询指标数据并生成图表 | 问数结果 | 查询超时返回可重试提示 |
| 3 | 用户导出或复用 | 智能问数、MinIO | 生成导出文件并记录历史 | 导出文件、历史记录 | 导出失败保留历史但标记失败 |

## 12. API 设计原则

| 项目 | 要求 |
| --- | --- |
| URI 风格 | RESTful，路径使用名词，避免动词 |
| 路径规则 | 小写、无尾斜杠、尽量不超过 30-35 字符 |
| 租户级 URI | `/v1/{organizationId}/...` |
| 平台级 URI | `/v1/...` + `tenantId` 参数 |
| 返回格式 | 统一使用 `R<T>` |
| 当前用户 | 统一通过 `AuthUtil` 获取 |
| 核心管理 API | 覆盖数据源、数据集、渠道、模板、任务、消息、监控、问数 |
| 外部触发 API | 提供任务触发/回调类接口，要求幂等键和签名校验 |

## 13. 数据库设计

### 13.1 表清单

| 序号 | 表名 | 中文名 | 归属模块 | 主用途 | 依赖表 | 被依赖表 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | `itr_data_source` | 数据源配置表 | 数据源管理 | 记录已接入的数据源与联通状态 | - | `itr_dataset` |
| 2 | `itr_dataset` | 数据集定义表 | 数据集管理 | 记录标准化数据集定义、DB SQL 取数定义或 API/BI 直连引用信息，以及预览摘要 | `itr_data_source` | `itr_content_template`、`itr_data_monitor_result`、`itr_anomaly_event` |
| 3 | `itr_channel_config` | 推送渠道配置表 | 推送渠道管理 | 记录飞书/邮件/短信/门户渠道配置 | - | `itr_push_task`、`itr_message_record` |
| 4 | `itr_content_template` | 内容模板表 | 内容模板管理 | 记录模板元数据、类型、渲染规则 | - | `itr_template_dataset_rel`、`itr_push_task` |
| 5 | `itr_template_dataset_rel` | 模板数据集关系表 | 内容模板管理 | 记录模板与数据集关系 | `itr_content_template`、`itr_dataset` | - |
| 6 | `itr_push_task` | 推送任务表 | 推送任务管理 | 记录任务基本信息、任务类型、状态 | `itr_content_template` | `itr_task_trigger_rule`、`itr_task_receiver`、`itr_task_schedule`、`itr_ticket` |
| 7 | `itr_task_trigger_rule` | 任务触发规则表 | 推送任务管理 | 记录阈值、事件、API 等触发规则 | `itr_push_task` | `itr_data_monitor_result`、`itr_anomaly_event` |
| 8 | `itr_task_receiver` | 任务接收对象表 | 推送任务管理 | 记录接收人、群组、组织对象 | `itr_push_task` | `itr_message_record` |
| 9 | `itr_task_schedule` | 任务调度配置表 | 推送任务管理 | 记录 cron 表达式、重试、节假日配置 | `itr_push_task` | `itr_task_run_log` |
| 10 | `itr_task_run_log` | 任务执行日志表 | 任务调度引擎 | 记录调度实例与执行状态 | `itr_push_task`、`itr_task_schedule` | `itr_data_monitor_result`、`itr_anomaly_event`、`itr_monitor_metric` |
| 11 | `itr_data_monitor_result` | 数据监控结果表 | 数据监控引擎 | 记录单次巡检的监控结果、基线和样本摘要 | `itr_push_task`、`itr_dataset`、`itr_task_run_log`、`itr_task_trigger_rule` | `itr_anomaly_event`、`itr_monitor_metric` |
| 12 | `itr_anomaly_event` | 异常事件表 | 异常检测引擎 | 记录异常归因结果与异常上下文 | `itr_push_task`、`itr_dataset`、`itr_data_monitor_result` | `itr_ticket`、`itr_monitor_metric` |
| 13 | `itr_ticket` | ITR工单表 | 消息触达中心 | 记录闭环类任务的处理实例 | `itr_push_task`、`itr_anomaly_event` | `itr_message_record`、`itr_todo_rel` |
| 14 | `itr_message_record` | 消息记录表 | 消息触达中心 | 记录多渠道消息投递结果 | `itr_ticket`、`itr_channel_config` | `itr_monitor_metric` |
| 15 | `itr_todo_rel` | 待办关联表 | ITR消息中心 | 记录工单与门户待办关联关系 | `itr_ticket` | - |
| 16 | `itr_query_history` | 问数历史表 | 智能问数 | 记录问句、语义、结果摘要、导出信息 | - | - |
| 17 | `itr_monitor_metric` | 监控指标快照表 | 任务监控分析 | 存储聚合后的监控指标与趋势 | `itr_task_run_log`、`itr_data_monitor_result`、`itr_anomaly_event`、`itr_message_record` | - |

### 13.2 核心表结构方向

#### 13.2.1 `itr_push_task`

| 字段名 | 类型 | 是否必填 | 默认值 | 描述 | 备注 |
| --- | --- | --- | --- | --- | --- |
| id | BIGINT | 是 | - | 主键 ID | 主键 |
| task_code | VARCHAR(64) | 是 | - | 任务编码 | 唯一业务编码 |
| task_name | VARCHAR(128) | 是 | - | 任务名称 | 业务可读名称 |
| task_type | VARCHAR(32) | 是 | - | 任务类型 | `single_push` / `closed_loop` |
| template_id | BIGINT | 是 | - | 关联模板 ID | 外键语义 |
| status | INT | 是 | 1 | 任务状态 | 待启用/运行中/已停用/异常 |
| effective_time | DATETIME | 否 | NULL | 生效时间 | 任务生效起点 |
| remark | VARCHAR(255) | 否 | NULL | 备注 | 管理说明 |
| create_user | BIGINT | 是 | 0 | 创建人 | 通用字段 |
| create_dept | BIGINT | 是 | 0 | 创建部门 | 通用字段 |
| create_time | DATETIME | 是 | CURRENT_TIMESTAMP | 创建时间 | 通用字段 |
| update_user | BIGINT | 是 | 0 | 更新人 | 通用字段 |
| update_time | DATETIME | 是 | CURRENT_TIMESTAMP | 更新时间 | 通用字段 |
| is_deleted | INT | 是 | 0 | 逻辑删除标记 | 通用字段 |
| version | BIGINT | 是 | 0 | 乐观锁版本号 | 通用字段 |
| tenant_id | BIGINT | 否 | 0 | 租户 ID | 多租户字段 |

#### 13.2.2 `itr_ticket`

| 字段名 | 类型 | 是否必填 | 默认值 | 描述 | 备注 |
| --- | --- | --- | --- | --- | --- |
| id | BIGINT | 是 | - | 主键 ID | 主键 |
| ticket_code | VARCHAR(64) | 是 | - | 工单编码 | 唯一业务编码 |
| task_id | BIGINT | 是 | - | 来源任务 ID | 关联任务 |
| anomaly_event_id | BIGINT | 否 | NULL | 关联异常事件 ID | 非闭环类可为空 |
| ticket_status | VARCHAR(32) | 是 | - | 工单状态 | 待推送/已读/处理中/已催办/已闭环 |
| sla_level | VARCHAR(16) | 否 | NULL | SLA 等级 | P1/P2/P3 |
| close_result | VARCHAR(255) | 否 | NULL | 闭环结果说明 | 自动验证结论 |
| last_remind_time | DATETIME | 否 | NULL | 最近催办时间 | 便于升级 |
| create_user | BIGINT | 是 | 0 | 创建人 | 通用字段 |
| create_dept | BIGINT | 是 | 0 | 创建部门 | 通用字段 |
| create_time | DATETIME | 是 | CURRENT_TIMESTAMP | 创建时间 | 通用字段 |
| update_user | BIGINT | 是 | 0 | 更新人 | 通用字段 |
| update_time | DATETIME | 是 | CURRENT_TIMESTAMP | 更新时间 | 通用字段 |
| status | INT | 是 | 1 | 数据状态 | 通用字段 |
| is_deleted | INT | 是 | 0 | 逻辑删除标记 | 通用字段 |
| version | BIGINT | 是 | 0 | 乐观锁版本号 | 通用字段 |
| tenant_id | BIGINT | 否 | 0 | 租户 ID | 多租户字段 |

#### 13.2.3 `itr_message_record`

| 字段名 | 类型 | 是否必填 | 默认值 | 描述 | 备注 |
| --- | --- | --- | --- | --- | --- |
| id | BIGINT | 是 | - | 主键 ID | 主键 |
| message_code | VARCHAR(64) | 是 | - | 消息编码 | 唯一业务编码 |
| ticket_id | BIGINT | 否 | NULL | 关联工单 ID | 单向推送类可为空 |
| task_id | BIGINT | 是 | - | 来源任务 ID | 关联任务 |
| channel_type | VARCHAR(32) | 是 | - | 推送渠道类型 | feishu/mail/sms/portal |
| receiver_key | VARCHAR(128) | 是 | - | 接收对象标识 | 用户/群组/组织 |
| send_result | VARCHAR(32) | 是 | - | 发送结果 | success/fail/sending |
| read_status | VARCHAR(32) | 否 | NULL | 阅读状态 | 支持已读回执时使用 |
| retry_count | INT | 是 | 0 | 已重试次数 | 与重试策略联动 |
| create_user | BIGINT | 是 | 0 | 创建人 | 通用字段 |
| create_dept | BIGINT | 是 | 0 | 创建部门 | 通用字段 |
| create_time | DATETIME | 是 | CURRENT_TIMESTAMP | 创建时间 | 通用字段 |
| update_user | BIGINT | 是 | 0 | 更新人 | 通用字段 |
| update_time | DATETIME | 是 | CURRENT_TIMESTAMP | 更新时间 | 通用字段 |
| status | INT | 是 | 1 | 数据状态 | 通用字段 |
| is_deleted | INT | 是 | 0 | 逻辑删除标记 | 通用字段 |
| version | BIGINT | 是 | 0 | 乐观锁版本号 | 通用字段 |
| tenant_id | BIGINT | 否 | 0 | 租户 ID | 多租户字段 |

#### 13.2.4 `itr_query_history`

| 字段名 | 类型 | 是否必填 | 默认值 | 描述 | 备注 |
| --- | --- | --- | --- | --- | --- |
| id | BIGINT | 是 | - | 主键 ID | 主键 |
| session_code | VARCHAR(64) | 是 | - | 问数会话编码 | 唯一业务编码 |
| query_text | VARCHAR(500) | 是 | - | 用户原始问句 | 需保留原文 |
| query_intent | TEXT | 否 | NULL | 解析后的语义意图 | JSON 文本 |
| result_summary | TEXT | 否 | NULL | 结果摘要 | 便于历史复用 |
| export_url | VARCHAR(255) | 否 | NULL | 导出文件地址 | 指向 MinIO |
| create_user | BIGINT | 是 | 0 | 创建人 | 通用字段 |
| create_dept | BIGINT | 是 | 0 | 创建部门 | 通用字段 |
| create_time | DATETIME | 是 | CURRENT_TIMESTAMP | 创建时间 | 通用字段 |
| update_user | BIGINT | 是 | 0 | 更新人 | 通用字段 |
| update_time | DATETIME | 是 | CURRENT_TIMESTAMP | 更新时间 | 通用字段 |
| status | INT | 是 | 1 | 数据状态 | 通用字段 |
| is_deleted | INT | 是 | 0 | 逻辑删除标记 | 通用字段 |
| version | BIGINT | 是 | 0 | 乐观锁版本号 | 通用字段 |
| tenant_id | BIGINT | 否 | 0 | 租户 ID | 多租户字段 |

#### 13.2.5 `itr_data_monitor_result`

| 字段名 | 类型 | 是否必填 | 默认值 | 描述 | 备注 |
| --- | --- | --- | --- | --- | --- |
| id | BIGINT | 是 | - | 主键 ID | 主键 |
| monitor_code | VARCHAR(64) | 是 | - | 监控结果编码 | 唯一业务编码 |
| task_id | BIGINT | 是 | - | 来源任务 ID | 关联任务 |
| run_log_id | BIGINT | 是 | - | 调度执行日志 ID | 关联执行实例 |
| dataset_id | BIGINT | 是 | - | 数据集 ID | 关联取数定义 |
| trigger_rule_id | BIGINT | 否 | NULL | 触发规则 ID | 关联监控规则 |
| monitor_type | VARCHAR(32) | 是 | - | 监控类型 | `rule/stat/ml` |
| monitor_status | VARCHAR(32) | 是 | - | 监控状态 | `not_hit/hit/fail` |
| hit_level | VARCHAR(16) | 否 | NULL | 命中级别 | `low/medium/high` |
| baseline_snapshot | TEXT | 否 | NULL | 基线快照 | JSON 文本 |
| sample_snapshot | TEXT | 否 | NULL | 样本摘要 | JSON 文本 |
| create_user | BIGINT | 是 | 0 | 创建人 | 通用字段 |
| create_dept | BIGINT | 是 | 0 | 创建部门 | 通用字段 |
| create_time | DATETIME | 是 | CURRENT_TIMESTAMP | 创建时间 | 通用字段 |
| update_user | BIGINT | 是 | 0 | 更新人 | 通用字段 |
| update_time | DATETIME | 是 | CURRENT_TIMESTAMP | 更新时间 | 通用字段 |
| status | INT | 是 | 1 | 数据状态 | 通用字段 |
| is_deleted | INT | 是 | 0 | 逻辑删除标记 | 通用字段 |
| version | BIGINT | 是 | 0 | 乐观锁版本号 | 通用字段 |
| tenant_id | BIGINT | 否 | 0 | 租户 ID | 多租户字段 |

### 13.3 索引设计

| 索引名 | 字段 | 类型 | 是否唯一 | 设计原因 |
| --- | --- | --- | --- | --- |
| `PK_ITR_PUSH_TASK` | `id` | PRIMARY | 是 | 主键 |
| `UNI_ITR_PUSH_TASK_CODE` | `task_code` | UNIQUE | 是 | 任务业务编码唯一 |
| `IND_ITR_PUSH_TASK_STATUS` | `status, task_type` | NORMAL | 否 | 支撑任务状态分类与列表查询 |
| `PK_ITR_TICKET` | `id` | PRIMARY | 是 | 主键 |
| `UNI_ITR_TICKET_CODE` | `ticket_code` | UNIQUE | 是 | 工单业务编码唯一 |
| `IND_ITR_TICKET_TASK` | `task_id, ticket_status` | NORMAL | 否 | 支撑工单列表与闭环查询 |
| `PK_ITR_MESSAGE_RECORD` | `id` | PRIMARY | 是 | 主键 |
| `IND_ITR_MSG_TASK_CHL` | `task_id, channel_type` | NORMAL | 否 | 支撑按任务和渠道统计 |
| `IND_ITR_MSG_RESULT` | `send_result, create_time` | NORMAL | 否 | 支撑发送结果分析与失败补偿 |
| `PK_ITR_TASK_RUN_LOG` | `id` | PRIMARY | 是 | 主键 |
| `IND_ITR_RUN_TASK_TIME` | `task_id, create_time` | NORMAL | 否 | 支撑任务执行趋势分析 |
| `PK_ITR_QUERY_HISTORY` | `id` | PRIMARY | 是 | 主键 |
| `IND_ITR_QH_USER_TIME` | `create_user, create_time` | NORMAL | 否 | 支撑按用户查询历史回溯 |

## 14. 非功能设计

| 维度 | 设计要求 |
| --- | --- |
| 权限与鉴权 | 管理类接口通过平台统一登录态鉴权，接口权限使用 `@Permission` 管控；当前用户统一通过 `AuthUtil` 获取 |
| 租户隔离 | 核心业务表预留 `tenant_id`，查询与写入链路统一透传租户上下文；平台级接口通过参数透传租户 |
| 审计追踪 | 任务发布、停用、模板变更、渠道变更、人工补发、人工关闭等关键动作落审计日志 |
| 幂等性 | 任务触发、消息发送、工单生成、待办创建均需具备幂等键，借助 Redis + 唯一索引控制重复执行 |
| 性能 | 定时巡检、消息发送、监控分析采用异步解耦；查询类接口优先分页和条件过滤，禁止全量重扫描 |
| 容错与降级 | 第三方渠道、BI 和算法能力调用统一设置超时、重试、熔断和失败告警；算法不可用时允许退化到规则/统计检测 |
| 可观测性 | 任务调度、检测命中、消息发送、待办创建、闭环验证全链路记录日志和监控指标 |
| 扩展性 | 模板渲染、检测算法、消息渠道采用适配器设计，便于后续新增渠道和算法类型 |

## 15. 风险与待确认事项

| 序号 | 问题/风险 | 影响范围 | 当前假设 | 需要确认人 | 处理方案 |
| --- | --- | --- | --- | --- | --- |
| 1 | 正式服务英文名与最终代码仓库命名未在 ITR 输入文件中明确 | 服务名、包名、部署名 | 当前按 `itr-robot` 与 `chery-dmp-itr-robot` 设计 | 架构负责人、技术负责人 | 架构评审时确认正式命名 |
| 2 | 第三方渠道范围在输入材料中存在飞书、邮件、短信、门户、企业微信、钉钉等差异 | 渠道适配、测试范围 | 当前按“飞书、邮件、短信、门户”最小集合设计 | 产品经理、运维负责人 | 详细设计前锁定首期渠道清单 |
| 3 | 闭环类任务的实际处置页面、附件上传、评论协同是否由 ITR 服务承接未完全明确 | ITR消息中心边界、接口设计 | 当前按“待办承接 + 跳转业务处理页”设计 | 产品经理、架构负责人 | 在模块详细设计中细化页面归属 |
| 4 | 数据监控引擎的规则 DSL、统计窗口和监控结果基线口径未统一 | 数据监控引擎方案、异常检测方案 | 当前按阈值、统计、ML 三类监控能力设计 | 产品经理、数据开发负责人、算法负责人 | 详细设计阶段冻结规则协议 |
| 5 | ML 检测能力来源和 SLA 未明确 | 数据监控引擎、异常检测引擎方案 | 当前按外部算法适配器模式设计，不自研训练平台 | 产品经理、算法负责人 | 架构评审时明确算法平台接入方式 |
| 6 | 数据权限、租户模型和组织树来源未在 ITR 输入中完整展开 | 权限模型、接口设计、测试用例 | 当前依赖现有组织权限平台 | 平台负责人、产品经理 | 在详细设计阶段补齐权限矩阵 |
| 7 | 调度频率、重试次数、节假日数据来源等运行参数未统一 | 调度实现、运维配置 | 当前仅确定能力，不固化参数值 | 运维负责人、产品经理 | 在详细设计中形成参数基线 |

## 16. 交付检查清单

- [x] 服务边界、模块边界、依赖关系已明确
- [x] 技术选型、工程结构、分层职责已明确
- [x] 主业务流程可支撑后续详细设计
- [x] 表清单、核心字段、索引方向已明确
- [x] API 设计原则已与项目规范对齐
- [x] 风险与待确认事项已显式列出
- [x] 文档更新记录已维护

## 17. 符合性检查

- 已按 `doc/template/${微服务名}服务 - 架构设计模版.md` 的服务级架构设计结构输出，覆盖服务边界、依赖关系、技术选型、总体架构、工程结构、模块划分、主业务流程、数据库设计和非功能设计。
- 已结合 `doc/ITR/PRD.md`、`doc/ITR/需求列表.md`、`doc/ITR/功能说明.md`、`doc/ITR/流程图.md` 以及 `doc/ITR/ITR机器人服务 - 需求规格.md` 生成，未超出上游需求边界扩张服务职责。
- 技术栈版本采用 `doc/tech-stack` 明确版本，数据库与 API 设计遵循共享规范；仍未明确的信息已显式列入“风险与待确认事项”。
