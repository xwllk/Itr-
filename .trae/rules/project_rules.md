# Chery 项目规则

## 项目定位

本仓库存放奇瑞 AI 协作开发规范，核心产物包括：

- 需求规格
- 架构设计
- 模块详细设计
- 模块测试用例
- 基于设计生成与审查的 Java 微服务代码

## 相关 Skills

- `chery-ai-collaboration`：总入口，负责阶段识别与规范装配
- `chery-requirement-spec`：生成服务级或模块级需求规格
- `chery-architecture-design`：生成服务架构设计
- `chery-module-detailed-design`：生成模块详细设计
- `chery-module-test-cases`：生成模块测试用例
- `chery-java-codegen`：按详细设计生成 Java 微服务代码
- `chery-code-review`：按仓库规范做代码审查

## 强制约束

- 始终优先遵循仓库中的规范文档，不自行发明流程、模板或命名。
- 先判断当前处于哪个交付阶段，再启用对应 skill，不要跳过上游文档直接产出下游内容。
- 输出时保持业务对象、字段、状态、接口语义在各文档与代码之间一致。
- 如果上游文档缺失，要明确说明假设和风险。
