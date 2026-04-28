<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import type { TablePaginationConfig } from 'ant-design-vue';

import StatusTag from '@/components/StatusTag.vue';
import { dataSources } from '@/mock/data';
import type { AssetPath, DataSourceItem } from '@/types';
import { getTableColumnProps } from '@/utils/table';

type DataSourceType = DataSourceItem['sourceType'];

const sourceTypeLabels: Record<DataSourceType, string> = {
  db: '数据库',
  api: 'API',
  bi: 'BI'
};

const sourceTypeColors: Record<DataSourceType, string> = {
  db: 'blue',
  api: 'cyan',
  bi: 'purple'
};

function getSourceTypeLabel(record: DataSourceItem): string {
  return sourceTypeLabels[record.sourceType];
}

function getSourceTypeColor(record: DataSourceItem): string {
  return sourceTypeColors[record.sourceType];
}

const keyword = ref('');
const activeId = ref<number | null>(dataSources[0]?.id ?? null);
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

function formatAssetPath(assetPath: AssetPath) {
  return `${assetPath.c1} / ${assetPath.c2} / ${assetPath.c3}`;
}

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

watch(
  filteredSources,
  (rows) => {
    const pageSize = Number(pagination.value.pageSize ?? 4);
    const maxPage = Math.max(1, Math.ceil(rows.length / pageSize));

    pagination.value.total = rows.length;

    if ((pagination.value.current ?? 1) > maxPage) {
      pagination.value.current = maxPage;
    }

    if (rows.length === 0) {
      activeId.value = null;
      pagination.value.current = 1;
      return;
    }

    if (!activeId.value || !rows.some((item) => item.id === activeId.value)) {
      activeId.value = rows[0].id;
    }
  },
  { immediate: true }
);

const pagedSources = computed(() => {
  const current = Number(pagination.value.current ?? 1);
  const pageSize = Number(pagination.value.pageSize ?? 4);
  const start = (current - 1) * pageSize;

  return filteredSources.value.slice(start, start + pageSize);
});

const activeSource = computed(
  () => filteredSources.value.find((item) => item.id === activeId.value) ?? null
);

const overviewMetrics = computed(() => {
  const total = sourceRows.value.length;
  const dbCount = sourceRows.value.filter((item) => item.sourceType === 'db').length;
  const apiCount = sourceRows.value.filter((item) => item.sourceType === 'api').length;
  const biCount = sourceRows.value.filter((item) => item.sourceType === 'bi').length;

  return [
    { label: '纳管数据源', value: String(total), hint: '统一治理数据库、API、BI 数据源', type: 'all' as const },
    { label: '数据库类型', value: String(dbCount), hint: '提供结构化数据查询的数据源', type: 'db' as const },
    { label: 'API 类型', value: String(apiCount), hint: '提供接口服务调用的数据源', type: 'api' as const },
    { label: 'BI 类型', value: String(biCount), hint: '提供可视化平台数据的数据源', type: 'bi' as const }
  ];
});

function handleMetricClick(type: 'all' | DataSourceType) {
  typeFilter.value = type;
}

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
  <div class="page-shell">
    <div class="page-stack">
      <section class="toolbar-card">
        <div>
          <h3>数据源台账与连通性测试</h3>
          <p>面向 ITR 侧展示已纳管数据源，支持分页浏览和单条连通性测试。</p>
        </div>
        <div class="toolbar-card__actions">
          <a-input v-model:value="keyword" placeholder="搜索数据源名称或编码" style="width: 220px" @change="handleSearchChange" />
          <a-select v-model:value="statusFilter" style="width: 140px" :options="[
            { label: '全部状态', value: 'all' },
            { label: '未测试', value: 0 },
            { label: '可用', value: 1 },
            { label: '不可用', value: 2 }
          ]" @change="handleSearchChange" />
        </div>
      </section>

      <section class="metric-grid">
        <article v-for="item in overviewMetrics" :key="item.label" class="metric-card"
          :class="{ 'is-active': typeFilter === item.type }" @click="handleMetricClick(item.type)">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <small>{{ item.hint }}</small>
        </article>
      </section>

      <section class="content-grid">
        <a-card title="数据源列表" :bordered="false" class="glass-card">
          <template #extra>
            <span class="panel-extra">共 {{ filteredSources.length }} 个数据源</span>
          </template>

          <a-table :data-source="pagedSources" :pagination="pagination" :locale="{ emptyText: '当前筛选条件下暂无数据源' }"
            row-key="id" @change="handleTableChange">
            <a-table-column v-bind="getTableColumnProps('text')" title="数据源名称" key="sourceName">
              <template #default="{ record }">
                <button class="link-button" type="button" @click="activeId = record.id">
                  {{ record.sourceName }}
                </button>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('text')" title="编码" data-index="sourceCode" key="sourceCode" />
            <a-table-column v-bind="getTableColumnProps('fixed')" title="类型" key="sourceType">
              <template #default="{ record }">
                <a-tag :color="getSourceTypeColor(record)">
                  {{ getSourceTypeLabel(record) }}
                </a-tag>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('fixed')" title="状态" key="connectivityStatus">
              <template #default="{ record }">
                <StatusTag :value="record.connectivityStatus" type="source" />
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('number')" title="延时(ms)" data-index="durationMs" key="durationMs" />
            <a-table-column v-bind="getTableColumnProps('text')" title="最近测试" data-index="lastTestTime" key="lastTestTime" />
            <a-table-column v-bind="getTableColumnProps('action')" title="操作" key="action" width="108">
              <template #default="{ record }">
                <a-button size="small" type="link" :loading="loadingId === record.id" @click="runTest(record)">
                  测试
                </a-button>
              </template>
            </a-table-column>
          </a-table>
        </a-card>

        <a-card title="数据源详情" :bordered="false" class="glass-card">
          <div v-if="activeSource" class="detail-stack">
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

            <!-- 数据库类型专有信息 -->
            <template v-if="activeSource.sourceType === 'db' && activeSource.dbProps">
              <a-divider>数据库配置</a-divider>
              <div class="detail-panel">
                <span>数据库类型</span>
                <strong>{{ activeSource.dbProps.dbType }}</strong>
              </div>
              <div class="detail-panel">
                <span>主机地址</span>
                <a-tooltip :title="`${activeSource.dbProps.host}:${activeSource.dbProps.port}`">
                  <strong class="text-truncate">{{ activeSource.dbProps.host }}:{{ activeSource.dbProps.port }}</strong>
                </a-tooltip>
              </div>
              <div class="detail-panel">
                <span>数据库名</span>
                <strong>{{ activeSource.dbProps.database }}</strong>
              </div>
              <div class="detail-panel">
                <span>用户名</span>
                <strong>{{ activeSource.dbProps.user }}</strong>
              </div>
              <div class="detail-panel">
                <span>字符集</span>
                <strong>{{ activeSource.dbProps.charset }}</strong>
              </div>
            </template>

            <!-- API 类型专有信息 -->
            <template v-if="activeSource.sourceType === 'api' && activeSource.apiProps">
              <a-divider>API 配置</a-divider>
              <div class="detail-panel">
                <span>API 地址</span>
                <a-tooltip :title="activeSource.apiProps.apiUrl">
                  <strong class="text-truncate">{{ activeSource.apiProps.apiUrl }}</strong>
                </a-tooltip>
              </div>
              <div class="detail-panel">
                <span>请求方法</span>
                <strong>{{ activeSource.apiProps.method }}</strong>
              </div>
              <div class="detail-panel">
                <span>认证方式</span>
                <strong>{{ activeSource.apiProps.authType }}</strong>
              </div>
              <div class="detail-panel">
                <span>超时时间</span>
                <strong>{{ activeSource.apiProps.timeout }} ms</strong>
              </div>
              <div class="detail-panel">
                <span>请求头</span>
                <a-tooltip :title="activeSource.apiProps.headers">
                  <p class="text-truncate-multiline">{{ activeSource.apiProps.headers }}</p>
                </a-tooltip>
              </div>
            </template>

            <!-- BI 类型专有信息 -->
            <template v-if="activeSource.sourceType === 'bi' && activeSource.biProps">
              <a-divider>BI 配置</a-divider>
              <div class="detail-panel">
                <span>BI 平台</span>
                <strong>{{ activeSource.biProps.biPlatform }}</strong>
              </div>
              <div class="detail-panel">
                <span>工作空间</span>
                <strong>{{ activeSource.biProps.workspace }}</strong>
              </div>
              <div class="detail-panel">
                <span>看板 ID</span>
                <strong>{{ activeSource.biProps.dashboardId }}</strong>
              </div>
              <div class="detail-panel">
                <span>刷新间隔</span>
                <strong>{{ activeSource.biProps.refreshInterval }}</strong>
              </div>
            </template>
          </div>
          <a-empty v-else description="当前筛选条件下暂无数据源" />
        </a-card>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.page-shell {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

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
  background: linear-gradient(135deg, #eef8ff, #fbfff3);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card h3 {
  margin: 0 0 8px;
}

.toolbar-card p,
.detail-panel p {
  margin: 8px 0 0;
  color: #5e6f84;
}

.toolbar-card__actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) 320px;
  gap: 20px;
}

.panel-extra {
  color: #6b7b8f;
  font-size: 12px;
}

.detail-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-inline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.detail-panel {
  padding: 14px;
  border-radius: 16px;
  background: #f8fbff;
}

.detail-panel span,
.asset-cell span {
  color: #617286;
}

.asset-cell {
  display: flex;
  flex-direction: column;
}

.asset-cell strong {
  color: #14213d;
}

.link-button {
  padding: 0;
  border: 0;
  background: transparent;
  color: #1d4ed8;
  cursor: pointer;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.metric-card {
  padding: 18px 20px;
  border-radius: 22px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.96), rgba(240, 247, 255, 0.9));
  box-shadow: 0 14px 30px rgba(19, 42, 73, 0.08);
  cursor: pointer;
  transition: all 0.2s ease;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 40px rgba(19, 42, 73, 0.12);
}

.metric-card.is-active {
  background: linear-gradient(160deg, rgba(29, 78, 216, 0.06), rgba(29, 78, 216, 0.02));
  border: 1px solid rgba(29, 78, 216, 0.2);
}

.metric-card span,
.panel-extra,
.detail-panel span,
.config-item span,
.remark-panel span {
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

.text-truncate {
  display: block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-truncate-multiline {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

@media (max-width: 1280px) {

  .content-grid,
  .metric-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 720px) {

  .metric-grid,
  .content-grid {
    grid-template-columns: 1fr;
  }

  .toolbar-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-card__actions {
    width: 100%;
  }
}
</style>
