---
name: chery-module-test-cases
description: 生成或更新奇瑞项目的模块测试用例文档。用于根据详细设计和代码产出 `xxx模块 - 测试用例.md`，覆盖正常、异常、边界、权限、租户和状态流转场景，并说明测试数据与预期结果。
---

# Chery Module Test Cases

## 先读

- [workflow](../../../.shared/chery-ai-collaboration/references/workflow.md)
- [code-standards](../../../.shared/chery-ai-collaboration/references/code-standards.md)
- 涉及接口时读 [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
- 测试用例模板：`../../../doc/template/${模块名}模块 - 测试用例模板.md`
- 先读对应模块的详细设计文档

## 输出约定

- 输出文件：`xxx模块 - 测试用例.md`
- 与同名模块详细设计一一对应

## 必须覆盖

- 每个公开 API 和核心业务行为
- 正常、异常、边界场景
- 权限、租户、状态流转、数据一致性场景
- 前置条件、测试数据、步骤、预期结果
- 响应码、错误信息和关键断言
- 覆盖率说明与未覆盖项

## 规则

- 用例必须可执行，不能依赖隐式前提。
- 命名与详细设计、代码保持一致。
- 优先设计真实业务场景，不要只写浅层 CRUD。
- 维护版本号与更新记录。

## 完成检查

- 主成功路径和关键失败路径都已覆盖。
- 每个重要接口或业务规则都有落地用例。
- 文件名符合规范。
