---
name: chery-module-detailed-design
description: 生成或更新奇瑞项目的模块详细设计文档。用于根据需求规格和架构设计产出 `xxx模块 - 详细设计.md`，定义 API、Service 方法、关键算法、数据关系、SQL 策略和代码生成清单，供后续代码生成直接使用。
---

# Chery Module Detailed Design

## 先读

- [workflow](../../../.shared/chery-ai-collaboration/references/workflow.md)
- [code-standards](../../../.shared/chery-ai-collaboration/references/code-standards.md)
- [database-standards](../../../.shared/chery-ai-collaboration/references/database-standards.md)
- [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
- `../../../doc/specification/AI协作开发流程指南.md`
- 详细设计模板：`../../../doc/template/${模块名}模块 - 详细设计模版.md`

## 输出约定

- 输出文件：`xxx模块 - 详细设计.md`
- 以上游需求规格和架构设计为准，不重新定义核心对象

## 必须覆盖

- API 清单、输入输出、租户/平台级差异
- Service 职责与关键方法
- 算法流程、异常路径、状态变化
- E-R 或数据关系说明
- SQL 策略、Query/Result 设计
- 代码生成清单，包含测试文件

## 规则

- 文档要达到“可直接生成代码”的粒度，不留关键字段或流程空白。
- 遵守 DTO/VO、Query/Result、Wrapper、数据库、API 命名规范。
- 除非用户要求，不要在设计文档里粘贴大段生产代码。
- 维护版本号与更新记录。

## 完成检查

- 代码生成器可以直接据此生成 Controller、Service、Mapper、Entity、DTO、VO、Wrapper 与测试。
- API、数据、算法三部分互相一致。
- 文件名符合规范。
