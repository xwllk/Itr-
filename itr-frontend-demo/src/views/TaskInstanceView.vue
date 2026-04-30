<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { dispatchRuns, messageRecords } from '@/mock/data';
import { getTableColumnProps } from '@/utils/table';

const runStatusFilter = ref<'all' | 0 | 1 | 2 | 3>('all');
const instanceTypeFilter = ref<'all' | 'running' | 'history'>('all');
const taskFilter = ref('all');
const keyword = ref('');
const activeId = ref<number>(dispatchRuns[0]?.id ?? 0);

const instanceRows = computed(() =>
  dispatchRuns.map((item) => {
    const messages = messageRecords.filter((record) => record.taskName === item.taskName);

    return {
      ...item,
      instanceType: item.runStatus === 0 || item.runStatus === 1 ? 'running' : 'history',
      messageCount: messages.length,
      successMessageCount: messages.filter((record) => record.sendResult === 'success').length,
      failMessageCount: messages.filter((record) => record.sendResult === 'fail').length
    };
  })
);

const filteredInstances = computed(() => {
  const query = keyword.value.trim().toLowerCase();

  return instanceRows.value.filter((item) => {
    const matchStatus = runStatusFilter.value === 'all' || item.runStatus === runStatusFilter.value;
    const matchType = instanceTypeFilter.value === 'all' || item.instanceType === instanceTypeFilter.value;
    const matchTask = taskFilter.value === 'all' || item.taskName === taskFilter.value;
    const matchKeyword =
      !query ||
      item.scheduleInstanceCode.toLowerCase().includes(query) ||
      item.taskName.toLowerCase().includes(query) ||
      item.executionLog.toLowerCase().includes(query);

    return matchStatus && matchType && matchTask && matchKeyword;
  });
});

const taskOptions = computed(() => [
  { label: '全部任务', value: 'all' },
  ...Array.from(new Set(dispatchRuns.map((item) => item.taskName))).map((taskName) => ({
    label: taskName,
    value: taskName
  }))
]);

const activeInstance = computed(
  () => instanceRows.value.find((item) => item.id === activeId.value) ?? instanceRows.value[0]
);

const instanceMessages = computed(() =>
  activeInstance.value ? messageRecords.filter((item) => item.taskName === activeInstance.value.taskName) : []
);

const metrics = computed(() => {
  const total = instanceRows.value.length;
  const running = instanceRows.value.filter((item) => item.instanceType === 'running').length;
  const success = instanceRows.value.filter((item) => item.runStatus === 2).length;
  const failed = instanceRows.value.filter((item) => item.runStatus === 3).length;

  return [
    { label: '全部实例', value: total, hint: '历史与运行中实例总量', type: 'all' as const, status: 'all' as const },
    { label: '运行中', value: running, hint: '待调度或执行中的实例', type: 'running' as const, status: 'all' as const },
    { label: '执行完成', value: success, hint: '已完成调度链路', type: 'history' as const, status: 2 as const },
    { label: '执行失败', value: failed, hint: '需补跑或人工介入', type: 'history' as const, status: 3 as const }
  ];
});

function applyMetricFilter(metric: (typeof metrics.value)[number]) {
  instanceTypeFilter.value = metric.type;
  runStatusFilter.value = metric.status;
}

function isMetricActive(metric: (typeof metrics.value)[number]) {
  return instanceTypeFilter.value === metric.type && runStatusFilter.value === metric.status;
}
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>任务实例列表</h3>
        <p>展示调度任务生成的运行实例，区分历史实例与正在运行实例，并关联消息推送结果。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-select
          v-model:value="taskFilter"
          show-search
          style="width: 220px"
          :options="taskOptions"
          option-filter-prop="label"
          placeholder="筛选任务"
        />
        <a-segmented
          v-model:value="instanceTypeFilter"
          :options="[
            { label: '全部', value: 'all' },
            { label: '运行中实例', value: 'running' },
            { label: '历史实例', value: 'history' }
          ]"
        />
        <a-select
          v-model:value="runStatusFilter"
          style="width: 150px"
          :options="[
            { label: '全部状态', value: 'all' },
            { label: '待调度', value: 0 },
            { label: '执行中', value: 1 },
            { label: '完成', value: 2 },
            { label: '失败', value: 3 }
          ]"
        />
        <a-input v-model:value="keyword" allow-clear style="width: 240px" placeholder="搜索实例编码/任务/日志" />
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

    <section class="content-grid">
      <a-card title="调度任务实例" :bordered="false" class="glass-card">
        <a-table :data-source="filteredInstances" :pagination="{ pageSize: 6 }" row-key="id" :scroll="{ x: 980 }">
          <a-table-column v-bind="getTableColumnProps('text')" title="实例编码" key="scheduleInstanceCode" :width="180">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">
                {{ record.scheduleInstanceCode }}
              </button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="任务名称" data-index="taskName" key="taskName" :width="190" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="实例类型" key="instanceType" :width="110">
            <template #default="{ record }">
              <a-tag :color="record.instanceType === 'running' ? 'processing' : 'default'">
                {{ record.instanceType === 'running' ? '运行中实例' : '历史实例' }}
              </a-tag>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="触发来源" data-index="triggerSource" key="triggerSource" :width="100" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="runStatus" :width="100">
            <template #default="{ record }">
              <StatusTag :value="record.runStatus" type="dispatch" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('number')" title="重试" data-index="retryCount" key="retryCount" :width="80" />
          <a-table-column v-bind="getTableColumnProps('number')" title="消息数" data-index="messageCount" key="messageCount" :width="90" />
          <a-table-column v-bind="getTableColumnProps('text')" title="创建时间" data-index="createdTime" key="createdTime" :width="160" />
        </a-table>
      </a-card>

      <a-card title="实例详情" :bordered="false" class="glass-card">
        <div v-if="activeInstance" class="detail-stack">
          <div class="detail-panel">
            <span>实例编码</span>
            <strong>{{ activeInstance.scheduleInstanceCode }}</strong>
          </div>
          <div class="detail-panel">
            <span>执行日志</span>
            <p>{{ activeInstance.executionLog }}</p>
          </div>
          <div class="detail-panel detail-panel--split">
            <div><span>成功消息</span><strong>{{ activeInstance.successMessageCount }}</strong></div>
            <div><span>失败消息</span><strong>{{ activeInstance.failMessageCount }}</strong></div>
          </div>
          <div class="message-mini-list">
            <strong>触发消息推送</strong>
            <article v-for="message in instanceMessages" :key="message.id">
              <span>{{ message.channelType }} · {{ message.receiverKey }}</span>
              <StatusTag :value="message.sendResult" type="send" />
            </article>
            <a-empty v-if="!instanceMessages.length" description="暂无关联消息" />
          </div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #eef7ff, #fffaf0); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .detail-panel p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; justify-content: flex-end; gap: 12px; flex-wrap: wrap; }
.metric-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.metric-card { padding: 18px 20px; border: 1px solid transparent; border-radius: 20px; background: linear-gradient(160deg, #ffffff, #f6faff); box-shadow: 0 14px 30px rgba(19, 42, 73, 0.08); text-align: left; cursor: pointer; }
.metric-card.is-active { border-color: rgba(23, 107, 248, 0.32); background: linear-gradient(160deg, #eef5ff, #fffaf0); }
.metric-card span, .metric-card small, .detail-panel span, .message-mini-list span { color: #72839a; font-size: 12px; }
.metric-card strong { display: block; margin: 8px 0; color: #14213d; font-size: 28px; }
.content-grid { display: grid; grid-template-columns: minmax(0, 1fr) 360px; gap: 20px; }
.detail-stack, .message-mini-list { display: flex; flex-direction: column; gap: 12px; }
.detail-panel, .message-mini-list { padding: 16px; border-radius: 18px; background: #f8fbff; }
.detail-panel strong { display: block; margin-top: 6px; color: #14213d; }
.detail-panel--split { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
.message-mini-list > strong { color: #14213d; }
.message-mini-list article { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 10px 0; border-top: 1px solid rgba(205, 219, 234, 0.7); }
.link-button { padding: 0; border: 0; background: transparent; color: #176bf8; cursor: pointer; }
@media (max-width: 1080px) { .content-grid, .metric-grid { grid-template-columns: 1fr; } .toolbar-card { align-items: flex-start; flex-direction: column; } }
</style>
