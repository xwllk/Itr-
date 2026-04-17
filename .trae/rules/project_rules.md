# Chery 项目规则

## 项目概述

本仓库沉淀的是奇瑞 AI 协作规范，核心产物包括需求规格、架构设计、模块详细设计、模块测试用例，以及基于这些设计生成和审查 Java 微服务代码。

## 相关 Skills

- `chery-requirement-spec`：生成服务级或模块级需求规格
- `chery-architecture-design`：生成服务架构设计
- `chery-module-detailed-design`：生成模块详细设计
- `chery-module-test-cases`：生成模块测试用例
- `chery-java-codegen`：按详细设计生成 Java 微服务代码
- `chery-code-review`：按仓库规范做代码审查
- `chery-ai-collaboration`：总入口，负责流程路由和共享规范引用

## 强制约束

- 始终使用中文输出。
- 始终优先遵循仓库根目录规范文件，而不是自行发明流程或模板。
- 先判断当前处于哪个交付阶段，再调用对应 skill，不要跳过上游文档直接下结论。
