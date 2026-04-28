<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue';
import { message, Modal } from 'ant-design-vue';
import type { TablePaginationConfig } from 'ant-design-vue';
import { useRoute, useRouter } from 'vue-router';

import StatusTag from '@/components/StatusTag.vue';
import { channels, dataSourceFieldCatalog, datasets, tasks, templates } from '@/mock/data';
import type { ChannelItem, SourceFieldOption, TaskEventRule, TaskItem, TaskTriggerType, TemplateItem } from '@/types';
import { getTableColumnProps } from '@/utils/table';

type TaskStatusFilter = 'all' | 'attention' | TaskItem['status'];
type TaskTypeFilter = 'all' | TaskItem['taskType'];
type TimeFilter = 'all' | 'today' | 'week';
type TriggerType = TaskTriggerType;
type DrawerMode = 'create' | 'edit' | 'copy';
type TaskStepKey = 'base' | 'template' | 'push' | 'schedule';

interface TaskAuditLog {
  id: number;
  taskId: number;
  time: string;
  operator: string;
  action: string;
  result: string;
}

interface TaskFormState {
  id: number;
  taskCode: string;
  taskName: string;
  taskType: TaskItem['taskType'];
  creator: string;
  remark: string;
  templateIds: number[];
  templateDatasetIds: number[];
  effectiveTime: string;
  slaLevel: string;
  channelIds: number[];
  triggerTypes: TriggerType[];
  triggerLogic: TaskItem['triggerLogic'];
  eventRules: TaskEventRule[];
  triggerSummary: string;
  cronExpression: string;
  retryPolicy: string;
  excludeHoliday: boolean;
  receiverMode: TaskItem['receiverMode'];
  receiversText: string;
}

const clone = <T>(value: T): T => JSON.parse(JSON.stringify(value)) as T;
const nowText = '2026-04-24 11:20';
const route = useRoute();
const router = useRouter();
const taskRows = ref<TaskItem[]>(clone(tasks));
const activeTaskId = ref<number | null>(null);
const keyword = ref('');
const creatorFilter = ref('all');
const statusFilter = ref<TaskStatusFilter>('all');
const typeFilter = ref<TaskTypeFilter>('all');
const timeFilter = ref<TimeFilter>('all');
const templateFilterId = ref<number | null>(null);
const templateFilterName = ref('');
const drawerOpen = ref(false);
const drawerMode = ref<DrawerMode>('create');
const drawerActiveStep = ref<TaskStepKey>('base');
const templateTreeKeyword = ref('');
const testingIds = ref<number[]>([]);
const selectedTaskIds = ref<number[]>([]);
const testModalOpen = ref(false);
const testResult = ref({
  pass: false,
  title: '',
  items: [] as Array<{ label: string; pass: boolean; message: string }>
});
const auditLogs = ref<TaskAuditLog[]>([
  {
    id: 1,
    taskId: 50001,
    time: '2026-04-23 07:40',
    operator: '张敏',
    action: '任务测试',
    result: '测试通过，任务进入可发布状态'
  },
  {
    id: 2,
    taskId: 50001,
    time: '2026-04-23 08:00',
    operator: '张敏',
    action: '发布任务',
    result: '任务已发布为运行中'
  },
  {
    id: 3,
    taskId: 50004,
    time: '2026-04-22 23:10',
    operator: '赵阳',
    action: '任务测试',
    result: '短信渠道不可用，测试未通过'
  }
]);
const pagination = ref<TablePaginationConfig>({
  current: 1,
  pageSize: 5,
  total: taskRows.value.length,
  showSizeChanger: false,
  showTotal: (total) => `共 ${total} 条`
});

const formState = reactive<TaskFormState>({
  id: 0,
  taskCode: '',
  taskName: '',
  taskType: 'single_push',
  creator: '',
  remark: '',
  templateIds: [templates[0].id],
  templateDatasetIds: templates[0].datasetIds ? [...templates[0].datasetIds] : [],
  effectiveTime: '2026-04-25 09:00',
  slaLevel: 'P3',
  channelIds: [channels[0].id],
  triggerTypes: ['schedule'],
  triggerLogic: 'AND',
  eventRules: [],
  triggerSummary: '每日 09:00 定时推送（cron: 0 0 9 * * ?）',
  cronExpression: '0 0 9 * * ?',
  retryPolicy: '失败后 3 分钟重试 2 次',
  excludeHoliday: true,
  receiverMode: 'manual',
  receiversText: '业务负责人,数据运营组'
});

const taskStepOrder: TaskStepKey[] = ['base', 'template', 'push', 'schedule'];
const taskStepItems = [
  {
    key: 'base',
    title: '基础信息',
    description: '任务名称、类型、生效时间和备注'
  },
  {
    key: 'template',
    title: '模板选择',
    description: '内容模板与模板数据集'
  },
  {
    key: 'push',
    title: '推送配置',
    description: '渠道、自定义对象与导入对象'
  },
  {
    key: 'schedule',
    title: '调度配置',
    description: '触发方式、节假日与重试策略'
  }
] as const;

const taskTypeLabels: Record<TaskItem['taskType'], string> = {
  single_push: '单向推送',
  closed_loop: '闭环验证'
};

const triggerTypeLabels: Record<TriggerType, string> = {
  schedule: '定时触发',
  event: '事件驱动',
  api: 'API 触发'
};

const cronPresetOptions = [
  { label: '每小时 05 分', value: '0 5 * * * ?', summary: '每小时第 05 分钟触发' },
  { label: '每日 09:00', value: '0 0 9 * * ?', summary: '每日 09:00 定时推送' },
  { label: '每周一 09:00', value: '0 0 9 ? * MON', summary: '每周一 09:00 定时推送' },
  { label: '每月 1 日 09:00', value: '0 0 9 1 * ?', summary: '每月 1 日 09:00 定时推送' }
] as const;

const slaOptions = [
  { label: 'P1 2小时响应', value: 'P1' },
  { label: 'P2 4小时响应', value: 'P2' },
  { label: 'P3 8小时响应', value: 'P3' }
];

const enabledTaskTemplates = computed(() => templates.filter((item) => item.status === 1));

const templateOptions = computed(() =>
  enabledTaskTemplates.value.map((item) => ({
    label: `${item.templateName}${item.status === 1 ? '' : '（未启用）'}`,
    value: item.id
  }))
);

const taskTemplateDragKey = 'itr-task-template-id';

interface TemplateTreeNode {
  key: string;
  title: string;
  children?: TemplateTreeNode[];
  template?: TemplateItem;
}

function buildTemplateTreeNodes(): TemplateTreeNode[] {
  interface LevelThreeBranch {
    key: string;
    title: string;
    children: Map<string, TemplateTreeNode>;
  }

  interface LevelTwoBranch {
    key: string;
    title: string;
    children: Map<string, LevelThreeBranch>;
  }

  interface LevelOneBranch {
    key: string;
    title: string;
    children: Map<string, LevelTwoBranch>;
  }

  const levelOneMap = new Map<string, LevelOneBranch>();

  enabledTaskTemplates.value.forEach((template) => {
    const assetPath = template.assetCategory;
    if (!assetPath) {
      return;
    }

    const { c1, c2, c3 } = assetPath;
    if (!levelOneMap.has(c1)) {
      levelOneMap.set(c1, {
        key: `asset:${c1}`,
        title: c1,
        children: new Map()
      });
    }

    const levelOne = levelOneMap.get(c1)!;
    if (!levelOne.children.has(c2)) {
      levelOne.children.set(c2, {
        key: `asset:${c1}/${c2}`,
        title: c2,
        children: new Map()
      });
    }

    const levelTwo = levelOne.children.get(c2)!;
    if (!levelTwo.children.has(c3)) {
      levelTwo.children.set(c3, {
        key: `asset:${c1}/${c2}/${c3}`,
        title: c3,
        children: new Map()
      });
    }

    const levelThree = levelTwo.children.get(c3)!;
    levelThree.children.set(`template:${template.id}`, {
      key: `template:${template.id}`,
      title: template.templateName,
      template: template
    });
  });

  const result: TemplateTreeNode[] = [];

  levelOneMap.forEach((levelOne) => {
    const levelOneNode: TemplateTreeNode = {
      key: levelOne.key,
      title: levelOne.title,
      children: []
    };

    levelOne.children.forEach((levelTwo) => {
      const levelTwoNode: TemplateTreeNode = {
        key: levelTwo.key,
        title: levelTwo.title,
        children: []
      };

      levelTwo.children.forEach((levelThree) => {
        const levelThreeNode: TemplateTreeNode = {
          key: levelThree.key,
          title: levelThree.title,
          children: Array.from(levelThree.children.values())
        };

        levelTwoNode.children!.push(levelThreeNode);
      });

      levelOneNode.children!.push(levelTwoNode);
    });

    result.push(levelOneNode);
  });

  return result;
}

const templateTreeNodes = computed(() => buildTemplateTreeNodes());

function filterTemplateTreeNodes(nodes: TemplateTreeNode[], searchText: string): TemplateTreeNode[] {
  const normalized = searchText.trim().toLowerCase();

  if (!normalized) {
    return nodes;
  }

  return nodes.reduce<TemplateTreeNode[]>((result, node) => {
    const children = filterTemplateTreeNodes(node.children ?? [], normalized);
    const matched =
      node.title.toLowerCase().includes(normalized) ||
      node.template?.templateName.toLowerCase().includes(normalized) ||
      node.template?.templateCode.toLowerCase().includes(normalized);

    if (matched || children.length > 0) {
      result.push({
        ...node,
        children
      });
    }

    return result;
  }, []);
}

const filteredTemplateTreeNodes = computed(() => filterTemplateTreeNodes(templateTreeNodes.value, templateTreeKeyword.value));

function countTemplateLeafNodes(nodes?: TemplateTreeNode[]): number {
  if (!nodes?.length) {
    return 0;
  }

  return nodes.reduce((total, node) => {
    if (node.template) {
      return total + 1;
    }

    return total + countTemplateLeafNodes(node.children);
  }, 0);
}

const channelOptions = computed(() =>
  channels.map((item) => ({
    label: `${item.channelName}${item.channelStatus === 1 ? '' : '（不可用）'}`,
    value: item.id
  }))
);

const operatorLabels: Record<TaskEventRule['operator'], string> = {
  gt: '大于',
  gte: '大于等于',
  lt: '小于',
  lte: '小于等于',
  eq: '等于',
  neq: '不等于',
  contains: '包含',
  between: '区间'
};

const operatorOptions = Object.entries(operatorLabels).map(([value, label]) => ({ label, value }));

const formTemplates = computed(() =>
  formState.templateIds
    .map((templateId) => templates.find((item) => item.id === templateId))
    .filter(Boolean) as TemplateItem[]
);
const primaryFormTemplate = computed(() => formTemplates.value[0] ?? null);

const availableTemplateDatasets = computed(() => {
  const datasetMap = new Map<number, (typeof datasets)[number]>();

  formTemplates.value.forEach((template) => {
    template.datasetIds.forEach((datasetId) => {
      const matched = datasets.find((item) => item.id === datasetId);
      if (matched?.status === 1) {
        datasetMap.set(matched.id, matched);
      }
    });
  });

  return Array.from(datasetMap.values());
});

const selectedTemplateDatasets = computed(() =>
  formState.templateDatasetIds
    .map((datasetId) => availableTemplateDatasets.value.find((item) => item.id === datasetId))
    .filter(Boolean)
);

const eventFieldOptions = computed(() => {
  const fieldOptions: Array<{
    label: string;
    value: string;
    datasetId: number;
    field: SourceFieldOption;
  }> = [];

  selectedTemplateDatasets.value.forEach((dataset) => {
    if (!dataset) {
      return;
    }

    (dataSourceFieldCatalog[dataset.sourceId] ?? []).forEach((field) => {
      fieldOptions.push({
        label: `${dataset.datasetName} / ${field.title} (${field.key})`,
        value: `${dataset.id}:${field.key}`,
        datasetId: dataset.id,
        field
      });
    });
  });

  return fieldOptions;
});

const hasEventTrigger = computed(() => formState.triggerTypes.includes('event'));
const hasScheduleTrigger = computed(() => formState.triggerTypes.includes('schedule'));

const creatorOptions = computed(() => [
  { label: '全部创建人', value: 'all' },
  ...Array.from(new Set(taskRows.value.map((item) => item.creator))).map((creator) => ({
    label: creator,
    value: creator
  }))
]);

function isAttentionTask(item: TaskItem) {
  return item.status === 4 || item.exceptionCount > 0 || (!item.lastTestPassed && item.status !== 0);
}

function matchCreateTime(item: TaskItem) {
  if (timeFilter.value === 'all') {
    return true;
  }

  if (timeFilter.value === 'today') {
    return item.createTime.startsWith('2026-04-24');
  }

  return item.createTime >= '2026-04-18 00:00';
}

const filteredTasks = computed(() => {
  const query = keyword.value.trim().toLowerCase();

  return taskRows.value.filter((item) => {
    const matchKeyword =
      !query ||
      item.taskName.toLowerCase().includes(query) ||
      item.taskCode.toLowerCase().includes(query) ||
      item.templateName.toLowerCase().includes(query) ||
      item.creator.toLowerCase().includes(query);
    const matchTemplate = templateFilterId.value === null || item.templateId === templateFilterId.value;
    const matchStatus =
      statusFilter.value === 'all' ||
      (statusFilter.value === 'attention' ? isAttentionTask(item) : item.status === statusFilter.value);
    const matchType = typeFilter.value === 'all' || item.taskType === typeFilter.value;
    const matchCreator = creatorFilter.value === 'all' || item.creator === creatorFilter.value;
    const matchTime = matchCreateTime(item);

    return matchKeyword && matchTemplate && matchStatus && matchType && matchCreator && matchTime;
  });
});

const pagedTasks = computed(() => {
  const current = Number(pagination.value.current ?? 1);
  const pageSize = Number(pagination.value.pageSize ?? 5);
  const start = (current - 1) * pageSize;

  pagination.value.total = filteredTasks.value.length;

  return filteredTasks.value.slice(start, start + pageSize);
});

const activeTask = computed<TaskItem | null>(() => {
  if (activeTaskId.value === null) {
    return null;
  }

  return taskRows.value.find((item) => item.id === activeTaskId.value) ?? null;
});

const hasActiveTask = computed(() => activeTask.value !== null);
const selectedTemplate = computed(() =>
  activeTask.value ? templates.find((item) => item.id === activeTask.value?.templateId) : undefined
);
const selectedChannels = computed(() =>
  activeTask.value ? (activeTask.value.channelIds.map(getChannelById).filter(Boolean) as ChannelItem[]) : []
);
const selectedSummary = computed(() =>
  activeTask.value
    ? `已选中 ${activeTask.value.taskName}，右侧查看详情`
    : `筛选命中 ${filteredTasks.value.length} 个任务，点击列表数据查看详情`
);
const canEditActive = computed(() => (activeTask.value ? activeTask.value.status !== 2 : false));
const canDeleteActive = computed(() =>
  activeTask.value ? [0, 3].includes(activeTask.value.status) && activeTask.value.lastRunTime === '-' : false
);
const canPublishActive = computed(() => (activeTask.value ? [0, 1, 3].includes(activeTask.value.status) : false));
const activeAuditLogs = computed(() =>
  activeTask.value ? auditLogs.value.filter((item) => item.taskId === activeTask.value?.id).slice(0, 4) : []
);
const selectedTasks = computed(() => taskRows.value.filter((item) => selectedTaskIds.value.includes(item.id)));
const rowSelection = computed(() => ({
  selectedRowKeys: selectedTaskIds.value,
  onChange: (keys: Array<string | number>) => {
    selectedTaskIds.value = keys.map(Number);
  }
}));
const compactTotalPages = computed(() => {
  const pageSize = Number(pagination.value.pageSize ?? 5);
  return Math.max(1, Math.ceil(filteredTasks.value.length / pageSize));
});
const hasTemplateRouteFilter = computed(() => templateFilterId.value !== null);

const overviewMetrics = computed(() => {
  const total = taskRows.value.length;
  const pending = taskRows.value.filter((item) => item.status === 1).length;
  const running = taskRows.value.filter((item) => item.status === 2).length;
  const stopped = taskRows.value.filter((item) => item.status === 3).length;
  const abnormal = taskRows.value.filter((item) => item.status === 4 || item.exceptionCount > 0).length;

  return [
    { label: '全部任务', value: total, filter: 'all' as TaskStatusFilter, hint: '当前纳管的推送任务总数' },
    { label: '待启用', value: pending, filter: 1 as TaskStatusFilter, hint: '已保存配置，等待发布启用' },
    { label: '运行中', value: running, filter: 2 as TaskStatusFilter, hint: '按触发规则自动执行' },
    { label: '已停用', value: stopped, filter: 3 as TaskStatusFilter, hint: '暂停执行，可继续维护配置' },
    { label: '异常关注', value: abnormal, filter: 'attention' as TaskStatusFilter, hint: '测试失败、执行异常或渠道不可用' }
  ];
});

const activeHealthItems = computed(() => {
  if (!activeTask.value) {
    return [];
  }

  return [
    {
      label: '模板引用状态',
      pass: selectedTemplate.value?.status === 1,
      message:
        selectedTemplate.value?.status === 1
          ? `${selectedTemplate.value.templateName} 已启用`
          : '关联模板未启用，发布前需切换为启用模板'
    },
    {
      label: '推送渠道可用性',
      pass: selectedChannels.value.length > 0 && selectedChannels.value.every((item) => item.channelStatus === 1),
      message:
        selectedChannels.value.length > 0
          ? selectedChannels.value.map((item) => `${item.channelName}/${item.channelStatus === 1 ? '可用' : '不可用'}`).join('、')
          : '尚未配置推送渠道'
    },
    {
      label: '接收对象完整性',
      pass: activeTask.value.receivers.length > 0,
      message: activeTask.value.receivers.length ? activeTask.value.receivers.join('、') : '至少配置一个接收对象'
    },
    {
      label: '最近测试结果',
      pass: activeTask.value.lastTestPassed,
      message: activeTask.value.lastTestTime ? `最近测试：${activeTask.value.lastTestTime}` : '尚未执行任务测试'
    }
  ];
});

const activeDetailItems = computed(() => {
  if (!activeTask.value) {
    return [];
  }

  return [
    { label: '任务类型', value: taskTypeLabels[activeTask.value.taskType] },
    { label: '触发方式', value: getTriggerTypeText(activeTask.value.triggerTypes) },
    { label: '触发规则', value: activeTask.value.triggerSummary },
    ...(activeTask.value.triggerTypes.includes('schedule')
      ? [{ label: 'Cron 表达式', value: activeTask.value.cronExpression || '-' }]
      : []),
    { label: 'SLA 级别', value: activeTask.value.slaLevel },
    { label: '生效时间', value: activeTask.value.effectiveTime },
    { label: '下次执行', value: activeTask.value.nextRunTime },
    { label: '重试策略', value: activeTask.value.retryPolicy },
    { label: '节假日剔除', value: activeTask.value.excludeHoliday ? '启用' : '不启用' }
  ];
});

const isDrawerCreateMode = computed(() => drawerMode.value === 'create');
const isDrawerFreeStepMode = computed(() => drawerMode.value === 'edit' || drawerMode.value === 'copy');
const drawerCurrentStepIndex = computed(() =>
  Math.max(0, taskStepOrder.indexOf(drawerActiveStep.value))
);
const drawerCanGoPrevious = computed(() => drawerCurrentStepIndex.value > 0);
const drawerCanGoNext = computed(() => drawerCurrentStepIndex.value < taskStepOrder.length - 1);
const drawerStepTitle = computed(() =>
  drawerMode.value === 'edit' ? '编辑任务步骤' : drawerMode.value === 'copy' ? '复制任务步骤' : '新增任务步骤'
);
const drawerStepHint = computed(() => {
  if (isDrawerCreateMode.value) {
    return '新增任务需按步骤完成配置，当前步骤补齐后才能进入下一步。';
  }
  return '编辑和复制支持自由切换步骤，修改后可直接保存。';
});

function validateTaskStep(step: TaskStepKey, showMessage: boolean) {
  const receivers = parseReceivers(formState.receiversText);
  const eventRuleValid =
    !hasEventTrigger.value ||
    formState.eventRules.every((item) => item.datasetId && item.fieldKey && item.operator && item.compareValue.trim());
  const cronValid = !hasScheduleTrigger.value || isCronExpressionValid(formState.cronExpression);

  if (step === 'base') {
    if (!formState.taskName.trim()) {
      if (showMessage) {
        message.warning('请先填写任务名称。');
      }
      return false;
    }
    if (!formState.effectiveTime.trim()) {
      if (showMessage) {
        message.warning('请先填写生效时间。');
      }
      return false;
    }
    if (formState.taskType === 'closed_loop' && !formState.slaLevel) {
      if (showMessage) {
        message.warning('闭环验证任务需要设置处置级别。');
      }
      return false;
    }
  }

  if (step === 'template') {
    if (!formState.templateIds.length) {
      if (showMessage) {
        message.warning('请至少选择一个关联内容模板。');
      }
      return false;
    }
    if (!formState.templateDatasetIds.length) {
      if (showMessage) {
        message.warning('请至少选择一个模板数据集。');
      }
      return false;
    }
  }

  if (step === 'push') {
    if (!formState.channelIds.length) {
      if (showMessage) {
        message.warning('请至少选择一个推送渠道。');
      }
      return false;
    }
    if (!receivers.length) {
      if (showMessage) {
        message.warning('请先补充接收对象。');
      }
      return false;
    }
  }

  if (step === 'schedule') {
    if (!formState.triggerTypes.length) {
      if (showMessage) {
        message.warning('请至少配置一种触发方式。');
      }
      return false;
    }
    if (!cronValid) {
      if (showMessage) {
        message.warning('请填写合法的 Cron 表达式。');
      }
      return false;
    }
    if (!eventRuleValid) {
      if (showMessage) {
        message.warning('请补齐事件触发规则的字段、运算符和比较值。');
      }
      return false;
    }
    if (!formState.retryPolicy) {
      if (showMessage) {
        message.warning('请先选择重试策略。');
      }
      return false;
    }
    if (!formState.triggerSummary.trim()) {
      if (showMessage) {
        message.warning('请先填写触发规则摘要。');
      }
      return false;
    }
  }

  return true;
}

const isFormValid = computed(() => {
  return (
    validateTaskStep('base', false) &&
    validateTaskStep('template', false) &&
    validateTaskStep('push', false) &&
    validateTaskStep('schedule', false)
  );
});

watch(
  () => route.query,
  (query) => {
    const rawTemplateId = Array.isArray(query.templateId) ? query.templateId[0] : query.templateId;
    const rawTemplateName = Array.isArray(query.templateName) ? query.templateName[0] : query.templateName;
    const nextTemplateId = rawTemplateId ? Number(rawTemplateId) : Number.NaN;

    templateFilterId.value = Number.isNaN(nextTemplateId) ? null : nextTemplateId;
    templateFilterName.value = rawTemplateName ? String(rawTemplateName) : '';
  },
  { immediate: true }
);

watch(filteredTasks, (list) => {
  if (!list.length) {
    activeTaskId.value = null;
    return;
  }

  if (activeTaskId.value !== null && !list.some((item) => item.id === activeTaskId.value)) {
    activeTaskId.value = null;
  }
});

watch([keyword, creatorFilter, statusFilter, typeFilter, timeFilter], () => {
  pagination.value.current = 1;
});

watch(hasActiveTask, (value) => {
  pagination.value.current = 1;
  pagination.value.pageSize = value ? 3 : 5;
});

watch(
  () => [...formState.templateIds],
  () => {
    syncTemplateDatasetSelection();
    const validValues = new Set(eventFieldOptions.value.map((item) => item.value));
    formState.eventRules = formState.eventRules.filter((item) => validValues.has(buildRuleValue(item) ?? ''));

    if (hasEventTrigger.value && !formState.eventRules.length && eventFieldOptions.value.length) {
      formState.eventRules = [createDefaultEventRule()];
    }
  }
);

watch(
  () => [...formState.triggerTypes],
  (triggerTypes) => {
    if (triggerTypes.includes('event') && !formState.eventRules.length && eventFieldOptions.value.length) {
      formState.eventRules = [createDefaultEventRule()];
    }
  }
);

function isCronExpressionValid(value: string) {
  const segments = value.trim().split(/\s+/).filter(Boolean);
  return segments.length === 6 || segments.length === 7;
}

function getChannelById(channelId: number) {
  return channels.find((item) => item.id === channelId);
}

function getTaskTypeLabel(taskType: TaskItem['taskType']) {
  return taskTypeLabels[taskType];
}

function getTriggerTypeText(triggerTypes: TriggerType[]) {
  return triggerTypes.map((item) => triggerTypeLabels[item]).join('、');
}

function getEventRuleText(rule: TaskEventRule) {
  const dataset = datasets.find((item) => item.id === rule.datasetId);

  return `${dataset?.datasetName ?? '未知数据集'} / ${rule.fieldTitle} ${operatorLabels[rule.operator]} ${rule.compareValue}`;
}

function findEventField(value: string) {
  return eventFieldOptions.value.find((item) => item.value === value);
}

function buildRuleValue(rule: TaskEventRule) {
  return rule.datasetId && rule.fieldKey ? `${rule.datasetId}:${rule.fieldKey}` : undefined;
}

function createDefaultEventRule(): TaskEventRule {
  const firstField = eventFieldOptions.value[0];

  return {
    id: `rule-${Date.now()}-${Math.random().toString(16).slice(2, 6)}`,
    datasetId: firstField?.datasetId ?? 0,
    fieldKey: firstField?.field.key ?? '',
    fieldTitle: firstField?.field.title ?? '',
    fieldType: firstField?.field.type ?? '',
    operator: firstField?.field.type === 'string' ? 'contains' : 'gt',
    compareValue: firstField?.field.type === 'percent' ? '8%' : ''
  };
}

function addEventRule() {
  if (!eventFieldOptions.value.length) {
    message.warning('当前内容模板未绑定可配置事件规则的数据集字段');
    return;
  }

  formState.eventRules = [...formState.eventRules, createDefaultEventRule()];
}

function removeEventRule(ruleId: string) {
  formState.eventRules = formState.eventRules.filter((item) => item.id !== ruleId);
}

function updateEventRuleField(rule: TaskEventRule, value: string) {
  const matched = findEventField(value);

  if (!matched) {
    return;
  }

  rule.datasetId = matched.datasetId;
  rule.fieldKey = matched.field.key;
  rule.fieldTitle = matched.field.title;
  rule.fieldType = matched.field.type;
  rule.operator = matched.field.type === 'string' ? 'contains' : 'gt';
  rule.compareValue = matched.field.type === 'percent' ? '8%' : '';
}

function handleEventRuleFieldChange(rule: TaskEventRule, value: unknown) {
  updateEventRuleField(rule, String(value));
}

function applyCronPreset(value: string, summary: string) {
  formState.cronExpression = value;
  if (!formState.triggerSummary.trim() || formState.triggerSummary.includes('cron:')) {
    formState.triggerSummary = `${summary}（cron: ${value}）`;
  }
}

function addAuditLog(taskId: number, operator: string, action: string, result: string) {
  auditLogs.value = [
    {
      id: Date.now(),
      taskId,
      time: nowText,
      operator: operator || '当前用户',
      action,
      result
    },
    ...auditLogs.value
  ];
}

function buildTaskCode() {
  const maxId = taskRows.value.reduce((max, item) => Math.max(max, item.id), 50000) + 1;

  return `ITR-TASK-${maxId}`;
}

function parseReceivers(value: string) {
  return value
    .split(/[,，\n]/)
    .map((item) => item.trim())
    .filter(Boolean);
}

function parseUploadReceivers() {
  const parsed = ['华东区售后群', '区域总监', '数据运营负责人', '门户待办责任人'];
  const current = parseReceivers(formState.receiversText);
  const merged = Array.from(new Set([...current, ...parsed]));

  formState.receiversText = merged.join(',');
  formState.receiverMode = 'upload';
  message.success(`已解析 ${parsed.length} 个接收对象，可继续人工调整`);
}

function handleTemplateDragStart(event: DragEvent, templateId: number): void {
  event.dataTransfer?.setData(taskTemplateDragKey, String(templateId));
  event.dataTransfer?.setData('text/plain', String(templateId));
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'copy';
  }
}

function addTemplateToSelection(templateId: number): void {
  const template = enabledTaskTemplates.value.find((item) => item.id === templateId);
  if (template) {
    if (!formState.templateIds.includes(templateId)) {
      formState.templateIds.push(templateId);
      message.success(`已关联模板：${template.templateName}`);
    } else {
      message.info(`模板 ${template.templateName} 已存在`);
    }
  }
}

function removeTemplateFromSelection(templateId: number): void {
  const template = templates.find((item) => item.id === templateId);
  if (template) {
    formState.templateIds = formState.templateIds.filter((id) => id !== templateId);
    message.success(`已移除模板：${template.templateName}`);
  }
}

function syncTemplateDatasetSelection() {
  const availableIds = availableTemplateDatasets.value.map((item) => item.id);
  const availableIdSet = new Set(availableIds);
  const nextIds = formState.templateDatasetIds.filter((datasetId) => availableIdSet.has(datasetId));

  formState.templateDatasetIds = nextIds.length ? nextIds : availableIds;
}

function toggleTemplateDatasetSelection(datasetId: number) {
  if (!availableTemplateDatasets.value.some((item) => item.id === datasetId)) {
    return;
  }

  if (formState.templateDatasetIds.includes(datasetId)) {
    const nextIds = formState.templateDatasetIds.filter((item) => item !== datasetId);
    formState.templateDatasetIds = nextIds.length ? nextIds : [datasetId];
    return;
  }

  formState.templateDatasetIds = [...formState.templateDatasetIds, datasetId];
}

function selectAllTemplateDatasets() {
  formState.templateDatasetIds = availableTemplateDatasets.value.map((item) => item.id);
}

function handleTemplateDrop(event: DragEvent): void {
  event.preventDefault();
  const rawTemplateId =
    event.dataTransfer?.getData(taskTemplateDragKey) || event.dataTransfer?.getData('text/plain');
  const templateId = Number(rawTemplateId);

  if (Number.isNaN(templateId)) {
    return;
  }

  addTemplateToSelection(templateId);
}

function ensureVisiblePage(taskId: number) {
  const pageSize = Number(pagination.value.pageSize ?? 5);
  const index = filteredTasks.value.findIndex((item) => item.id === taskId);

  if (index >= 0) {
    pagination.value.current = Math.floor(index / pageSize) + 1;
  }
}

function setActive(taskId: number) {
  activeTaskId.value = taskId;
  ensureVisiblePage(taskId);
}

function closeActiveTask() {
  activeTaskId.value = null;
}

function getTableRowProps(record: TaskItem) {
  return {
    class: activeTaskId.value === record.id ? 'task-row is-active' : 'task-row',
    onClick: () => setActive(record.id)
  };
}

function toggleSelectedTask(taskId: number, checked: boolean) {
  if (checked) {
    if (!selectedTaskIds.value.includes(taskId)) {
      selectedTaskIds.value = [...selectedTaskIds.value, taskId];
    }
    return;
  }

  selectedTaskIds.value = selectedTaskIds.value.filter((item) => item !== taskId);
}

function handleCompactSelectionChange(taskId: number, event: Event) {
  toggleSelectedTask(taskId, (event.target as HTMLInputElement).checked);
}

function resolveTask(record?: TaskItem | null) {
  const target = record ?? activeTask.value;

  if (!target) {
    message.warning('请先从列表选择任务');
    return null;
  }

  return target;
}

function resetFilters() {
  keyword.value = '';
  creatorFilter.value = 'all';
  statusFilter.value = 'all';
  typeFilter.value = 'all';
  timeFilter.value = 'all';
  clearTemplateRouteFilter();
}

function clearTemplateRouteFilter() {
  if (templateFilterId.value === null && !templateFilterName.value) {
    return;
  }

  const nextQuery = { ...route.query };
  delete nextQuery.templateId;
  delete nextQuery.templateName;
  void router.replace({ query: nextQuery });
}

function handleTableChange(page: TablePaginationConfig) {
  pagination.value.current = page.current ?? 1;
  pagination.value.pageSize = page.pageSize ?? 5;
}

function handleCompactPageChange(page: number) {
  pagination.value.current = page;
}

function goCompactPrevPage() {
  const current = Number(pagination.value.current ?? 1);
  pagination.value.current = Math.max(1, current - 1);
}

function goCompactNextPage() {
  const current = Number(pagination.value.current ?? 1);
  pagination.value.current = Math.min(compactTotalPages.value, current + 1);
}

function resetForm() {
  const defaultTemplate = enabledTaskTemplates.value[0] ?? templates[0];

  Object.assign(formState, {
    id: 0,
    taskCode: buildTaskCode(),
    taskName: '',
    taskType: 'single_push',
    creator: '',
    remark: '',
    templateIds: [defaultTemplate.id],
    templateDatasetIds: [...defaultTemplate.datasetIds],
    effectiveTime: '2026-04-25 09:00',
    slaLevel: 'P3',
    channelIds: channels.filter((item) => item.channelStatus === 1).slice(0, 1).map((item) => item.id),
    triggerTypes: ['schedule'],
    triggerLogic: 'AND',
    eventRules: [],
    triggerSummary: '每日 09:00 定时推送（cron: 0 0 9 * * ?）',
    cronExpression: '0 0 9 * * ?',
    retryPolicy: '失败后 3 分钟重试 2 次',
    excludeHoliday: true,
    receiverMode: 'manual',
    receiversText: '业务负责人,数据运营组'
  });
}

function handleDrawerStepChange(nextKey: string) {
  const nextStep = nextKey as TaskStepKey;

  if (isDrawerFreeStepMode.value) {
    drawerActiveStep.value = nextStep;
    return;
  }

  const currentIndex = taskStepOrder.indexOf(drawerActiveStep.value);
  const nextIndex = taskStepOrder.indexOf(nextStep);

  if (nextIndex <= currentIndex) {
    drawerActiveStep.value = nextStep;
    return;
  }

  for (let index = currentIndex; index < nextIndex; index += 1) {
    if (!validateTaskStep(taskStepOrder[index], true)) {
      return;
    }
  }

  drawerActiveStep.value = nextStep;
}

function goToPreviousDrawerStep() {
  const currentIndex = taskStepOrder.indexOf(drawerActiveStep.value);

  if (currentIndex <= 0) {
    return;
  }

  drawerActiveStep.value = taskStepOrder[currentIndex - 1];
}

function goToNextDrawerStep() {
  const currentIndex = taskStepOrder.indexOf(drawerActiveStep.value);

  if (currentIndex < 0 || currentIndex >= taskStepOrder.length - 1) {
    return;
  }

  if (isDrawerCreateMode.value && !validateTaskStep(taskStepOrder[currentIndex], true)) {
    return;
  }

  drawerActiveStep.value = taskStepOrder[currentIndex + 1];
}

function fillForm(record: TaskItem, mode: DrawerMode) {
  const recordTemplate = templates.find((item) => item.id === record.templateId);

  Object.assign(formState, {
    id: mode === 'copy' ? 0 : record.id,
    taskCode: mode === 'copy' ? buildTaskCode() : record.taskCode,
    taskName: mode === 'copy' ? `${record.taskName} 副本` : record.taskName,
    taskType: record.taskType,
    creator: record.creator,
    remark: record.remark,
    templateIds: [record.templateId],
    templateDatasetIds: [...(record.templateDatasetIds?.length ? record.templateDatasetIds : recordTemplate?.datasetIds ?? [])],
    effectiveTime: record.effectiveTime,
    slaLevel: record.slaLevel,
    channelIds: [...record.channelIds],
    triggerTypes: [...record.triggerTypes],
    triggerLogic: record.triggerLogic,
    eventRules: clone(record.eventRules),
    triggerSummary: record.triggerSummary,
    cronExpression: record.cronExpression,
    retryPolicy: record.retryPolicy,
    excludeHoliday: record.excludeHoliday,
    receiverMode: record.receiverMode,
    receiversText: record.receivers.join(',')
  });
}

function openCreateDrawer() {
  drawerMode.value = 'create';
  drawerActiveStep.value = 'base';
  resetForm();
  drawerOpen.value = true;
}

function openEditDrawer(record?: TaskItem | null) {
  const target = resolveTask(record);

  if (!target) {
    return;
  }

  if (target.status === 2) {
    message.warning('运行中任务需先停用，才能修改核心配置');
    return;
  }

  drawerMode.value = 'edit';
  drawerActiveStep.value = 'base';
  fillForm(target, 'edit');
  drawerOpen.value = true;
}

function openCopyDrawer(record?: TaskItem | null) {
  const target = resolveTask(record);

  if (!target) {
    return;
  }

  drawerMode.value = 'copy';
  drawerActiveStep.value = 'base';
  fillForm(target, 'copy');
  drawerOpen.value = true;
}

function closeDrawer() {
  drawerActiveStep.value = 'base';
  drawerOpen.value = false;
}

function buildTaskFromForm(base?: TaskItem): TaskItem {
  const primaryTemplateId = formState.templateIds[0] ?? templates[0]?.id ?? 0;
  const template = templates.find((item) => item.id === primaryTemplateId) ?? templates[0];
  const receivers = parseReceivers(formState.receiversText);

  return {
    id: base?.id ?? Date.now(),
    taskCode: formState.taskCode.trim(),
    taskName: formState.taskName.trim(),
    taskType: formState.taskType,
    creator: formState.creator.trim(),
    createTime: base?.createTime ?? nowText,
    updateTime: nowText,
    remark: formState.remark.trim(),
    templateId: primaryTemplateId,
    templateName: template.templateName,
    templateDatasetIds: [...formState.templateDatasetIds],
    status: base?.status ?? 0,
    effectiveTime: formState.effectiveTime.trim(),
    slaLevel: formState.slaLevel,
    channelIds: [...formState.channelIds],
    triggerTypes: [...formState.triggerTypes],
    triggerLogic: formState.triggerLogic,
    eventRules: clone(formState.eventRules),
    cronExpression: formState.cronExpression.trim(),
    retryPolicy: formState.retryPolicy.trim(),
    excludeHoliday: formState.excludeHoliday,
    lastTestPassed: false,
    lastTestTime: base?.lastTestTime ?? '',
    lastRunTime: base?.lastRunTime ?? '-',
    nextRunTime: base?.nextRunTime ?? '-',
    successRate: base?.successRate ?? '0%',
    exceptionCount: base?.exceptionCount ?? 0,
    receiverMode: formState.receiverMode,
    receivers,
    triggerSummary: formState.triggerSummary.trim()
  };
}

function saveTask() {
  if (!isFormValid.value) {
    message.error('请补齐任务名称、模板与数据集、推送渠道、接收对象和调度规则');
    return;
  }

  if (drawerMode.value === 'edit') {
    const targetIndex = taskRows.value.findIndex((item) => item.id === formState.id);

    if (targetIndex < 0) {
      return;
    }

    const oldTask = taskRows.value[targetIndex];
    taskRows.value[targetIndex] = buildTaskFromForm(oldTask);
    taskRows.value[targetIndex].status = oldTask.status === 3 ? 3 : 1;
    activeTaskId.value = oldTask.id;
    addAuditLog(oldTask.id, formState.creator, '更新任务', '核心配置已更新，最近测试结果已失效');
    closeDrawer();
    message.success(`已更新任务 ${taskRows.value[targetIndex].taskName}`);
    return;
  }

  const nextTask = buildTaskFromForm();

  taskRows.value = [nextTask, ...taskRows.value];
  activeTaskId.value = nextTask.id;
  pagination.value.current = 1;
  addAuditLog(nextTask.id, nextTask.creator, drawerMode.value === 'copy' ? '复制任务' : '新增任务', '任务已保存为草稿');
  closeDrawer();
  message.success(drawerMode.value === 'copy' ? '任务副本已创建' : '任务草稿已创建');
}

function buildTestItems(record: TaskItem) {
  const template = templates.find((item) => item.id === record.templateId);
  const taskChannels = record.channelIds.map(getChannelById).filter(Boolean) as ChannelItem[];

  return [
    {
      label: '取数与模板渲染',
      pass: template?.status === 1,
      message: template?.status === 1 ? '模板已启用，变量定义可用于渲染' : '模板未启用或已停用'
    },
    {
      label: '渠道发送链路',
      pass: taskChannels.length > 0 && taskChannels.every((item) => item.channelStatus === 1),
      message:
        taskChannels.length > 0
          ? taskChannels.map((item) => `${item.channelName}/${item.channelStatus === 1 ? '可用' : '不可用'}`).join('、')
          : '未配置渠道'
    },
    {
      label: '接收对象解析',
      pass: record.receivers.length > 0,
      message: record.receivers.length ? `已解析 ${record.receivers.length} 个接收对象` : '接收对象为空'
    },
    {
      label: '定时触发配置',
      pass: !record.triggerTypes.includes('schedule') || isCronExpressionValid(record.cronExpression),
      message: record.triggerTypes.includes('schedule')
        ? `Cron 表达式：${record.cronExpression || '未配置'}`
        : '当前任务未启用定时触发'
    },
    {
      label: '事件触发规则',
      pass:
        !record.triggerTypes.includes('event') ||
        (record.eventRules.length > 0 && record.eventRules.every((item) => item.fieldKey && item.compareValue)),
      message: record.triggerTypes.includes('event')
        ? record.eventRules.length
          ? record.eventRules.map(getEventRuleText).join('；')
          : '事件触发任务必须至少配置一条数据集字段规则'
        : '当前任务未启用事件触发'
    },
    {
      label: 'SLA 与闭环规则',
      pass: record.taskType === 'single_push' || !!record.slaLevel,
      message: record.taskType === 'single_push' ? '单向推送不强制闭环 SLA' : `${record.slaLevel} 处置级别已配置`
    }
  ];
}

function isTesting(taskId: number) {
  return testingIds.value.includes(taskId);
}

function testTask(record?: TaskItem | null) {
  const targetRecord = resolveTask(record);

  if (!targetRecord) {
    return;
  }

  if (!testingIds.value.includes(targetRecord.id)) {
    testingIds.value = [...testingIds.value, targetRecord.id];
  }

  window.setTimeout(() => {
    const target = taskRows.value.find((item) => item.id === targetRecord.id);

    if (!target) {
      testingIds.value = testingIds.value.filter((item) => item !== targetRecord.id);
      return;
    }

    const items = buildTestItems(target);
    const pass = items.every((item) => item.pass);

    target.lastTestPassed = pass;
    target.lastTestTime = nowText;
    target.exceptionCount = pass ? 0 : Math.max(target.exceptionCount, 1);

    testResult.value = {
      pass,
      title: `${target.taskName} 测试${pass ? '通过' : '未通过'}`,
      items
    };
    testModalOpen.value = true;
    testingIds.value = testingIds.value.filter((item) => item !== targetRecord.id);

    if (pass && target.status === 0) {
      target.status = 1;
    }

    addAuditLog(target.id, target.creator, '任务测试', pass ? '测试通过，任务可发布' : '测试未通过，请修复模板、渠道或接收对象');
    message[pass ? 'success' : 'warning'](pass ? '任务测试通过，可发布启用' : '任务测试未通过，请修复配置后再发布');
  }, 480);
}

function publishTask(record?: TaskItem | null) {
  const targetRecord = resolveTask(record);

  if (!targetRecord) {
    return;
  }

  const target = taskRows.value.find((item) => item.id === targetRecord.id);

  if (!target) {
    return;
  }

  if (target.status !== 2 && ![0, 1, 3].includes(target.status)) {
    message.warning('当前状态不支持发布');
    return;
  }

  if (!target.lastTestPassed) {
    message.warning('发布前必须先通过一次任务测试');
    return;
  }

  const items = buildTestItems(target);
  if (!items.every((item) => item.pass)) {
    message.error('依赖模板、渠道或接收对象不可用，不能发布');
    return;
  }

  target.status = 2;
  target.effectiveTime = target.effectiveTime || nowText;
  target.nextRunTime = target.nextRunTime === '-' ? target.effectiveTime : target.nextRunTime;
  target.updateTime = nowText;
  addAuditLog(target.id, target.creator, '发布任务', '任务已发布并进入运行中');
  message.success(`${target.taskName} 已发布并进入运行中`);
}

function toggleTaskStatus(record?: TaskItem | null) {
  const targetRecord = resolveTask(record);

  if (!targetRecord) {
    return;
  }

  const target = taskRows.value.find((item) => item.id === targetRecord.id);

  if (!target) {
    return;
  }

  if (target.status === 2) {
    target.status = 3;
    target.nextRunTime = '-';
    target.updateTime = nowText;
    addAuditLog(target.id, target.creator, '停用任务', '任务已暂停自动调度');
    message.success(`${target.taskName} 已停用`);
    return;
  }

  if (!target.lastTestPassed) {
    message.warning('重新启用前需要先通过任务测试');
    return;
  }

  target.status = 2;
  target.nextRunTime = target.effectiveTime || nowText;
  target.updateTime = nowText;
  addAuditLog(target.id, target.creator, '重新启用', '任务已重新进入运行中');
  message.success(`${target.taskName} 已重新启用`);
}

function runTaskOnce(record?: TaskItem | null) {
  const targetRecord = resolveTask(record);

  if (!targetRecord) {
    return;
  }

  const target = taskRows.value.find((item) => item.id === targetRecord.id);

  if (!target) {
    return;
  }

  if (target.status !== 2) {
    message.warning('仅运行中任务支持手动触发');
    return;
  }

  target.lastRunTime = nowText;
  target.successRate = target.exceptionCount > 0 ? '97.2%' : '99.1%';
  target.updateTime = nowText;
  addAuditLog(target.id, target.creator, '手动触发执行', '已创建一次性调度实例并进入执行队列');
  message.success(`${target.taskName} 已手动触发执行`);
}

function batchTestSelected() {
  if (!selectedTasks.value.length) {
    message.warning('请先勾选任务');
    return;
  }

  selectedTasks.value.forEach((item, index) => {
    window.setTimeout(() => testTask(item), index * 160);
  });
}

function batchStopSelected() {
  const runningTasks = selectedTasks.value.filter((item) => item.status === 2);

  if (!runningTasks.length) {
    message.warning('已勾选任务中没有运行中任务');
    return;
  }

  runningTasks.forEach((item) => {
    item.status = 3;
    item.nextRunTime = '-';
    item.updateTime = nowText;
    addAuditLog(item.id, item.creator, '批量停用', '任务已通过批量操作暂停自动调度');
  });

  message.success(`已停用 ${runningTasks.length} 个运行中任务`);
}

function deleteTask(record?: TaskItem | null) {
  const target = resolveTask(record);

  if (!target) {
    return;
  }

  if (target.status === 2) {
    message.warning('运行中任务不能删除，请先停用');
    return;
  }

  if (target.lastRunTime !== '-' && target.status !== 0) {
    message.warning('存在执行记录的任务仅可停用，不支持删除');
    return;
  }

  Modal.confirm({
    title: '确认删除任务',
    content: `删除后将从当前任务清单移除 ${target.taskName}，配置以操作日志方式留痕。`,
    okText: '删除',
    cancelText: '取消',
    onOk: () => {
      taskRows.value = taskRows.value.filter((item) => item.id !== target.id);
      selectedTaskIds.value = selectedTaskIds.value.filter((item) => item !== target.id);
      addAuditLog(target.id, target.creator, '删除任务', '任务已从清单移除');

      if (activeTaskId.value === target.id) {
        activeTaskId.value = null;
      }

      message.success('任务已删除');
    }
  });
}
</script>

<template>
  <div class="page-stack">

    <section class="toolbar-card">
      <div>
        <h3>推送任务管理台</h3>
        <p>统一配置基础信息、模板数据集、推送对象与调度策略，按四步完成任务维护。</p>
        <div v-if="hasTemplateRouteFilter" class="toolbar-route-filter">
          <a-tag color="blue">模板筛选</a-tag>
          <span>{{ templateFilterName || `模板 ID ${templateFilterId}` }}</span>
          <a-button type="link" size="small" @click="clearTemplateRouteFilter">清除</a-button>
        </div>
      </div>
      <div class="toolbar-card__actions">
        <a-select v-model:value="typeFilter" :options="[
          { label: '全部类型', value: 'all' },
          { label: '单向推送', value: 'single_push' },
          { label: '闭环验证', value: 'closed_loop' }
        ]" />
        <a-select v-model:value="statusFilter" :options="[
          { label: '全部状态', value: 'all' },
          { label: '草稿', value: 0 },
          { label: '待启用', value: 1 },
          { label: '运行中', value: 2 },
          { label: '已停用', value: 3 },
          { label: '异常', value: 4 },
          { label: '异常关注', value: 'attention' }
        ]" />
        <a-input v-model:value="keyword" style="width: 220px" allow-clear placeholder="搜索任务名称、编码、模板" />
        <a-button @click="resetFilters">重置筛选</a-button>
        <a-button :disabled="!selectedTaskIds.length" @click="batchTestSelected">批量测试</a-button>
        <a-button :disabled="!selectedTaskIds.length" @click="batchStopSelected">批量停用</a-button>
        <a-button type="primary" @click="openCreateDrawer">新增任务</a-button>
      </div>
    </section>

    <section class="metric-grid">
      <button v-for="item in overviewMetrics" :key="item.label" class="metric-card"
        :class="{ 'is-active': statusFilter === item.filter }" type="button" @click="statusFilter = item.filter">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.hint }}</small>
      </button>
    </section>

    <section class="workspace-grid" :class="{ 'has-detail': hasActiveTask }">
      <a-card title="任务列表" :bordered="false" class="glass-card workspace-list-card">
        <template #extra>
          <!-- <span class="panel-extra">{{ selectedSummary }}</span> -->
        </template>

        <a-table v-if="!hasActiveTask" :data-source="pagedTasks" :pagination="pagination" row-key="id"
          :row-selection="rowSelection" :custom-row="getTableRowProps" :scroll="{ x: 1120 }"
          @change="handleTableChange">
          <a-table-column v-bind="getTableColumnProps('text')" title="任务名称" key="taskName" :width="260">
            <template #default="{ record }">
              <button class="task-entry" :class="{ 'is-active': record.id === activeTaskId }" type="button"
                @click.stop="setActive(record.id)">
                <strong>{{ record.taskName }}</strong>
                <span>{{ record.taskCode }} · {{ record.creator }}</span>
              </button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="任务类型" key="taskType" :width="120">
            <template #default="{ record }">
              <a-tag :color="record.taskType === 'closed_loop' ? 'purple' : 'blue'">
                {{ getTaskTypeLabel(record.taskType) }}
              </a-tag>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="模板" data-index="templateName" key="templateName" :width="180" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="触发方式" key="triggerType" :width="110">
            <template #default="{ record }">{{ getTriggerTypeText(record.triggerTypes) }}</template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="SLA" data-index="slaLevel" key="slaLevel" :width="80" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="status" :width="100">
            <template #default="{ record }">
              <StatusTag :value="record.status" type="task" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('number')" title="成功率" data-index="successRate" key="successRate" :width="90" />
          <a-table-column v-bind="getTableColumnProps('text')" title="创建时间" data-index="createTime" key="createTime" :width="160" />
          <a-table-column v-bind="getTableColumnProps('text')" title="下次执行" data-index="nextRunTime" key="nextRunTime" :width="160" />
          <a-table-column v-bind="getTableColumnProps('action')" title="操作" key="action" :width="300" fixed="right">
            <template #default="{ record }">
              <div class="table-actions">
                <a-button size="small" type="link" @click="openEditDrawer(record)"
                  v-if="record.status !== 2">编辑</a-button>
                <a-button size="small" type="link" @click="openCopyDrawer(record)">复制</a-button>
                <a-button size="small" type="link" :loading="isTesting(record.id)"
                  @click="testTask(record)">测试</a-button>
                <a-button size="small" type="link" v-if="record.status === 2" @click="runTaskOnce(record)">触发</a-button>
                <a-button size="small" type="link"
                  @click="record.status === 2 ? toggleTaskStatus(record) : publishTask(record)">
                  {{ record.status === 2 ? '停用' : '发布' }}
                </a-button>
              </div>
            </template>
          </a-table-column>
        </a-table>

        <div v-else class="compact-task-list">
          <div class="compact-task-list__cards">
            <button v-for="record in pagedTasks" :key="record.id" class="compact-task-card"
              :class="{ 'is-active': record.id === activeTaskId }" type="button" @click="setActive(record.id)">
              <div class="compact-task-card__head">
                <a-checkbox :checked="selectedTaskIds.includes(record.id)" @click.stop
                  @change="handleCompactSelectionChange(record.id, $event)" />
                <StatusTag :value="record.status" type="task" />
              </div>
              <strong>{{ record.taskName }}</strong>
              <span>{{ record.taskCode }}</span>
              <small>{{ record.creator }} · {{ record.templateName }}</small>
              <div class="compact-task-card__tags">
                <a-tag :color="record.taskType === 'closed_loop' ? 'purple' : 'blue'">
                  {{ getTaskTypeLabel(record.taskType) }}
                </a-tag>
                <a-tag>{{ getTriggerTypeText(record.triggerTypes) }}</a-tag>
              </div>
              <div class="compact-task-card__footer">
                <span>下次执行</span>
                <strong>{{ record.nextRunTime }}</strong>
              </div>
            </button>
            <a-empty v-if="!pagedTasks.length" description="当前筛选条件下暂无任务" />
          </div>
          <div class="compact-task-pagination">
            <span class="compact-task-pagination__total">共 {{ filteredTasks.length }} 条</span>
            <div class="compact-task-pagination__actions">
              <a-pagination size="small" :current="Number(pagination.current ?? 1)"
                :page-size="Number(pagination.pageSize ?? 5)" :total="filteredTasks.length" :show-less-items="true"
                @change="handleCompactPageChange" />
            </div>
          </div>
        </div>
      </a-card>

      <div v-if="activeTask" class="detail-stack">
        <a-card :bordered="false" class="glass-card detail-main-card">
          <template #extra>
            <div class="card-actions">
              <a-button size="small" @click="closeActiveTask">收起详情</a-button>
              <a-button size="small" :disabled="!canEditActive" @click="openEditDrawer()">编辑</a-button>
              <a-button size="small" @click="openCopyDrawer()">复制</a-button>
              <a-button size="small" :loading="isTesting(activeTask.id)" @click="testTask()">测试</a-button>
              <a-button size="small" :disabled="activeTask.status !== 2" @click="runTaskOnce()">手动触发</a-button>
              <a-button size="small" type="primary" :disabled="activeTask.status !== 2 && !canPublishActive"
                @click="activeTask.status === 2 ? toggleTaskStatus() : publishTask()">
                {{ activeTask.status === 2 ? '停用' : '发布' }}
              </a-button>
            </div>
          </template>

          <div class="task-hero">
            <div class="task-hero__top">
              <div>
                <span>当前任务</span>
                <h4>{{ activeTask.taskName }}</h4>
                <p>{{ activeTask.taskCode }} · {{ taskTypeLabels[activeTask.taskType] }} · {{ activeTask.creator }}</p>
              </div>
              <StatusTag :value="activeTask.status" type="task" />
            </div>
            <div class="hero-tags">
              <a-tag v-for="triggerType in activeTask.triggerTypes" :key="triggerType">
                {{ triggerTypeLabels[triggerType] }}
              </a-tag>
              <a-tag color="blue">{{ activeTask.slaLevel }}</a-tag>
              <a-tag :color="activeTask.lastTestPassed ? 'success' : 'warning'">
                {{ activeTask.lastTestPassed ? '测试通过' : '待测试' }}
              </a-tag>
            </div>
          </div>

          <div class="detail-grid">
            <div v-for="item in activeDetailItems" :key="item.label" class="detail-panel">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>

          <div class="detail-section-grid">
            <section class="detail-section-card">
              <div class="detail-section-card__title">关联配置</div>
              <div class="config-block">
                <span>内容模板</span>
                <strong>{{ selectedTemplate?.templateName ?? activeTask.templateName }}</strong>
                <small>状态：{{ selectedTemplate?.status === 1 ? '已启用' : '未启用' }}</small>
              </div>
              <div class="channel-list">
                <article v-for="item in selectedChannels" :key="item.id">
                  <strong>{{ item.channelName }}</strong>
                  <StatusTag :value="item.channelStatus" type="channel" />
                </article>
              </div>
              <div class="receiver-list">
                <a-tag v-for="receiver in activeTask.receivers" :key="receiver">{{ receiver }}</a-tag>
              </div>
            </section>

            <section class="detail-section-card">
              <div class="detail-section-card__title">发布前检查</div>
              <div class="check-list compact-check-list">
                <article v-for="item in activeHealthItems" :key="item.label" :class="{ 'is-pass': item.pass }">
                  <StatusTag :value="item.pass ? 'success' : 'fail'" type="send" />
                  <div>
                    <strong>{{ item.label }}</strong>
                    <p>{{ item.message }}</p>
                  </div>
                </article>
              </div>
              <div class="danger-actions">
                <a-button size="small" :disabled="!canDeleteActive" danger @click="deleteTask()">删除任务</a-button>
              </div>
            </section>

            <section class="detail-section-card detail-section-card--logs">
              <div class="detail-section-card__title">操作记录</div>
              <div class="audit-list compact-audit-list">
                <article v-for="item in activeAuditLogs" :key="item.id">
                  <span>{{ item.time }} · {{ item.operator }}</span>
                  <strong>{{ item.action }}</strong>
                  <p>{{ item.result }}</p>
                </article>
                <a-empty v-if="!activeAuditLogs.length" description="暂无操作记录" />
              </div>
            </section>
          </div>
        </a-card>
      </div>
    </section>

    <a-drawer v-model:open="drawerOpen"
      :title="drawerMode === 'edit' ? '编辑任务配置' : drawerMode === 'copy' ? '复制任务' : '新增任务'" width="720" destroy-on-close>
      <a-form layout="vertical">
        <section class="drawer-progress-card">
          <div class="drawer-progress-card__head">
            <div>
              <strong>{{ drawerStepTitle }}</strong>
              <span>{{ drawerStepHint }}</span>
            </div>
          </div>
          <div class="drawer-step-shortcuts">
            <button v-for="(item, index) in taskStepItems" :key="`${item.key}-shortcut`" type="button"
              class="drawer-step-shortcuts__item" :class="{ 'is-active': drawerActiveStep === item.key }"
              @click="handleDrawerStepChange(item.key)">
              <span>{{ `0${index + 1}` }}</span>
              <strong>{{ item.title }}</strong>
            </button>
          </div>
        </section>

        <section v-show="drawerActiveStep === 'base'" class="drawer-step-panel">
          <div class="drawer-grid">
            <a-form-item label="任务名称" required>
              <a-input v-model:value="formState.taskName" placeholder="请输入任务名称" />
            </a-form-item>
            <a-form-item label="任务类型" required>
              <a-select v-model:value="formState.taskType" :options="[
                { label: '单向推送', value: 'single_push' },
                { label: '闭环验证', value: 'closed_loop' }
              ]" />
            </a-form-item>
          </div>
          <div class="drawer-grid">
          </div>
          <div class="drawer-grid">
            <a-form-item label="生效时间" required>
              <a-input v-model:value="formState.effectiveTime" placeholder="YYYY-MM-DD HH:mm" />
            </a-form-item>
            <a-form-item label="处置级别" :required="formState.taskType === 'closed_loop'">
              <a-select v-model:value="formState.slaLevel" :options="slaOptions" />
            </a-form-item>
          </div>
          <a-form-item label="备注">
            <a-textarea v-model:value="formState.remark" :rows="3" placeholder="请输入任务说明或维护备注" />
          </a-form-item>
        </section>

        <section v-show="drawerActiveStep === 'template'" class="drawer-step-panel">
          <div class="task-template-binding">
            <div class="task-template-tree-panel">
              <div class="task-template-library-head">
                <strong>内容模板库</strong>
                <span>{{ enabledTaskTemplates.length }} 个已启用模板 · 双击或拖入右侧</span>
              </div>
              <div class="task-template-library-toolbar">
                <a-input v-model:value="templateTreeKeyword" placeholder="搜索分类或模板" allow-clear />
                <a-button size="small" @click="templateTreeKeyword = ''">全部</a-button>
              </div>
              <div v-if="filteredTemplateTreeNodes.length" class="task-template-tree">
                <details v-for="levelOne in filteredTemplateTreeNodes" :key="levelOne.key" open
                  class="task-template-tree__node task-template-tree__node--level1">
                  <summary class="task-template-tree__summary ">
                    <span class="asset-tree-node__badge asset-tree-node__badge--c1">C1</span>
                    <span class="task-template-tree__title task-template-tree__summary--level1">{{ levelOne.title
                      }}</span>
                    <span class="asset-tree-node__count">{{ countTemplateLeafNodes(levelOne.children) }}</span>
                  </summary>
                  <div v-for="levelTwo in levelOne.children ?? []" :key="levelTwo.key">
                    <details class="task-template-tree__node task-template-tree__node--level2" open>
                      <summary class="task-template-tree__summary">
                        <span class="asset-tree-node__badge asset-tree-node__badge--c2">C2</span>
                        <span class="task-template-tree__subtitle task-template-tree__summary--level2">{{ levelTwo.title
                          }}</span>
                        <span class="asset-tree-node__count">{{ countTemplateLeafNodes(levelTwo.children) }}</span>
                      </summary>
                      <div v-for="levelThree in levelTwo.children ?? []" :key="levelThree.key">
                        <details class="task-template-tree__node task-template-tree__node--level3" open>
                          <summary class="task-template-tree__summary">
                            <span class="asset-tree-node__badge asset-tree-node__badge--c3">C3</span>
                            <span class="task-template-tree__leaf-title task-template-tree__summary--level3">{{
                              levelThree.title }}</span>
                            <span class="asset-tree-node__count">{{ levelThree.children?.length ?? 0 }}</span>
                          </summary>
                          <div class="task-template-tree__leaf-group">
                            <button v-for="leaf in levelThree.children ?? []" :key="leaf.key" type="button"
                              class="task-template-tree__template" draggable="true"
                              @dragstart="($event) => handleTemplateDragStart($event, leaf.template!.id)"
                              @dblclick="addTemplateToSelection(leaf.template!.id)">
                              <strong>{{ leaf.template?.templateName }}</strong>
                              <span>{{ leaf.template?.templateType === 'rich_text' ? '文本消息模板' : '图表卡片模板' }} ·
                                双击或拖入右侧</span>
                              <small>
                                {{ leaf.template?.datasetIds.length ?? 0 }} 个模板数据集 ·
                                {{ leaf.template?.assetCategory
                                  ?
                                  `${leaf.template.assetCategory.c1}/${leaf.template.assetCategory.c2}/${leaf.template.assetCategory.c3}`
                                : '未分类' }}
                              </small>
                            </button>
                          </div>
                        </details>
                      </div>
                    </details>
                  </div>
                </details>
              </div>
              <a-empty v-else description="未找到匹配的内容模板" />
            </div>

            <section class="task-template-dropzone" @dragover.prevent @drop="handleTemplateDrop">
              <div class="task-template-library-head">
                <strong>已关联模板</strong>
                <span>{{ formTemplates.length }} 个已选模板</span>
              </div>
              <div class="task-template-dropzone__content">
                <a-empty v-if="!formTemplates.length" description="从左侧拖拽模板到这里" />
                <div v-else class="task-template-cards">
                  <article v-for="template in formTemplates" :key="template.id" class="task-template-card">
                    <div class="task-template-card__meta">
                      <strong>{{ template.templateName }}</strong>
                      <small>{{ template.templateType === 'rich_text' ? '文本消息模板' : '图表卡片模板' }} · {{
                        template.assetCategory
                          ?
                          `${template.assetCategory.c1}/${template.assetCategory.c2}/${template.assetCategory.c3}` : '未分类'
                      }}</small>
                      <p>已带入 {{ template.datasetIds.length }} 个模板数据集，可继续在下方数据集区域做任务级筛选。</p>
                    </div>
                    <div class="task-template-card__actions">
                      <StatusTag :value="template.status" type="template" />
                      <a-button size="small" type="text" danger @click="removeTemplateFromSelection(template.id)">
                        移除
                      </a-button>
                    </div>
                  </article>
                </div>
              </div>
            </section>
          </div>

          <section class="task-dataset-panel">
            <div class="task-dataset-panel__head">
              <div>
                <strong>模板数据集</strong>
                <span>参考已选内容模板，勾选本任务允许引用的数据集字段，事件规则将基于这里的字段范围生成。</span>
              </div>
            </div>

            <a-empty v-if="!availableTemplateDatasets.length" description="请先选择内容模板，再关联模板数据集" />
            <div v-else class="task-dataset-grid">
              <button v-for="dataset in availableTemplateDatasets" :key="dataset.id" type="button"
                class="task-dataset-card" :class="{ 'is-active': formState.templateDatasetIds.includes(dataset.id) }"
                @click="toggleTemplateDatasetSelection(dataset.id)">
                <div class="task-dataset-card__top">
                  <strong>{{ dataset.datasetName }}</strong>
                  <a-tag :color="dataset.status === 1 ? 'success' : dataset.status === 2 ? 'warning' : 'default'">
                    {{ dataset.status === 1 ? '启用' : dataset.status === 2 ? '停用' : '草稿' }}
                  </a-tag>
                </div>
                <span>{{ dataset.sourceName }} · {{ dataset.queryMode === 'db_sql' ? 'SQL 数据集' : '直连数据集' }}</span>
                <small>{{ dataset.assetPath.c1 }}/{{ dataset.assetPath.c2 }}/{{ dataset.assetPath.c3 }}</small>
              </button>
            </div>
          </section>
        </section>

        <section v-show="drawerActiveStep === 'push'" class="drawer-step-panel">
          <a-form-item label="推送渠道" required>
            <a-select v-model:value="formState.channelIds" mode="multiple" :options="channelOptions" />
          </a-form-item>



          <div class="upload-parser">
            <div>
              <strong>接收对象上传解析</strong>
              <p>模拟上传人员/群组清单后自动解析绑定，解析后仍可在下方人工调整。</p>
            </div>
            <a-button @click="parseUploadReceivers">解析示例清单</a-button>
          </div>

          <a-form-item :label="'推送对象'" required>
            <a-textarea v-model:value="formState.receiversText" :rows="4" placeholder="导入后可继续补充人员、群组或组织，多个对象用逗号或换行分隔" />
          </a-form-item>
        </section>

        <section v-show="drawerActiveStep === 'schedule'" class="drawer-step-panel">
          <div class="drawer-grid">
            <a-form-item label="触发方式" required>
              <a-select v-model:value="formState.triggerTypes" mode="multiple" :options="[
                { label: '定时触发', value: 'schedule' },
                { label: '事件驱动', value: 'event' },
                { label: 'API 触发', value: 'api' }
              ]" />
            </a-form-item>
          </div>

          <a-form-item label="节假日剔除">
            <a-checkbox v-model:checked="formState.excludeHoliday">剔除节假日后不生成节假日调度实例</a-checkbox>
          </a-form-item>

          <section v-if="hasEventTrigger" class="event-rule-panel">
            <div class="event-rule-panel__head">
              <div>
                <strong>事件触发规则</strong>
                <p>
                  字段来源于模板步骤中已勾选的数据集：{{ primaryFormTemplate?.templateName ?? '未选择模板' }}，共
                  {{ eventFieldOptions.length }} 个可选字段。
                </p>
              </div>
              <a-button @click="addEventRule">新增规则</a-button>
            </div>

            <a-form-item label="条件组合" required class="event-rule-panel__logic">
              <a-segmented v-model:value="formState.triggerLogic" :options="[
                { label: 'AND', value: 'AND' },
                { label: 'OR', value: 'OR' }
              ]" />
            </a-form-item>

            <a-alert v-if="!eventFieldOptions.length" type="warning" show-icon
              message="当前模板步骤未勾选可配置字段的数据集，请先回到模板选择步骤补齐。" class="mb-16" />

            <div class="dataset-field-source">
              <a-tag v-for="dataset in selectedTemplateDatasets" :key="dataset?.id">
                {{ dataset?.datasetName }}
              </a-tag>
            </div>

            <div class="event-rule-list">
              <article v-for="rule in formState.eventRules" :key="rule.id" class="event-rule-item">
                <a-select :value="buildRuleValue(rule)" show-search style="min-width: 260px"
                  :options="eventFieldOptions" option-filter-prop="label" placeholder="选择数据集字段"
                  @change="handleEventRuleFieldChange(rule, $event)" />
                <a-select v-model:value="rule.operator" style="width: 130px" :options="operatorOptions" />
                <a-input v-model:value="rule.compareValue" style="width: 180px" placeholder="阈值/文本/区间" />
                <a-button danger @click="removeEventRule(rule.id)">删除</a-button>
              </article>
            </div>
          </section>

          <section v-if="hasScheduleTrigger" class="cron-panel">
            <a-form-item label="Cron 表达式" required>
              <a-input v-model:value="formState.cronExpression" placeholder="如：0 0 9 * * ?" />
            </a-form-item>
            <div class="cron-panel__helper">
              <span>Cron 快捷示例</span>
              <div class="cron-panel__chips">
                <button v-for="preset in cronPresetOptions" :key="preset.value" class="cron-chip" type="button"
                  @click="applyCronPreset(preset.value, preset.summary)">
                  {{ preset.label }}
                </button>
              </div>
              <small>前端按 6 到 7 段表达式做基础校验，正式入库仍以后端 cron 校验为准。</small>
            </div>
          </section>

          <div class="drawer-grid">
            <a-form-item label="重试策略" required>
              <a-select v-model:value="formState.retryPolicy" :options="[
                { label: '不重试', value: '不重试' },
                { label: '失败后 3 分钟重试 2 次', value: '失败后 3 分钟重试 2 次' },
                { label: '失败后 5 分钟重试 3 次', value: '失败后 5 分钟重试 3 次' },
                { label: '失败后 10 分钟重试 1 次', value: '失败后 10 分钟重试 1 次' },
                { label: '失败后立即重试 1 次', value: '失败后立即重试 1 次' }
              ]" placeholder="请选择重试策略" />
            </a-form-item>
          </div>
          <a-form-item label="调度规则摘要" required>
            <a-textarea v-model:value="formState.triggerSummary" :rows="4"
              placeholder="描述 cron 定时规则、事件条件、API 状态值或组合触发语义" />
          </a-form-item>
        </section>
      </a-form>

      <a-alert v-if="!isFormValid" type="warning" show-icon
        message="保存前需补齐任务名称、模板与数据集、推送渠道、接收对象和调度规则；定时触发需填写合法 cron 表达式，闭环任务必须设置 SLA。" class="mb-16" />

      <div class="drawer-actions">
        <a-button @click="closeDrawer">取消</a-button>
        <a-button v-if="drawerCanGoPrevious" @click="goToPreviousDrawerStep">上一步</a-button>
        <a-button v-if="drawerCanGoNext" @click="goToNextDrawerStep">下一步</a-button>
        <a-button v-if="!isDrawerCreateMode || !drawerCanGoNext" type="primary" :disabled="!isFormValid"
          @click="saveTask">
          {{ drawerMode === 'edit' ? '保存修改' : drawerMode === 'copy' ? '创建副本' : '保存草稿' }}
        </a-button>
      </div>
    </a-drawer>

    <a-modal v-model:open="testModalOpen" :title="testResult.title" :footer="null" width="560">
      <a-alert :type="testResult.pass ? 'success' : 'warning'"
        :message="testResult.pass ? '测试链路通过，可继续发布任务。' : '存在未通过项，请修复后重新测试。'" show-icon class="mb-16" />
      <div class="test-list">
        <article v-for="item in testResult.items" :key="item.label">
          <StatusTag :value="item.pass ? 'success' : 'fail'" type="send" />
          <div>
            <strong>{{ item.label }}</strong>
            <p>{{ item.message }}</p>
          </div>
        </article>
      </div>
    </a-modal>
  </div>
</template>

<style scoped lang="scss">
.page-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar-card {
  display: grid;
  align-items: center;
  justify-content: space-between;
  grid-template-columns: minmax(220px, 0.9fr) minmax(0, 1.7fr);
  gap: 16px;
  padding: 24px;
  border-radius: 24px;
  background: linear-gradient(135deg, #f2fbff, #fff8ee);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card__intro {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.toolbar-card h3 {
  margin: 0 0 8px;
}

.toolbar-card p {
  margin: 0;
  color: #5b6b7d;
}

.toolbar-route-filter {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
  color: #5b6b7d;
  font-size: 12px;
}

.toolbar-filter-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px 18px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.82);
}

.toolbar-filter-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.toolbar-filter-panel__head strong {
  display: block;
  margin-top: 4px;
  color: #14213d;
  font-size: 15px;
}

.toolbar-filter-panel__summary {
  color: #607086;
  font-size: 12px;
  white-space: nowrap;
}

.toolbar-eyebrow {
  color: #72839a;
  font-size: 12px;
}

.toolbar-filter-grid {
  display: grid;
  grid-template-columns: minmax(220px, 1.35fr) repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.toolbar-filter-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.toolbar-filter-item label {
  color: #5f7086;
  font-size: 12px;
  font-weight: 600;
}

.toolbar-filter-item--search {
  min-width: 0;
}

.toolbar-card__actions,
.toolbar-card__ops,
.card-actions,
.table-actions,
.drawer-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-card__ops,
.drawer-actions,
.danger-actions {
  justify-content: flex-end;
}

.toolbar-card__ops--panel {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 16px 18px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
}

.toolbar-card__ops-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
}

.metric-card {
  padding: 18px 20px;
  border: 1px solid transparent;
  border-radius: 22px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.96), rgba(239, 247, 255, 0.9));
  box-shadow: 0 14px 30px rgba(19, 42, 73, 0.08);
  text-align: left;
  cursor: pointer;
}

.metric-card.is-active {
  border-color: rgba(29, 78, 216, 0.3);
}

.metric-card span,
.panel-extra,
.task-entry span,
.task-hero span,
.detail-panel span,
.config-block span {
  color: #72839a;
  font-size: 12px;
}

.metric-card strong {
  display: block;
  margin-top: 8px;
  color: #14213d;
  font-size: 30px;
  line-height: 1;
}

.metric-card small {
  display: block;
  margin-top: 10px;
  color: #607086;
}

.workspace-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 20px;
  align-items: start;
  transition: grid-template-columns 0.28s ease;
}

.workspace-grid.has-detail {
  grid-template-columns: 280px minmax(0, 1fr);
}

.detail-stack,
.compact-task-list,
.check-list,
.test-list,
.audit-list,
.event-rule-list,
.cron-panel__chips {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-stack,
.workspace-list-card {
  min-width: 0;
}

.compact-task-list {
  min-height: 100%;
}

.compact-task-list__cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.workspace-list-card :deep(.task-row td) {
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.workspace-list-card :deep(.task-row.is-active td) {
  background: rgba(239, 246, 255, 0.86);
}

.compact-task-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
  padding: 14px;
  border: 1px solid rgba(204, 218, 234, 0.78);
  border-radius: 18px;
  background: linear-gradient(160deg, #ffffff, #f6faff);
  box-shadow: 0 10px 22px rgba(19, 42, 73, 0.06);
  color: #14213d;
  text-align: left;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.compact-task-card:hover,
.compact-task-card.is-active {
  border-color: rgba(29, 78, 216, 0.24);
  box-shadow: 0 14px 28px rgba(34, 78, 145, 0.1);
  transform: translateY(-1px);
}

.compact-task-card__head,
.compact-task-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.compact-task-card strong {
  color: #14213d;
  font-size: 15px;
  line-height: 1.4;
}

.compact-task-card span,
.compact-task-card small {
  color: #6b7a90;
}

.compact-task-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.compact-task-card__footer {
  padding-top: 10px;
  border-top: 1px solid rgba(219, 228, 239, 0.9);
}

.compact-task-card__footer strong {
  font-size: 12px;
}

.compact-task-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 8px;
}

.compact-task-pagination__total {
  color: #6b7a90;
  font-size: 12px;
}

.compact-task-pagination__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.task-entry {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  width: 100%;
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 16px;
  background: transparent;
  color: #14213d;
  text-align: left;
  cursor: pointer;
}

.task-entry.is-active {
  border-color: rgba(29, 78, 216, 0.18);
  background: linear-gradient(135deg, #f3f7ff, #f8fbff);
}

.task-hero {
  padding: 16px 18px;
  border-radius: 20px;
  background: linear-gradient(140deg, #f5f8ff, #f7fffb);
  margin-bottom: 16px;
}

.detail-main-card {
  min-height: 100%;
}

.task-hero__top,
.channel-list article,
.check-list article,
.test-list article {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.task-hero h4 {
  margin: 6px 0 0;
  color: #14213d;
  font-size: 22px;
}

.task-hero p {
  margin: 8px 0 0;
  color: #5f7086;
}

.hero-tags,
.receiver-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.detail-grid,
.drawer-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.drawer-progress-card {
  margin-bottom: 16px;
  padding: 14px 16px;
  border: 1px solid rgba(29, 78, 216, 0.14);
  border-radius: 18px;
  background: linear-gradient(135deg, #f8fbff, #fff8ee);
}

.drawer-progress-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.drawer-progress-card__head strong,
.drawer-step-panel__head strong {
  color: #14213d;
}

.drawer-progress-card__head span,
.drawer-step-panel__head span {
  display: block;
  margin-top: 4px;
  color: #607086;
  font-size: 12px;
}

.drawer-step-shortcuts {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 10px;
  margin-top: 12px;
}

.drawer-step-shortcuts__item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 12px;
  border: 1px solid rgba(29, 78, 216, 0.12);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.92);
  color: #14213d;
  cursor: pointer;
  transition: all 0.2s ease;
}

.drawer-step-shortcuts__item span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 999px;
  background: rgba(29, 78, 216, 0.08);
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 700;
}

.drawer-step-shortcuts__item strong {
  color: inherit;
  font-size: 13px;
}

.drawer-step-shortcuts__item:hover {
  border-color: rgba(29, 78, 216, 0.28);
  transform: translateY(-1px);
}

.drawer-step-shortcuts__item.is-active {
  border-color: rgba(191, 91, 42, 0.24);
  background: linear-gradient(135deg, rgba(191, 91, 42, 0.08), rgba(255, 255, 255, 0.96));
  box-shadow: 0 10px 22px rgba(19, 42, 73, 0.06);
}

.drawer-step-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.drawer-step-panel__head {
  margin-bottom: 4px;
}

.detail-section-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1.05fr) minmax(0, 1.15fr);
  gap: 12px;
  margin-top: 12px;
}

.detail-section-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  padding: 14px 16px;
  border-radius: 18px;
  background: #f8fbff;
}

.detail-section-card__title {
  color: #14213d;
  font-size: 15px;
  font-weight: 700;
}

.detail-panel,
.config-block,
.channel-list article,
.check-list article,
.test-list article,
.audit-list article,
.upload-parser,
.event-rule-panel,
.cron-panel,
.event-rule-item {
  padding: 14px 16px;
  border-radius: 18px;
  background: #f8fbff;
}

.detail-panel strong,
.config-block strong {
  display: block;
  margin-top: 8px;
  color: #14213d;
  line-height: 1.5;
}

.config-block small,
.check-list p,
.test-list p,
.audit-list p,
.upload-parser p,
.event-rule-panel p,
.cron-panel p,
.cron-panel small {
  display: block;
  margin: 6px 0 0;
  color: #607086;
}

.audit-list span {
  color: #72839a;
  font-size: 12px;
}

.audit-list strong {
  display: block;
  margin-top: 6px;
  color: #14213d;
}

.channel-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}

.check-list article,
.test-list article {
  justify-content: flex-start;
}

.check-list article.is-pass {
  background: #f6fffb;
}

.compact-check-list,
.compact-audit-list {
  gap: 10px;
}

.danger-actions {
  display: flex;
  margin-top: auto;
}

.upload-parser {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.push-mode-panel,
.task-dataset-panel {
  padding: 16px;
  border: 1px solid #e1e8f2;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfdff, #f8fbff);
}

.push-mode-panel__head,
.task-dataset-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.push-mode-panel__head strong,
.task-dataset-panel__head strong {
  color: #14213d;
  font-size: 14px;
  font-weight: 600;
}

.push-mode-panel__head span,
.task-dataset-panel__head span,
.push-mode-card small,
.task-dataset-card span,
.task-dataset-card small {
  color: #72839a;
  font-size: 12px;
  line-height: 1.6;
}

.push-mode-grid,
.task-dataset-grid,
.task-template-cards {
  display: grid;
  gap: 12px;
}

.push-mode-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.task-dataset-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.push-mode-card,
.task-dataset-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  width: 100%;
  padding: 14px 16px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 16px;
  background: #fff;
  color: #14213d;
  text-align: left;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.push-mode-card:hover,
.task-dataset-card:hover {
  border-color: rgba(29, 78, 216, 0.28);
  box-shadow: 0 10px 22px rgba(19, 42, 73, 0.06);
  transform: translateY(-1px);
}

.push-mode-card.is-active,
.task-dataset-card.is-active {
  border-color: rgba(29, 78, 216, 0.32);
  background: linear-gradient(135deg, #f5f9ff, #fffaf4);
  box-shadow: 0 12px 24px rgba(19, 42, 73, 0.08);
}

.push-mode-card span {
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 700;
}

.push-mode-card strong,
.task-dataset-card strong {
  color: #14213d;
  font-size: 14px;
}

.task-dataset-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.event-rule-panel {
  margin-bottom: 16px;
}

.cron-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.cron-panel__helper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.cron-panel__helper span {
  color: #14213d;
  font-size: 13px;
  font-weight: 600;
}

.cron-panel__chips {
  flex-direction: row;
  flex-wrap: wrap;
  gap: 10px;
}

.cron-chip {
  padding: 8px 12px;
  border: 1px solid rgba(29, 78, 216, 0.18);
  border-radius: 999px;
  background: #fff;
  color: #1d4ed8;
  cursor: pointer;
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease,
    color 0.2s ease;
}

.cron-chip:hover {
  border-color: rgba(29, 78, 216, 0.34);
  background: #eff6ff;
}

.event-rule-panel__head,
.event-rule-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.event-rule-panel__head {
  margin-bottom: 12px;
}

.event-rule-panel__logic {
  margin-bottom: 12px;
}

.dataset-field-source {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.event-rule-item {
  flex-wrap: wrap;
  background: #fff;
}

.drawer-actions {
  margin-top: 20px;
}

.mb-16 {
  margin-bottom: 16px;
}

.task-template-binding {
  display: grid;
  grid-template-columns: minmax(260px, 1.1fr) minmax(0, 0.9fr);
  gap: 12px;
  margin-bottom: 24px;
}

.task-template-tree-panel,
.task-template-dropzone {
  padding: 16px;
  border: 1px solid #e1e8f2;
  border-radius: 8px;
  background: #fbfdff;
}

.task-template-library-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.task-template-library-head strong {
  color: #14213d;
  font-size: 14px;
  font-weight: 600;
}

.task-template-library-head span {
  color: #72839a;
  font-size: 12px;
}

.task-template-library-toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.task-template-tree {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 520px;
  max-height: 610px;
  overflow: auto;
}

.asset-tree-node__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 26px;
  height: 26px;
  padding: 0;
  border-radius: 5px;
  color: #fff;
  font-size: 16px;
  letter-spacing: 0.02em;
  box-shadow: 0 4px 10px rgba(31, 42, 68, 0.1);
}

.asset-tree-node__badge--c1 {
  background: linear-gradient(180deg, #222733 0%, #222733 100%);
}

.asset-tree-node__badge--c2 {
  background: linear-gradient(180deg, #727272 0%, #727272 100%);
}

.asset-tree-node__badge--c3 {
  background: linear-gradient(180deg, #c2c4c3 0%, #c2c4c3 100%);
}

.asset-tree-node__count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 10px;
  background: #e6f4ff;
  color: #1890ff;
  font-size: 11px;
  font-weight: 600;
}

.task-template-tree__node,
.task-template-tree__leaf-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.task-template-tree__node {
  padding: 10px 12px;
  border: 1px solid rgba(23, 100, 255, 0.08);
  border-radius: 8px;
  background: #fff;
}

.task-template-tree__node--level2,
.task-template-tree__node--level3 {
  margin-left: 12px;
  padding-left: 12px;
  border-left: 1px dashed rgba(23, 100, 255, 0.18);
}

.task-template-tree__summary {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  list-style: none;
}

.task-template-tree__summary::-webkit-details-marker {
  display: none;
}

.task-template-tree__summary::before {
  content: '';
  width: 8px;
  height: 8px;
  border-right: 2px solid #7e8da5;
  border-bottom: 2px solid #7e8da5;
  transform: rotate(-45deg);
  transition: transform 0.2s ease;
}

.task-template-tree__node[open]>.task-template-tree__summary::before {
  transform: rotate(45deg);
}

.task-template-tree__summary--level1 {
  font-weight: 700;
}

.task-template-tree__summary--level2 {
  font-weight: 500;
}

.task-template-tree__title {
  color: #14213d;
  font-size: 13px;
}

.task-template-tree__subtitle {
  color: #14213d;
  font-size: 13px;
  font-weight: 600;
}

.task-template-tree__leaf-title {
  color: #74839a;
  font-size: 12px;
}

.task-template-tree__leaf-group {
  margin-top: 2px;
}

.task-template-tree__template {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 8px;
  background: linear-gradient(135deg, #fff9f3, #f7fbff);
  color: #14213d;
  text-align: left;
  cursor: grab;
  transition:
    border-color 0.2s ease,
    box-shadow 0.2s ease,
    transform 0.2s ease;
}

.task-template-tree__template:hover {
  border-color: rgba(29, 78, 216, 0.28);
  box-shadow: 0 10px 22px rgba(19, 42, 73, 0.06);
  transform: translateY(-1px);
}

.task-template-tree__template:active {
  cursor: grabbing;
}

.task-template-tree__template strong {
  font-size: 13px;
  font-weight: 500;
}

.task-template-tree__template span,
.task-template-tree__template small {
  color: #72839a;
  font-size: 12px;
  line-height: 1.5;
}

.task-template-dropzone {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  background: #fbfdff;
}

.task-template-dropzone__content {
  flex: 1;
  display: flex;
  align-items: flex-start;
  justify-content: flex-start;
}

.task-template-cards {
  display: grid;
  align-content: start;
  align-items: start;
  width: 100%;
  grid-template-columns: repeat(1, minmax(0, 1fr));
}

.task-template-card {
  display: flex;
  align-items: center;
  align-self: start;
  gap: 8px;
  width: 100%;
  padding: 6px 10px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 8px;
  background: #ffffff;
}

.task-template-card__meta {
  min-width: 0;
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

.task-template-card strong {
  color: #14213d;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.task-template-card small,
.task-template-card p {
  color: #72839a;
  font-size: 12px;
  margin: 0;
  line-height: 1.4;
}

.task-template-card p {
  white-space: normal;
}

.task-template-card__actions {
  display: flex;
  flex: 0 0 auto;
  flex-direction: row;
  align-items: center;
  gap: 4px;
  align-self: center;
}

@media (max-width: 1280px) {
  .task-template-binding {
    grid-template-columns: 1fr;
  }

  .task-template-cards,
  .push-mode-grid,
  .task-dataset-grid {
    grid-template-columns: 1fr;
  }

  .toolbar-card {
    grid-template-columns: 1fr;
  }

  .toolbar-filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .metric-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .workspace-grid,
  .workspace-grid.has-detail {
    grid-template-columns: 1fr;
  }

  .detail-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .detail-section-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .detail-section-card--logs {
    grid-column: 1 / -1;
  }
}

@media (max-width: 820px) {

  .toolbar-card,
  .detail-grid,
  .detail-section-grid,
  .drawer-step-shortcuts,
  .drawer-grid {
    grid-template-columns: 1fr;
  }

  .task-template-library-toolbar {
    flex-direction: column;
  }

  .toolbar-filter-panel__head,
  .compact-task-pagination,
  .compact-task-pagination__actions {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-filter-grid {
    grid-template-columns: 1fr;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }

  .toolbar-card__ops,
  .drawer-actions,
  .danger-actions {
    justify-content: flex-start;
  }
}
</style>
