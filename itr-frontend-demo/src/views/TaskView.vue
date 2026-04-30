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

interface ReceiverPerson {
  id: string;
  name: string;
  role: string;
  tags: string[];
}

interface ReceiverTeam {
  id: string;
  name: string;
  count: number;
  people: ReceiverPerson[];
}

interface ReceiverDepartment {
  id: string;
  name: string;
  count: number;
  teams: ReceiverTeam[];
}

interface ReceiverOrg {
  id: string;
  name: string;
  count: number;
  departments: ReceiverDepartment[];
}

interface ReceiverArea {
  key: string;
  label: string;
  orgs: ReceiverOrg[];
}

type ReceiverObjectType = 'person' | 'org' | 'group' | 'import';

interface ReceiverSubject {
  name: string;
  type: ReceiverObjectType;
  desc: string;
}

interface CronEditorState {
  second: string;
  minute: string;
  hour: string;
  day: string;
  month: string;
  week: string;
  year: string;
}

type CronEditorFieldKey = keyof CronEditorState;

interface CronFieldConfig {
  key: CronEditorFieldKey;
  label: string;
  range: string;
  every: string;
  unset?: string;
  cycle: string;
  step: string;
  specify: string;
}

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
const receiverTreeKeyword = ref('');
const receiverActiveArea = ref('east');
const receiverImportOpen = ref(false);
const receiverImportDraft = ref('');
const receiverFileInput = ref<HTMLInputElement | null>(null);
const cronEditorOpen = ref(false);
const cronEditorState = reactive<CronEditorState>({
  second: '0',
  minute: '0',
  hour: '9',
  day: '*',
  month: '*',
  week: '?',
  year: ''
});
const draggingTemplateId = ref<number | null>(null);
const draggingEventRuleId = ref<string | null>(null);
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
    result: '测试通过，任务进入待启用状态'
  },
  {
    id: 2,
    taskId: 50001,
    time: '2026-04-23 08:00',
    operator: '张敏',
    action: '启用任务',
    result: '任务已启用为运行中'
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
    slaLevel: 'P3-8h',
  channelIds: [channels[0].id],
  triggerTypes: ['api'],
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
    description: '任务名称、生效时间、Cron 和重试'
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
    title: '触发条件',
    description: '事件驱动与 API 触发'
  }
];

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
];

const cronFieldConfigs: CronFieldConfig[] = [
  { key: 'second', label: '秒', range: '0-59，允许 , - * /', every: '*', cycle: '0-30', step: '0/10', specify: '0' },
  { key: 'minute', label: '分钟', range: '0-59，允许 , - * /', every: '*', cycle: '0-30', step: '0/5', specify: '0' },
  { key: 'hour', label: '小时', range: '0-23，允许 , - * /', every: '*', cycle: '9-18', step: '0/2', specify: '9' },
  { key: 'day', label: '日', range: '1-31，允许 , - * / ? L W', every: '*', unset: '?', cycle: '1-15', step: '1/2', specify: '1' },
  { key: 'month', label: '月', range: '1-12，允许 , - * /', every: '*', cycle: '1-12', step: '1/3', specify: '1' },
  { key: 'week', label: '周', range: '1-7 或 SUN-SAT，允许 , - * / ? L #', every: '*', unset: '?', cycle: 'MON-FRI', step: '1/2', specify: 'MON' },
  { key: 'year', label: '年', range: '可选，留空表示不限制年份', every: '', cycle: '2026-2028', step: '2026/1', specify: '2026' }
];

const receiverAreas: ReceiverArea[] = [
  {
    key: 'east',
    label: '华东区域',
    orgs: [
      {
        id: 'east-after-sale',
        name: '华东区域公司',
        count: 28,
        departments: [
          {
            id: 'east-after-sale-dept',
            name: '售后服务中心',
            count: 16,
            teams: [
              {
                id: 'east-shanghai-team',
                name: '上海战区服务组',
                count: 8,
                people: [
                  { id: 'u-east-01', name: '张敏', role: '售后负责人', tags: ['上海', 'P1'] },
                  { id: 'u-east-03', name: '华东区售后群', role: '组织群组', tags: ['群组', '默认'] }
                ]
              },
              {
                id: 'east-nanjing-team',
                name: '南京闭环处置组',
                count: 8,
                people: [
                  { id: 'u-east-02', name: '周倩', role: '区域总监', tags: ['南京', '闭环'] },
                  { id: 'u-east-06', name: '南京闭环群', role: '组织群组', tags: ['群组'] }
                ]
              }
            ]
          },
          {
            id: 'east-data-dept',
            name: '数据运营中心',
            count: 12,
            teams: [
              {
                id: 'east-data-quality-team',
                name: '质量指标运营组',
                count: 6,
                people: [
                  { id: 'u-east-04', name: '数据运营负责人', role: '数据校验', tags: ['运营'] },
                  { id: 'u-east-05', name: '李妍', role: '指标分析师', tags: ['日报'] }
                ]
              },
              {
                id: 'east-portal-team',
                name: '门户待办协同组',
                count: 6,
                people: [
                  { id: 'u-east-07', name: '门户待办责任人', role: '待办处理', tags: ['门户'] },
                  { id: 'u-east-08', name: '华东运营协同群', role: '组织群组', tags: ['群组'] }
                ]
              }
            ]
          }
        ]
      }
    ]
  },
  {
    key: 'north',
    label: '华北区域',
    orgs: [
      {
        id: 'north-after-sale',
        name: '华北区域公司',
        count: 22,
        departments: [
          {
            id: 'north-service-dept',
            name: '售后服务中心',
            count: 13,
            teams: [
              {
                id: 'north-beijing-team',
                name: '北京服务一组',
                count: 7,
                people: [
                  { id: 'u-north-01', name: '王磊', role: '售后负责人', tags: ['北京'] },
                  { id: 'u-north-02', name: '赵阳', role: '渠道值班', tags: ['短信'] }
                ]
              },
              {
                id: 'north-tianjin-team',
                name: '天津服务协同组',
                count: 6,
                people: [
                  { id: 'u-north-05', name: '华北服务群', role: '组织群组', tags: ['群组'] },
                  { id: 'u-north-06', name: '刘洋', role: '区域协调', tags: ['协同'] }
                ]
              }
            ]
          },
          {
            id: 'north-operation-dept',
            name: '经营分析中心',
            count: 9,
            teams: [
              {
                id: 'north-board-team',
                name: '区域看板运营组',
                count: 9,
                people: [
                  { id: 'u-north-03', name: '经营分析经理', role: '区域看板', tags: ['看板'] },
                  { id: 'u-north-04', name: '华北门户待办组', role: '组织群组', tags: ['门户'] }
                ]
              }
            ]
          }
        ]
      }
    ]
  },
  {
    key: 'south',
    label: '华南区域',
    orgs: [
      {
        id: 'south-after-sale',
        name: '华南区域公司',
        count: 19,
        departments: [
          {
            id: 'south-service-dept',
            name: '售后服务中心',
            count: 10,
            teams: [
              {
                id: 'south-guangzhou-team',
                name: '广州服务组',
                count: 5,
                people: [
                  { id: 'u-south-01', name: '陈晨', role: '售后负责人', tags: ['广州'] },
                  { id: 'u-south-02', name: '华南区服务群', role: '组织群组', tags: ['群组'] }
                ]
              },
              {
                id: 'south-shenzhen-team',
                name: '深圳渠道跟进组',
                count: 5,
                people: [
                  { id: 'u-south-05', name: '深圳渠道群', role: '组织群组', tags: ['渠道'] },
                  { id: 'u-south-06', name: '黄俊', role: '渠道跟进', tags: ['跟进'] }
                ]
              }
            ]
          },
          {
            id: 'south-data-dept',
            name: '数据运营中心',
            count: 9,
            teams: [
              {
                id: 'south-data-team',
                name: '月报运营组',
                count: 9,
                people: [
                  { id: 'u-south-03', name: '林浩', role: '数据运营', tags: ['月报'] },
                  { id: 'u-south-04', name: '区域运营负责人', role: '运营审批', tags: ['审批'] }
                ]
              }
            ]
          }
        ]
      }
    ]
  }
];

const slaOptions = [
  { label: 'P1', value: 'P1', defaultHours: '2' },
  { label: 'P2', value: 'P2', defaultHours: '4' },
  { label: 'P3', value: 'P3', defaultHours: '8' }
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
const hasApiTrigger = computed(() => formState.triggerTypes.includes('api'));
const selectedReceiverNames = computed(() => parseReceivers(formState.receiversText));
const selectedReceiverNameSet = computed(() => new Set(selectedReceiverNames.value));
const receiverSubjects = computed(() => {
  const subjectMap = new Map<string, ReceiverSubject>();

  receiverAreas.forEach((area) => {
    area.orgs.forEach((org) => {
      subjectMap.set(org.name, { name: org.name, type: 'org', desc: area.label });
      org.departments.forEach((department) => {
        subjectMap.set(department.name, { name: department.name, type: 'org', desc: org.name });
        department.teams.forEach((team) => {
          subjectMap.set(team.name, { name: team.name, type: 'group', desc: department.name });
          team.people.forEach((person) => {
            subjectMap.set(person.name, {
              name: person.name,
              type: person.tags.includes('群组') ? 'group' : 'person',
              desc: person.role
            });
          });
        });
      });
    });
  });

  return subjectMap;
});
const selectedReceiverTags = computed(() =>
  selectedReceiverNames.value.map((name) => {
    const matched = receiverSubjects.value.get(name);

    return {
      name,
      type: matched?.type ?? ('import' as ReceiverObjectType),
      desc: matched?.desc ?? '导入对象'
    };
  })
);
const currentReceiverArea = computed(
  () => receiverAreas.find((item) => item.key === receiverActiveArea.value) ?? receiverAreas[0]
);
const filteredReceiverOrgs = computed(() => {
  const query = receiverTreeKeyword.value.trim().toLowerCase();

  if (!query) {
    return currentReceiverArea.value.orgs;
  }

  return currentReceiverArea.value.orgs
    .map((org) => {
      const orgMatched = org.name.toLowerCase().includes(query);
      const departments = org.departments
        .map((department) => {
          const departmentMatched = department.name.toLowerCase().includes(query);
          const teams = department.teams
            .map((team) => {
              const teamMatched = team.name.toLowerCase().includes(query);
              const people = team.people.filter(
                (person) =>
                  orgMatched ||
                  departmentMatched ||
                  teamMatched ||
                  person.name.toLowerCase().includes(query) ||
                  person.role.toLowerCase().includes(query) ||
                  person.tags.some((tag) => tag.toLowerCase().includes(query))
              );

              return { ...team, people };
            })
            .filter((team) => team.people.length || team.name.toLowerCase().includes(query));

          return { ...department, teams };
        })
        .filter((department) => department.teams.length || department.name.toLowerCase().includes(query));

      return { ...org, departments };
    })
    .filter((org) => org.departments.length || org.name.toLowerCase().includes(query));
});
const cronExpressionPreview = computed(() => buildCronExpressionFromEditor());
const cronFieldRows = computed(() =>
  cronFieldConfigs.map((field) => ({
    label: field.label,
    value: cronEditorState[field.key] || (field.key === 'year' ? '-' : '*')
  }))
);
const cronRecentPreview = computed(() => [
  '2026-04-29 09:00:00',
  '2026-04-30 09:00:00',
  '2026-05-01 09:00:00',
  '2026-05-02 09:00:00',
  '2026-05-03 09:00:00'
]);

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

function isDraftTask(task?: TaskItem | null) {
  return task?.status === 0;
}

function isRunningTask(task?: TaskItem | null) {
  return task?.status === 2;
}

function isStoppedTask(task?: TaskItem | null) {
  return task?.status === 3;
}

function isPendingEnableTask(task?: TaskItem | null) {
  return task?.status === 1;
}

function canEditTask(task?: TaskItem | null) {
  return task ? task.status !== 2 : false;
}

function canDeleteTask(task?: TaskItem | null) {
  return isDraftTask(task);
}

function canEnableTask(task?: TaskItem | null) {
  return task ? [1, 3].includes(task.status) && task.lastTestPassed : false;
}

function canStopTask(task?: TaskItem | null) {
  return isRunningTask(task);
}

function getToggleTaskActionLabel(task?: TaskItem | null) {
  return isRunningTask(task) ? '停用' : '启用';
}

const canEditActive = computed(() => canEditTask(activeTask.value));
const canDeleteActive = computed(() => canDeleteTask(activeTask.value));
const canToggleActive = computed(() =>
  activeTask.value ? canEnableTask(activeTask.value) || canStopTask(activeTask.value) : false
);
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
    { label: '待启用', value: pending, filter: 1 as TaskStatusFilter, hint: '已完成测试校验，等待正式启用' },
    { label: '运行中', value: running, filter: 2 as TaskStatusFilter, hint: '按触发规则自动执行' },
    { label: '已停用', value: stopped, filter: 3 as TaskStatusFilter, hint: '暂停执行，可继续维护配置' },
    { label: '异常', value: abnormal, filter: 'attention' as TaskStatusFilter, hint: '测试失败、执行异常或渠道不可用' }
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
          : '关联模板未启用，启用任务前需切换为启用模板'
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
    { label: 'Cron 表达式', value: activeTask.value.cronExpression || '-' },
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
  const cronValid = isCronExpressionValid(formState.cronExpression);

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
    if (!cronValid) {
      if (showMessage) {
        message.warning('请填写合法的 Cron 表达式。');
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
        message.warning('请先填写调度规则摘要。');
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
    if (!eventRuleValid) {
      if (showMessage) {
        message.warning('请补齐事件触发规则的字段、运算符和比较值。');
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

function parseSlaValue(value: string) {
  const [level = 'P3', rawHours] = value.split('-');
  const matched = slaOptions.find((item) => item.value === level);
  const hours = rawHours?.replace(/h$/i, '') || matched?.defaultHours || '8';

  return { level, hours };
}

function formatSlaLabel(value: string) {
  const { level, hours } = parseSlaValue(value);
  return `${level} ${hours}小时响应`;
}

function handleSlaLevelChange(level: string) {
  const matched = slaOptions.find((item) => item.value === level);
  const currentHours = parseSlaValue(formState.slaLevel).hours || matched?.defaultHours || '8';
  formState.slaLevel = `${level}-${currentHours}h`;
}

function handleSlaHoursChange(value: unknown) {
  const { level } = parseSlaValue(formState.slaLevel);
  const hours = String(value ?? '').replace(/[^\d.]/g, '') || '0';
  formState.slaLevel = `${level}-${hours}h`;
}

function handleSlaLevelSelect(value: unknown) {
  handleSlaLevelChange(String(value));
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

function syncReceivers(receivers: string[], mode: TaskFormState['receiverMode'] = formState.receiverMode) {
  formState.receiversText = Array.from(new Set(receivers.map((item) => item.trim()).filter(Boolean))).join(',');
  formState.receiverMode = mode;
}

function addReceiver(receiverName: string) {
  syncReceivers([...selectedReceiverNames.value, receiverName], formState.receiverMode);
}

function addReceiverOrg(org: ReceiverOrg) {
  syncReceivers([...selectedReceiverNames.value, org.name], 'manual');
  message.success(`已添加组织：${org.name}`);
}

function addReceiverDepartment(department: ReceiverDepartment) {
  syncReceivers([...selectedReceiverNames.value, department.name], 'manual');
  message.success(`已添加部门：${department.name}`);
}

function addReceiverTeam(team: ReceiverTeam) {
  syncReceivers([...selectedReceiverNames.value, team.name], 'manual');
  message.success(`已添加小组：${team.name}`);
}

function removeReceiver(receiverName: string) {
  syncReceivers(selectedReceiverNames.value.filter((item) => item !== receiverName), formState.receiverMode);
}

function clearReceivers() {
  syncReceivers([], 'manual');
}

function openReceiverImport() {
  receiverFileInput.value?.click();
}

function handleReceiverFileChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];

  if (!file) {
    return;
  }

  const reader = new FileReader();
  reader.onload = () => {
    receiverImportDraft.value = String(reader.result ?? '');
    receiverImportOpen.value = true;
    formState.receiverMode = 'upload';
    message.success(`已读取文件：${file.name}`);
  };
  reader.readAsText(file, 'UTF-8');
  input.value = '';
}

function confirmReceiverImport() {
  const parsed = parseReceivers(receiverImportDraft.value);

  if (!parsed.length) {
    message.warning('请至少保留一个导入对象');
    return;
  }

  syncReceivers([...selectedReceiverNames.value, ...parsed], 'upload');
  receiverImportOpen.value = false;
  message.success(`已确认导入 ${parsed.length} 个接收对象`);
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
  draggingTemplateId.value = templateId;
  event.dataTransfer?.setData(taskTemplateDragKey, String(templateId));
  event.dataTransfer?.setData('text/plain', String(templateId));
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'copy';
  }
}

function handleSelectedTemplateDragStart(event: DragEvent, templateId: number): void {
  draggingTemplateId.value = templateId;
  event.dataTransfer?.setData(taskTemplateDragKey, String(templateId));
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move';
  }
}

function reorderTemplateSelection(targetTemplateId: number): void {
  const sourceTemplateId = draggingTemplateId.value;

  if (!sourceTemplateId || sourceTemplateId === targetTemplateId) {
    return;
  }

  const sourceIndex = formState.templateIds.indexOf(sourceTemplateId);
  const targetIndex = formState.templateIds.indexOf(targetTemplateId);

  if (sourceIndex < 0 || targetIndex < 0) {
    return;
  }

  const nextIds = [...formState.templateIds];
  const [moved] = nextIds.splice(sourceIndex, 1);
  nextIds.splice(targetIndex, 0, moved);
  formState.templateIds = nextIds;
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
    class: activeTaskId.value === record.id ? 'task-row is-active' : 'task-row'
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
    slaLevel: 'P3-8h',
    channelIds: channels.filter((item) => item.channelStatus === 1).slice(0, 1).map((item) => item.id),
    triggerTypes: ['api'],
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
    triggerTypes: record.triggerTypes.filter((item) => item !== 'schedule').length
      ? record.triggerTypes.filter((item) => item !== 'schedule')
      : ['api'],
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
      label: '调度规则配置',
      pass: isCronExpressionValid(record.cronExpression) && !!record.retryPolicy && !!record.triggerSummary,
      message: `Cron 表达式：${record.cronExpression || '未配置'}；重试策略：${record.retryPolicy || '未配置'}`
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
      message: record.taskType === 'single_push' ? '单向推送不强制闭环 SLA' : `${formatSlaLabel(record.slaLevel)} 已配置`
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

    addAuditLog(target.id, target.creator, '任务测试', pass ? '测试通过，草稿任务进入待启用状态' : '测试未通过，请修复模板、渠道或接收对象');
    message[pass ? 'success' : 'warning'](pass ? '任务测试通过，可继续启用任务' : '任务测试未通过，请修复配置后再启用');
  }, 480);
}

function handleEventRuleDragStart(event: DragEvent, ruleId: string) {
  draggingEventRuleId.value = ruleId;
  event.dataTransfer?.setData('text/plain', ruleId);
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move';
  }
}

function reorderEventRule(targetRuleId: string) {
  const sourceRuleId = draggingEventRuleId.value;

  if (!sourceRuleId || sourceRuleId === targetRuleId) {
    return;
  }

  const sourceIndex = formState.eventRules.findIndex((rule) => rule.id === sourceRuleId);
  const targetIndex = formState.eventRules.findIndex((rule) => rule.id === targetRuleId);

  if (sourceIndex < 0 || targetIndex < 0) {
    return;
  }

  const nextRules = [...formState.eventRules];
  const [moved] = nextRules.splice(sourceIndex, 1);
  nextRules.splice(targetIndex, 0, moved);
  formState.eventRules = nextRules;
}

function getReceiverTypeLabel(type: ReceiverObjectType) {
  return type === 'person' ? '人员' : type === 'org' ? '组织' : type === 'group' ? '群组' : '导入';
}

function buildCronExpressionFromEditor() {
  const { second, minute, hour, day, month, week, year } = cronEditorState;
  const requiredFields = [second, minute, hour, day, month, week].map((item) => item.trim() || '*');
  const optionalYear = year.trim();

  return optionalYear ? [...requiredFields, optionalYear].join(' ') : requiredFields.join(' ');
}

function openCronEditor() {
  const [second = '0', minute = '0', hour = '9', day = '*', month = '*', week = '?', year = ''] = formState.cronExpression
    .trim()
    .split(/\s+/);

  Object.assign(cronEditorState, { second, minute, hour, day, month, week, year });
  cronEditorOpen.value = true;
}

function confirmCronEditor() {
  const nextExpression = buildCronExpressionFromEditor();

  if (!isCronExpressionValid(nextExpression)) {
    message.warning('请补齐 Cron 表达式的 6 段配置');
    return;
  }

  applyCronPreset(nextExpression, `自定义调度 ${nextExpression}`);
  cronEditorOpen.value = false;
}

function toggleTrigger(triggerType: TriggerType, checked: boolean) {
  if (checked) {
    if (!formState.triggerTypes.includes(triggerType)) {
      formState.triggerTypes = [...formState.triggerTypes, triggerType];
    }
    return;
  }

  formState.triggerTypes = formState.triggerTypes.filter((item) => item !== triggerType);
}

function handleTriggerSwitch(triggerType: TriggerType, checked: unknown) {
  toggleTrigger(triggerType, Boolean(checked));
}

function handleApiTriggerSwitch(checked: unknown) {
  handleTriggerSwitch('api', checked);
}

function handleEventTriggerSwitch(checked: unknown) {
  handleTriggerSwitch('event', checked);
}

function setCronFieldValue(key: CronEditorFieldKey, value: string) {
  cronEditorState[key] = value;
}

function handleCronFieldValueChange(key: CronEditorFieldKey, value: unknown) {
  setCronFieldValue(key, String(value));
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

  if (![1, 3].includes(target.status)) {
    message.warning(target.status === 0 ? '草稿任务需先测试通过后进入待启用状态' : '当前状态不支持启用');
    return;
  }

  if (!target.lastTestPassed) {
    message.warning('启用前必须先通过一次任务测试');
    return;
  }

  const items = buildTestItems(target);
  if (!items.every((item) => item.pass)) {
    message.error('依赖模板、渠道或接收对象不可用，不能启用');
    return;
  }

  target.status = 2;
  target.effectiveTime = target.effectiveTime || nowText;
  target.nextRunTime = target.nextRunTime === '-' ? target.effectiveTime : target.nextRunTime;
  target.updateTime = nowText;
  addAuditLog(target.id, target.creator, '启用任务', '任务已启用并进入运行中');
  message.success(`${target.taskName} 已启用并进入运行中`);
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

  if (target.status !== 0) {
    message.warning('只有草稿状态任务才可删除');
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
          { label: '异常', value: 'attention' }
        ]" />
        <a-input v-model:value="keyword" style="width: 220px" allow-clear placeholder="搜索任务名称、编码、模板" />
        <a-button @click="resetFilters">重置筛选</a-button>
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
          <a-table-column v-bind="getTableColumnProps('fixed')" title="SLA" key="slaLevel" :width="120">
            <template #default="{ record }">{{ formatSlaLabel(record.slaLevel) }}</template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="status" :width="100">
            <template #default="{ record }">
              <StatusTag :value="record.status" type="task" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('number')" title="成功率" data-index="successRate" key="successRate" :width="90" />
          <a-table-column v-bind="getTableColumnProps('text')" title="创建时间" data-index="createTime" key="createTime" :width="160" />
          <a-table-column v-bind="getTableColumnProps('text')" title="下次执行" data-index="nextRunTime" key="nextRunTime" :width="160" />
          <a-table-column v-bind="getTableColumnProps('action')" title="操作" key="action" :width="190" fixed="right">
            <template #default="{ record }">
              <div class="table-actions">
                <a-button size="small" type="link" :loading="isTesting(record.id)"
                  @click="testTask(record)">测试</a-button>
                <a-button size="small" type="link" :disabled="!canEditTask(record)"
                  @click="openEditDrawer(record)">编辑</a-button>
                <a-dropdown>
                  <a-button size="small" type="link">更多</a-button>
                  <template #overlay>
                    <a-menu>
                      <a-menu-item key="copy" @click="openCopyDrawer(record)">复制</a-menu-item>
                      <a-menu-item v-if="canStopTask(record) || isPendingEnableTask(record) || isStoppedTask(record)"
                        key="toggle" :disabled="!canStopTask(record) && !canEnableTask(record)"
                        @click="record.status === 2 ? toggleTaskStatus(record) : publishTask(record)">
                        {{ getToggleTaskActionLabel(record) }}
                      </a-menu-item>
                      <a-menu-item v-if="canDeleteTask(record)" key="delete" danger @click="deleteTask(record)">
                        删除
                      </a-menu-item>
                    </a-menu>
                  </template>
                </a-dropdown>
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
              <a-button v-if="canStopTask(activeTask) || isPendingEnableTask(activeTask) || isStoppedTask(activeTask)"
                size="small" type="primary" :disabled="!canToggleActive"
                @click="activeTask.status === 2 ? toggleTaskStatus() : publishTask()">
                {{ getToggleTaskActionLabel(activeTask) }}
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
              <a-tag color="blue">{{ formatSlaLabel(activeTask.slaLevel) }}</a-tag>
              <a-tag :color="activeTask.lastTestPassed ? 'success' : 'warning'">
                {{ activeTask.lastTestPassed ? '测试通过' : '待测试' }}
              </a-tag>
            </div>
          </div>

          <div class="detail-grid detail-grid--schedule">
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
              <div class="receiver-list">
                <a-tag v-for="receiver in activeTask.receivers" :key="receiver">{{ receiver }}</a-tag>
              </div>
            </section>

            <section class="detail-section-card">
              <div class="detail-section-card__title">启用前检查</div>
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

    <a-modal v-model:open="drawerOpen"
      :title="drawerMode === 'edit' ? '编辑任务配置' : drawerMode === 'copy' ? '复制任务' : '新增任务'" width="80%"
      wrap-class-name="task-config-modal" :footer="null" destroy-on-close @cancel="closeDrawer">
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
          <div class="base-config-layout">
            <section class="base-config-card base-config-card--main">
              <div class="base-config-card__head">
                <strong>任务基础</strong>
                <span>定义任务身份、类型和生效策略。</span>
              </div>
              <div class="drawer-grid drawer-grid--two">
                <a-form-item label="任务名称" required>
                  <a-input v-model:value="formState.taskName" placeholder="请输入任务名称" />
                </a-form-item>
                <a-form-item label="任务类型" required>
                  <a-select v-model:value="formState.taskType" :options="[
                    { label: '单向推送', value: 'single_push' },
                    { label: '闭环验证', value: 'closed_loop' }
                  ]" />
                </a-form-item>
                <a-form-item label="生效时间" required>
                  <a-input v-model:value="formState.effectiveTime" placeholder="YYYY-MM-DD HH:mm" />
                </a-form-item>
                <a-form-item label="处置级别" :required="formState.taskType === 'closed_loop'">
                  <div class="sla-editor">
                    <a-select :value="parseSlaValue(formState.slaLevel).level"
                      :options="slaOptions.map((item) => ({ label: item.label, value: item.value }))"
                      @change="handleSlaLevelSelect" />
                    <a-input-number :value="Number(parseSlaValue(formState.slaLevel).hours)" :min="0.5" :step="0.5"
                      addon-after="小时响应" @change="handleSlaHoursChange" />
                  </div>
                </a-form-item>
              </div>
              <a-form-item label="备注">
                <a-textarea v-model:value="formState.remark" :rows="4" placeholder="请输入任务说明或维护备注" />
              </a-form-item>
            </section>

            <section class="base-config-card base-config-card--schedule">
              <div class="base-config-card__head">
                <strong>调度与重试</strong>
                <span>Cron 可点击输入框打开可视化编辑器。</span>
              </div>
              <a-form-item label="Cron 表达式" required>
                <a-input v-model:value="formState.cronExpression" readonly placeholder="如：0 0 9 * * ?"
                  @click="openCronEditor">
                  <template #addonAfter>
                    <a-button type="link" size="small" @click.stop="openCronEditor">可视化编辑</a-button>
                  </template>
                </a-input>
              </a-form-item>
              <div class="cron-panel__helper">
                <span>Cron 快捷示例</span>
                <div class="cron-panel__chips">
                  <button v-for="preset in cronPresetOptions" :key="preset.value" class="cron-chip" type="button"
                    @click="applyCronPreset(preset.value, preset.summary)">
                    {{ preset.label }}
                  </button>
                </div>
              </div>
              <div class="drawer-grid drawer-grid--two">
                <a-form-item label="重试策略" required>
                  <a-select v-model:value="formState.retryPolicy" :options="[
                    { label: '不重试', value: '不重试' },
                    { label: '失败后 3 分钟重试 2 次', value: '失败后 3 分钟重试 2 次' },
                    { label: '失败后 5 分钟重试 3 次', value: '失败后 5 分钟重试 3 次' },
                    { label: '失败后 10 分钟重试 1 次', value: '失败后 10 分钟重试 1 次' },
                    { label: '失败后立即重试 1 次', value: '失败后立即重试 1 次' }
                  ]" placeholder="请选择重试策略" />
                </a-form-item>
                <a-form-item label="节假日剔除">
                  <a-checkbox v-model:checked="formState.excludeHoliday">剔除节假日后不生成调度实例</a-checkbox>
                </a-form-item>
              </div>
              <a-form-item label="调度规则摘要" required>
                <a-textarea v-model:value="formState.triggerSummary" :rows="4"
                  placeholder="描述 cron 调度规则、执行窗口、节假日剔除和重试语义" />
              </a-form-item>
            </section>
          </div>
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
                  <article v-for="(template, index) in formTemplates" :key="template.id" class="task-template-card"
                    draggable="true" @dragstart="($event) => handleSelectedTemplateDragStart($event, template.id)"
                    @dragover.prevent @drop="reorderTemplateSelection(template.id)">
                    <span class="task-template-card__order">{{ index + 1 }}</span>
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
            <a-checkbox-group v-model:value="formState.channelIds" class="channel-checkbox-group">
              <a-checkbox v-for="channel in channels" :key="channel.id" :value="channel.id"
                :disabled="channel.channelStatus !== 1">
                {{ channel.channelName }}
                <span v-if="channel.channelStatus !== 1">（不可用）</span>
              </a-checkbox>
            </a-checkbox-group>
          </a-form-item>

          <section class="receiver-transfer-panel">
            <div class="receiver-transfer-panel__head">
              <div>
                <strong>推送对象</strong>
                <span>左侧按区域组织筛选人员或群组，右侧维护最终接收对象。</span>
              </div>
              <a-tag color="blue">已选择 {{ selectedReceiverNames.length }} 个</a-tag>
            </div>

            <div class="receiver-transfer">
              <div class="receiver-transfer__source">
                <div class="receiver-transfer__toolbar">
                  <a-input v-model:value="receiverTreeKeyword" allow-clear placeholder="筛选组织、人员、角色或标签" />
                </div>
                <a-tabs v-model:activeKey="receiverActiveArea" size="small" class="receiver-area-tabs">
                  <a-tab-pane v-for="area in receiverAreas" :key="area.key" :tab="area.label" />
                </a-tabs>
                <div class="receiver-org-tree">
                  <details v-for="org in filteredReceiverOrgs" :key="org.id" open class="receiver-org-node">
                    <summary>
                      <div>
                        <strong>{{ org.name }}</strong>
                        <span>{{ org.count }} 人 · {{ org.departments.length }} 个中心/部门</span>
                      </div>
                      <a-button size="small" type="link" @click.stop.prevent="addReceiverOrg(org)">添加组织</a-button>
                    </summary>
                    <div class="receiver-department-list">
                      <details v-for="department in org.departments" :key="department.id" open
                        class="receiver-department-node">
                        <summary>
                          <div>
                            <strong>{{ department.name }}</strong>
                            <span>{{ department.count }} 人 · {{ department.teams.length }} 个小组</span>
                          </div>
                          <a-button size="small" type="link"
                            @click.stop.prevent="addReceiverDepartment(department)">添加部门</a-button>
                        </summary>
                        <div class="receiver-team-list">
                          <details v-for="team in department.teams" :key="team.id" open class="receiver-team-node">
                            <summary>
                              <div>
                                <strong>{{ team.name }}</strong>
                                <span>{{ team.count }} 人 · {{ team.people.length }} 个常用对象</span>
                              </div>
                              <a-button size="small" type="link"
                                @click.stop.prevent="addReceiverTeam(team)">添加小组</a-button>
                            </summary>
                            <button v-for="person in team.people" :key="person.id" type="button"
                              class="receiver-person-node"
                              :class="{ 'is-selected': selectedReceiverNameSet.has(person.name) }"
                              @click="addReceiver(person.name)">
                              <span>
                                <strong>{{ person.name }}</strong>
                                <small>{{ person.role }}</small>
                              </span>
                              <span class="receiver-person-node__tags">
                                <a-tag v-for="tag in person.tags" :key="tag">{{ tag }}</a-tag>
                              </span>
                            </button>
                          </details>
                        </div>
                      </details>
                    </div>
                  </details>
                  <a-empty v-if="!filteredReceiverOrgs.length" description="未找到匹配的组织或人员" />
                </div>
              </div>

              <div class="receiver-transfer__target">
                <div class="receiver-target-head">
                  <div>
                    <strong>已选择对象</strong>
                    <span>支持导入后修改确认，也可逐个移除。</span>
                  </div>
                  <div class="receiver-target-head__actions">
                    <a-button size="small" @click="openReceiverImport">上传文件导入</a-button>
                    <a-button size="small" :disabled="!selectedReceiverNames.length" @click="clearReceivers">清空</a-button>
                  </div>
                </div>

                <div class="receiver-selected-list">
                  <span v-for="receiver in selectedReceiverTags" :key="receiver.name" class="receiver-selected-tag"
                    :class="`receiver-selected-tag--${receiver.type}`">
                    <strong>{{ receiver.name }}</strong>
                    <small>{{ getReceiverTypeLabel(receiver.type) }}</small>
                    <button type="button" @click="removeReceiver(receiver.name)">×</button>
                  </span>
                  <a-empty v-if="!selectedReceiverNames.length" description="请从左侧组织树选择或导入对象" />
                </div>
              </div>
            </div>
          </section>
        </section>

        <section v-show="drawerActiveStep === 'schedule'" class="drawer-step-panel">
          <section class="trigger-switch-panel">
            <article class="trigger-switch-card" :class="{ 'is-active': hasApiTrigger }">
              <div class="trigger-switch-card__content">
                <div class="trigger-switch-card__title">
                  <strong>API 触发</strong>
                  <a-popover trigger="click" placement="leftTop">
                    <template #content>
                      <div class="api-trigger-popover">
                        <strong>调用信息</strong>
                        <p>请求地址：/api/itr/push-task/{{ formState.taskCode || 'ITR-TASK-NEW' }}/trigger</p>
                        <p>鉴权方式：Header: X-ITR-Signature</p>
                        <p>幂等字段：requestId + bizKey</p>
                      </div>
                    </template>
                    <button type="button" class="api-help-button">?</button>
                  </a-popover>
                </div>
                <span>外部系统通过接口主动触发推送任务。</span>
              </div>
              <a-switch :checked="hasApiTrigger" @change="handleApiTriggerSwitch" />
            </article>
            <article class="trigger-switch-card" :class="{ 'is-active': hasEventTrigger }">
              <div>
                <strong>事件驱动</strong>
                <span>基于模板数据集字段命中条件后触发任务。</span>
              </div>
              <a-switch :checked="hasEventTrigger" @change="handleEventTriggerSwitch" />
            </article>
          </section>

          <a-alert type="info" show-icon
            message="定时调度、Cron 表达式、节假日剔除、重试策略和调度规则摘要已前置到第一步维护。" class="mb-16" />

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

            <a-alert v-if="!eventFieldOptions.length" type="warning" show-icon
              message="当前模板步骤未勾选可配置字段的数据集，请先回到模板选择步骤补齐。" class="mb-16" />

            <div class="dataset-field-source">
              <a-tag v-for="dataset in selectedTemplateDatasets" :key="dataset?.id">
                {{ dataset?.datasetName }}
              </a-tag>
            </div>

            <div class="event-rule-list">
              <article v-for="(rule, index) in formState.eventRules" :key="rule.id" class="event-rule-item"
                draggable="true" @dragstart="($event) => handleEventRuleDragStart($event, rule.id)"
                @dragover.prevent @drop="reorderEventRule(rule.id)">
                <span class="event-rule-item__drag">拖动</span>
                <a-select :value="buildRuleValue(rule)" show-search style="min-width: 250px"
                  :options="eventFieldOptions" option-filter-prop="label" placeholder="选择数据集字段"
                  @change="handleEventRuleFieldChange(rule, $event)" />
                <a-select v-model:value="rule.operator" style="width: 130px" :options="operatorOptions" />
                <a-input v-model:value="rule.compareValue" style="width: 160px" placeholder="阈值/文本/区间" />
                <a-segmented v-if="index < formState.eventRules.length - 1" v-model:value="formState.triggerLogic"
                  :options="[
                    { label: 'AND', value: 'AND' },
                    { label: 'OR', value: 'OR' }
                  ]" />
                <a-tag v-else color="default">末条</a-tag>
                <a-button danger @click="removeEventRule(rule.id)">删除</a-button>
              </article>
            </div>
          </section>

        </section>
      </a-form>

      <a-alert v-if="!isFormValid" type="warning" show-icon
        message="保存前需补齐任务名称、模板与数据集、推送渠道、接收对象和调度规则；Cron 表达式需合法，闭环任务必须设置 SLA。" class="mb-16" />

      <div class="drawer-actions">
        <a-button @click="closeDrawer">取消</a-button>
        <a-button v-if="drawerCanGoPrevious" @click="goToPreviousDrawerStep">上一步</a-button>
        <a-button v-if="drawerCanGoNext" @click="goToNextDrawerStep">下一步</a-button>
        <a-button v-if="!isDrawerCreateMode || !drawerCanGoNext" type="primary" :disabled="!isFormValid"
          @click="saveTask">
          {{ drawerMode === 'edit' ? '保存修改' : drawerMode === 'copy' ? '创建副本' : '保存草稿' }}
        </a-button>
      </div>
    </a-modal>

    <a-modal v-model:open="cronEditorOpen" title="Cron 可视化编辑器" width="1040" ok-text="应用表达式" cancel-text="取消"
      @ok="confirmCronEditor">
      <div class="cron-editor">
        <a-alert type="info" show-icon message="按秒、分、时、日、月、周、年配置 Cron，支持 *、?、数字、区间、步长和指定值。"
          class="mb-16" />
        <div class="cron-editor__layout">
          <div class="cron-editor__fields">
            <section v-for="field in cronFieldConfigs" :key="field.key" class="cron-field-card">
              <div class="cron-field-card__head">
                <strong>{{ field.label }}</strong>
                <span>{{ field.range }}</span>
              </div>
              <a-input :value="cronEditorState[field.key]" size="small" placeholder="请输入字段值"
                @update:value="handleCronFieldValueChange(field.key, $event)" />
              <div class="cron-field-card__actions">
                <button type="button" @click="setCronFieldValue(field.key, field.every)">
                  {{ field.key === 'year' ? '不限制' : '每' + field.label }}
                </button>
                <button v-if="field.unset" type="button" @click="setCronFieldValue(field.key, field.unset)">不指定</button>
                <button type="button" @click="setCronFieldValue(field.key, field.cycle)">周期</button>
                <button type="button" @click="setCronFieldValue(field.key, field.step)">间隔</button>
                <button type="button" @click="setCronFieldValue(field.key, field.specify)">指定</button>
              </div>
            </section>
          </div>
          <aside class="cron-editor__side">
            <div class="cron-editor__preview">
              <span>Cron 表达式</span>
              <code>{{ cronExpressionPreview }}</code>
            </div>
            <div class="cron-editor__table">
              <div v-for="row in cronFieldRows" :key="row.label">
                <span>{{ row.label }}</span>
                <code>{{ row.value }}</code>
              </div>
            </div>
            <div class="cron-editor__recent">
              <span>最近 5 次运行时间预览</span>
              <p v-for="item in cronRecentPreview" :key="item">{{ item }}</p>
            </div>
          </aside>
        </div>
      </div>
    </a-modal>

    <a-modal v-model:open="receiverImportOpen" title="确认导入推送对象" width="620" ok-text="确认导入" cancel-text="取消"
      @ok="confirmReceiverImport">
      <a-alert type="info" show-icon message="已读取上传文件内容，可在下方修改对象名称；每行或逗号分隔一个对象，确认后写入右侧已选择对象。"
        class="mb-16" />
      <a-textarea v-model:value="receiverImportDraft" :rows="8" placeholder="请输入人员、群组或组织名称" />
    </a-modal>

    <a-modal v-model:open="testModalOpen" :title="testResult.title" :footer="null" width="560">
      <a-alert :type="testResult.pass ? 'success' : 'warning'"
        :message="testResult.pass ? '测试链路通过，可继续启用任务。' : '存在未通过项，请修复后重新测试。'" show-icon class="mb-16" />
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
:global(.task-config-modal .ant-modal-body) {
  max-height: calc(100vh - 190px);
  overflow: auto;
  background: linear-gradient(180deg, #ffffff 0%, #f7faff 100%);
}

:global(.task-config-modal .ant-modal-content) {
  border-radius: 18px;
  overflow: hidden;
}

:global(.task-config-modal .ant-modal) {
  max-width: 80vw;
}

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

.toolbar-card__actions {
  justify-content: flex-end;
  justify-self: end;
  max-width: 760px;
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

.detail-grid--schedule {
  grid-template-columns: repeat(5, minmax(0, 1fr));
}

.drawer-grid--two {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.base-config-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 0.9fr);
  gap: 16px;
}

.base-config-card {
  padding: 16px;
  border: 1px solid #e1e8f2;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfdff, #f8fbff);
}

.base-config-card--schedule {
  background: linear-gradient(160deg, #f7fbff, #fffaf4);
}

.base-config-card__head {
  margin-bottom: 14px;
}

.base-config-card__head strong {
  display: block;
  color: #14213d;
  font-size: 15px;
}

.base-config-card__head span {
  display: block;
  margin-top: 4px;
  color: #72839a;
  font-size: 12px;
}

.sla-editor {
  display: grid;
  grid-template-columns: minmax(92px, 0.8fr) minmax(160px, 1.2fr);
  gap: 10px;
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

.receiver-transfer-panel {
  padding: 16px;
  border: 1px solid #e1e8f2;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfdff, #f8fbff);
}

.receiver-transfer-panel__head,
.receiver-target-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.receiver-transfer-panel__head {
  margin-bottom: 14px;
}

.receiver-transfer-panel__head strong,
.receiver-target-head strong,
.receiver-org-node summary strong,
.receiver-department-node summary strong,
.receiver-team-node summary strong,
.receiver-person-node strong {
  color: #14213d;
}

.receiver-transfer-panel__head span,
.receiver-target-head span,
.receiver-org-node summary span,
.receiver-department-node summary span,
.receiver-team-node summary span,
.receiver-person-node small {
  display: block;
  margin-top: 4px;
  color: #72839a;
  font-size: 12px;
}

.receiver-transfer {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(320px, 0.9fr);
  gap: 14px;
}

.receiver-transfer__source,
.receiver-transfer__target {
  min-width: 0;
  padding: 14px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 16px;
  background: #fff;
}

.receiver-transfer__toolbar {
  margin-bottom: 10px;
}

.receiver-area-tabs {
  margin-bottom: 10px;
}

.receiver-org-tree,
.receiver-selected-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 360px;
  overflow: auto;
}

.receiver-org-node,
.receiver-department-node,
.receiver-team-node {
  padding: 10px 12px;
  border: 1px solid rgba(23, 100, 255, 0.08);
  border-radius: 12px;
  background: #f8fbff;
}

.receiver-department-node,
.receiver-team-node {
  margin-top: 8px;
  background: #fff;
}

.receiver-team-node {
  border-color: rgba(23, 107, 248, 0.12);
  background: #fbfdff;
}

.receiver-org-node summary,
.receiver-department-node summary,
.receiver-team-node summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  cursor: pointer;
}

.receiver-department-list,
.receiver-team-list {
  margin-left: 14px;
  padding-left: 12px;
  border-left: 1px dashed rgba(23, 107, 248, 0.18);
}

.receiver-person-node,
.receiver-selected-list article {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  width: 100%;
  margin-top: 8px;
  padding: 10px 12px;
  border: 1px solid rgba(205, 219, 234, 0.8);
  border-radius: 12px;
  background: #fff;
}

.receiver-person-node {
  text-align: left;
  cursor: pointer;
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease,
    transform 0.2s ease;
}

.receiver-person-node:hover,
.receiver-person-node.is-selected {
  border-color: rgba(23, 107, 248, 0.3);
  background: #f3f8ff;
  transform: translateY(-1px);
}

.receiver-person-node__tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 4px;
}

.receiver-target-head {
  margin-bottom: 12px;
}

.receiver-target-head__actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.receiver-selected-list {
  display: flex;
  flex-direction: row;
  align-content: flex-start;
  flex-wrap: wrap;
  gap: 10px;
  min-height: 214px;
  margin-bottom: 12px;
}

.receiver-selected-tag {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 34px;
  padding: 7px 26px 7px 10px;
  border: 1px solid rgba(23, 107, 248, 0.18);
  border-radius: 999px;
  background: #eff6ff;
  color: #1553bb;
}

.receiver-selected-tag strong {
  font-size: 13px;
}

.receiver-selected-tag small {
  color: currentColor;
  font-size: 11px;
  opacity: 0.76;
}

.receiver-selected-tag button {
  position: absolute;
  top: -6px;
  right: -5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  padding: 0;
  border: 1px solid rgba(15, 23, 42, 0.08);
  border-radius: 999px;
  background: #fff;
  color: #64748b;
  cursor: pointer;
}

.receiver-selected-tag--org {
  border-color: rgba(191, 91, 42, 0.22);
  background: #fff7ed;
  color: #9a3412;
}

.receiver-selected-tag--group {
  border-color: rgba(8, 145, 178, 0.22);
  background: #ecfeff;
  color: #0e7490;
}

.receiver-selected-tag--import {
  border-color: rgba(100, 116, 139, 0.22);
  background: #f8fafc;
  color: #475569;
}

.hidden-file-input {
  display: none;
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

.trigger-switch-panel {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.trigger-switch-card,
.api-trigger-panel {
  padding: 16px;
  border: 1px solid #e1e8f2;
  border-radius: 18px;
  background: #fff;
}

.trigger-switch-card {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease,
    box-shadow 0.2s ease;
}

.trigger-switch-card__content {
  flex: 1;
  min-width: 0;
}

.trigger-switch-card__title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.api-help-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border: 1px solid rgba(23, 107, 248, 0.22);
  border-radius: 999px;
  background: #eef5ff;
  color: #176bf8;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.api-trigger-popover {
  max-width: 360px;
}

.api-trigger-popover strong {
  display: block;
  margin-bottom: 8px;
  color: #14213d;
}

.api-trigger-popover p {
  margin: 6px 0 0;
  color: #5f7086;
  font-size: 12px;
}

.trigger-switch-card.is-active {
  border-color: rgba(23, 107, 248, 0.3);
  background: linear-gradient(135deg, #f3f8ff, #fffaf4);
  box-shadow: 0 12px 24px rgba(19, 42, 73, 0.07);
}

.trigger-switch-card strong,
.api-trigger-panel strong {
  display: block;
  color: #14213d;
  font-size: 14px;
}

.trigger-switch-card span,
.api-trigger-panel span {
  display: block;
  margin-top: 4px;
  color: #72839a;
  font-size: 12px;
}

.api-trigger-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.api-trigger-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.api-trigger-grid article,
.cron-editor__preview,
.cron-editor__table,
.cron-editor__recent {
  padding: 12px;
  border: 1px solid rgba(205, 219, 234, 0.9);
  border-radius: 12px;
  background: #f8fbff;
}

.api-trigger-grid small,
.cron-editor__preview span {
  display: block;
  margin-bottom: 6px;
  color: #72839a;
  font-size: 12px;
}

.api-trigger-grid code,
.cron-editor__preview code,
.cron-editor__table code {
  color: #1553bb;
  white-space: pre-wrap;
}

.channel-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 18px;
  padding: 14px 16px;
  border: 1px solid #e1e8f2;
  border-radius: 14px;
  background: #fff;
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
  cursor: grab;
}

.event-rule-item__drag {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 10px;
  border-radius: 999px;
  background: #eef5ff;
  color: #176bf8;
  font-size: 12px;
}

.cron-editor__layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 16px;
}

.cron-editor__fields {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.cron-field-card {
  padding: 14px;
  border: 1px solid #e1e8f2;
  border-radius: 14px;
  background: linear-gradient(180deg, #ffffff, #f8fbff);
}

.cron-field-card__head {
  margin-bottom: 10px;
}

.cron-field-card__head strong {
  display: block;
  color: #14213d;
  font-size: 14px;
}

.cron-field-card__head span {
  display: block;
  margin-top: 4px;
  color: #72839a;
  font-size: 12px;
}

.cron-field-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.cron-field-card__actions button {
  padding: 5px 9px;
  border: 1px solid rgba(23, 107, 248, 0.16);
  border-radius: 999px;
  background: #eef5ff;
  color: #176bf8;
  font-size: 12px;
  cursor: pointer;
}

.cron-editor__side {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cron-editor__preview code {
  display: block;
  font-size: 16px;
  font-weight: 700;
}

.cron-editor__table {
  display: grid;
  gap: 8px;
}

.cron-editor__table div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.cron-editor__table span,
.cron-editor__recent span {
  color: #72839a;
  font-size: 12px;
}

.cron-editor__recent p {
  margin: 8px 0 0;
  color: #14213d;
  font-size: 12px;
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

.task-template-card {
  cursor: grab;
}

.task-template-card__order {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border-radius: 999px;
  background: #eef5ff;
  color: #176bf8;
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 1280px) {
  .task-template-binding {
    grid-template-columns: 1fr;
  }

  .task-template-cards,
  .push-mode-grid,
  .task-dataset-grid,
  .receiver-transfer,
  .base-config-layout,
  .trigger-switch-panel,
  .api-trigger-grid {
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

  .detail-grid--schedule {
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
  .detail-grid--schedule,
  .detail-section-grid,
  .drawer-step-shortcuts,
  .drawer-grid,
  .drawer-grid--two,
  .sla-editor,
  .cron-editor__layout,
  .cron-editor__fields {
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
