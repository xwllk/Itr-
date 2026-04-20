---
name: chery-code-review
description: 按奇瑞协作流程和仓库规范审查 Java 微服务代码及相关设计产物。用于在交付前发现逻辑缺陷、行为回归、命名与规范违规、数据库或接口设计问题，以及缺失测试和上线风险。
---

# Chery Code Review

## 先读

- [code-standards](../../../.shared/chery-ai-collaboration/references/code-standards.md)
- 涉及表结构或 SQL 时读 [database-standards](../../../.shared/chery-ai-collaboration/references/database-standards.md)
- 涉及接口时读 [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
- 有条件时同时读需求、架构、详细设计、测试用例文档

## 审查重点

- 先找逻辑 bug、行为回归和高风险假设
- 检查实现是否偏离详细设计
- 检查命名、分层、事务、异常、租户、权限与状态流转问题
- 检查数据库与 API 规范违规
- 检查测试缺口和覆盖不足

## 输出规则

- 发现项优先，按严重度排序
- 尽量给出具体文件和行号
- 总结要简短，放在发现项之后
- 如果没有发现问题，要明确写“未发现问题”，并补充残余风险或验证缺口

## 完成检查

- 最高风险问题已排在最前
- 审查结论清楚说明是否可交付
- 测试缺口、假设和阻塞项表达明确
