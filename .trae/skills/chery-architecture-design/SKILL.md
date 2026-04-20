---
name: chery-architecture-design
description: 生成或更新奇瑞项目的服务架构设计文档。用于根据需求规格产出 `xxx服务 - 架构设计.md`，明确服务边界、模块拆分、上下游依赖、技术选型、数据库设计方向和主业务流程。
---

# Chery Architecture Design

## 先读

- [workflow](../../../.shared/chery-ai-collaboration/references/workflow.md)
- [database-standards](../../../.shared/chery-ai-collaboration/references/database-standards.md)
- 涉及接口时读 [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
- 技术选型与版本请读 [tech-stack](../../../.shared/chery-ai-collaboration/references/tech-stack.md)
- `../../../doc/specification/AI协作开发流程指南.md`
- 架构模板：`../../../doc/template/${微服务名}服务 - 架构设计模版.md`

## 输出约定

- 输出文件：`xxx服务 - 架构设计.md`
- 严格基于需求规格，不随意新增超出范围的服务职责

## 必须覆盖

- 服务定位与边界
- 模块拆分与分层结构
- 上下游依赖与调用关系
- 技术栈与关键中间件选择
- 数据库设计方向、核心表、关键索引
- 主业务流程和跨模块数据流转

## 规则

- 架构决策要能直接支撑后续详细设计，不写空泛结论。
- 术语与上游需求规格保持一致。
- 数据库与接口设计要符合共享规范。
- 输入不足时指出缺口，不要静默脑补关键边界。
- 维护版本号与更新记录。

## 完成检查

- 详细设计可以直接基于此文继续推进。
- 服务边界、依赖、数据库方向、主流程都已明确。
- 文件名符合规范。
