# Chery AI Collaboration Rules

本仓库是奇瑞 AI 协作规范仓库，默认按“需求规格 -> 架构设计 -> 模块详细设计 -> 测试用例 -> 代码生成 -> 代码审查”的链路工作。

## 先读这些规则

- [项目规则](./.codex/rules/project_rules.md)
- [流程规则](./.codex/rules/workflow_rules.md)
- [代码规则](./.codex/rules/code_rules.md)

## 共享规范入口

以下精简引用是本仓库给 Codex 和 Trae 共同使用的主入口：

- [workflow](./.shared/chery-ai-collaboration/references/workflow.md)
- [code-standards](./.shared/chery-ai-collaboration/references/code-standards.md)
- [database-standards](./.shared/chery-ai-collaboration/references/database-standards.md)
- [api-standards](./.shared/chery-ai-collaboration/references/api-standards.md)
- [tech-stack](./.shared/chery-ai-collaboration/references/tech-stack.md)
- [ui-style](./.shared/chery-ui-style/references/ui-style.md)

## 可用 Skills

- `chery-ai-collaboration`
- `chery-requirement-spec`
- `chery-architecture-design`
- `chery-module-detailed-design`
- `chery-module-test-cases`
- `chery-java-codegen`
- `chery-code-review`
- `chery-ui-style`

Codex 本地 skill 定义位于 `./.codex/skills/`，Trae skill 定义位于 `./.trae/skills/`。

## 执行约束

- 优先遵循 `doc/specification` 与 `doc/template` 中的文档，不自行发明模板。
- 涉及框架版本、依赖版本、中间件选型时，优先遵循 `doc/tech-stack/back-end.md` 与 `doc/tech-stack/fore-end.md`。
- 编码前先搜索已有工具类、基类、Wrapper、Mapper XML、测试和 `JAVA开发工具类.md` 的能力，尽量复用。
- 输出时保持业务对象、字段、状态和接口语义在需求、设计、测试和代码中一致。
- 如果上游输入缺失，要明确写出假设与风险，不要静默补全关键业务规则。
