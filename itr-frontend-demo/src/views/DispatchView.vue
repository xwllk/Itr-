<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { dispatchRuns } from '@/mock/data';
import { getTableColumnProps } from '@/utils/table';

const statusFilter = ref<'all' | 0 | 1 | 2 | 3>('all');
const activeId = ref<number>(dispatchRuns[0].id);

const filteredRuns = computed(() => {
  if (statusFilter.value === 'all') {
    return dispatchRuns;
  }
  return dispatchRuns.filter((item) => item.runStatus === statusFilter.value);
});

const activeRun = computed(() => dispatchRuns.find((item) => item.id === activeId.value) ?? dispatchRuns[0]);
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>任务调度与补跑中心</h3>
        <p>承接人工触发、API 触发、定时调度和失败补跑，并沉淀全链路执行日志。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-segmented
          v-model:value="statusFilter"
          :options="[
            { label: '全部', value: 'all' },
            { label: '待调度', value: 0 },
            { label: '执行中', value: 1 },
            { label: '完成', value: 2 },
            { label: '失败', value: 3 }
          ]"
        />
        <a-button>人工触发</a-button>
        <a-button type="primary">失败重试</a-button>
      </div>
    </section>

    <section class="content-grid">
      <a-card title="调度实例" :bordered="false" class="glass-card">
        <a-table :data-source="filteredRuns" :pagination="false" row-key="id">
          <a-table-column v-bind="getTableColumnProps('text')" title="实例编码" key="scheduleInstanceCode">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">{{ record.scheduleInstanceCode }}</button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="任务" data-index="taskName" key="taskName" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="来源" data-index="triggerSource" key="triggerSource" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="runStatus">
            <template #default="{ record }">
              <StatusTag :value="record.runStatus" type="dispatch" />
            </template>
          </a-table-column>
        </a-table>
      </a-card>

      <a-card title="执行详情" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel"><span>触发来源</span><strong>{{ activeRun.triggerSource }}</strong></div>
          <div class="detail-panel"><span>重试次数</span><strong>{{ activeRun.retryCount }}</strong></div>
          <div class="detail-panel"><span>执行日志</span><p>{{ activeRun.executionLog }}</p></div>
          <div class="detail-panel">
            <span>设计约束</span>
            <p>调度模块只做执行编排，不直接计算业务异常结论；幂等键、重试和节假日排除都应由此模块统一治理。</p>
          </div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #f4f7ff, #fafff4); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .detail-panel p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; gap: 12px; flex-wrap: wrap; }
.content-grid { display: grid; grid-template-columns: minmax(0, 1.2fr) 360px; gap: 20px; }
.detail-stack { display: flex; flex-direction: column; gap: 12px; }
.detail-panel { padding: 16px; border-radius: 18px; background: #f8fbff; }
.detail-panel span { color: #617286; }
.link-button { padding: 0; border: 0; background: transparent; color: #1d4ed8; cursor: pointer; }
@media (max-width: 1080px) { .content-grid { grid-template-columns: 1fr; } }
</style>
