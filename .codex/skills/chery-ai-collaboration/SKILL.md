---
name: chery-ai-collaboration
description: 在奇瑞项目中按协作规范推进需求规格、架构设计、模块详细设计、测试用例、Java 微服务代码生成或代码审查。用于需要遵守 `doc/specification` 下规范文档，并根据当前阶段自动装配 workflow、code、database、api 规则的场景。
---

# Chery AI Collaboration

作为奇瑞 AI 协作总入口使用，先判断任务处于哪个阶段，再按需加载共享规范，避免一次性读取整套长文。

## 快速流程

1. 先判断当前阶段：需求、架构、详细设计、测试、代码生成、代码审查。
2. 先读 [workflow](../../../.shared/chery-ai-collaboration/references/workflow.md)。
3. 再按阶段补读：
   - 代码生成或代码审查：读 [code-standards](../../../.shared/chery-ai-collaboration/references/code-standards.md)
   - 涉及库表或 SQL：读 [database-standards](../../../.shared/chery-ai-collaboration/references/database-standards.md)
   - 涉及接口：读 [api-standards](../../../.shared/chery-ai-collaboration/references/api-standards.md)
   - 涉及依赖版本、框架选型、中间件或前端技术方案：读 [tech-stack](../../../.shared/chery-ai-collaboration/references/tech-stack.md)
4. 需要输出正式文档时，再打开 `doc/template` 下对应模板。
5. 落地前检查当前工作区是否已有模块、工具类、Wrapper、Mapper XML、测试与相近设计文档。
6. 交付时补一段“符合性检查”，说明遵循了哪些规范、哪些前提缺失。

## 强制规则

- 仓库中的规范文档是第一真相源，不要自己发明流程、模板或命名。
- 保持交付链路完整：产品需求 -> 需求规格 -> 架构设计 -> 详细设计 -> 测试用例 -> 代码生成 -> 代码审查。
- 业务对象、字段定义、状态值、接口语义在各阶段保持一致。
- 修改设计文档时维护版本号和更新记录。
- 涉及代码时默认同步生成单元测试；如果做不到，要明确说明原因。
- 生成代码前先搜索现有实现和工具能力，禁止重复造轮子。
- 规范提到但仓库缺失的文件要显式说明，不要假装已经阅读过。

## 根文档入口

- `../../../doc/specification/AI协作开发流程指南.md`
- `../../../doc/specification/AI编程助手.md`
- `../../../doc/specification/编程规范.md`
- `../../../doc/specification/数据库规范.md`
- `../../../doc/specification/RESTAPI规约.md`
- `../../../doc/specification/JAVA开发工具类.md`
- `../../../doc/specification/开发 - 微服务开发命名规范.md`
- `../../../doc/tech-stack/back-end.md`
- `../../../doc/tech-stack/fore-end.md`
