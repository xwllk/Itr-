<script setup lang="ts">
import { computed, ref } from 'vue';
import type { TablePaginationConfig } from 'ant-design-vue';

import StatusTag from '@/components/StatusTag.vue';
import { dataSources } from '@/mock/data';
import type { DataSourceItem } from '@/types';

const keyword = ref('');
const activeId = ref<number>(dataSources[0].id);
const loadingId = ref<number | null>(null);
const typeFilter = ref<'all' | 'db' | 'api' | 'bi'>('all');
const statusFilter = ref<'all' | 0 | 1 | 2>('all');
const sourceRows = ref<DataSourceItem[]>(dataSources.map((item) => ({ ...item })));
const pagination = ref<TablePaginationConfig>({
  current: 1,
  pageSize: 4,
  total: dataSources.length,
  showSizeChanger: false,
  showTotal: (total) => `共 ${total} 条`
});

const filteredSources = computed(() =>
  sourceRows.value.filter((item) => {
    const matchKeyword =
      item.sourceName.includes(keyword.value) || item.sourceCode.includes(keyword.value);
    const matchType = typeFilter.value === 'all' || item.sourceType === typeFilter.value;
    const matchStatus =
      statusFilter.value === 'all' || item.connectivityStatus === statusFilter.value;

    return matchKeyword && matchType && matchStatus;
  })
);

const pagedSources = computed(() => {
  const current = Number(pagination.value.current ?? 1);
  const pageSize = Number(pagination.value.pageSize ?? 4);
  const start = (current - 1) * pageSize;

  pagination.value.total = filteredSources.value.length;

  return filteredSources.value.slice(start, start + pageSize);
});

const activeSource = computed(
  () => sourceRows.value.find((item) => item.id === activeId.value) ?? sourceRows.value[0]
);

const handlePageChange = (page: number, pageSize: number) => {
  pagination.value.current = page;
  pagination.value.pageSize = pageSize;
};

const handleTableChange = (page: TablePaginationConfig) => {
  handlePageChange(page.current ?? 1, page.pageSize ?? 4);
};

const runTest = (record: DataSourceItem) => {
  loadingId.value = record.id;

  window.setTimeout(() => {
    const target = sourceRows.value.find((item) => item.id === record.id);
    if (!target) {
      loadingId.value = null;
      return;
    }

    const nextDuration = record.id % 2 === 0 ? 268 : 1487;
    const passed = record.id % 3 !== 0;

    target.lastTestTime = '2026-04-23 10:42';
    target.durationMs = nextDuration;
    target.connectivityStatus = passed ? 1 : 2;
    target.failReason = passed ? '' : '认证响应超时，请检查网关和访问凭证';

    activeId.value = target.id;
    loadingId.value = null;
  }, 500);
};

const handleSearchChange = () => {
  pagination.value.current = 1;
};
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>数据源台账与连通性测试</h3>
        <p>面向 ITR 侧展示已纳管数据源，支持分页浏览、单条测试和测试耗时追踪。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-input
          v-model:value="keyword"
          placeholder="搜索数据源名称或编码"
          style="width: 220px"
          @change="handleSearchChange"
        />
        <a-select
          v-model:value="typeFilter"
          style="width: 140px"
          :options="[
            { label: '全部类型', value: 'all' },
            { label: 'DB', value: 'db' },
            { label: 'API', value: 'api' },
            { label: 'BI', value: 'bi' }
          ]"
          @change="handleSearchChange"
        />
        <a-select
          v-model:value="statusFilter"
          style="width: 140px"
          :options="[
            { label: '全部状态', value: 'all' },
            { label: '未校验', value: 0 },
            { label: '可用', value: 1 },
            { label: '不可用', value: 2 }
          ]"
          @change="handleSearchChange"
        />
      </div>
    </section>

    <section class="content-grid">
      <a-card title="数据源列表" :bordered="false" class="glass-card">
        <a-table
          :data-source="pagedSources"
          :pagination="pagination"
          row-key="id"
          @change="handleTableChange"
        >
          <a-table-column title="数据源名称" key="sourceName">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">
                {{ record.sourceName }}
              </button>
            </template>
          </a-table-column>
          <a-table-column title="编码" data-index="sourceCode" key="sourceCode" />
          <a-table-column title="类型" data-index="sourceType" key="sourceType" />
          <a-table-column title="状态" key="connectivityStatus">
            <template #default="{ record }">
              <StatusTag :value="record.connectivityStatus" type="source" />
            </template>
          </a-table-column>
          <a-table-column title="延时(ms)" data-index="durationMs" key="durationMs" />
          <a-table-column title="最近测试" data-index="lastTestTime" key="lastTestTime" />
          <a-table-column title="操作" key="action" width="108">
            <template #default="{ record }">
              <a-button
                size="small"
                type="link"
                :loading="loadingId === record.id"
                @click="runTest(record)"
              >
                测试
              </a-button>
            </template>
          </a-table-column>
        </a-table>
      </a-card>

      <a-card title="数据源详情" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel">
            <span>数据源编码</span>
            <strong>{{ activeSource.sourceCode }}</strong>
          </div>
          <div class="detail-panel">
            <span>数据源类型</span>
            <strong>{{ activeSource.sourceType }}</strong>
          </div>
          <div class="detail-panel">
            <span>最近测试</span>
            <div class="detail-inline">
              <StatusTag :value="activeSource.connectivityStatus" type="source" />
              <strong>{{ activeSource.lastTestTime }}</strong>
            </div>
          </div>
          <div class="detail-panel">
            <span>延时毫秒数</span>
            <strong>{{ activeSource.durationMs }} ms</strong>
          </div>
          <div class="detail-panel">
            <span>失败原因</span>
            <p>{{ activeSource.failReason || '当前最近一次测试已通过。' }}</p>
          </div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #eef8ff, #fbfff3); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .detail-panel p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; gap: 12px; flex-wrap: wrap; }
.content-grid { display: grid; grid-template-columns: minmax(0, 1.55fr) 300px; gap: 20px; }
.detail-stack { display: flex; flex-direction: column; gap: 12px; }
.detail-inline { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.detail-panel { padding: 14px; border-radius: 16px; background: #f8fbff; }
.detail-panel span { color: #617286; }
.link-button { padding: 0; border: 0; background: transparent; color: #1d4ed8; cursor: pointer; }
@media (max-width: 1080px) { .content-grid { grid-template-columns: 1fr; } }
</style>
