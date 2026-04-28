import type {
  AnomalyItem,
  AssetTreeNode,
  ChannelItem,
  ChatSessionItem,
  DataSourceItem,
  DashboardMetric,
  DispatchRunItem,
  DatasetItem,
  InboxMessageItem,
  MessageRecordItem,
  MonitorTaskItem,
  MonitorResultItem,
  SamplePayload,
  SourceFieldOption,
  TaskItem,
  TemplateItem
} from '@/types';

export const dashboardMetrics: DashboardMetric[] = [
  { label: '运行中任务', value: '18', trend: '+3 较昨日', status: 'up' },
  { label: '今日异常命中', value: '12', trend: '-2 较昨日', status: 'down' },
  { label: '消息成功率', value: '98.4%', trend: '+0.6%', status: 'up' },
  { label: '待闭环事项', value: '27', trend: '保持稳定', status: 'steady' }
];

export const trendSeries: Array<[string, number, number, number]> = [
  ['04-17', 92, 6, 12],
  ['04-18', 95, 8, 18],
  ['04-19', 94, 9, 16],
  ['04-20', 96, 5, 11],
  ['04-21', 97, 7, 14],
  ['04-22', 99, 4, 9],
  ['04-23', 98, 6, 12]
];

export const assetTreeNodes: AssetTreeNode[] = [
  {
    key: 'c1:制造运营',
    title: '制造运营',
    level: 'c1',
    children: [
      {
        key: 'c2:制造运营/生产执行',
        title: '生产执行',
        level: 'c2',
        children: [
          {
            key: 'c3:制造运营/生产执行/产线异常',
            title: '产线异常',
            level: 'c3'
          }
        ]
      },
      {
        key: 'c2:制造运营/质量管控',
        title: '质量管控',
        level: 'c2',
        children: [
          {
            key: 'c3:制造运营/质量管控/质量缺陷',
            title: '质量缺陷',
            level: 'c3'
          }
        ]
      }
    ]
  },
  {
    key: 'c1:经营服务',
    title: '经营服务',
    level: 'c1',
    children: [
      {
        key: 'c2:经营服务/经营分析',
        title: '经营分析',
        level: 'c2',
        children: [
          {
            key: 'c3:经营服务/经营分析/满意度洞察',
            title: '满意度洞察',
            level: 'c3'
          }
        ]
      },
      {
        key: 'c2:经营服务/售后服务',
        title: '售后服务',
        level: 'c2',
        children: [
          {
            key: 'c3:经营服务/售后服务/服务工单',
            title: '服务工单',
            level: 'c3'
          }
        ]
      }
    ]
  },
  {
    key: 'c1:组织经营',
    title: '组织经营',
    level: 'c1',
    children: [
      {
        key: 'c2:组织经营/人效运营',
        title: '人效运营',
        level: 'c2',
        children: [
          {
            key: 'c3:组织经营/人效运营/出勤效能',
            title: '出勤效能',
            level: 'c3'
          }
        ]
      }
    ]
  }
];

export const dataSources: DataSourceItem[] = [
  {
    id: 10001,
    sourceCode: 'MES-DB-001',
    sourceName: '制造执行系统',
    assetPath: {
      c1: '制造运营',
      c2: '生产执行',
      c3: '产线异常'
    },
    sourceType: 'db',
    connectivityStatus: 1,
    lastTestTime: '2026-04-23 09:12',
    durationMs: 126,
    failReason: '',
    dbProps: {
      dbType: 'MySQL',
      host: 'mes-db.example.com',
      port: 3306,
      database: 'mes_prod',
      user: 'mes_readonly',
      charset: 'utf8mb4'
    }
  },
  {
    id: 10002,
    sourceCode: 'FINBI-API-008',
    sourceName: '经营分析 BI',
    assetPath: {
      c1: '经营服务',
      c2: '经营分析',
      c3: '满意度洞察'
    },
    sourceType: 'bi',
    connectivityStatus: 1,
    lastTestTime: '2026-04-23 08:44',
    durationMs: 238,
    failReason: '',
    biProps: {
      biPlatform: 'QuickBI',
      dashboardId: 'DA-2026-0018',
      workspace: '经营分析空间',
      refreshInterval: '1小时'
    }
  },
  {
    id: 10003,
    sourceCode: 'CRM-API-015',
    sourceName: '售后服务接口',
    assetPath: {
      c1: '经营服务',
      c2: '售后服务',
      c3: '服务工单'
    },
    sourceType: 'api',
    connectivityStatus: 2,
    lastTestTime: '2026-04-23 10:06',
    durationMs: 1845,
    failReason: 'token 已过期，请重新获取访问凭证',
    apiProps: {
      apiUrl: 'https://crm.example.com/api/v1/service/tickets',
      method: 'GET',
      authType: 'Bearer Token',
      timeout: 30000,
      headers: '{"Content-Type":"application/json"}'
    }
  },
  {
    id: 10004,
    sourceCode: 'QMS-DB-003',
    sourceName: '质量管理系统',
    assetPath: {
      c1: '制造运营',
      c2: '质量管控',
      c3: '质量缺陷'
    },
    sourceType: 'db',
    connectivityStatus: 0,
    lastTestTime: '2026-04-22 17:21',
    durationMs: 0,
    failReason: '',
    dbProps: {
      dbType: 'PostgreSQL',
      host: 'qms-db.example.com',
      port: 5432,
      database: 'qms_prod',
      user: 'qms_ro',
      charset: 'UTF8'
    }
  },
  {
    id: 10005,
    sourceCode: 'SCM-API-012',
    sourceName: '供应链协同接口',
    assetPath: {
      c1: '经营服务',
      c2: '售后服务',
      c3: '服务工单'
    },
    sourceType: 'api',
    connectivityStatus: 1,
    lastTestTime: '2026-04-23 09:58',
    durationMs: 412,
    failReason: '',
    apiProps: {
      apiUrl: 'https://scm.example.com/api/v1/cooperation',
      method: 'POST',
      authType: 'API Key',
      timeout: 20000,
      headers: '{"X-API-Key":"********"}'
    }
  },
  {
    id: 10006,
    sourceCode: 'HR-BI-006',
    sourceName: '人效分析看板',
    assetPath: {
      c1: '组织经营',
      c2: '人效运营',
      c3: '出勤效能'
    },
    sourceType: 'bi',
    connectivityStatus: 2,
    lastTestTime: '2026-04-23 07:53',
    durationMs: 1320,
    failReason: 'token 已过期，请重新获取访问凭证',
    biProps: {
      biPlatform: 'SmartBI',
      dashboardId: 'DA-2026-0009',
      workspace: '组织人效空间',
      refreshInterval: '30分钟'
    }
  }
];

export const dataSourceFieldCatalog: Record<number, SourceFieldOption[]> = {
  10001: [
    { key: 'factoryName', title: '工厂', type: 'string' },
    { key: 'lineName', title: '产线', type: 'string' },
    { key: 'alarmCount', title: '告警数', type: 'number' },
    { key: 'alarmRate', title: '告警率', type: 'percent' },
    { key: 'reportDate', title: '日期', type: 'date' },
    { key: 'shiftName', title: '班次', type: 'string' }
  ],
  10002: [
    { key: 'regionName', title: '区域', type: 'string' },
    { key: 'weekNo', title: '周次', type: 'string' },
    { key: 'satisfactionScore', title: '满意度', type: 'number' },
    { key: 'complaintCount', title: '投诉数', type: 'number' },
    { key: 'trendTag', title: '趋势标签', type: 'string' }
  ],
  10003: [
    { key: 'regionName', title: '区域', type: 'string' },
    { key: 'dealerName', title: '经销商', type: 'string' },
    { key: 'score', title: '满意度', type: 'number' },
    { key: 'weekNo', title: '周次', type: 'string' },
    { key: 'complaintCount', title: '投诉数', type: 'number' }
  ],
  10004: [
    { key: 'partNo', title: '零件号', type: 'string' },
    { key: 'defectCount', title: '缺陷数', type: 'number' },
    { key: 'inspectionDate', title: '检验日期', type: 'date' }
  ],
  10005: [
    { key: 'dealerName', title: '经销商', type: 'string' },
    { key: 'ticketNo', title: '工单号', type: 'string' },
    { key: 'responseHours', title: '响应时长', type: 'number' },
    { key: 'satisfactionFlag', title: '满意标识', type: 'string' },
    { key: 'reportDate', title: '上报日期', type: 'date' }
  ],
  10006: [
    { key: 'orgName', title: '组织', type: 'string' },
    { key: 'attendanceRate', title: '出勤率', type: 'percent' },
    { key: 'overtimeHours', title: '加班时长', type: 'number' }
  ]
};

export const dataSourceSampleRows: Record<number, SamplePayload> = {
  10001: [
    {
      factoryName: '芜湖工厂',
      lineName: '焊装二线',
      alarmCount: 5,
      alarmRate: '9.8%',
      reportDate: '2026-04-23',
      shiftName: '白班'
    },
    {
      factoryName: '大连工厂',
      lineName: '涂装一线',
      alarmCount: 3,
      alarmRate: '8.1%',
      reportDate: '2026-04-23',
      shiftName: '夜班'
    }
  ],
  10002: [
    {
      regionName: '华东区',
      weekNo: '2026-W16',
      satisfactionScore: 92.1,
      complaintCount: 4,
      trendTag: '较上周提升'
    },
    {
      regionName: '华南区',
      weekNo: '2026-W16',
      satisfactionScore: 90.4,
      complaintCount: 6,
      trendTag: '基本持平'
    }
  ],
  10003: [
    {
      regionName: '华东区',
      dealerName: '芜湖体验中心',
      score: 92.1,
      weekNo: '2026-W16',
      complaintCount: 4
    }
  ],
  10004: [
    {
      partNo: 'A-12001',
      defectCount: 2,
      inspectionDate: '2026-04-23'
    }
  ],
  10005: [
    {
      dealerName: '芜湖体验中心',
      ticketNo: 'CRM-20260423-001',
      responseHours: 3.5,
      satisfactionFlag: '已回访',
      reportDate: '2026-04-23'
    },
    {
      dealerName: '南京服务中心',
      ticketNo: 'CRM-20260423-002',
      responseHours: 4.2,
      satisfactionFlag: '待回访',
      reportDate: '2026-04-23'
    }
  ],
  10006: [
    {
      orgName: '制造中心',
      attendanceRate: '96.2%',
      overtimeHours: 118
    }
  ]
};

export const datasets: DatasetItem[] = [
  {
    id: 20001,
    sourceId: 10001,
    sourceType: 'db',
    datasetName: '生产异常日报数据集',
    sourceName: '制造执行系统',
    assetPath: {
      c1: '制造运营',
      c2: '生产执行',
      c3: '产线异常'
    },
    queryMode: 'db_sql',
    queryDefinition:
      'SELECT factory_name AS factoryName,\n       line_name AS lineName,\n       alarm_count AS alarmCount,\n       alarm_rate AS alarmRate,\n       report_date AS reportDate\nFROM mes_alarm_daily\nWHERE report_date >= CURRENT_DATE - INTERVAL 7 DAY\nORDER BY report_date DESC\nLIMIT 20;',
    outputType: 'list',
    status: 1,
    previewPassed: true,
    previewMessage: 'SQL 样本预览通过，当前返回列表型样本 2 条。',
    referenceCount: 6,
    sampleCount: 2,
    updateTime: '2026-04-23 10:15',
    fieldMappings: dataSourceFieldCatalog[10001].map(field => ({
      originalKey: field.key,
      displayTitle: field.title,
      originalTitle: field.title,
      fieldType: field.type
    }))
  },
  {
    id: 20002,
    sourceId: 10002,
    sourceType: 'bi',
    datasetName: '经营分析周报数据集',
    sourceName: '经营分析 BI',
    assetPath: {
      c1: '经营服务',
      c2: '经营分析',
      c3: '满意度洞察'
    },
    queryMode: 'direct_list',
    queryDefinition: '直连 BI 看板“经营分析 BI / 满意度周报”返回的列表结果，不做字段加工。',
    outputType: 'list',
    status: 2,
    previewPassed: true,
    previewMessage: 'BI 直连模式已启用，直接复用上游列表样本。',
    referenceCount: 1,
    sampleCount: 2,
    updateTime: '2026-04-22 18:42',
    fieldMappings: dataSourceFieldCatalog[10002].map(field => ({
      originalKey: field.key,
      displayTitle: field.title,
      originalTitle: field.title,
      fieldType: field.type
    }))
  },
  {
    id: 20003,
    sourceId: 10005,
    sourceType: 'api',
    datasetName: '售后服务响应数据集',
    sourceName: '供应链协同接口',
    assetPath: {
      c1: '经营服务',
      c2: '售后服务',
      c3: '服务工单'
    },
    queryMode: 'direct_list',
    queryDefinition: '直连 API `/crm/service/tickets/weekly` 返回的列表结果，不做字段加工。',
    outputType: 'list',
    status: 0,
    previewPassed: true,
    previewMessage: 'API 直连模式无需加工，当前样本列表可直接用于模板和监控。',
    referenceCount: 0,
    sampleCount: 2,
    updateTime: '2026-04-23 11:06',
    fieldMappings: dataSourceFieldCatalog[10005].map(field => ({
      originalKey: field.key,
      displayTitle: field.title,
      originalTitle: field.title,
      fieldType: field.type
    }))
  }
];

export const channels: ChannelItem[] = [
  {
    id: 30001,
    channelCode: 'CH-FEISHU-001',
    channelName: '飞书机器人-生产告警',
    channelType: 'feishu',
    channelStatus: 1,
    owner: '张三',
    endpoint: 'https://open.feishu.cn/open-apis/bot/v2/hook/feishu-prod-alert',
    secretMasked: 'fs_prod_****_alert',
    lastVerifyTime: '2026-04-23 09:20',
    verifyResult: 'Webhook 校验成功，机器人回执耗时 182ms',
    routingScope: '生产异常、停线告警、班次日报',
    retryPolicy: '失败后 3 分钟重试 2 次',
    timeoutSeconds: 8,
    successRate: '99.2%',
    referencedTaskCount: 3,
    lastMessageTime: '2026-04-23 14:08',
    remark: '生产场景高优先级渠道，命中异常后优先推送班组群和产线负责人。'
  },
  {
    id: 30002,
    channelCode: 'CH-MAIL-001',
    channelName: '邮件网关-运营周报',
    channelType: 'mail',
    channelStatus: 1,
    owner: '张三',
    endpoint: 'smtp.exmail.qq.com:465',
    secretMasked: 'mail_pwd_****_weekly',
    lastVerifyTime: '2026-04-22 18:30',
    verifyResult: 'SMTP 连通正常，附件渲染链路已通过抽样验证',
    routingScope: '经营周报、满意度周报、管理层抄送',
    retryPolicy: '失败后 10 分钟重试 1 次',
    timeoutSeconds: 15,
    successRate: '97.8%',
    referencedTaskCount: 1,
    lastMessageTime: '2026-04-23 10:20',
    remark: '周报和月报统一走邮件渠道，发送前需要校验附件大小限制。'
  },
  {
    id: 30003,
    channelCode: 'CH-PORTAL-001',
    channelName: '门户待办中心',
    channelType: 'portal',
    channelStatus: 0,
    owner: '李四',
    endpoint: 'https://portal.example.com/api/todo/create',
    secretMasked: 'portal_app_****_todo',
    lastVerifyTime: '2026-04-21 15:08',
    verifyResult: '待完成联调，门户回执字段映射仍需确认',
    routingScope: '闭环待办、升级催办、审批协同',
    retryPolicy: '创建失败后 5 分钟重试 3 次',
    timeoutSeconds: 12,
    successRate: '93.4%',
    referencedTaskCount: 2,
    lastMessageTime: '2026-04-23 09:05',
    remark: '运行中任务引用该渠道时不可删除，只能停用并保留配置快照。'
  },
  {
    id: 30004,
    channelCode: 'CH-SMS-001',
    channelName: '短信网关-升级通知',
    channelType: 'sms',
    channelStatus: 2,
    owner: '王五',
    endpoint: 'https://sms-gateway.example.com/open/send',
    secretMasked: 'sms_sign_****_urgent',
    lastVerifyTime: '2026-04-23 08:10',
    verifyResult: '签名已过期，已自动停用待维护',
    routingScope: 'P1 升级通知、夜间值班短信、超时催办',
    retryPolicy: '失败后 1 分钟重试 3 次',
    timeoutSeconds: 6,
    successRate: '88.5%',
    referencedTaskCount: 0,
    lastMessageTime: '2026-04-22 23:45',
    remark: '短信成本较高，仅保留给高优先级场景，启用前需重新申请签名。'
  }
];

export const templates: TemplateItem[] = [
  {
    id: 40001,
    templateCode: 'TPL-20260423-001',
    templateName: '生产异常日报模板',
    templateDesc: '用于产线异常监控日报推送，突出异常数量、重点产线排行和分级处置建议。',
    templateType: 'html',
    assetCategory: {
      c1: '制造运营',
      c2: '生产执行',
      c3: '产线异常'
    },
    editorMode: 'visual',
    datasetIds: [20001, 20002],
    datasetCount: 2,
    renderRule: '{"layout":"hero-table-summary","highlight":"alarmRate > 8%"}',
    editorSchema:
      '{"version":"1.1","blocks":[{"component":"hero","binding":"alarmCount"},{"component":"table","binding":"lineName"},{"component":"summary","binding":"alarmRateBand"}]}',
    status: 1,
    updateTime: '2026-04-23 09:54',
    blocks: [
      {
        id: 'block-1',
        component: 'hero',
        title: '异常概览卡片',
        binding: 'alarmCount',
        style: '强调数字 + 渐变背景'
      },
      {
        id: 'block-2',
        component: 'table',
        title: '产线异常排行',
        binding: 'lineName',
        style: '紧凑表格 + 条件高亮'
      },
      {
        id: 'block-3',
        component: 'summary',
        title: '处置建议',
        binding: 'alarmRateBand',
        style: '双色提示条'
      }
    ],
    htmlContent:
      '<section class="card"><h2>生产异常日报</h2><p>共发现 12 条异常，涉及 4 条重点产线。</p></section>'
  },
  {
    id: 40002,
    templateCode: 'TPL-20260422-002',
    templateName: '售后满意度周报模板',
    templateDesc: '用于售后满意度周报群发，聚合核心评分趋势、区域波动和运营复盘摘要。',
    templateType: 'rich_text',
    assetCategory: {
      c1: '经营服务',
      c2: '售后服务',
      c3: '服务工单'
    },
    editorMode: 'mixed',
    datasetIds: [20003],
    datasetCount: 1,
    renderRule: '{"layout":"header-chart","tone":"weekly"}',
    editorSchema:
      '{"version":"1.1","blocks":[{"component":"header","binding":"weekNo"},{"component":"chart","binding":"score"}]}',
    status: 0,
    updateTime: '2026-04-22 20:18',
    blocks: [
      {
        id: 'block-4',
        component: 'header',
        title: '周报标题区',
        binding: 'weekNo',
        style: '蓝底白字'
      },
      {
        id: 'block-5',
        component: 'chart',
        title: '满意度趋势',
        binding: 'score',
        style: '折线图 + 基准线'
      }
    ],
    htmlContent:
      '<section class="card"><h2>售后满意度周报</h2><p>本周满意度均值 92.1，环比提升 1.6%。</p></section>'
  },
  {
    id: 40003,
    templateCode: 'TPL-20260421-003',
    templateName: '经营分析快报模板',
    templateDesc: '面向管理层的经营分析快报模板，适合展示重点指标趋势、风险提醒和行动建议。',
    templateType: 'html',
    assetCategory: {
      c1: '经营服务',
      c2: '经营分析',
      c3: '满意度洞察'
    },
    editorMode: 'code',
    datasetIds: [20002],
    datasetCount: 1,
    renderRule: '{"layout":"header-summary","audience":"management"}',
    editorSchema:
      '{"version":"1.0","blocks":[{"component":"header","binding":"weekNo"},{"component":"summary","binding":"trendTag"}]}',
    status: 2,
    updateTime: '2026-04-21 16:20',
    blocks: [
      {
        id: 'block-6',
        component: 'header',
        title: '快报标题',
        binding: 'weekNo',
        style: '深色标题 + 时间角标'
      },
      {
        id: 'block-7',
        component: 'summary',
        title: '趋势摘要',
        binding: 'trendTag',
        style: '高亮摘要条'
      }
    ],
    htmlContent:
      '<section class="card"><h2>经营分析快报</h2><p>本周满意度趋势平稳，重点区域维持改善态势。</p></section>'
  }
];

export const tasks: TaskItem[] = [
  {
    id: 50001,
    taskCode: 'ITR-TASK-50001',
    taskName: '生产异常闭环任务',
    taskType: 'closed_loop',
    creator: '张敏',
    createTime: '2026-04-20 14:12',
    updateTime: '2026-04-23 07:40',
    remark: '监控生产异常，命中后生成闭环待办并按 P1 规则升级。',
    templateId: 40001,
    templateName: '生产异常日报模板',
    status: 2,
    effectiveTime: '2026-04-23 08:00',
    slaLevel: 'P1',
    channelIds: [30001, 30003],
    triggerTypes: ['schedule', 'event'],
    triggerLogic: 'AND',
    eventRules: [
      {
        id: 'rule-50001-1',
        datasetId: 20001,
        fieldKey: 'alarmRate',
        fieldTitle: '告警率',
        fieldType: 'percent',
        operator: 'gt',
        compareValue: '8%'
      },
      {
        id: 'rule-50001-2',
        datasetId: 20001,
        fieldKey: 'alarmCount',
        fieldTitle: '告警数',
        fieldType: 'number',
        operator: 'gte',
        compareValue: '5'
      }
    ],
    cronExpression: '0 5 * * * ?',
    retryPolicy: '失败后 3 分钟重试 2 次',
    excludeHoliday: false,
    lastTestPassed: true,
    lastTestTime: '2026-04-23 07:40',
    lastRunTime: '2026-04-23 10:00',
    nextRunTime: '2026-04-23 11:05',
    successRate: '98.6%',
    exceptionCount: 2,
    receiverMode: 'manual',
    receivers: ['制造部值班群', '厂长', '运维负责人'],
    triggerSummary: 'cron: 0 5 * * * ? + 告警率超过 8%'
  },
  {
    id: 50002,
    taskCode: 'ITR-TASK-50002',
    taskName: '售后满意度周报推送',
    taskType: 'single_push',
    creator: '李晨',
    createTime: '2026-04-21 10:30',
    updateTime: '2026-04-23 17:30',
    remark: '每周推送售后满意度摘要，供区域管理团队复盘。',
    templateId: 40002,
    templateName: '售后满意度周报模板',
    status: 1,
    effectiveTime: '2026-04-24 09:00',
    slaLevel: 'P3',
    channelIds: [30002],
    triggerTypes: ['schedule'],
    triggerLogic: 'AND',
    eventRules: [],
    cronExpression: '0 0 9 ? * MON',
    retryPolicy: '失败后 10 分钟重试 1 次',
    excludeHoliday: true,
    lastTestPassed: true,
    lastTestTime: '2026-04-23 17:30',
    lastRunTime: '2026-04-23 10:20',
    nextRunTime: '2026-04-27 09:00',
    successRate: '96.8%',
    exceptionCount: 0,
    receiverMode: 'manual',
    receivers: ['售后运营群', '区域总监'],
    triggerSummary: 'cron: 0 0 9 ? * MON 定时推送'
  },
  {
    id: 50003,
    taskCode: 'ITR-TASK-50003',
    taskName: '经营分析快报草稿',
    taskType: 'single_push',
    creator: '王琳',
    createTime: '2026-04-24 09:10',
    updateTime: '2026-04-24 09:10',
    remark: '管理层经营分析快报，待确认模板字段后发布。',
    templateId: 40003,
    templateName: '经营分析快报模板',
    status: 0,
    effectiveTime: '2026-04-25 08:30',
    slaLevel: 'P3',
    channelIds: [30002],
    triggerTypes: ['event', 'api'],
    triggerLogic: 'OR',
    eventRules: [
      {
        id: 'rule-50003-1',
        datasetId: 20002,
        fieldKey: 'trendTag',
        fieldTitle: '趋势标签',
        fieldType: 'string',
        operator: 'contains',
        compareValue: '下降'
      }
    ],
    cronExpression: '',
    retryPolicy: '失败后 5 分钟重试 2 次',
    excludeHoliday: false,
    lastTestPassed: false,
    lastTestTime: '',
    lastRunTime: '-',
    nextRunTime: '-',
    successRate: '0%',
    exceptionCount: 0,
    receiverMode: 'upload',
    receivers: ['经营管理部', '财务分析组'],
    triggerSummary: '外部 API 调用 + 指标异常事件'
  },
  {
    id: 50004,
    taskCode: 'ITR-TASK-50004',
    taskName: '短信升级通知停用任务',
    taskType: 'closed_loop',
    creator: '赵阳',
    createTime: '2026-04-18 18:45',
    updateTime: '2026-04-22 23:10',
    remark: '短信签名过期，已停用等待渠道修复。',
    templateId: 40001,
    templateName: '生产异常日报模板',
    status: 3,
    effectiveTime: '2026-04-21 20:00',
    slaLevel: 'P2',
    channelIds: [30004],
    triggerTypes: ['event'],
    triggerLogic: 'AND',
    eventRules: [
      {
        id: 'rule-50004-1',
        datasetId: 20001,
        fieldKey: 'alarmCount',
        fieldTitle: '告警数',
        fieldType: 'number',
        operator: 'gte',
        compareValue: '10'
      }
    ],
    cronExpression: '',
    retryPolicy: '失败后 1 分钟重试 3 次',
    excludeHoliday: false,
    lastTestPassed: false,
    lastTestTime: '2026-04-22 23:10',
    lastRunTime: '2026-04-22 23:45',
    nextRunTime: '-',
    successRate: '88.5%',
    exceptionCount: 4,
    receiverMode: 'manual',
    receivers: ['夜间值班负责人', '制造中心负责人'],
    triggerSummary: 'P1/P2 异常超时未处理'
  }
];

export const dispatchRuns: DispatchRunItem[] = [
  {
    id: 80001,
    scheduleInstanceCode: 'RUN-20260423-001',
    taskName: '生产异常闭环任务',
    triggerSource: 'cron',
    runStatus: 2,
    retryCount: 0,
    executionLog: '09:00 拉起成功，完成数据监控、异常检测和消息投递',
    createdTime: '2026-04-23 09:00'
  },
  {
    id: 80002,
    scheduleInstanceCode: 'RUN-20260423-002',
    taskName: '生产异常闭环任务',
    triggerSource: 'retry',
    runStatus: 3,
    retryCount: 2,
    executionLog: 'ML 监控调用超时，已达到重试上限',
    createdTime: '2026-04-23 10:00'
  },
  {
    id: 80003,
    scheduleInstanceCode: 'RUN-20260423-003',
    taskName: '售后满意度周报推送',
    triggerSource: 'api',
    runStatus: 1,
    retryCount: 0,
    executionLog: '已创建调度实例，正在渲染模板内容',
    createdTime: '2026-04-23 10:20'
  }
];

export const monitorResults: MonitorResultItem[] = [
  {
    id: 70001,
    monitorCode: 'DM-20260423-001',
    taskName: '生产异常闭环任务',
    datasetName: '生产异常日报数据集',
    monitorType: 'rule',
    monitorStatus: 'hit',
    hitLevel: 'high',
    baselineSnapshot: '近 7 日均值 6.2，本次 12',
    sampleSnapshot: '焊装二线 5 条，涂装一线 3 条',
    monitorTime: '2026-04-23 09:10'
  },
  {
    id: 70002,
    monitorCode: 'DM-20260423-002',
    taskName: '售后满意度周报推送',
    datasetName: '售后满意度周报数据集',
    monitorType: 'stat',
    monitorStatus: 'not_hit',
    hitLevel: 'low',
    baselineSnapshot: '近 4 周均值 91.6，本次 92.1',
    sampleSnapshot: '华东区、华南区高于均值',
    monitorTime: '2026-04-23 09:35'
  },
  {
    id: 70003,
    monitorCode: 'DM-20260423-003',
    taskName: '生产异常闭环任务',
    datasetName: '生产异常日报数据集',
    monitorType: 'ml',
    monitorStatus: 'fail',
    hitLevel: 'medium',
    baselineSnapshot: '模型服务超时，使用上次稳定窗口',
    sampleSnapshot: '等待补跑',
    monitorTime: '2026-04-23 10:05'
  }
];

export const anomalies: AnomalyItem[] = [
  {
    id: 90001,
    taskName: '生产异常闭环任务',
    datasetName: '生产异常日报数据集',
    detectType: 'rule',
    anomalyLevel: 'high',
    detectStatus: 2,
    anomalyContext: '焊装二线告警率连续 3 个周期超过 8%，建议升级产线负责人处理',
    createdTime: '2026-04-23 09:12'
  },
  {
    id: 90002,
    taskName: '售后满意度周报推送',
    datasetName: '售后满意度周报数据集',
    detectType: 'stat',
    anomalyLevel: 'low',
    detectStatus: 1,
    anomalyContext: '波动落在可接受范围内，本次不生成异常事件',
    createdTime: '2026-04-23 09:35'
  }
];

export const messageRecords: MessageRecordItem[] = [
  {
    id: 110001,
    ticketCode: 'ITR-20260423-001',
    taskName: '生产异常闭环任务',
    channelType: 'feishu',
    receiverKey: '制造部值班群',
    sendResult: 'success',
    retryCount: 0,
    contentSummary: '生产异常日报已发送，包含 4 条重点产线异常和处置建议。',
    closedLoop: true,
    ticketStatus: '处理中'
  },
  {
    id: 110002,
    ticketCode: 'ITR-20260423-001',
    taskName: '生产异常闭环任务',
    channelType: 'portal',
    receiverKey: '厂长待办',
    sendResult: 'sending',
    retryCount: 1,
    contentSummary: '门户待办创建中，等待回执。',
    closedLoop: true,
    ticketStatus: '已推送'
  },
  {
    id: 110003,
    ticketCode: 'ITR-20260423-018',
    taskName: '售后满意度周报推送',
    channelType: 'mail',
    receiverKey: '运营管理邮箱组',
    sendResult: 'fail',
    retryCount: 2,
    contentSummary: '邮件附件渲染失败，已进入补发队列。',
    closedLoop: false,
    ticketStatus: '待推送'
  }
];

export const inboxMessages: InboxMessageItem[] = [
  {
    id: 120001,
    ticketId: 70001,
    title: '生产异常闭环处理',
    summary: '焊装二线告警率持续超阈值，请在 2 小时内完成确认。',
    readStatus: 'unread',
    readTime: '',
    portalTodoId: 'TODO-9981',
    actionUrl: 'https://portal.example.com/todo/9981',
    todoStatus: 1
  },
  {
    id: 120002,
    ticketId: 70002,
    title: '满意度周报已送达',
    summary: '本周满意度均值 92.1，环比提升 1.6%。',
    readStatus: 'read',
    readTime: '2026-04-23 09:48',
    portalTodoId: '',
    actionUrl: 'https://portal.example.com/report/2026-W16',
    todoStatus: 0
  }
];

export const monitorTaskMetrics: MonitorTaskItem[] = [
  {
    taskId: 50001,
    taskName: '生产异常闭环任务',
    taskStatus: 2,
    latestRunStatus: 2,
    latestMetricStatus: 2,
    lastRunTime: '2026-04-23 09:00'
  },
  {
    taskId: 50002,
    taskName: '售后满意度周报推送',
    taskStatus: 1,
    latestRunStatus: 1,
    latestMetricStatus: 0,
    lastRunTime: '2026-04-23 10:20'
  }
];

export const chatSessions: ChatSessionItem[] = [
  {
    id: 130001,
    sessionCode: 'CHAT-20260423-001',
    queryText: '本周生产异常最多的工厂有哪些？',
    queryIntent: '{"metric":"alarmCount","dimension":"factoryName","timeRange":"week"}',
    resultSummary: '芜湖工厂和大连工厂异常量最高，合计占比 63%。',
    chartType: 'bar',
    chartData: [
      ['芜湖工厂', 32],
      ['大连工厂', 21],
      ['青岛工厂', 14]
    ],
    status: 2,
    exportUrl: 'https://minio.example.com/export/chat-130001.xlsx'
  },
  {
    id: 130002,
    sessionCode: 'CHAT-20260423-002',
    queryText: '最近三天闭环超时任务有多少？',
    queryIntent: '{"metric":"timeoutTicketCount","dimension":"day","timeRange":"3d"}',
    resultSummary: '最近三天共有 7 个闭环任务超时，其中昨日最多。',
    chartType: 'line',
    chartData: [
      ['04-21', 2],
      ['04-22', 4],
      ['04-23', 1]
    ],
    status: 2,
    exportUrl: 'https://minio.example.com/export/chat-130002.pdf'
  }
];
