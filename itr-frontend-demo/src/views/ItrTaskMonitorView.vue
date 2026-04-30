<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import { useRouter } from 'vue-router';

import TrendChart from '@/components/TrendChart.vue';
import { trendSeries } from '@/mock/data';

type MonitorState = 'running' | 'abnormal' | 'completed';
type ControlState = 'active' | 'paused';
type TaskFilter = 'all' | MonitorState;
type LogLevel = 'info' | 'success' | 'warn' | 'error';

interface TaskLogItem {
  id: string;
  time: string;
  title: string;
  detail: string;
  level: LogLevel;
}

interface DispositionItem {
  id: string;
  time: string;
  operator: string;
  action: string;
  result: string;
}

interface PushRecordItem {
  id: string;
  time: string;
  channel: 'feishu' | 'portal' | 'mail' | 'sms';
  receiver: string;
  content: string;
  status: 'success' | 'sending' | 'fail';
  event: string;
}

interface ItrMonitorTask {
  id: number;
  taskCode: string;
  taskName: string;
  state: MonitorState;
  controlState: ControlState;
  owner: string;
  dutyGroup: string;
  taskType: '单向推送' | '闭环任务';
  templateName: string;
  datasetName: string;
  channels: string[];
  tags: string[];
  triggerSummary: string;
  nextTriggerTime: string;
  lastTriggerTime: string;
  lastDuration: string;
  currentPhase: string;
  latestSnapshot: string;
  exceptionReason: string;
  successRate: number;
  pushCount: number;
  successPushCount: number;
  timeoutCount: number;
  exceptionCount: number;
  completedCount: number;
  runningInstances: number;
  actionHint: string;
  logs: TaskLogItem[];
  reasons: string[];
  records: DispositionItem[];
  pushRecords: PushRecordItem[];
}

const router = useRouter();

const stateLabels: Record<MonitorState, string> = {
  running: '运行中',
  abnormal: '异常',
  completed: '已完成'
};

const stateDescriptions: Record<MonitorState, string> = {
  running: '实时关注调度日志与执行链路，支持快速暂停或人工补跑。',
  abnormal: '优先查看异常原因、失败步骤和最近处置记录，避免告警持续扩大。',
  completed: '查看任务成功闭环结果、推送回执和最终处置留痕。'
};

const logLevelLabels: Record<LogLevel, string> = {
  info: '执行日志',
  success: '成功回执',
  warn: '提醒信息',
  error: '异常告警'
};

const pushChannelLabels: Record<PushRecordItem['channel'], string> = {
  feishu: '飞书',
  portal: '门户待办',
  mail: '邮件',
  sms: '短信'
};

const pushStatusLabels: Record<PushRecordItem['status'], string> = {
  success: '成功',
  sending: '推送中',
  fail: '失败'
};

const pushStatusColors: Record<PushRecordItem['status'], string> = {
  success: 'success',
  sending: 'processing',
  fail: 'error'
};

const initialMonitorTasks: ItrMonitorTask[] = [
  {
    id: 91001,
    taskCode: 'ITR-MON-91001',
    taskName: '生产异常闭环督办',
    state: 'running',
    controlState: 'active',
    owner: '张敏',
    dutyGroup: '制造质量组',
    taskType: '闭环任务',
    templateName: '生产异常日报模板',
    datasetName: '生产异常日报数据集',
    channels: ['飞书机器人-生产告警', '门户待办中心'],
    tags: ['P1', '小时级巡检'],
    triggerSummary: '每小时 05 分轮询 + 告警率 > 8% 触发升级闭环',
    nextTriggerTime: '2026-04-27 16:35',
    lastTriggerTime: '2026-04-27 15:35',
    lastDuration: '01分42秒',
    currentPhase: '门户待办创建后等待处置反馈',
    latestSnapshot: '焊装二线告警率 9.6%，门户待办已推送到厂长工作台',
    exceptionReason: '无',
    successRate: 98.6,
    pushCount: 126,
    successPushCount: 124,
    timeoutCount: 0,
    exceptionCount: 0,
    completedCount: 21,
    runningInstances: 2,
    actionHint: '建议继续监控门户回执，必要时手动催办。',
    logs: [
      {
        id: '91001-log-1',
        time: '2026-04-27 15:37',
        title: '门户待办创建成功',
        detail: '待办单 TODO-12091 已发送至厂长与制造值班负责人。',
        level: 'success'
      },
      {
        id: '91001-log-2',
        time: '2026-04-27 15:36',
        title: '飞书机器人推送成功',
        detail: '异常日报已写入飞书群，耗时 182ms。',
        level: 'success'
      },
      {
        id: '91001-log-3',
        time: '2026-04-27 15:35',
        title: '调度实例启动',
        detail: 'RUN-20260427-1035 已开始执行，数据快照命中高优先级规则。',
        level: 'info'
      }
    ],
    reasons: [
      '当前无异常原因，需持续关注待办处置反馈。',
      '若 30 分钟内无门户回执，将自动升级为催办流程。'
    ],
    records: [
      {
        id: '91001-rec-1',
        time: '2026-04-27 15:38',
        operator: '系统',
        action: '自动创建待办',
        result: '已完成门户待办下发并关联工单 ITR-20260427-1001'
      },
      {
        id: '91001-rec-2',
        time: '2026-04-27 15:36',
        operator: '值班机器人',
        action: '群消息推送',
        result: '飞书群与门户双通道推送全部成功'
      }
    ],
    pushRecords: [
      {
        id: '91001-push-1',
        time: '2026-04-27 15:37',
        channel: 'portal',
        receiver: '厂长工作台',
        content: '焊装二线告警率 9.6%，请确认异常处置负责人和闭环时限。',
        status: 'success',
        event: '门户待办创建'
      },
      {
        id: '91001-push-2',
        time: '2026-04-27 15:36',
        channel: 'feishu',
        receiver: '制造部值班群',
        content: '生产异常日报已推送，包含 4 条重点产线异常和升级建议。',
        status: 'success',
        event: '群消息通知'
      }
    ]
  },
  {
    id: 91002,
    taskCode: 'ITR-MON-91002',
    taskName: '售后满意度周报推送',
    state: 'abnormal',
    controlState: 'active',
    owner: '李晨',
    dutyGroup: '售后运营组',
    taskType: '单向推送',
    templateName: '售后满意度周报模板',
    datasetName: '售后服务响应数据集',
    channels: ['邮件网关-运营周报'],
    tags: ['周报', '管理层抄送'],
    triggerSummary: '每周一 09:00 定时推送，失败后 10 分钟重试 1 次',
    nextTriggerTime: '2026-04-28 09:00',
    lastTriggerTime: '2026-04-27 09:00',
    lastDuration: '04分18秒',
    currentPhase: '附件渲染失败，处于补发队列',
    latestSnapshot: '邮件正文生成完成，但 PPT 附件导出失败，重试仍未恢复',
    exceptionReason: '附件渲染服务返回文件大小校验失败，补发队列已生成。',
    successRate: 91.4,
    pushCount: 48,
    successPushCount: 43,
    timeoutCount: 0,
    exceptionCount: 3,
    completedCount: 7,
    runningInstances: 0,
    actionHint: '建议先人工触发补跑，确认附件模板渲染是否恢复。',
    logs: [
      {
        id: '91002-log-1',
        time: '2026-04-27 09:04',
        title: '附件导出失败',
        detail: '渲染引擎返回 “文件大小超限”，当前任务进入补发队列。',
        level: 'error'
      },
      {
        id: '91002-log-2',
        time: '2026-04-27 09:02',
        title: '内容模板渲染完成',
        detail: '周报正文已生成，等待附件输出。',
        level: 'info'
      }
    ],
    reasons: [
      '邮件附件导出体积超出阈值，导致补发队列持续积压。',
      '模板中的图表截图尺寸较大，建议压缩后再补跑。'
    ],
    records: [
      {
        id: '91002-rec-1',
        time: '2026-04-27 09:06',
        operator: '李晨',
        action: '异常确认',
        result: '已定位为附件导出链路问题，等待模板压缩'
      },
      {
        id: '91002-rec-2',
        time: '2026-04-27 09:05',
        operator: '系统',
        action: '生成补发队列',
        result: '已创建邮件补发记录并通知运营组'
      }
    ],
    pushRecords: [
      {
        id: '91002-push-1',
        time: '2026-04-27 09:04',
        channel: 'mail',
        receiver: '运营管理邮箱组',
        content: '售后满意度周报正文已生成，附件导出失败等待补发。',
        status: 'fail',
        event: '邮件附件推送'
      }
    ]
  },
  {
    id: 91003,
    taskCode: 'ITR-MON-91003',
    taskName: '供应商交期预警超时催办',
    state: 'abnormal',
    controlState: 'active',
    owner: '王琳',
    dutyGroup: '供应链协同组',
    taskType: '闭环任务',
    templateName: '供应商交期预警模板',
    datasetName: '供应链协同响应数据集',
    channels: ['门户待办中心', '短信网关-升级通知'],
    tags: ['P2', '催办升级'],
    triggerSummary: '事件触发 + 响应时长 > 4 小时自动催办',
    nextTriggerTime: '等待人工处置',
    lastTriggerTime: '2026-04-27 13:20',
    lastDuration: '02分06秒',
    currentPhase: '供应商经理待办未关闭，超过 SLA 45 分钟',
    latestSnapshot: '南京供应商交期预警已催办 2 次，门户待办仍为处理中',
    exceptionReason: '待办响应超时，短信渠道因签名停用未能发出升级提醒。',
    successRate: 87.2,
    pushCount: 74,
    successPushCount: 64,
    timeoutCount: 4,
    exceptionCount: 1,
    completedCount: 11,
    runningInstances: 0,
    actionHint: '建议恢复短信渠道后立即补发，并对超时待办执行人工升级。',
    logs: [
      {
        id: '91003-log-1',
        time: '2026-04-27 14:05',
        title: '短信升级失败',
        detail: '短信网关签名已停用，升级通知未成功发出。',
        level: 'error'
      },
      {
        id: '91003-log-2',
        time: '2026-04-27 13:40',
        title: '门户待办超时',
        detail: '待办单 TODO-33701 已超过 P2 SLA，自动转入催办状态。',
        level: 'warn'
      }
    ],
    reasons: [
      '门户待办已超时 45 分钟，仍未收到处理结果。',
      '短信升级链路不可用，导致二次提醒未完成闭环。'
    ],
    records: [
      {
        id: '91003-rec-1',
        time: '2026-04-27 14:08',
        operator: '供应链值班员',
        action: '电话催办',
        result: '已联系责任经理，预计 20 分钟内回填处置结果'
      },
      {
        id: '91003-rec-2',
        time: '2026-04-27 13:42',
        operator: '系统',
        action: '自动催办',
        result: '门户待办转为催办状态，但短信升级失败'
      }
    ],
    pushRecords: [
      {
        id: '91003-push-1',
        time: '2026-04-27 13:40',
        channel: 'portal',
        receiver: '供应商经理待办',
        content: '南京供应商交期预警已超 SLA，请 30 分钟内回填处置结果。',
        status: 'success',
        event: '超时催办'
      },
      {
        id: '91003-push-2',
        time: '2026-04-27 14:05',
        channel: 'sms',
        receiver: '供应链值班经理',
        content: '供应商交期预警升级提醒发送失败，短信签名当前不可用。',
        status: 'fail',
        event: '升级提醒'
      }
    ]
  },
  {
    id: 91004,
    taskCode: 'ITR-MON-91004',
    taskName: '经销商客诉闭环回检',
    state: 'completed',
    controlState: 'active',
    owner: '赵阳',
    dutyGroup: '客户运营组',
    taskType: '闭环任务',
    templateName: '客诉闭环结果模板',
    datasetName: '客户服务工单数据集',
    channels: ['门户待办中心', '飞书机器人-生产告警'],
    tags: ['闭环回检', '日报'],
    triggerSummary: '每日 18:00 汇总回检，已关闭工单自动归档',
    nextTriggerTime: '2026-04-27 18:00',
    lastTriggerTime: '2026-04-27 11:10',
    lastDuration: '58秒',
    currentPhase: '本轮已完成归档，等待下一次汇总',
    latestSnapshot: '12 条客诉工单全部回填处置结果，闭环归档已完成',
    exceptionReason: '无',
    successRate: 99.8,
    pushCount: 62,
    successPushCount: 62,
    timeoutCount: 0,
    exceptionCount: 0,
    completedCount: 18,
    runningInstances: 0,
    actionHint: '可查看本轮闭环归档记录，必要时再次人工回检。',
    logs: [
      {
        id: '91004-log-1',
        time: '2026-04-27 11:11',
        title: '闭环结果归档完成',
        detail: '已将 12 条工单的处置结果写回消息中心并归档。',
        level: 'success'
      },
      {
        id: '91004-log-2',
        time: '2026-04-27 11:10',
        title: '调度实例完成',
        detail: 'RUN-20260427-1104 成功执行，未发现异常回执。',
        level: 'success'
      }
    ],
    reasons: [
      '当前无异常，任务已按计划完成闭环回检。'
    ],
    records: [
      {
        id: '91004-rec-1',
        time: '2026-04-27 11:12',
        operator: '系统',
        action: '归档闭环结果',
        result: '归档完成并同步至处置结果看板'
      }
    ],
    pushRecords: [
      {
        id: '91004-push-1',
        time: '2026-04-27 11:11',
        channel: 'portal',
        receiver: '客户运营组',
        content: '12 条客诉工单处置结果已归档，可查看闭环回检摘要。',
        status: 'success',
        event: '闭环归档通知'
      }
    ]
  },
  {
    id: 91005,
    taskCode: 'ITR-MON-91005',
    taskName: '经营快报驾驶舱推送',
    state: 'running',
    controlState: 'paused',
    owner: '周岚',
    dutyGroup: '经营分析组',
    taskType: '单向推送',
    templateName: '经营分析快报模板',
    datasetName: '经营分析周报数据集',
    channels: ['邮件网关-运营周报'],
    tags: ['管理驾驶舱', '已暂停'],
    triggerSummary: '每日上午 08:30 定时推送，暂停后等待人工恢复',
    nextTriggerTime: '等待人工恢复',
    lastTriggerTime: '2026-04-27 08:30',
    lastDuration: '01分08秒',
    currentPhase: '渠道切换评估中，当前自动执行已暂停',
    latestSnapshot: '今日推送已取消，等待调整收件人范围后恢复',
    exceptionReason: '无',
    successRate: 96.2,
    pushCount: 39,
    successPushCount: 37,
    timeoutCount: 0,
    exceptionCount: 0,
    completedCount: 13,
    runningInstances: 0,
    actionHint: '暂停状态下不参与实时执行统计，可手动恢复后继续调度。',
    logs: [
      {
        id: '91005-log-1',
        time: '2026-04-27 10:20',
        title: '任务已暂停',
        detail: '经营驾驶舱收件范围待确认，已暂停自动触发。',
        level: 'warn'
      }
    ],
    reasons: [
      '暂停并非异常，仅为业务范围调整中的人工控制。'
    ],
    records: [
      {
        id: '91005-rec-1',
        time: '2026-04-27 10:20',
        operator: '周岚',
        action: '暂停任务',
        result: '待驾驶舱收件人名单确认后恢复执行'
      }
    ],
    pushRecords: [
      {
        id: '91005-push-1',
        time: '2026-04-27 08:30',
        channel: 'mail',
        receiver: '经营管理邮箱组',
        content: '经营快报推送已暂停，本日不再自动发送驾驶舱摘要。',
        status: 'sending',
        event: '暂停前推送确认'
      }
    ]
  }
];

function cloneMonitorTask(task: ItrMonitorTask): ItrMonitorTask {
  return {
    ...task,
    channels: [...task.channels],
    tags: [...task.tags],
    logs: task.logs.map((item) => ({ ...item })),
    reasons: [...task.reasons],
    records: task.records.map((item) => ({ ...item })),
    pushRecords: task.pushRecords.map((item) => ({ ...item }))
  };
}

const monitorTasks = ref<ItrMonitorTask[]>(initialMonitorTasks.map(cloneMonitorTask));
const activeFilter = ref<TaskFilter>('all');
const activeTaskId = ref<number | null>(monitorTasks.value[0]?.id ?? null);
const drawerOpen = ref(false);
const pushRecordModalOpen = ref(false);
const pushRecordTaskId = ref<number | null>(null);
const activeLane = ref<MonitorState>('running');
const detailTab = ref<'data' | 'logs' | 'records'>('data');
const taskPage = ref(1);
const taskPageSize = 3;

function matchesLane(task: ItrMonitorTask, lane: MonitorState) {
  if (lane === 'running') {
    return task.state === 'running' && task.controlState === 'active';
  }

  return task.state === lane;
}

const filteredTasks = computed(() => {
  if (activeFilter.value === 'all') {
    return monitorTasks.value;
  }

  const lane: MonitorState = activeFilter.value;
  return monitorTasks.value.filter((item) => matchesLane(item, lane));
});

const taskTotalPages = computed(() =>
  Math.max(1, Math.ceil(filteredTasks.value.length / taskPageSize))
);

const pagedTasks = computed(() => {
  const start = (taskPage.value - 1) * taskPageSize;
  return filteredTasks.value.slice(start, start + taskPageSize);
});

watch(
  filteredTasks,
  (items) => {
    if (taskPage.value > taskTotalPages.value) {
      taskPage.value = taskTotalPages.value;
    }

    if (!items.length) {
      activeTaskId.value = monitorTasks.value[0]?.id ?? null;
      return;
    }
  },
  { immediate: true }
);

watch(
  pagedTasks,
  (items) => {
    if (!items.length) {
      return;
    }

    if (!items.some((item) => item.id === activeTaskId.value)) {
      activeTaskId.value = items[0].id;
    }
  },
  { immediate: true }
);

const activeTask = computed(() => monitorTasks.value.find((item) => item.id === activeTaskId.value) ?? null);
const activePushRecordTask = computed(() =>
  monitorTasks.value.find((item) => item.id === pushRecordTaskId.value) ?? activeTask.value
);
const pushRecordRows = computed(() => activePushRecordTask.value?.pushRecords ?? []);
const pushRecordSummary = computed(() => ({
  total: pushRecordRows.value.length,
  success: pushRecordRows.value.filter((item) => item.status === 'success').length,
  fail: pushRecordRows.value.filter((item) => item.status === 'fail').length
}));

const liveExecutionCount = computed(() =>
  monitorTasks.value
    .filter((item) => item.state === 'running' && item.controlState === 'active')
    .reduce((sum, item) => sum + item.runningInstances, 0)
);

const totalPushCount = computed(() => monitorTasks.value.reduce((sum, item) => sum + item.pushCount, 0));
const totalSuccessPushCount = computed(() => monitorTasks.value.reduce((sum, item) => sum + item.successPushCount, 0));
const totalPausedCount = computed(() => monitorTasks.value.filter((item) => item.controlState === 'paused').length);
const runningTaskCount = computed(() => monitorTasks.value.filter((item) => matchesLane(item, 'running')).length);
const abnormalTaskCount = computed(() => monitorTasks.value.filter((item) => matchesLane(item, 'abnormal')).length);
const completedTaskCount = computed(() => monitorTasks.value.filter((item) => matchesLane(item, 'completed')).length);

const pushSuccessRate = computed(() => {
  if (!totalPushCount.value) {
    return 0;
  }

  return (totalSuccessPushCount.value / totalPushCount.value) * 100;
});

const overviewCards = computed(() => [
  {
    label: '实时任务执行数量',
    value: `${liveExecutionCount.value}`,
    note: `${runningTaskCount.value} 个任务正在运行视角内`,
    tone: 'blue'
  },
  {
    label: '推送成功率',
    value: `${pushSuccessRate.value.toFixed(1)}%`,
    note: `${totalSuccessPushCount.value}/${totalPushCount.value} 条消息推送成功`,
    tone: 'emerald'
  },
  {
    label: '异常任务数量',
    value: `${abnormalTaskCount.value}`,
    note: '优先跟进失败链路与异常原因',
    tone: 'red'
  }
]);

const drawerTasks = computed(() => monitorTasks.value.filter((item) => matchesLane(item, activeLane.value)));

const filterTabs = computed(() => [
  { label: '全部任务', value: 'all' as const, count: monitorTasks.value.length },
  { label: '运行中', value: 'running' as const, count: runningTaskCount.value },
  { label: '异常', value: 'abnormal' as const, count: abnormalTaskCount.value },
  { label: '已完成', value: 'completed' as const, count: completedTaskCount.value }
]);

const healthSummary = computed(() => {
  const task = activeTask.value;

  if (!task) {
    return [];
  }

  return [
    { label: '渠道', value: `${task.channels.length} 个`, note: task.channels.join(' / ') },
    { label: '责任人', value: task.owner },
    { label: '推送成功率', value: `${task.successRate.toFixed(1)}%`, note: `${task.successPushCount}/${task.pushCount} 成功` },
    { label: '执行实例', value: `${task.runningInstances} 个`, note: task.currentPhase }
  ];
});

function selectTask(taskId: number) {
  activeTaskId.value = taskId;
}

function handleTaskPageChange(page: number) {
  taskPage.value = page;
}

function viewTaskConfig(taskId: number) {
  activeTaskId.value = taskId;
  void router.push({
    name: 'tasks',
    query: { taskId: String(taskId) }
  });
}

function openPushRecords(taskId: number) {
  activeTaskId.value = taskId;
  pushRecordTaskId.value = taskId;
  pushRecordModalOpen.value = true;
}

function getPushChannelLabel(channel: PushRecordItem['channel']) {
  return pushChannelLabels[channel];
}

function getPushStatusLabel(status: PushRecordItem['status']) {
  return pushStatusLabels[status];
}

function getPushStatusColor(status: PushRecordItem['status']) {
  return pushStatusColors[status];
}

function pushTaskLog(task: ItrMonitorTask, item: TaskLogItem) {
  task.logs.unshift(item);
}

function pushTaskRecord(task: ItrMonitorTask, item: DispositionItem) {
  task.records.unshift(item);
}

function manualTrigger(taskId: number) {
  const task = monitorTasks.value.find((item) => item.id === taskId);

  if (!task) {
    return;
  }

  task.state = 'running';
  task.controlState = 'active';
  task.runningInstances = Math.max(1, task.runningInstances || 0);
  task.lastTriggerTime = '2026-04-27 16:18';
  task.nextTriggerTime = '2026-04-27 16:35';
  task.currentPhase = '人工触发执行中，等待新一轮回执';
  task.latestSnapshot = '监控页已发起补跑，当前链路正在重建执行实例。';
  task.actionHint = '已人工触发，可继续观察最新执行日志与消息回执。';

  pushTaskLog(task, {
    id: `${task.id}-manual-${task.logs.length + 1}`,
    time: '2026-04-27 16:18',
    title: '人工触发执行',
    detail: '监控值班员已在当前页面发起补跑，执行链路重新进入运行中。',
    level: 'info'
  });

  pushTaskRecord(task, {
    id: `${task.id}-record-${task.records.length + 1}`,
    time: '2026-04-27 16:18',
    operator: '监控值班员',
    action: '手动触发执行',
    result: '已提交补跑请求，并恢复为实时监控状态'
  });

  message.success(`${task.taskName} 已手动触发执行`);
}

</script>

<template>
  <div class="monitor-page">
    <!-- <section class="hero-panel">
      <div class="hero-panel__content">
        <span class="hero-panel__eyebrow">ITR 任务监控工作台</span>
        <h2>围绕任务运行状态做实时监控、异常跟踪和处置闭环。</h2>
        <p>
          当前页面聚焦实时任务执行数量、推送成功率、异常任务数量和处置闭环情况，
          并支持对运行中、异常、已超时、已完成任务做更多查看、详情追踪和人工干预。
        </p>
      </div>
      <div class="hero-panel__summary">
        <article>
          <span>当前监控状态</span>
          <strong>实时监控中</strong>
          <small>{{ liveExecutionCount }} 个执行实例在线</small>
        </article>
        <article>
          <span>关注提醒</span>
          <strong>{{ abnormalTaskCount + timeoutTaskCount }} 个重点任务</strong>
          <small>异常与超时任务优先跟进</small>
        </article>
      </div>
    </section> -->

    <section class="overview-grid">
      <article v-for="card in overviewCards" :key="card.label" class="overview-card"
        :class="`overview-card--${card.tone}`">
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <p>{{ card.note }}</p>
      </article>
    </section>



    <section class="workspace-grid">
      <a-card :bordered="false" class="glass-card list-panel">
        <template #title>
          <div class="panel-heading">
            <strong>任务运行工作台</strong>
            <span>按状态查看详细配置信息与执行数据，支持查看详情、手动触发、暂停/恢复</span>
          </div>
        </template>

        <div class="filter-tabs">
          <button v-for="tab in filterTabs" :key="tab.value" type="button" class="filter-tab"
            :class="{ 'is-active': activeFilter === tab.value }" @click="activeFilter = tab.value">
            <span>{{ tab.label }}</span>
            <strong>{{ tab.count }}</strong>
          </button>
        </div>

        <div class="task-list">
          <article v-for="task in pagedTasks" :key="task.id" class="task-card"
            :class="{ 'is-active': activeTaskId === task.id }" @click="selectTask(task.id)">
            <div class="task-card__head">
              <div>
                <span>{{ task.taskCode }}</span>
                <strong>{{ task.taskName }}</strong>
              </div>
              <div class="task-card__badges">
                <span class="state-pill" :class="`state-pill--${task.state}`">{{ stateLabels[task.state] }}</span>
                <span class="control-pill" :class="`control-pill--${task.controlState}`">
                  {{ task.controlState === 'active' ? '自动执行中' : '已暂停' }}
                </span>
              </div>
            </div>

            <p class="task-card__summary">{{ task.latestSnapshot }}</p>

            <div class="task-card__meta">
              <div>
                <span>触发规则</span>
                <strong>{{ task.triggerSummary }}</strong>
              </div>
              <div>
                <span>最近执行</span>
                <strong>{{ task.lastTriggerTime }}</strong>
              </div>
              <div>
                <span>推送成功率</span>
                <strong>{{ task.successRate.toFixed(1) }}%</strong>
              </div>
            </div>

            <div class="task-card__footer">
              <div class="task-card__tags">
                <a-tag v-for="tag in task.tags" :key="tag">{{ tag }}</a-tag>
              </div>
              <div class="task-card__actions">
                <a-button type="link" @click.stop="selectTask(task.id)">查看详情</a-button>
                <a-button type="link" @click.stop="manualTrigger(task.id)">手动触发</a-button>
                <a-button type="link" @click.stop="openPushRecords(task.id)">推送记录</a-button>
              </div>
            </div>
          </article>

          <a-empty v-if="!filteredTasks.length" description="当前筛选条件下暂无任务" />
        </div>

        <div v-if="filteredTasks.length" class="task-pagination">
          <span class="task-pagination__total">
            共 {{ filteredTasks.length }} 个任务，第 {{ taskPage }}/{{ taskTotalPages }} 页
          </span>
          <a-pagination :current="taskPage" :page-size="taskPageSize" :total="filteredTasks.length" size="small"
            :show-size-changer="false" @change="handleTaskPageChange" />
        </div>
      </a-card>

      <a-card v-if="activeTask" :bordered="false" class="glass-card detail-panel">
        <template #title>
          <div class="panel-heading detail-heading">
            <div>
              <strong>{{ activeTask.taskName }}</strong>
              <span>{{ stateDescriptions[activeTask.state] }}</span>
            </div>
            <div class="detail-heading__badges">
              <span class="state-pill" :class="`state-pill--${activeTask.state}`">
                {{ stateLabels[activeTask.state] }}
              </span>
              <span class="control-pill" :class="`control-pill--${activeTask.controlState}`">
                {{ activeTask.controlState === 'active' ? '自动执行中' : '已暂停' }}
              </span>
            </div>
          </div>
        </template>

        <a-alert v-if="activeTask.state === 'abnormal'" show-icon type="warning" :message="activeTask.exceptionReason"
          class="detail-alert" />

        <div class="detail-actions">
          <a-button type="primary" @click="manualTrigger(activeTask.id)">手动触发执行</a-button>
          <a-button @click="viewTaskConfig(activeTask.id)">查看任务配置</a-button>
          <a-button @click="openPushRecords(activeTask.id)">推送记录</a-button>
        </div>

        <div class="detail-metrics">
          <article v-for="item in healthSummary" :key="item.label" class="detail-metric">
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
            <p>{{ item.note }}</p>
          </article>
        </div>

        <section class="detail-section detail-section--tabs">
          <a-tabs v-model:activeKey="detailTab">
            <a-tab-pane key="data" tab="执行数据">
              <div class="detail-section__head detail-section__head--tab">
                <strong>执行数据</strong>
                <span>最新阶段：{{ activeTask.currentPhase }}</span>
              </div>
              <div class="data-pairs">
                <div class="data-pair">
                  <span>上次触发时间</span>
                  <strong>{{ activeTask.lastTriggerTime }}</strong>
                </div>
                <div class="data-pair">
                  <span>下次执行时间</span>
                  <strong>{{ activeTask.nextTriggerTime }}</strong>
                </div>
                <div class="data-pair">
                  <span>执行耗时</span>
                  <strong>{{ activeTask.lastDuration }}</strong>
                </div>
                <div class="data-pair">
                  <span>实时实例数</span>
                  <strong>{{ activeTask.runningInstances }}</strong>
                </div>
              </div>
              <div class="progress-stack">
                <div>
                  <div class="progress-stack__label">
                    <span>推送成功率</span>
                    <strong>{{ activeTask.successRate.toFixed(1) }}%</strong>
                  </div>
                  <a-progress :percent="Number(activeTask.successRate.toFixed(1))" :show-info="false"
                    stroke-color="#176BF8" />
                </div>
              </div>
              <p class="section-tip">{{ activeTask.actionHint }}</p>

              <div class="detail-section__head detail-section__head--tab detail-section__head--nested">
                <strong>异常原因</strong>
                <span>{{ activeTask.reasons.length }} 条说明</span>
              </div>
              <div class="reason-list">
                <article v-for="reason in activeTask.reasons" :key="reason">
                  {{ reason }}
                </article>
              </div>
            </a-tab-pane>

            <a-tab-pane key="logs" tab="执行日志">
              <div class="detail-section__head detail-section__head--tab">
                <strong>执行日志</strong>
                <span>最近 {{ activeTask.logs.length }} 条</span>
              </div>
              <div class="log-list">
                <article v-for="log in activeTask.logs" :key="log.id" class="log-item">
                  <div class="log-item__head">
                    <span class="log-pill" :class="`log-pill--${log.level}`">{{ logLevelLabels[log.level] }}</span>
                    <strong>{{ log.title }}</strong>
                  </div>
                  <p>{{ log.detail }}</p>
                  <small>{{ log.time }}</small>
                </article>
              </div>
            </a-tab-pane>

            <a-tab-pane key="records" tab="处置记录">
              <div class="detail-section__head detail-section__head--tab">
                <strong>处置记录</strong>
                <span>支持留痕审计</span>
              </div>
              <a-timeline>
                <a-timeline-item v-for="record in activeTask.records" :key="record.id">
                  <div class="record-item">
                    <strong>{{ record.action }}</strong>
                    <p>{{ record.result }}</p>
                    <small>{{ record.time }} · {{ record.operator }}</small>
                  </div>
                </a-timeline-item>
              </a-timeline>
            </a-tab-pane>
          </a-tabs>
        </section>
      </a-card>
    </section>

    <a-drawer v-model:open="drawerOpen" :title="`${stateLabels[activeLane]}任务 · 更多查看`" width="540" placement="right">
      <div class="drawer-caption">
        <strong>{{ drawerTasks.length }} 个任务命中当前状态</strong>
        <p>{{ stateDescriptions[activeLane] }}</p>
      </div>

      <div class="drawer-list">
        <article v-for="task in drawerTasks" :key="task.id" class="drawer-task">
          <div class="drawer-task__head">
            <div>
              <span>{{ task.taskCode }}</span>
              <strong>{{ task.taskName }}</strong>
            </div>
            <span class="state-pill" :class="`state-pill--${task.state}`">{{ stateLabels[task.state] }}</span>
          </div>

          <p>{{ task.latestSnapshot }}</p>

          <div class="drawer-task__metrics">
            <div>
              <span>任务配置</span>
              <strong>{{ task.triggerSummary }}</strong>
            </div>
            <div>
              <span>执行日志</span>
              <strong>{{ task.logs[0]?.detail ?? '暂无' }}</strong>
            </div>
            <div>
              <span>异常原因</span>
              <strong>{{ task.exceptionReason }}</strong>
            </div>
            <div>
              <span>处置记录</span>
              <strong>{{ task.records[0]?.result ?? '暂无' }}</strong>
            </div>
          </div>

          <div class="drawer-task__actions">
            <a-button type="link" @click="selectTask(task.id); drawerOpen = false">查看详情</a-button>
            <a-button type="link" @click="manualTrigger(task.id)">手动触发</a-button>
            <a-button type="link" @click="openPushRecords(task.id); drawerOpen = false">推送记录</a-button>
          </div>
        </article>

        <a-empty v-if="!drawerTasks.length" description="当前状态下暂无任务" />
      </div>
    </a-drawer>

    <a-modal
      v-model:open="pushRecordModalOpen"
      :title="`${activePushRecordTask?.taskName ?? '任务'} · 推送记录`"
      width="860px"
      :footer="null"
    >
      <div class="push-record-summary" v-if="activePushRecordTask">
        <article>
          <span>推送总数</span>
          <strong>{{ pushRecordSummary.total }}</strong>
        </article>
        <article>
          <span>成功数</span>
          <strong>{{ pushRecordSummary.success }}</strong>
        </article>
        <article>
          <span>失败数</span>
          <strong>{{ pushRecordSummary.fail }}</strong>
        </article>
      </div>

      <a-table :data-source="pushRecordRows" :pagination="{ pageSize: 5 }" row-key="id" :scroll="{ x: 780 }">
        <a-table-column title="推送时间" data-index="time" key="time" :width="160" />
        <a-table-column title="渠道" key="channel" :width="110">
          <template #default="{ record }">
            <a-tag color="blue">{{ getPushChannelLabel(record.channel) }}</a-tag>
          </template>
        </a-table-column>
        <a-table-column title="推送对象" data-index="receiver" key="receiver" :width="150" />
        <a-table-column title="推送事件" data-index="event" key="event" :width="140" />
        <a-table-column title="消息内容" data-index="content" key="content" :width="260" />
        <a-table-column title="状态" key="status" :width="100">
          <template #default="{ record }">
            <a-tag :color="getPushStatusColor(record.status)">
              {{ getPushStatusLabel(record.status) }}
            </a-tag>
          </template>
        </a-table-column>
      </a-table>
    </a-modal>
  </div>
</template>

<style scoped lang="scss">
.monitor-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
  --page-bg: #eef0fa;
  --panel-border: #dbe3ef;
  --panel-shadow: 0 14px 34px rgba(19, 42, 73, 0.08);
  --title-color: #1a1a38;
  --text-color: #6a6a9f;
  --muted-color: #9797b5;
}

.hero-panel,
.overview-card,
.lane-card,
.task-card,
.detail-metric,
.reason-list article,
.log-item,
.drawer-task {
  border: 1px solid var(--panel-border);
  box-shadow: var(--panel-shadow);
}

.hero-panel {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(320px, 0.85fr);
  gap: 18px;
  padding: 26px;
  border-radius: 24px;
  background:
    radial-gradient(circle at left top, rgba(23, 107, 248, 0.18), transparent 32%),
    linear-gradient(135deg, #ffffff, #f6f9ff);
}

.hero-panel__content,
.hero-panel__summary,
.overview-card,
.lane-card,
.task-card,
.detail-panel,
.detail-section,
.drawer-task,
.drawer-caption {
  display: flex;
  flex-direction: column;
}

.hero-panel__eyebrow,
.overview-card span,
.panel-heading span,
.lane-card span,
.task-card span,
.task-card__summary,
.detail-metric span,
.data-pair span,
.progress-stack__label span,
.section-tip,
.log-item small,
.record-item small,
.drawer-task span,
.drawer-caption p {
  color: var(--text-color);
}

.hero-panel__eyebrow {
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.hero-panel h2,
.overview-card strong,
.lane-card strong,
.task-card strong,
.panel-heading strong,
.detail-metric strong,
.data-pair strong,
.detail-section__head strong,
.log-item strong,
.record-item strong,
.drawer-task strong,
.drawer-caption strong {
  color: var(--title-color);
}

.hero-panel h2 {
  margin: 12px 0 10px;
  font-size: 30px;
  line-height: 1.35;
}

.hero-panel p {
  margin: 0;
  max-width: 760px;
  color: #5f7086;
}

.hero-panel__summary {
  gap: 14px;
}

.hero-panel__summary article {
  padding: 16px 18px;
  border: 1px solid rgba(23, 107, 248, 0.12);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.8);
}

.hero-panel__summary span,
.hero-panel__summary small {
  color: var(--text-color);
}

.hero-panel__summary strong {
  display: block;
  margin: 6px 0;
  color: var(--title-color);
  font-size: 22px;
}

.overview-grid,
.dashboard-grid,
.workspace-grid,
.lane-grid,
.detail-metrics,
.filter-tabs,
.task-card__meta,
.drawer-task__metrics,
.data-pairs {
  display: grid;
  gap: 16px;
}

.overview-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.overview-card {
  padding: 18px;
  border-radius: 18px;
  background: #ffffff;
}

.overview-card strong {
  display: block;
  margin: 10px 0 6px;
  font-size: 28px;
}

.overview-card p,
.lane-card p,
.task-card__summary,
.detail-metric p,
.log-item p,
.record-item p,
.drawer-task p {
  margin: 0;
}

.overview-card--blue {
  background: linear-gradient(160deg, #eef5ff, #ffffff);
}

.overview-card--emerald {
  background: linear-gradient(160deg, #effcf6, #ffffff);
}

.overview-card--red {
  background: linear-gradient(160deg, #fff4f3, #ffffff);
}

.overview-card--gold {
  background: linear-gradient(160deg, #fff9ee, #ffffff);
}

.overview-card--orange {
  background: linear-gradient(160deg, #fff6ef, #ffffff);
}

.overview-card--slate {
  background: linear-gradient(160deg, #f5f7fb, #ffffff);
}

.dashboard-grid {
  grid-template-columns: minmax(0, 1.3fr) minmax(360px, 0.7fr);
}

.glass-card {
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(248, 251, 255, 0.98));
}

.glass-card :deep(.ant-card-head) {
  min-height: auto;
  padding: 18px 20px 0;
  border-bottom: 0;
}

.glass-card :deep(.ant-card-body) {
  padding: 18px 20px 20px;
}

.panel-heading {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.lane-grid {
  grid-template-columns: 1fr;
}

.lane-card {
  padding: 16px;
  border-radius: 18px;
  background: #ffffff;
}

.lane-card--blue {
  background: linear-gradient(160deg, #eff6ff, #ffffff);
}

.lane-card--red {
  background: linear-gradient(160deg, #fff3f1, #ffffff);
}

.lane-card--orange {
  background: linear-gradient(160deg, #fff7ef, #ffffff);
}

.lane-card--emerald {
  background: linear-gradient(160deg, #effcf6, #ffffff);
}

.lane-card__head,
.lane-card__foot,
.task-card__head,
.task-card__footer,
.detail-section__head,
.progress-stack__label,
.drawer-task__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.lane-card__head strong {
  display: block;
  margin-top: 6px;
  font-size: 28px;
}

.lane-card__foot {
  margin-top: 14px;
}

.workspace-grid {
  grid-template-columns: minmax(0, 1.05fr) minmax(360px, 0.95fr);
  align-items: start;
}

.filter-tabs {
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin-bottom: 18px;
}

.filter-tab {
  padding: 14px 16px;
  border: 1px solid var(--panel-border);
  border-radius: 16px;
  background: #f8fbff;
  color: var(--title-color);
  text-align: left;
  cursor: pointer;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.filter-tab span {
  display: block;
  color: var(--text-color);
  font-size: 12px;
}

.filter-tab strong {
  display: block;
  margin-top: 8px;
  font-size: 22px;
}

.filter-tab.is-active {
  border-color: rgba(23, 107, 248, 0.28);
  background: linear-gradient(160deg, #eef5ff, #ffffff);
  box-shadow: 0 10px 24px rgba(23, 107, 248, 0.08);
  transform: translateY(-1px);
}

.task-list,
.reason-list,
.log-list,
.drawer-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.task-card {
  padding: 18px;
  border-radius: 18px;
  background: #ffffff;
  cursor: pointer;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.task-card:hover,
.task-card.is-active {
  border-color: rgba(23, 107, 248, 0.24);
  box-shadow: 0 16px 28px rgba(23, 107, 248, 0.1);
  transform: translateY(-1px);
}

.task-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 18px;
}

.task-pagination__total {
  color: var(--text-color);
  font-size: 12px;
}

.task-card__badges,
.detail-heading__badges {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.task-card__summary {
  margin: 12px 0;
}

.task-card__meta {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin-bottom: 14px;
}

.task-card__meta strong,
.drawer-task__metrics strong {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.5;
}

.task-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.task-card__actions,
.detail-actions,
.drawer-task__actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.detail-panel {
  gap: 18px;
}

.detail-alert {
  margin-bottom: -2px;
}

.detail-actions {
  margin-bottom: 2px;
}

.detail-metrics {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.detail-metric {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fbff;
}

.detail-metric strong {
  display: block;
  margin: 8px 0 4px;
  font-size: 18px;
}

.detail-section {
  gap: 14px;
  padding: 18px;
  border-radius: 18px;
  background: #f8fbff;
}

.detail-section--tabs {
  padding: 8px 18px 18px;
}

.detail-section--tabs :deep(.ant-tabs-nav) {
  margin-bottom: 18px;
}

.detail-section--tabs :deep(.ant-tabs-tab) {
  padding: 10px 0;
}

.data-pairs {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.data-pair strong {
  display: block;
  margin-top: 6px;
}

.progress-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-tip {
  margin: 0;
  color: #5f7086;
}

.detail-section__head--tab {
  margin-bottom: 14px;
}

.detail-section__head--nested {
  margin-top: 18px;
}

.reason-list article,
.log-item,
.drawer-task {
  padding: 14px 16px;
  border-radius: 16px;
  background: #ffffff;
}

.log-item__head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.log-item p,
.record-item p {
  margin: 8px 0 6px;
  color: #5f7086;
}

.record-item strong {
  font-size: 14px;
}

.drawer-caption {
  gap: 6px;
  margin-bottom: 16px;
}

.drawer-task__metrics {
  grid-template-columns: 1fr;
  margin: 12px 0;
}

.push-record-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.push-record-summary article {
  padding: 14px 16px;
  border: 1px solid var(--panel-border);
  border-radius: 16px;
  background: linear-gradient(160deg, #f8fbff, #ffffff);
}

.push-record-summary span {
  color: var(--text-color);
  font-size: 12px;
}

.push-record-summary strong {
  display: block;
  margin-top: 6px;
  color: var(--title-color);
  font-size: 22px;
}

.state-pill,
.control-pill,
.log-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.2;
}

.state-pill--running {
  background: rgba(23, 107, 248, 0.12);
  color: #176bf8;
}

.state-pill--abnormal {
  background: rgba(255, 77, 79, 0.12);
  color: #ff4d4f;
}

.state-pill--completed {
  background: rgba(0, 184, 122, 0.12);
  color: #00b87a;
}

.control-pill--active {
  background: rgba(23, 107, 248, 0.08);
  color: #176bf8;
}

.control-pill--paused {
  background: rgba(151, 151, 181, 0.18);
  color: #6a6a9f;
}

.log-pill--info {
  background: rgba(23, 107, 248, 0.08);
  color: #176bf8;
}

.log-pill--success {
  background: rgba(0, 184, 122, 0.1);
  color: #00b87a;
}

.log-pill--warn {
  background: rgba(250, 173, 20, 0.14);
  color: #ff9100;
}

.log-pill--error {
  background: rgba(255, 77, 79, 0.12);
  color: #ff4d4f;
}

@media (max-width: 1480px) {
  .overview-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 1240px) {

  .hero-panel,
  .dashboard-grid,
  .workspace-grid {
    grid-template-columns: 1fr;
  }

  .filter-tabs {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 820px) {

  .overview-grid,
  .filter-tabs,
  .task-card__meta,
  .detail-metrics,
  .data-pairs {
    grid-template-columns: 1fr;
  }

  .hero-panel {
    padding: 20px;
  }

  .hero-panel h2 {
    font-size: 24px;
  }

  .task-card__head,
  .task-card__footer,
  .detail-section__head,
  .drawer-task__head,
  .task-pagination {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
