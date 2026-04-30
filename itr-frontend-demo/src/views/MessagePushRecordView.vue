<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { dispatchRuns, messageRecords, tasks } from '@/mock/data';
import { getTableColumnProps } from '@/utils/table';

const taskFilter = ref('all');
const instanceFilter = ref('all');
const pushTypeFilter = ref('all');
const channelFilter = ref('all');
const receiverFilter = ref('');
const sendStatusFilter = ref<'all' | 'sending' | 'success' | 'fail'>('all');

const channelLabels: Record<string, string> = {
  feishu: '飞书',
  portal: '门户待办',
  mail: '邮件',
  sms: '短信',
  wechat: '企业微信'
};

const pushRows = computed(() =>
  messageRecords.map((item, index) => {
    const matchedRun = dispatchRuns.find((run) => run.taskName === item.taskName);

    return {
      ...item,
      pushCode: `PUSH-20260423-${String(index + 1).padStart(3, '0')}`,
      scheduleInstanceCode: matchedRun?.scheduleInstanceCode ?? '-',
      triggerSource: matchedRun?.triggerSource ?? '-',
      pushType: item.closedLoop ? '闭环待办' : '普通消息',
      pushEvent: matchedRun
        ? `${matchedRun.triggerSource.toUpperCase()} 触发 ${matchedRun.scheduleInstanceCode}`
        : '人工补发触发',
      pushTime: matchedRun?.createdTime ?? '2026-04-23 09:30'
    };
  })
);

const taskOptions = computed(() => [
  { label: '全部任务', value: 'all' },
  ...tasks.map((task) => ({ label: task.taskName, value: task.taskName }))
]);

const instanceOptions = computed(() => [
  { label: '全部实例', value: 'all' },
  ...dispatchRuns.map((run) => ({ label: run.scheduleInstanceCode, value: run.scheduleInstanceCode }))
]);

const pushTypeOptions = computed(() => [
  { label: '全部推送类型', value: 'all' },
  ...Array.from(new Set(pushRows.value.map((item) => item.pushType))).map((type) => ({
    label: type,
    value: type
  }))
]);

const channelOptions = computed(() => [
  { label: '全部渠道', value: 'all' },
  ...Array.from(new Set(pushRows.value.map((item) => item.channelType))).map((channel) => ({
    label: channelLabels[channel] ?? channel,
    value: channel
  }))
]);

const filteredPushRows = computed(() => {
  const receiverQuery = receiverFilter.value.trim().toLowerCase();

  return pushRows.value.filter((item) => {
    const matchTask = taskFilter.value === 'all' || item.taskName === taskFilter.value;
    const matchInstance = instanceFilter.value === 'all' || item.scheduleInstanceCode === instanceFilter.value;
    const matchPushType = pushTypeFilter.value === 'all' || item.pushType === pushTypeFilter.value;
    const matchChannel = channelFilter.value === 'all' || item.channelType === channelFilter.value;
    const matchSendStatus = sendStatusFilter.value === 'all' || item.sendResult === sendStatusFilter.value;
    const matchReceiver = !receiverQuery || item.receiverKey.toLowerCase().includes(receiverQuery);

    return matchTask && matchInstance && matchPushType && matchChannel && matchSendStatus && matchReceiver;
  });
});

function resetFilters() {
  taskFilter.value = 'all';
  instanceFilter.value = 'all';
  pushTypeFilter.value = 'all';
  channelFilter.value = 'all';
  sendStatusFilter.value = 'all';
  receiverFilter.value = '';
}

const metrics = computed(() => {
  const total = pushRows.value.length;
  const success = pushRows.value.filter((item) => item.sendResult === 'success').length;
  const sending = pushRows.value.filter((item) => item.sendResult === 'sending').length;
  const fail = pushRows.value.filter((item) => item.sendResult === 'fail').length;

  return [
    { label: '推送总数', value: total, hint: '实例触发后的消息记录', status: 'all' as const },
    { label: '发送成功', value: success, hint: '渠道已返回成功回执', status: 'success' as const },
    { label: '发送中', value: sending, hint: '等待渠道或门户回执', status: 'sending' as const },
    { label: '发送失败', value: fail, hint: '需要重试或人工处理', status: 'fail' as const }
  ];
});

function applyMetricFilter(metric: (typeof metrics.value)[number]) {
  sendStatusFilter.value = metric.status;
}

function isMetricActive(metric: (typeof metrics.value)[number]) {
  return sendStatusFilter.value === metric.status;
}
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>消息推送记录</h3>
        <p>独立展示任务实例触发后的消息列表，支持按任务、任务实例、渠道、推送类型和推送对象查询。</p>
      </div>
      <div class="filter-card">
        <a-select v-model:value="taskFilter" show-search option-filter-prop="label" :options="taskOptions" />
        <a-select v-model:value="instanceFilter" show-search option-filter-prop="label" :options="instanceOptions" />
        <a-select v-model:value="pushTypeFilter" :options="pushTypeOptions" />
        <a-select v-model:value="channelFilter" :options="channelOptions" />
        <a-input v-model:value="receiverFilter" allow-clear placeholder="输入推送对象查询" />
        <a-button @click="resetFilters">重置</a-button>
      </div>
    </section>

    <section class="metric-grid">
      <button v-for="item in metrics" :key="item.label" type="button" class="metric-card"
        :class="{ 'is-active': isMetricActive(item) }" @click="applyMetricFilter(item)">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.hint }}</small>
      </button>
    </section>

    <section>
      <a-card title="消息列表" :bordered="false" class="glass-card">
        <a-table :data-source="filteredPushRows" :pagination="{ pageSize: 8 }" row-key="id" :scroll="{ x: 1180 }">
          <a-table-column v-bind="getTableColumnProps('text')" title="消息内容" key="contentSummary" :width="280">
            <template #default="{ record }">
              <div class="message-content-cell">
                <strong>{{ record.pushCode }}</strong>
                <p>{{ record.contentSummary }}</p>
              </div>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="推送类型" key="pushType" :width="120">
            <template #default="{ record }">
              <a-tag :color="record.closedLoop ? 'warning' : 'blue'">{{ record.pushType }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="推送对象" data-index="receiverKey" key="receiverKey" :width="160" />
          <a-table-column v-bind="getTableColumnProps('text')" title="所属任务" data-index="taskName" key="taskName" :width="190" />
          <a-table-column v-bind="getTableColumnProps('text')" title="推送时间" key="pushTime" :width="180">
            <template #default="{ record }">
              <div class="event-cell">
                <strong>{{ record.pushTime }}</strong>
              </div>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="推送状态" key="sendResult" :width="120">
            <template #default="{ record }">
              <StatusTag :value="record.sendResult" type="send" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="渠道" key="channelType" :width="110">
            <template #default="{ record }">{{ channelLabels[record.channelType] ?? record.channelType }}</template>
          </a-table-column>
        </a-table>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: grid; grid-template-columns: minmax(240px, 0.8fr) minmax(0, 1.6fr); align-items: center; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #f2fbff, #fff8ef); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .message-content-cell p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; justify-content: flex-end; gap: 12px; flex-wrap: wrap; }
.filter-card { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)) auto; gap: 12px; padding: 16px; border: 1px solid rgba(205, 219, 234, 0.9); border-radius: 18px; background: rgba(255, 255, 255, 0.86); box-shadow: 0 12px 28px rgba(19, 42, 73, 0.06); }
.metric-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.metric-card { padding: 18px 20px; border: 1px solid transparent; border-radius: 20px; background: linear-gradient(160deg, #ffffff, #f6faff); box-shadow: 0 14px 30px rgba(19, 42, 73, 0.08); text-align: left; cursor: pointer; }
.metric-card.is-active { border-color: rgba(23, 107, 248, 0.32); background: linear-gradient(160deg, #eef5ff, #fffaf0); }
.metric-card span, .metric-card small, .event-cell span { color: #72839a; font-size: 12px; }
.metric-card strong { display: block; margin: 8px 0; color: #14213d; font-size: 28px; }
.message-content-cell strong, .event-cell strong { color: #14213d; }
.event-cell { display: flex; flex-direction: column; gap: 4px; }
@media (max-width: 1080px) { .filter-card, .metric-grid, .toolbar-card { grid-template-columns: 1fr; } }
</style>
