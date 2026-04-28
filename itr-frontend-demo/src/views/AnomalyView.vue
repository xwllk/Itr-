<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { anomalies } from '@/mock/data';
import { getTableColumnProps } from '@/utils/table';

const activeId = ref<number>(anomalies[0].id);
const levelFilter = ref<'all' | 'low' | 'medium' | 'high'>('all');

const filteredAnomalies = computed(() => {
  if (levelFilter.value === 'all') {
    return anomalies;
  }
  return anomalies.filter((item) => item.anomalyLevel === levelFilter.value);
});

const activeAnomaly = computed(() => anomalies.find((item) => item.id === activeId.value) ?? anomalies[0]);
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>异常事件判定台</h3>
        <p>基于规则、统计和 ML 能力输出异常事件及上下文，作为消息触达和闭环任务的上游输入。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-select
          v-model:value="levelFilter"
          style="width: 160px"
          :options="[
            { label: '全部等级', value: 'all' },
            { label: '高', value: 'high' },
            { label: '中', value: 'medium' },
            { label: '低', value: 'low' }
          ]"
        />
        <a-button type="primary">发起异常检测</a-button>
      </div>
    </section>

    <section class="content-grid">
      <a-card title="异常事件" :bordered="false" class="glass-card">
        <a-table :data-source="filteredAnomalies" :pagination="false" row-key="id">
          <a-table-column v-bind="getTableColumnProps('text')" title="任务" key="taskName">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">{{ record.taskName }}</button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="检测类型" data-index="detectType" key="detectType" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="detectStatus">
            <template #default="{ record }">
              <StatusTag :value="record.detectStatus" type="detect" />
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('fixed')" title="等级" data-index="anomalyLevel" key="anomalyLevel" />
        </a-table>
      </a-card>

      <a-card title="异常上下文" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel"><span>数据集</span><strong>{{ activeAnomaly.datasetName }}</strong></div>
          <div class="detail-panel"><span>等级</span><strong>{{ activeAnomaly.anomalyLevel }}</strong></div>
          <div class="detail-panel"><span>上下文</span><p>{{ activeAnomaly.anomalyContext }}</p></div>
          <div class="detail-panel"><span>创建时间</span><strong>{{ activeAnomaly.createdTime }}</strong></div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #fff3f3, #f3fbff); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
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
