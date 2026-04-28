<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import type { TablePaginationConfig } from 'ant-design-vue';

import StatusTag from '@/components/StatusTag.vue';
import { channels } from '@/mock/data';
import type { ChannelItem, ChannelType } from '@/types';
import { getTableColumnProps } from '@/utils/table';

type ChannelStatusValue = ChannelItem['channelStatus'];
type ChannelTypeFilter = 'all' | ChannelType;
type ChannelStatusFilter = 'all' | ChannelStatusValue;
type DrawerMode = 'create' | 'edit';

const nowText = '2026-04-23 16:40';
const clone = <T>(value: T): T => JSON.parse(JSON.stringify(value)) as T;
const fallbackChannel = clone(channels[0]);

const channelTypeLabels: Record<ChannelType, string> = {
  feishu: '飞书',
  mail: '邮件',
  sms: '短信',
  portal: '门户'
};

const channelTypeColors: Record<ChannelType, string> = {
  feishu: 'cyan',
  mail: 'blue',
  sms: 'volcano',
  portal: 'purple'
};

const endpointLabels: Record<ChannelType, string> = {
  feishu: 'Webhook 地址',
  mail: 'SMTP 地址',
  sms: '短信网关地址',
  portal: '门户服务地址'
};

const secretLabels: Record<ChannelType, string> = {
  feishu: '签名密钥',
  mail: '邮箱口令',
  sms: '短信签名',
  portal: '应用密钥'
};

const endpointPlaceholders: Record<ChannelType, string> = {
  feishu: '请输入飞书机器人 Webhook 地址',
  mail: '请输入 SMTP 服务器和端口',
  sms: '请输入短信网关地址',
  portal: '请输入门户待办或消息中心接口地址'
};

const secretPlaceholders: Record<ChannelType, string> = {
  feishu: '请输入脱敏后的飞书签名密钥',
  mail: '请输入脱敏后的邮箱授权码',
  sms: '请输入脱敏后的短信签名或模板编码',
  portal: '请输入脱敏后的门户应用密钥'
};

const defaultRoutingScopes: Record<ChannelType, string> = {
  feishu: '生产异常、停线告警、班次播报',
  mail: '周报月报、管理抄送、汇总摘要',
  sms: '高优先级升级、夜间值班、超时催办',
  portal: '待办创建、闭环流转、审批协同'
};

const defaultRemarks: Record<ChannelType, string> = {
  feishu: '建议与值班群、责任人群进行双路通知，避免单点漏收。',
  mail: '涉及附件发送时，需要关注大小限制和统一抄送策略。',
  sms: '短信成本较高，建议仅用于高优先级场景和夜间值班升级。',
  portal: '门户渠道发布前需要完成回执字段和动作链接联调确认。'
};

const successTemplates: Record<ChannelType, string> = {
  feishu: 'Webhook 校验成功，机器人回执耗时 176ms',
  mail: 'SMTP 校验成功，附件渲染链路响应正常',
  sms: '短信网关响应成功，签名及模板编码校验通过',
  portal: '门户接口连通成功，待办创建回执字段完整'
};

const channelRows = ref<ChannelItem[]>(clone(channels));
const activeId = ref<number>(channelRows.value[0].id);
const keyword = ref('');
const typeFilter = ref<ChannelTypeFilter>('all');
const statusFilter = ref<ChannelStatusFilter>('all');
const pagination = ref<TablePaginationConfig>({
  current: 1,
  pageSize: 3,
  total: channelRows.value.length,
  showSizeChanger: false,
  showTotal: (total) => `共 ${total} 条`
});
const drawerOpen = ref(false);
const drawerMode = ref<DrawerMode>('create');
const verifyingIds = ref<number[]>([]);

const formState = reactive({
  id: 0,
  channelCode: '',
  channelName: '',
  channelType: 'feishu' as ChannelType,
  channelStatus: 0 as ChannelStatusValue,
  owner: '',
  endpoint: '',
  secretMasked: '',
  routingScope: defaultRoutingScopes.feishu,
  timeoutSeconds: 8,
  retryPolicy: '失败后 3 分钟重试 2 次',
  remark: defaultRemarks.feishu
});

const activeMetric = ref<string>('all');

const filteredChannels = computed(() => {
  const query = keyword.value.trim().toLowerCase();

  return channelRows.value.filter((item) => {
    const matchKeyword =
      !query ||
      item.channelName.toLowerCase().includes(query) ||
      item.channelCode.toLowerCase().includes(query) ||
      item.owner.toLowerCase().includes(query) ||
      item.endpoint.toLowerCase().includes(query);
    const matchType = typeFilter.value === 'all' || item.channelType === typeFilter.value;
    const matchStatus = statusFilter.value === 'all' || item.channelStatus === statusFilter.value;
    const matchMetric = activeMetric.value === 'all' || activeMetric.value === 'enabled' ||
      (activeMetric.value === 'risky' && (
        item.channelStatus !== 1 ||
        item.verifyResult.includes('待') ||
        item.verifyResult.includes('过期') ||
        item.verifyResult.includes('停用')
      ));

    return matchKeyword && matchType && matchStatus && matchMetric;
  });
});

const pagedChannels = computed(() => {
  const current = Number(pagination.value.current ?? 1);
  const pageSize = Number(pagination.value.pageSize ?? 3);
  const start = (current - 1) * pageSize;

  pagination.value.total = filteredChannels.value.length;

  return filteredChannels.value.slice(start, start + pageSize);
});

watch(filteredChannels, (list) => {
  if (!list.length) {
    return;
  }

  if (!list.some((item) => item.id === activeId.value)) {
    activeId.value = list[0].id;
  }
});

watch(pagedChannels, (list) => {
  if (!list.length) {
    return;
  }

  if (!list.some((item) => item.id === activeId.value)) {
    activeId.value = list[0].id;
  }
});

watch([keyword, typeFilter, statusFilter], () => {
  pagination.value.current = 1;
});

const activeChannel = computed<ChannelItem>(() => {
  return channelRows.value.find((item) => item.id === activeId.value) ?? filteredChannels.value[0] ?? fallbackChannel;
});

const overviewMetrics = computed(() => {
  const total = channelRows.value.length;
  const enabled = channelRows.value.filter((item) => item.channelStatus === 1).length;
  const risky = channelRows.value.filter(
    (item) =>
      item.channelStatus !== 1 ||
      item.verifyResult.includes('待') ||
      item.verifyResult.includes('过期') ||
      item.verifyResult.includes('停用')
  ).length;
  const referenced = channelRows.value.reduce((sum, item) => sum + item.referencedTaskCount, 0);

  return [
    { type: 'all', label: '纳管渠道数', value: String(total), hint: '统一治理飞书、邮件、短信和门户配置' },
    { type: 'enabled', label: '启用渠道数', value: String(enabled), hint: '可直接被推送任务引用的渠道数量' },
    { type: 'risky', label: '风险待处理', value: String(risky), hint: '草稿、停用或校验待处理的渠道数量' },
  ];
});


const selectedSummary = computed(() => `当前筛选命中 ${filteredChannels.value.length} 个渠道`);
const endpointFieldLabel = computed(() => endpointLabels[formState.channelType]);
const secretFieldLabel = computed(() => secretLabels[formState.channelType]);
const endpointPlaceholder = computed(() => endpointPlaceholders[formState.channelType]);
const secretPlaceholder = computed(() => secretPlaceholders[formState.channelType]);
const activeStatusActionLabel = computed(() => (activeChannel.value.channelStatus === 1 ? '停用渠道' : '启用渠道'));
const activeSuccessPercent = computed(() => Number(activeChannel.value.successRate.replace('%', '')) || 0);
const activeSuccessStatus = computed(() => {
  if (activeSuccessPercent.value >= 95) {
    return 'success';
  }

  if (activeSuccessPercent.value >= 90) {
    return 'normal';
  }

  return 'exception';
});

const activeConfigItems = computed(() => [
  { label: endpointLabels[activeChannel.value.channelType], value: activeChannel.value.endpoint },
  { label: secretLabels[activeChannel.value.channelType], value: activeChannel.value.secretMasked },
  { label: '路由范围', value: activeChannel.value.routingScope },
  { label: '重试策略', value: activeChannel.value.retryPolicy }
]);

const activeGovernanceRules = computed(() => [
  `${channelTypeLabels[activeChannel.value.channelType]}渠道敏感参数仅展示脱敏值，前端不回传明文。`,
  activeChannel.value.referencedTaskCount > 0
    ? `当前渠道已被 ${activeChannel.value.referencedTaskCount} 个任务引用，不支持直接删除，只能停用并保留配置快照。`
    : '当前渠道未被任务引用，可在后续版本补充删除能力。',
  activeChannel.value.channelStatus === 1
    ? '启用态渠道建议每次配置变更后立即执行一次联通校验。'
    : '草稿或停用态渠道发布前，需要先确认参数完整性与回执链路。'
]);

const recentAttentionList = computed(() =>
  channelRows.value.filter(
    (item) =>
      item.channelStatus !== 1 ||
      item.verifyResult.includes('待') ||
      item.verifyResult.includes('过期') ||
      item.verifyResult.includes('停用')
  )
);

const isDuplicateCode = computed(() =>
  channelRows.value.some(
    (item) =>
      item.channelCode.toLowerCase() === formState.channelCode.trim().toLowerCase() &&
      item.id !== formState.id
  )
);

const isFormValid = computed(
  () =>
    !!formState.channelCode.trim() &&
    !!formState.channelName.trim() &&
    !!formState.owner.trim() &&
    !!formState.endpoint.trim() &&
    !!formState.secretMasked.trim() &&
    !!formState.routingScope.trim() &&
    !isDuplicateCode.value
);

function buildChannelCode(channelType: ChannelType) {
  const prefix = channelType.toUpperCase();
  const count = channelRows.value.filter((item) => item.channelType === channelType).length + 1;

  return `CH-${prefix}-${String(count).padStart(3, '0')}`;
}

function getChannelTypeLabel(channelType: ChannelType) {
  return channelTypeLabels[channelType];
}

function getChannelTypeColor(channelType: ChannelType) {
  return channelTypeColors[channelType];
}

function fillForm(record: ChannelItem) {
  Object.assign(formState, {
    id: record.id,
    channelCode: record.channelCode,
    channelName: record.channelName,
    channelType: record.channelType,
    channelStatus: record.channelStatus,
    owner: record.owner,
    endpoint: record.endpoint,
    secretMasked: record.secretMasked,
    routingScope: record.routingScope,
    timeoutSeconds: record.timeoutSeconds,
    retryPolicy: record.retryPolicy,
    remark: record.remark
  });
}

function resetForm(channelType: ChannelType = 'feishu') {
  Object.assign(formState, {
    id: 0,
    channelCode: buildChannelCode(channelType),
    channelName: '',
    channelType,
    channelStatus: 0,
    owner: '',
    endpoint: '',
    secretMasked: '',
    routingScope: defaultRoutingScopes[channelType],
    timeoutSeconds: channelType === 'mail' ? 15 : channelType === 'sms' ? 6 : 8,
    retryPolicy:
      channelType === 'sms' ? '失败后 1 分钟重试 3 次' : channelType === 'mail' ? '失败后 10 分钟重试 1 次' : '失败后 3 分钟重试 2 次',
    remark: defaultRemarks[channelType]
  });
}

function handleFormTypeChange(nextType: ChannelType) {
  const previousRemark = formState.remark;
  const previousScope = formState.routingScope;

  formState.channelType = nextType;

  if (drawerMode.value === 'create') {
    formState.channelCode = buildChannelCode(nextType);
  }

  if (!previousScope || Object.values(defaultRoutingScopes).includes(previousScope)) {
    formState.routingScope = defaultRoutingScopes[nextType];
  }

  if (!previousRemark || Object.values(defaultRemarks).includes(previousRemark)) {
    formState.remark = defaultRemarks[nextType];
  }
}

function setActive(channelId: number) {
  activeId.value = channelId;
}

function ensureVisiblePage(channelId: number) {
  const pageSize = Number(pagination.value.pageSize ?? 3);
  const index = filteredChannels.value.findIndex((item) => item.id === channelId);

  if (index >= 0) {
    pagination.value.current = Math.floor(index / pageSize) + 1;
  }
}

function isVerifying(channelId: number) {
  return verifyingIds.value.includes(channelId);
}

function startVerify(channelId: number) {
  if (!verifyingIds.value.includes(channelId)) {
    verifyingIds.value = [...verifyingIds.value, channelId];
  }
}

function finishVerify(channelId: number) {
  verifyingIds.value = verifyingIds.value.filter((item) => item !== channelId);
}

function buildVerifyResult(record: ChannelItem) {
  if (record.channelStatus === 0 && record.channelType === 'portal') {
    return '门户回执字段仍在联调，当前保留草稿态等待完成接口确认';
  }

  if (record.channelStatus === 2) {
    return `${channelTypeLabels[record.channelType]}配置联通正常，当前渠道保持停用态`;
  }

  return successTemplates[record.channelType];
}

function verifyChannel(record: ChannelItem, silent = false) {
  if (isVerifying(record.id)) {
    return;
  }

  startVerify(record.id);

  window.setTimeout(() => {
    const target = channelRows.value.find((item) => item.id === record.id);

    if (!target) {
      finishVerify(record.id);
      return;
    }

    target.lastVerifyTime = nowText;
    target.verifyResult = buildVerifyResult(target);

    if (target.channelStatus === 1) {
      target.successRate =
        target.channelType === 'mail' ? '98.1%' : target.channelType === 'portal' ? '94.2%' : '99.3%';
    }

    finishVerify(record.id);

    if (!silent) {
      message.success(`${target.channelName} 校验完成`);
    }
  }, 420);
}

function verifyFilteredChannels() {
  if (!filteredChannels.value.length) {
    message.warning('当前筛选条件下没有可校验的渠道');
    return;
  }

  filteredChannels.value.forEach((item, index) => {
    window.setTimeout(() => {
      verifyChannel(item, true);
    }, index * 120);
  });

  window.setTimeout(() => {
    message.success(`已完成 ${filteredChannels.value.length} 个渠道的批量校验`);
  }, filteredChannels.value.length * 120 + 520);
}

function toggleChannelStatus(record: ChannelItem) {
  const target = channelRows.value.find((item) => item.id === record.id);

  if (!target) {
    return;
  }

  target.channelStatus = target.channelStatus === 1 ? 2 : 1;
  target.lastVerifyTime = nowText;
  target.verifyResult =
    target.channelStatus === 1 ? '渠道已启用，建议立即执行一次联通校验' : '渠道已停用，保留配置快照供任务引用排查';

  message.success(target.channelStatus === 1 ? `${target.channelName} 已启用` : `${target.channelName} 已停用`);
}

function handleTableChange(page: TablePaginationConfig) {
  pagination.value.current = page.current ?? 1;
  pagination.value.pageSize = page.pageSize ?? 3;
}

function openCreateDrawer() {
  drawerMode.value = 'create';
  resetForm();
  drawerOpen.value = true;
}

function openEditDrawer(record: ChannelItem = activeChannel.value) {
  drawerMode.value = 'edit';
  fillForm(record);
  drawerOpen.value = true;
}

function closeDrawer() {
  drawerOpen.value = false;
}

function saveChannel() {
  if (!isFormValid.value) {
    message.error(isDuplicateCode.value ? '渠道编码重复，请调整后再保存' : '请补齐渠道必填信息');
    return;
  }

  if (drawerMode.value === 'edit') {
    const target = channelRows.value.find((item) => item.id === formState.id);

    if (!target) {
      return;
    }

    Object.assign(target, {
      channelCode: formState.channelCode.trim(),
      channelName: formState.channelName.trim(),
      channelType: formState.channelType,
      channelStatus: formState.channelStatus,
      owner: formState.owner.trim(),
      endpoint: formState.endpoint.trim(),
      secretMasked: formState.secretMasked.trim(),
      routingScope: formState.routingScope.trim(),
      timeoutSeconds: formState.timeoutSeconds,
      retryPolicy: formState.retryPolicy,
      remark: formState.remark.trim(),
      lastVerifyTime: nowText,
      verifyResult: '配置已更新，建议立即执行即时校验'
    });

    activeId.value = target.id;
    ensureVisiblePage(target.id);
    drawerOpen.value = false;
    message.success(`已更新渠道 ${target.channelName}`);
    return;
  }

  const nextChannel: ChannelItem = {
    id: Date.now(),
    channelCode: formState.channelCode.trim(),
    channelName: formState.channelName.trim(),
    channelType: formState.channelType,
    channelStatus: formState.channelStatus,
    owner: formState.owner.trim(),
    endpoint: formState.endpoint.trim(),
    secretMasked: formState.secretMasked.trim(),
    lastVerifyTime: nowText,
    verifyResult: formState.channelStatus === 1 ? '渠道已创建并启用，建议执行一次联通校验' : '渠道已创建，待补充校验结果',
    routingScope: formState.routingScope.trim(),
    retryPolicy: formState.retryPolicy,
    timeoutSeconds: formState.timeoutSeconds,
    successRate: formState.channelStatus === 1 ? '99.0%' : '0%',
    referencedTaskCount: 0,
    lastMessageTime: '-',
    remark: formState.remark.trim()
  };

  channelRows.value = [nextChannel, ...channelRows.value];
  activeId.value = nextChannel.id;
  ensureVisiblePage(nextChannel.id);
  drawerOpen.value = false;
  message.success(`已新增渠道 ${nextChannel.channelName}`);
}

function handleMetricClick(metricType: string) {
  activeMetric.value = metricType;

  switch (metricType) {
    case 'all':
      statusFilter.value = 'all';
      break;
    case 'enabled':
      statusFilter.value = 1;
      break;
    case 'risky':
      statusFilter.value = 'all';
      break;
  }

  keyword.value = '';
  typeFilter.value = 'all';
  pagination.value.current = 1;
}

function resetFilters() {
  keyword.value = '';
  typeFilter.value = 'all';
  statusFilter.value = 'all';
  activeMetric.value = 'all';
}
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>推送渠道治理台</h3>
        <p>统一管理飞书、邮件、短信、门户渠道的配置、启停、联通校验和任务引用关系。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-select v-model:value="typeFilter" style="width: 140px" :options="[
          { label: '全部类型', value: 'all' },
          { label: '飞书', value: 'feishu' },
          { label: '邮件', value: 'mail' },
          { label: '短信', value: 'sms' },
          { label: '门户', value: 'portal' }
        ]" />
        <a-select v-model:value="statusFilter" style="width: 140px" :options="[
          { label: '全部状态', value: 'all' },
          { label: '草稿', value: 0 },
          { label: '启用', value: 1 },
          { label: '停用', value: 2 }
        ]" />
        <a-input v-model:value="keyword" style="width: 250px" allow-clear placeholder="搜索渠道名称、编码、负责人" />
      </div>
      <div class="toolbar-card__ops">
        <a-button @click="resetFilters">重置筛选</a-button>
        <a-button :disabled="!filteredChannels.length" @click="verifyFilteredChannels">批量校验</a-button>
        <a-button type="primary" @click="openCreateDrawer">新增渠道</a-button>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="item in overviewMetrics" :key="item.label" class="metric-card"
        :class="{ 'is-active': activeMetric === item.type }" @click="handleMetricClick(item.type)">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.hint }}</small>
      </article>
    </section>

    <section class="workspace-grid">
      <a-card title="渠道列表" :bordered="false" class="glass-card">
        <template #extra>
          <span class="panel-extra">{{ selectedSummary }}</span>
        </template>

        <a-table :data-source="pagedChannels" :pagination="pagination" row-key="id" :scroll="{ x: 980 }"
          @change="handleTableChange">
          <a-table-column v-bind="getTableColumnProps('text')" title="渠道名称" key="channelName" :width="230">
            <template #default="{ record }">
              <button class="channel-entry" :class="{ 'is-active': record.id === activeId }" type="button"
                @click="setActive(record.id)">
                <strong>{{ record.channelName }}</strong>
                <span>{{ record.channelCode }} · {{ record.owner }}</span>
              </button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="类型" key="channelType" :width="120">
            <template #default="{ record }">
              <a-tag :color="getChannelTypeColor(record.channelType)">
                {{ getChannelTypeLabel(record.channelType) }}
              </a-tag>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="channelStatus" :width="110">
            <template #default="{ record }">
              <StatusTag :value="record.channelStatus" type="channel" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('number')" title="引用任务" data-index="referencedTaskCount" key="referencedTaskCount" :width="100" />
          <a-table-column v-bind="getTableColumnProps('number')" title="成功率" data-index="successRate" key="successRate" :width="100" />
          <a-table-column v-bind="getTableColumnProps('text')" title="最近校验" data-index="lastVerifyTime" key="lastVerifyTime" :width="170" />
          <a-table-column v-bind="getTableColumnProps('action')" title="操作" key="action" :width="180">
            <template #default="{ record }">
              <div class="table-actions">
                <a-button size="small" type="link" @click="openEditDrawer(record)">编辑</a-button>
                <a-button size="small" type="link" :loading="isVerifying(record.id)" @click="verifyChannel(record)">
                  校验
                </a-button>
                <a-button size="small" type="link" @click="toggleChannelStatus(record)">
                  {{ record.channelStatus === 1 ? '停用' : '启用' }}
                </a-button>
              </div>
            </template>
          </a-table-column>
        </a-table>
      </a-card>

      <div class="detail-stack">
        <a-card :bordered="false" class="glass-card">
          <div class="channel-hero">
            <div>
              <div class="channel-hero__eyebrow">当前选中渠道</div>
              <div class="channel-hero__title">
                <h4>{{ activeChannel.channelName }}</h4>
                <StatusTag :value="activeChannel.channelStatus" type="channel" />
              </div>
              <p>{{ activeChannel.channelCode }} · {{ getChannelTypeLabel(activeChannel.channelType) }} · 负责人 {{
                activeChannel.owner }}</p>
            </div>
            <div class="hero-tags">
              <a-tag :color="getChannelTypeColor(activeChannel.channelType)">{{
                getChannelTypeLabel(activeChannel.channelType)
              }}</a-tag>
              <a-tag>{{ activeChannel.routingScope }}</a-tag>
            </div>
          </div>

          <a-alert :type="activeChannel.channelStatus === 1 ? 'success' : 'warning'"
            :message="activeChannel.verifyResult" show-icon class="mb-16" />

          <div class="detail-grid">
            <div class="detail-panel">
              <span>最近投递</span>
              <strong>{{ activeChannel.lastMessageTime }}</strong>
            </div>
            <div class="detail-panel">
              <span>超时阈值</span>
              <strong>{{ activeChannel.timeoutSeconds }} 秒</strong>
            </div>
            <div class="detail-panel">
              <span>任务引用</span>
              <strong>{{ activeChannel.referencedTaskCount }} 个</strong>
            </div>
            <div class="detail-panel detail-panel--progress">
              <span>近 7 日成功率</span>
              <strong>{{ activeChannel.successRate }}</strong>
              <a-progress :percent="activeSuccessPercent" :status="activeSuccessStatus" :show-info="false"
                size="small" />
            </div>
          </div>
        </a-card>

        <a-card title="配置快照" :bordered="false" class="glass-card">
          <div class="config-grid">
            <div v-for="item in activeConfigItems" :key="item.label" class="config-item">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
          <div class="remark-panel">
            <span>维护备注</span>
            <p>{{ activeChannel.remark }}</p>
          </div>
        </a-card>
      </div>
    </section>

    <a-drawer v-model:open="drawerOpen" :title="drawerMode === 'create' ? '新增渠道' : '编辑渠道'" width="520" destroy-on-close>
      <a-form layout="vertical">
        <div class="drawer-grid">
          <a-form-item label="渠道名称" required>
            <a-input v-model:value="formState.channelName" placeholder="请输入渠道名称" />
          </a-form-item>
          <a-form-item label="渠道编码" required>
            <a-input v-model:value="formState.channelCode" placeholder="请输入渠道编码" />
          </a-form-item>
        </div>

        <div class="drawer-grid">
          <a-form-item label="渠道类型" required>
            <a-select :value="formState.channelType" :options="[
              { label: '飞书', value: 'feishu' },
              { label: '邮件', value: 'mail' },
              { label: '短信', value: 'sms' },
              { label: '门户', value: 'portal' }
            ]" @change="handleFormTypeChange" />
          </a-form-item>
          <a-form-item label="状态" required>
            <a-select v-model:value="formState.channelStatus" :options="[
              { label: '草稿', value: 0 },
              { label: '启用', value: 1 },
              { label: '停用', value: 2 }
            ]" />
          </a-form-item>
        </div>

        <div class="drawer-grid">
          <a-form-item label="负责人" required>
            <a-input v-model:value="formState.owner" placeholder="请输入负责人或归属组" />
          </a-form-item>
          <a-form-item label="超时阈值(秒)" required>
            <a-input-number v-model:value="formState.timeoutSeconds" :min="3" :max="60" style="width: 100%" />
          </a-form-item>
        </div>

        <a-form-item :label="endpointFieldLabel" required>
          <a-input v-model:value="formState.endpoint" :placeholder="endpointPlaceholder" />
        </a-form-item>

        <a-form-item :label="secretFieldLabel" required>
          <a-input v-model:value="formState.secretMasked" :placeholder="secretPlaceholder" />
        </a-form-item>

        <a-form-item label="路由范围" required>
          <a-input v-model:value="formState.routingScope" placeholder="请输入渠道覆盖的消息场景" />
        </a-form-item>

        <a-form-item label="重试策略" required>
          <a-select v-model:value="formState.retryPolicy" :options="[
            { label: '不重试', value: '不重试' },
            { label: '失败后 3 分钟重试 2 次', value: '失败后 3 分钟重试 2 次' },
            { label: '失败后 5 分钟重试 3 次', value: '失败后 5 分钟重试 3 次' },
            { label: '失败后 10 分钟重试 1 次', value: '失败后 10 分钟重试 1 次' },
            { label: '失败后立即重试 1 次', value: '失败后立即重试 1 次' }
          ]" placeholder="请选择重试策略" />
        </a-form-item>

        <a-form-item label="维护备注">
          <a-textarea v-model:value="formState.remark" :rows="4" placeholder="补充运维约束、发布注意事项或联调说明" />
        </a-form-item>

        <a-alert v-if="isDuplicateCode" type="error" show-icon message="渠道编码已存在，请调整为唯一值。" class="mb-16" />
      </a-form>

      <div class="drawer-actions">
        <a-button @click="closeDrawer">取消</a-button>
        <a-button type="primary" :disabled="!isFormValid" @click="saveChannel">
          {{ drawerMode === 'create' ? '创建渠道' : '保存修改' }}
        </a-button>
      </div>
    </a-drawer>
  </div>
</template>

<style scoped lang="scss">
.page-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 24px;
  border-radius: 24px;
  background: linear-gradient(135deg, #fff8ee, #eef8ff);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card h3 {
  margin: 0 0 8px;
}

.toolbar-card p {
  margin: 0;
  color: #5b6b7d;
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
.drawer-actions {
  justify-content: flex-end;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.metric-card {
  padding: 18px 20px;
  border-radius: 22px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.96), rgba(240, 247, 255, 0.9));
  box-shadow: 0 14px 30px rgba(19, 42, 73, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 36px rgba(19, 42, 73, 0.12);
}

.metric-card.is-active {
  background: linear-gradient(160deg, rgba(29, 78, 216, 0.08), rgba(59, 130, 246, 0.06));
  border: 2px solid rgba(29, 78, 216, 0.25);
  box-shadow: 0 18px 36px rgba(29, 78, 216, 0.15);
}

.metric-card.is-active strong {
  color: #1d4ed8;
}

.metric-card span,
.panel-extra,
.channel-entry span,
.detail-panel span,
.config-item span,
.remark-panel span,
.channel-hero__eyebrow {
  color: #72839a;
  font-size: 12px;
}

.metric-card strong {
  display: block;
  margin-top: 8px;
  font-size: 32px;
  line-height: 1;
  color: #14213d;
}

.metric-card small {
  display: block;
  margin-top: 10px;
  color: #607086;
}

.workspace-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) 420px;
  gap: 20px;
}

.detail-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.channel-entry {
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

.channel-entry.is-active {
  border-color: rgba(29, 78, 216, 0.18);
  background: linear-gradient(135deg, #f3f7ff, #f8fbff);
}

.channel-hero {
  padding: 18px;
  border-radius: 20px;
  background: linear-gradient(140deg, #f5f8ff, #f7fffb);
  margin-bottom: 16px;
}

.channel-hero__title {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 6px;
}

.channel-hero__title h4 {
  margin: 0;
  font-size: 22px;
  color: #14213d;
}

.channel-hero p,
.remark-panel p {
  margin: 8px 0 0;
  color: #5f7086;
}

.hero-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 14px;
}

.detail-grid,
.config-grid,
.drawer-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.detail-panel,
.config-item,
.remark-panel {
  padding: 16px;
  border-radius: 18px;
  background: #f8fbff;
}

.detail-panel strong,
.config-item strong {
  display: block;
  margin-top: 8px;
  color: #14213d;
}

.detail-panel--progress :deep(.ant-progress) {
  margin-top: 10px;
}

.config-item strong {
  line-height: 1.6;
  word-break: break-all;
}

.remark-panel {
  margin-top: 12px;
}

.rule-list {
  margin: 0;
  padding-left: 18px;
  color: #53657d;
}

.rule-list li+li {
  margin-top: 8px;
}

.attention-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 18px;
}

.drawer-actions {
  margin-top: 24px;
}

.mb-16 {
  margin-bottom: 16px;
}

@media (max-width: 1280px) {

  .workspace-grid,
  .metric-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 1080px) {

  .workspace-grid,
  .detail-grid,
  .config-grid,
  .drawer-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {

  .toolbar-card,
  .metric-grid {
    grid-template-columns: 1fr;
  }

  .toolbar-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-card__ops,
  .drawer-actions {
    justify-content: flex-start;
  }
}
</style>
