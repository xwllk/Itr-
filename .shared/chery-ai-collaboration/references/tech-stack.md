# Tech Stack Reference

提炼自以下仓库文档：

- `../../../doc/tech-stack/back-end.md`
- `../../../doc/tech-stack/fore-end.md`

使用原则：

- 后端微服务、Java、数据库、中间件、基础组件版本优先以 `back-end.md` 为准。
- 前端页面、管理端、门户端、前后端联调涉及的前端框架和构建链路优先以 `fore-end.md` 为准。
- 如果 `doc/specification` 中的示例版本与 `doc/tech-stack` 不一致，以 `doc/tech-stack` 中较新的明确版本为准，并在输出中说明采用依据。

## 后端技术栈摘要

### 运行时与语言

- OpenJDK `17`
- Java 工具库以仓库已有依赖为准，常见包括 Hutool、Guava、Lombok、commons-lang3、commons-collections4

### 核心框架

- Spring Framework `6.1.15`
- Spring Boot `3.2.12`
- Spring Cloud `2023.0.3`
- Spring Cloud Alibaba `2023.0.1.2`
- MyBatis `3.5.16`
- MyBatis-Plus `3.5.8`

### 常用组件

- Druid `1.2.23`
- Jackson `2.18.0`
- FastJSON `2.0.51/2.0.53`
- OkHttp `4.12.0`
- Logback `1.5.3`
- Knife4j `4.5.0`
- Redisson `3.17.7`
- XXL-JOB `2.1.2`
- Spring Security JWT `1.1.1.RELEASE`

### 服务治理与中间件

- Nacos `2.4.3`（文档中另有 `2.3.0` 示例，落地时需按实际环境确认）
- Kafka `3.6.2`
- RabbitMQ `3.13.3`
- MinIO `RELEASE.2023-09-23T03-47-50Z`
- Redis `5.0.x`
- Elasticsearch `7.12.1`

### 数据库驱动

- MySQL Connector `8.3.0`
- PostgreSQL `42.6.2/42.2.28`
- Oracle `21.9.0.0/12.2.0.1`
- SQL Server `10.2.3.jre17`
- OpenGauss `5.0.0`
- 达梦 `8.1.2.192`
- 人大金仓 `8.6.0`

## 前端技术栈摘要

- Node.js `22.14.0`
- Vue `3.5.13`
- TypeScript
- Vite `5.4.19`
- Pinia `2.3.1`
- Vue Router `4.3.2`
- Ant Design Vue `4.2.6`
- Sass `1.85.1`
- axios `1.8.3`
- logicflow `1.2.8`
- ECharts `5.4.0`
- CodeMirror `5.65.16`
- @wangeditor/editor `5.1.23`

## 使用建议

- 写架构设计时，把技术选型章节的版本来源明确指向 `doc/tech-stack`。
- 写详细设计或代码时，如果需要新增依赖、组件或中间件，先检查是否已经在 `doc/tech-stack` 中定义。
- 做前端任务时，先核对 `fore-end.md`，不要默认使用其他框架或版本。
