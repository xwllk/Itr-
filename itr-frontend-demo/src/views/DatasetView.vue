<script setup lang="ts">
import { computed, ref, watch } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { dataSourceFieldCatalog, dataSourceSampleRows, dataSources, datasets } from '@/mock/data';
import type { DataSourceItem, DatasetItem, SamplePayload, SampleRow, SourceFieldOption } from '@/types';

type SampleTableRow = SampleRow & { __rowKey: string };

const clone = <T>(value: T): T => JSON.parse(JSON.stringify(value)) as T;
const nowText = '2026-04-23 15:30';
const pageSize = 5;
const allSourceFilterValue = 'all';
const allTypeFilterValue = 'all';

const sourceTypeLabels: Record<DataSourceItem['sourceType'], string> = {
  db: 'DB',
  api: 'API',
  bi: 'BI'
};

const queryModeLabels: Record<DatasetItem['queryMode'], string> = {
  db_sql: 'SQL 取样',
  direct_list: '直连列表'
};

const datasetRows = ref<DatasetItem[]>(clone(datasets));
const activeDatasetId = ref<number>(datasetRows.value[0].id);
const currentPage = ref(1);
const configMode = ref(false);
const editMode = ref(false);
const filterForm = ref({
  keyword: '',
  sourceId: allSourceFilterValue as number | typeof allSourceFilterValue,
  sourceType: allTypeFilterValue as DataSourceItem['sourceType'] | typeof allTypeFilterValue
});

const sourceFilterOptions = computed(() => [
  { label: '全部数据源', value: allSourceFilterValue },
  ...dataSources.map((item) => ({ label: item.sourceName, value: item.id }))
]);

const typeFilterOptions = [
  { label: '全部类型', value: allTypeFilterValue },
  { label: 'DB', value: 'db' },
  { label: 'API', value: 'api' },
  { label: 'BI', value: 'bi' }
] as const;

function getSourceById(sourceId: number) {
  return dataSources.find((item) => item.id === sourceId) ?? dataSources[0];
}

function getSourceFields(sourceId: number): SourceFieldOption[] {
  return clone(dataSourceFieldCatalog[sourceId] ?? []);
}

function getSampleRows(sourceId: number): SamplePayload {
  return clone(dataSourceSampleRows[sourceId] ?? []);
}

function buildDbDefaultSql(sourceName: string) {
  return [
    '-- 请输入用于提取样本数据的 SQL',
    `-- 数据源：${sourceName}`,
    'SELECT *',
    'FROM demo_table',
    'LIMIT 20;'
  ].join('\n');
}

function buildDirectDefinition(source: DataSourceItem) {
  if (source.sourceType === 'api') {
    return `直连 API 来源：${source.sourceName}，直接复用上游返回的列表结果。`;
  }

  return `直连 BI 来源：${source.sourceName}，直接复用上游报表或指标列表结果。`;
}

function buildPreviewMessage(dataset: DatasetItem) {
  if (dataset.sourceType === 'db') {
    return dataset.previewPassed
      ? 'SQL 样本已获取，当前预览为最新列表型样本。'
      : '请先填写 SQL，再点击“获取样本”。';
  }

  if (dataset.sourceType === 'api') {
    return 'API 直连模式无需加工，直接复用上游列表结果。';
  }

  return 'BI 直连模式无需加工，直接复用上游列表结果。';
}

function buildDatasetDraft(sourceId = dataSources[0].id): DatasetItem {
  const source = getSourceById(sourceId);

  return {
    id: Date.now(),
    sourceId: source.id,
    sourceType: source.sourceType,
    datasetName: source.sourceType === 'db' ? '未命名 SQL 数据集' : `未命名${sourceTypeLabels[source.sourceType]}数据集`,
    sourceName: source.sourceName,
    queryMode: source.sourceType === 'db' ? 'db_sql' : 'direct_list',
    queryDefinition: source.sourceType === 'db' ? buildDbDefaultSql(source.sourceName) : buildDirectDefinition(source),
    outputType: 'list',
    status: 0,
    previewPassed: source.sourceType !== 'db',
    previewMessage: '',
    referenceCount: 0,
    sampleCount: source.sourceType === 'db' ? 0 : getSampleRows(source.id).length,
    updateTime: nowText
  };
}

function touchDataset(dataset: DatasetItem, previewPassed = dataset.previewPassed) {
  dataset.previewPassed = previewPassed;
  dataset.previewMessage = buildPreviewMessage(dataset);
  dataset.sampleCount = previewPassed ? getSampleRows(dataset.sourceId).length : 0;
  dataset.updateTime = nowText;
}

const filteredDatasetRows = computed(() => {
  const keyword = filterForm.value.keyword.trim().toLowerCase();

  return datasetRows.value.filter((item) => {
    const matchKeyword =
      !keyword ||
      item.datasetName.toLowerCase().includes(keyword) ||
      item.sourceName.toLowerCase().includes(keyword);
    const matchSource =
      filterForm.value.sourceId === allSourceFilterValue || item.sourceId === filterForm.value.sourceId;
    const matchType =
      filterForm.value.sourceType === allTypeFilterValue ||
      item.sourceType === filterForm.value.sourceType;

    return matchKeyword && matchSource && matchType;
  });
});
const total = computed(() => filteredDatasetRows.value.length);
const pagedDatasetRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredDatasetRows.value.slice(start, start + pageSize);
});

const activeDataset = computed(() => {
  return datasetRows.value.find((item) => item.id === activeDatasetId.value) ?? datasetRows.value[0];
});

const activeSource = computed(() => getSourceById(activeDataset.value.sourceId));
const activeSourceFields = computed(() => getSourceFields(activeDataset.value.sourceId));
const activeSampleRows = computed<SampleTableRow[]>(() =>
  (activeDataset.value.previewPassed ? getSampleRows(activeDataset.value.sourceId) : []).map((row, index) => ({
    ...row,
    __rowKey: `${activeDataset.value.id}-${index}`
  }))
);
const activeSampleColumns = computed(() =>
  activeSourceFields.value.map((item) => ({
    title: item.title,
    dataIndex: item.key,
    key: item.key
  }))
);
const activeSampleJson = computed(() => JSON.stringify(activeSampleRows.value.map(({ __rowKey, ...row }) => row), null, 2));

watch(
  () => [filterForm.value.keyword, filterForm.value.sourceId, filterForm.value.sourceType],
  () => {
    currentPage.value = 1;
  }
);

function ensureVisiblePage(datasetId: number) {
  const index = datasetRows.value.findIndex((item) => item.id === datasetId);

  if (index >= 0) {
    currentPage.value = Math.floor(index / pageSize) + 1;
  }
}

function loadDataset(datasetId: number) {
  activeDatasetId.value = datasetId;
  ensureVisiblePage(datasetId);
  configMode.value = true;
  editMode.value = false;
}

function createDatasetCard() {
  const draft = buildDatasetDraft();
  touchDataset(draft, draft.previewPassed);
  datasetRows.value.unshift(draft);
  currentPage.value = 1;
  activeDatasetId.value = draft.id;
  configMode.value = true;
  editMode.value = true;
}

function editDataset(datasetId: number) {
  loadDataset(datasetId);
  editMode.value = true;
}

function handleActiveNameChange(value: string) {
  activeDataset.value.datasetName = value;
  activeDataset.value.updateTime = nowText;
}

function handleActiveSourceChange(sourceId: number) {
  const source = getSourceById(sourceId);

  activeDataset.value.sourceId = source.id;
  activeDataset.value.sourceType = source.sourceType;
  activeDataset.value.sourceName = source.sourceName;
  activeDataset.value.queryMode = source.sourceType === 'db' ? 'db_sql' : 'direct_list';
  activeDataset.value.queryDefinition =
    source.sourceType === 'db' ? buildDbDefaultSql(source.sourceName) : buildDirectDefinition(source);

  touchDataset(activeDataset.value, source.sourceType !== 'db');
}

function handleActiveQueryChange(value: string) {
  activeDataset.value.queryDefinition = value;

  if (activeDataset.value.sourceType === 'db') {
    touchDataset(activeDataset.value, false);
  } else {
    activeDataset.value.updateTime = nowText;
  }
}

function fetchActiveSamples() {
  if (activeDataset.value.sourceType !== 'db') {
    return;
  }

  if (!activeDataset.value.queryDefinition.trim()) {
    touchDataset(activeDataset.value, false);
    return;
  }

  touchDataset(activeDataset.value, true);
}

function saveActiveDataset() {
  if (activeDataset.value.sourceType === 'db' && !activeDataset.value.previewPassed) {
    return;
  }

  activeDataset.value.updateTime = nowText;
  editMode.value = false;
}

function handlePageChange(page: number) {
  currentPage.value = page;

  const visibleIds = pagedDatasetRows.value.map((item) => item.id);
  if (!visibleIds.includes(activeDatasetId.value) && visibleIds[0]) {
    activeDatasetId.value = visibleIds[0];
  }
}

function backToListView() {
  configMode.value = false;
  editMode.value = false;
}

function enableEditMode() {
  editMode.value = true;
}

function resetFilters() {
  filterForm.value = {
    keyword: '',
    sourceId: allSourceFilterValue,
    sourceType: allTypeFilterValue
  };
  currentPage.value = 1;
}

function handleSearchChange() {
  currentPage.value = 1;
}
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>数据集管理工作台</h3>
        <p>{{ configMode ? (editMode ? '当前为编辑态，可修改右侧配置并获取样本。' : '当前为查看态，点击“编辑当前数据集”后才可修改配置。') : '默认全屏展示数据集列表，支持分页浏览；点击卡片查看配置，点击编辑进入修改态。' }}</p>
      </div>
      <div class="toolbar-card__actions">
        <a-input
          v-model:value="filterForm.keyword"
          placeholder="搜索数据集名称或数据源名称"
          style="width: 220px"
          allow-clear
          @change="handleSearchChange"
        />
        <a-select
          v-model:value="filterForm.sourceId"
          style="width: 180px"
          :options="sourceFilterOptions"
          @change="handleSearchChange"
        />
        <a-select
          v-model:value="filterForm.sourceType"
          style="width: 140px"
          :options="typeFilterOptions"
          @change="handleSearchChange"
        />
      </div>
      <div class="toolbar-card__ops">
        <a-button @click="resetFilters">重置筛选</a-button>
        <a-button v-if="configMode" @click="backToListView">返回列表</a-button>
        <a-button type="primary" @click="createDatasetCard">新增数据集</a-button>
      </div>
    </section>

    <section v-if="!configMode">
      <a-card title="数据集列表" :bordered="false" class="glass-card full-list-panel">
        <template #extra>
          <span class="panel-extra">共 {{ total }} 个数据集</span>
        </template>

        <div class="dataset-list dataset-list--full">
          <article
            v-for="item in pagedDatasetRows"
            :key="item.id"
            class="dataset-item"
          >
            <div class="dataset-item__top">
              <button type="button" class="dataset-select" @click="loadDataset(item.id)">
                <strong>{{ item.datasetName }}</strong>
              </button>
              <StatusTag :value="item.status" type="dataset" />
            </div>
            <p>{{ item.sourceName }} · {{ sourceTypeLabels[item.sourceType] }} · {{ queryModeLabels[item.queryMode] }}</p>
            <small>输出 {{ item.outputType }} · 样本 {{ item.sampleCount }} 条 · {{ item.updateTime }}</small>
            <div class="dataset-item__actions">
              <a-button size="small" type="link" @click="editDataset(item.id)">编辑</a-button>
            </div>
          </article>
        </div>

        <div class="pagination-wrap">
          <a-pagination
            size="small"
            :current="currentPage"
            :page-size="pageSize"
            :total="total"
            @change="handlePageChange"
          />
        </div>
      </a-card>
    </section>

    <section v-else class="workspace-grid">
      <a-card title="数据集列表" :bordered="false" class="glass-card list-panel">
        <template #extra>
          <span class="panel-extra">共 {{ total }} 个数据集</span>
        </template>

        <div class="dataset-list">
          <article
            v-for="item in pagedDatasetRows"
            :key="item.id"
            class="dataset-item"
            :class="{ 'is-active': item.id === activeDatasetId }"
          >
            <div class="dataset-item__top">
              <button type="button" class="dataset-select" @click="loadDataset(item.id)">
                <strong>{{ item.datasetName }}</strong>
              </button>
              <StatusTag :value="item.status" type="dataset" />
            </div>
            <p>{{ item.sourceName }} · {{ sourceTypeLabels[item.sourceType] }} · {{ queryModeLabels[item.queryMode] }}</p>
            <small>输出 {{ item.outputType }} · 样本 {{ item.sampleCount }} 条 · {{ item.updateTime }}</small>
            <div class="dataset-item__actions">
              <a-button size="small" type="link" @click="editDataset(item.id)">编辑</a-button>
            </div>
          </article>
        </div>

        <div class="pagination-wrap">
          <a-pagination
            size="small"
            :current="currentPage"
            :page-size="pageSize"
            :total="total"
            @change="handlePageChange"
          />
        </div>
      </a-card>

      <div class="editor-stack">
        <a-card title="数据集配置" :bordered="false" class="glass-card">
          <template #extra>
            <span class="panel-extra">{{ editMode ? '编辑态' : '查看态' }}</span>
          </template>
          <div class="config-grid">
            <a-form-item label="数据集名称" required>
              <a-input
                :value="activeDataset.datasetName"
                :disabled="!editMode"
                placeholder="请输入数据集名称"
                @update:value="handleActiveNameChange"
              />
            </a-form-item>
            <a-form-item label="关联数据源" required>
              <a-select
                :value="activeDataset.sourceId"
                :disabled="!editMode"
                :options="dataSources.map((item) => ({ label: `${item.sourceName} (${sourceTypeLabels[item.sourceType]})`, value: item.id }))"
                @change="handleActiveSourceChange"
              />
            </a-form-item>
          </div>

          <div class="dataset-meta">
            <div>
              <span>数据源类型</span>
              <strong>{{ sourceTypeLabels[activeDataset.sourceType] }}</strong>
            </div>
            <div>
              <span>取样模式</span>
              <strong>{{ queryModeLabels[activeDataset.queryMode] }}</strong>
            </div>
            <div>
              <span>输出类型</span>
              <strong>{{ activeDataset.outputType }}</strong>
            </div>
            <div>
              <span>预览状态</span>
              <strong>{{ activeDataset.previewPassed ? '已获取样本' : '待获取样本' }}</strong>
            </div>
          </div>

          <div class="detail-stack">
            <a-card v-if="activeDataset.sourceType === 'db'" title="SQL 配置" size="small">
              <div class="card-stack">
                <a-alert
                  message="当前数据源为 DB，必须粘贴 SQL 并获取样本。"
                  type="info"
                  show-icon
                />
                <a-textarea
                  :value="activeDataset.queryDefinition"
                  :rows="10"
                  :disabled="!editMode"
                  placeholder="请输入用于提取样本数据的 SQL"
                  @update:value="handleActiveQueryChange"
                />
                <div class="sql-actions">
                  <a-button type="primary" :disabled="!editMode" @click="fetchActiveSamples">获取样本</a-button>
                  <span>{{ activeDataset.previewMessage }}</span>
                </div>
              </div>
            </a-card>

            <a-card v-else title="直连来源说明" size="small">
              <div class="card-stack">
                <a-alert
                  :message="`当前为 ${sourceTypeLabels[activeDataset.sourceType]} 直连模式，无需做字段选择、数据过滤、数据转换和输出结构加工。`"
                  type="success"
                  show-icon
                />
                <div class="detail-box">
                  <span>来源说明</span>
                  <strong>{{ activeDataset.queryDefinition }}</strong>
                </div>
              </div>
            </a-card>

            <a-card title="配置说明" size="small">
              <ul class="rule-list">
                <li>新增数据集会先在左侧插入卡片，再在右侧继续配置。</li>
                <li>点击卡片或卡片中的“编辑”按钮，都会在右侧切换到当前数据集配置。</li>
                <li>样本列表固定显示在当前配置的下方，方便边调边看。</li>
              </ul>
            </a-card>

            <div class="footer-actions">
              <a-button @click="backToListView">返回列表</a-button>
              <a-button v-if="!editMode" type="primary" @click="enableEditMode">编辑当前数据集</a-button>
              <a-button v-else type="primary" @click="saveActiveDataset">保存配置</a-button>
            </div>
          </div>
        </a-card>

        <a-card title="样本列表预览" :bordered="false" class="glass-card">
          <a-alert
            :message="activeDataset.previewMessage"
            :type="activeDataset.previewPassed ? 'success' : 'warning'"
            show-icon
            class="mb-16"
          />
          <a-tabs>
            <a-tab-pane key="sample-table" tab="列表预览">
              <a-table
                :columns="activeSampleColumns"
                :data-source="activeSampleRows"
                :pagination="false"
                row-key="__rowKey"
              />
            </a-tab-pane>
            <a-tab-pane key="sample-json" tab="JSON 预览">
              <a-textarea :value="activeSampleJson" :rows="12" readonly />
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </div>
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
  background: linear-gradient(135deg, #fffef8, #eef9ff);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card h3 {
  margin: 0 0 8px;
}

.toolbar-card p {
  margin: 0;
  color: #5b6b7d;
}

.toolbar-card__actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-card__ops {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.workspace-grid {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr);
  gap: 20px;
}

.editor-stack,
.dataset-list,
.detail-stack,
.card-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.list-panel {
  display: flex;
  flex-direction: column;
}

.full-list-panel {
  width: 100%;
}

.panel-extra {
  color: #6b7b8f;
  font-size: 12px;
}

.dataset-item {
  padding: 16px;
  border: 1px solid #d6e0ea;
  border-radius: 18px;
  background: #f9fbfd;
}

.dataset-list--full {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.dataset-item.is-active {
  border-color: #1d4ed8;
  box-shadow: inset 0 0 0 1px rgba(29, 78, 216, 0.22);
  background: linear-gradient(135deg, #f3f7ff, #f6fdff);
}

.dataset-item__top,
.dataset-item__actions,
.footer-actions,
.sql-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.dataset-select {
  padding: 0;
  border: 0;
  background: transparent;
  color: #14213d;
  cursor: pointer;
  text-align: left;
  font: inherit;
}

.dataset-item p {
  margin: 8px 0 4px;
  color: #617286;
}

.dataset-item small {
  color: #8091a7;
}

.dataset-item__actions {
  justify-content: flex-end;
  margin-top: 10px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.config-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.dataset-meta {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.dataset-meta div,
.detail-box {
  padding: 14px;
  border-radius: 18px;
  background: #f8fbff;
}

.dataset-meta span,
.detail-box span {
  display: block;
  color: #7a8ba1;
  font-size: 12px;
}

.dataset-meta strong,
.detail-box strong {
  display: block;
  margin-top: 6px;
  color: #14213d;
}

.sql-actions {
  justify-content: flex-start;
  flex-wrap: wrap;
  color: #617286;
}

.rule-list {
  margin: 0;
  padding-left: 18px;
  color: #53657d;
}

.rule-list li {
  margin-bottom: 8px;
}

.footer-actions {
  justify-content: flex-end;
}

.mb-16 {
  margin-bottom: 16px;
}

@media (max-width: 1200px) {
  .workspace-grid,
  .config-grid,
  .dataset-meta {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .toolbar-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-card__ops {
    justify-content: flex-start;
  }
}
</style>
