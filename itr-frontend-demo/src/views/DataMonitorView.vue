<script setup lang="ts">
import { computed, ref } from 'vue';

import { monitorResults } from '@/mock/data';
import StatusTag from '@/components/StatusTag.vue';
import { getTableColumnProps } from '@/utils/table';

const statusFilter = ref<'all' | 'not_hit' | 'hit' | 'fail'>('all');
const activeId = ref<number>(monitorResults[0].id);

const filteredResults = computed(() => {
  if (statusFilter.value === 'all') {
    return monitorResults;
  }
  return monitorResults.filter((item) => item.monitorStatus === statusFilter.value);
});

const activeResult = computed(() => {
  return monitorResults.find((item) => item.id === activeId.value) ?? monitorResults[0];
});
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>数据监控执行面板</h3>
        <p>聚合阈值巡检、统计检测和 ML 监控结果，沉淀监控快照供异常检测与运营分析复用。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-segmented
          v-model:value="statusFilter"
          :options="[
            { label: '全部', value: 'all' },
            { label: '已命中', value: 'hit' },
            { label: '未命中', value: 'not_hit' },
            { label: '执行失败', value: 'fail' }
          ]"
        />
      </div>
    </section>

    <section class="content-grid">
      <a-card title="监控结果列表" :bordered="false" class="glass-card">
        <a-table
          :data-source="filteredResults"
          :pagination="false"
          row-key="id"
        >
          <a-table-column v-bind="getTableColumnProps('text')" title="结果编码" key="monitorCode">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">
                {{ record.monitorCode }}
              </button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="任务" data-index="taskName" key="taskName" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="监控类型" data-index="monitorType" key="monitorType" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="monitorStatus">
            <template #default="{ record }">
              <StatusTag :value="record.monitorStatus" type="monitor" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="命中级别" data-index="hitLevel" key="hitLevel" />
          <a-table-column v-bind="getTableColumnProps('text')" title="时间" data-index="monitorTime" key="monitorTime" />
        </a-table>
      </a-card>

      <a-card title="结果详情" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel">
            <span>任务 / 数据集</span>
            <strong>{{ activeResult.taskName }} / {{ activeResult.datasetName }}</strong>
          </div>
          <div class="detail-panel">
            <span>监控状态</span>
            <div class="detail-inline">
              <StatusTag :value="activeResult.monitorStatus" type="monitor" />
              <strong>{{ activeResult.hitLevel }}</strong>
            </div>
          </div>
          <div class="detail-panel">
            <span>基线快照</span>
            <p>{{ activeResult.baselineSnapshot }}</p>
          </div>
          <div class="detail-panel">
            <span>样本快照</span>
            <p>{{ activeResult.sampleSnapshot }}</p>
          </div>
          <div class="detail-panel">
            <span>链路说明</span>
            <p>调度执行后触发数据监控，引擎只负责结果沉淀，不直接发消息；命中结果再交给异常检测与监控分析模块消费。</p>
          </div>
        </div>
      </a-card>
    </section>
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
  background: linear-gradient(135deg, #f6f8ff, #eefcf5);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card h3 {
  margin: 0 0 8px;
}

.toolbar-card p {
  margin: 0;
  color: #5b6b7d;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) 360px;
  gap: 20px;
}

.detail-stack {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.detail-panel {
  padding: 16px;
  border-radius: 18px;
  background: #f8fbff;
}

.detail-panel span {
  color: #627287;
}

.detail-panel p {
  margin: 10px 0 0;
  color: #18314d;
}

.detail-inline {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.link-button {
  padding: 0;
  border: 0;
  background: transparent;
  color: #1d4ed8;
  cursor: pointer;
}

@media (max-width: 1080px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .toolbar-card {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
