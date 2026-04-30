# ITR Frontend Demo

ITR Frontend Demo 是 ITR 机器人服务的前端演示工程，用于呈现任务编排、模板管理、数据源配置、任务监控分析和智能问数等后台控制台能力。

## 技术栈

| 类型 | 技术 | 版本 |
| --- | --- | --- |
| 运行环境 | Node.js | 22.14.0 |
| 前端框架 | Vue | 3.5.13 |
| 开发语言 | TypeScript | 5.7.3 |
| 构建工具 | Vite | 5.4.19 |
| 状态管理 | Pinia | 2.3.1 |
| 路由 | Vue Router | 4.3.2 |
| UI 组件库 | Ant Design Vue | 4.2.6 |
| 图表 | ECharts | 5.4.0 |
| 样式 | Sass | 1.85.1 |
| HTTP 客户端 | axios | 1.8.3 |

## 快速开始

```bash
npm install
npm run dev
```

默认开发服务由 Vite 启动，终端会输出本地访问地址，通常为 `http://localhost:5173/`。

## 常用命令

| 命令 | 说明 |
| --- | --- |
| `npm run dev` | 启动本地开发服务 |
| `npm run build` | 执行 TypeScript 类型检查并生成生产构建产物 |
| `npm run preview` | 本地预览 `dist` 构建结果 |

## 页面范围

当前路由入口位于 `src/router/index.ts`，默认重定向到 `/itr-task-monitor`。

| 路由 | 页面 | 说明 |
| --- | --- | --- |
| `/data-sources` | 数据源管理 | 维护 DB、API、BI 等数据源配置与连通状态 |
| `/datasets` | 数据集管理 | 管理数据集字段、资产目录、同步和发布状态 |
| `/channels` | 推送渠道管理 | 管理消息触达渠道及渠道状态 |
| `/templates` | 内容模板库 | 配置推送模板、变量和内容预览 |
| `/tasks` | 推送任务管理 | 编排推送任务、规则、对象和执行策略 |
| `/task-instances` | 任务实例列表 | 查看任务实例执行状态和处理结果 |
| `/message-push-records` | 消息推送记录 | 查询消息推送明细、状态和失败原因 |
| `/itr-task-monitor` | ITR 任务监控 | 聚合展示 ITR 任务运行、异常、重试和链路信息 |
| `/monitor-analytics` | 任务监控分析 | 分析任务趋势、成功率、异常分布和触达效果 |
| `/chat` | 智能问数 | 基于演示数据进行自然语言问数交互 |

以下页面已保留路由或组件能力，当前侧边菜单中未全部开放：`/dashboard`、`/dispatch`、`/data-monitor`、`/anomalies`、`/message-touch`、`/inbox`。

## 目录结构

```text
itr-frontend-demo/
├── src/
│   ├── components/      # 通用展示组件，如图表、状态标签、资产树过滤器
│   ├── layouts/         # 应用布局和侧边导航
│   ├── mock/            # 演示数据
│   ├── router/          # 路由配置
│   ├── stores/          # Pinia 状态
│   ├── styles/          # 全局样式
│   ├── types/           # 业务类型定义
│   ├── utils/           # 表格和通用工具
│   └── views/           # 业务页面
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

## 开发约定

- 页面级组件放在 `src/views`，可复用展示组件放在 `src/components`。
- 业务类型统一维护在 `src/types/index.ts`，避免在页面中重复定义结构。
- 演示数据集中放在 `src/mock/data.ts`，新增页面优先复用已有数据对象和状态枚举。
- 路由标题通过 `route.meta.title` 配置，布局会读取当前路由标题展示在顶部区域。
- UI 风格遵循仓库中的奇瑞浅色企业后台规范，优先使用 Ant Design Vue 组件和现有样式 token。

## 与服务端联调

当前工程主要使用本地 mock 数据承载演示流程。接入真实后端时建议：

1. 在 `src` 下新增统一 API 层，集中封装 axios 实例、请求拦截和错误处理。
2. 保持前端字段名与 `doc/ITR` 下需求、架构、详细设计中的业务对象语义一致。
3. 将 mock 数据逐步替换为接口响应，保留必要的空态、加载态和异常态展示。
4. 对列表查询、分页、筛选、状态流转等行为优先复用当前页面交互模型。

## 相关文档

- `../doc/ITR/ITR机器人服务 - 需求规格.md`
- `../doc/ITR/ITR机器人服务 - 架构设计.md`
- `../doc/ITR/详细设计/ITR消息中心模块 - 详细设计.md`
- `../doc/tech-stack/fore-end.md`

