<script setup lang="ts">
import { computed, ref, watch, h, nextTick, type CSSProperties } from 'vue';
import { message, Modal } from 'ant-design-vue';

import AssetTreeFilter from '@/components/AssetTreeFilter.vue';
import StatusTag from '@/components/StatusTag.vue';
import {
  assetTreeNodes,
  dataSourceFieldCatalog,
  dataSourceSampleRows,
  dataSources,
  datasets
} from '@/mock/data';
import type {
  AssetPath,
  AssetTreeNode,
  DataSourceItem,
  DatasetItem,
  FieldMapping,
  SamplePayload,
  SampleRow,
  SourceFieldOption
} from '@/types';
import { getSampleColumnDisplayType, getTableColumnProps, getTableTextAlign } from '@/utils/table';

type SampleTableRow = SampleRow & { __rowKey: string };

const clone = <T>(value: T): T => JSON.parse(JSON.stringify(value)) as T;
const nowText = '2026-04-23 15:30';
const pageSize = 5;
const allSourceFilterValue = 'all';
const allTypeFilterValue = 'all';
const allStatusFilterValue = 'all';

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
const activeDatasetId = ref<number | null>(datasetRows.value[0]?.id ?? null);
const currentPage = ref(1);
const configMode = ref(false);
const editMode = ref(false);
const selectedAssetKey = ref('');

// 表头编辑相关状态
const fieldEditMode = ref(false);
const tempFieldTitles = ref<Record<string, string>>({});
const fieldInputRef = ref<HTMLElement | null>(null);

const filterForm = ref({
  keyword: '',
  sourceId: allSourceFilterValue as number | typeof allSourceFilterValue,
  sourceType: allTypeFilterValue as DataSourceItem['sourceType'] | typeof allTypeFilterValue,
  status: allStatusFilterValue as DatasetItem['status'] | typeof allStatusFilterValue
});

function buildAssetKeys(assetPath: AssetPath) {
  return [
    `c1:${assetPath.c1}`,
    `c2:${assetPath.c1}/${assetPath.c2}`,
    `c3:${assetPath.c1}/${assetPath.c2}/${assetPath.c3}`
  ];
}

function formatAssetPath(assetPath: AssetPath) {
  return `${assetPath.c1} / ${assetPath.c2} / ${assetPath.c3}`;
}

function findAssetTrail(nodes: AssetTreeNode[], key: string, parents: string[] = []): string[] {
  for (const node of nodes) {
    const nextTrail = [...parents, node.title];

    if (node.key === key) {
      return nextTrail;
    }

    const nestedTrail = findAssetTrail(node.children ?? [], key, nextTrail);
    if (nestedTrail.length > 0) {
      return nestedTrail;
    }
  }

  return [];
}

const currentAssetLabel = computed(() => {
  const trail = findAssetTrail(assetTreeNodes, selectedAssetKey.value);
  return trail.length > 0 ? trail.join(' / ') : '全部';
});

const visibleSources = computed(() =>
  dataSources.filter(
    (item) => !selectedAssetKey.value || buildAssetKeys(item.assetPath).includes(selectedAssetKey.value)
  )
);

function calculateAssetDatasetCounts(nodes: AssetTreeNode[]): AssetTreeNode[] {
  const getNodeDatasetsCount = (node: AssetTreeNode): number => {
    if (node.level === 'c3') {
      // 叶子节点，直接计算匹配的数据集
      return datasets.filter(dataset => {
        const keys = buildAssetKeys(dataset.assetPath);
        return keys.includes(node.key);
      }).length;
    }

    // 非叶子节点，递归计算所有子节点的和
    let count = 0;
    if (node.children) {
      for (const child of node.children) {
        count += getNodeDatasetsCount(child);
      }
    }
    return count;
  };

  const addCountToNodes = (nodes: AssetTreeNode[]): AssetTreeNode[] => {
    return nodes.map(node => {
      const count = getNodeDatasetsCount(node);
      const children = node.children ? addCountToNodes(node.children) : undefined;
      return {
        ...node,
        datasetCount: count,
        children
      } as any;
    });
  };

  return addCountToNodes(nodes);
}

const treeDataWithCounts = computed(() => calculateAssetDatasetCounts(assetTreeNodes));

const sourceFilterOptions = computed(() => [
  { label: '全部数据源', value: allSourceFilterValue },
  ...visibleSources.value.map((item) => ({ label: item.sourceName, value: item.id }))
]);

const typeFilterOptions = [
  { label: '全部类型', value: allTypeFilterValue },
  { label: 'DB', value: 'db' },
  { label: 'API', value: 'api' },
  { label: 'BI', value: 'bi' }
] as const;

const statusFilterOptions = [
  { label: '全部状态', value: allStatusFilterValue },
  { label: '草稿', value: 0 },
  { label: '启用', value: 1 },
  { label: '停用', value: 2 },
  { label: '删除', value: 3 }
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

function buildDatasetDraft(sourceId = visibleSources.value[0]?.id ?? dataSources[0].id): DatasetItem {
  const source = getSourceById(sourceId);
  const sourceFields = getSourceFields(source.id);

  return {
    id: Date.now(),
    sourceId: source.id,
    sourceType: source.sourceType,
    datasetName:
      source.sourceType === 'db' ? '' : `未命名${sourceTypeLabels[source.sourceType]}数据集`,
    sourceName: source.sourceName,
    assetPath: { ...source.assetPath },
    queryMode: source.sourceType === 'db' ? 'db_sql' : 'direct_list',
    queryDefinition:
      source.sourceType === 'db'
        ? buildDbDefaultSql(source.sourceName)
        : buildDirectDefinition(source),
    outputType: 'list',
    status: 0,
    previewPassed: source.sourceType !== 'db',
    previewMessage: '',
    referenceCount: 0,
    sampleCount: source.sourceType === 'db' ? 0 : getSampleRows(source.id).length,
    updateTime: nowText,
    fieldMappings: sourceFields.map(field => ({
      originalKey: field.key,
      displayTitle: field.title,
      originalTitle: field.title,
      fieldType: field.type
    }))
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
    const matchStatus =
      filterForm.value.status === allStatusFilterValue || item.status === filterForm.value.status;
    const matchAsset =
      !selectedAssetKey.value || buildAssetKeys(item.assetPath).includes(selectedAssetKey.value);

    return matchKeyword && matchSource && matchType && matchStatus && matchAsset;
  });
});

const total = computed(() => filteredDatasetRows.value.length);
const pagedDatasetRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredDatasetRows.value.slice(start, start + pageSize);
});

watch(
  () => [
    filterForm.value.keyword,
    filterForm.value.sourceId,
    filterForm.value.sourceType,
    filterForm.value.status,
    selectedAssetKey.value
  ],
  () => {
    currentPage.value = 1;
  }
);

watch(
  filteredDatasetRows,
  (rows) => {
    const maxPage = Math.max(1, Math.ceil(rows.length / pageSize));

    if (currentPage.value > maxPage) {
      currentPage.value = maxPage;
    }

    if (rows.length === 0) {
      activeDatasetId.value = null;
      configMode.value = false;
      editMode.value = false;
      return;
    }

    if (!activeDatasetId.value || !rows.some((item) => item.id === activeDatasetId.value)) {
      activeDatasetId.value = rows[0].id;
    }
  },
  { immediate: true }
);

const activeDataset = computed(() => {
  return filteredDatasetRows.value.find((item) => item.id === activeDatasetId.value) ?? null;
});

const activeSource = computed(() => {
  return activeDataset.value ? getSourceById(activeDataset.value.sourceId) : null;
});
const activeSourceFields = computed(() =>
  activeDataset.value ? getSourceFields(activeDataset.value.sourceId) : []
);
const activeSampleRows = computed<SampleTableRow[]>(() =>
  activeDataset.value && activeDataset.value.previewPassed
    ? getSampleRows(activeDataset.value.sourceId).map((row, index) => ({
      ...row,
      __rowKey: `${activeDataset.value?.id}-${index}`
    }))
    : []
);
const activeSampleColumns = computed(() => {
  if (activeDataset.value?.fieldMappings) {
    return activeDataset.value.fieldMappings.map((item) => ({
      title: item.displayTitle,
      dataIndex: item.originalKey,
      key: item.originalKey,
      customTitle: true,
      fieldType: item.fieldType
    }));
  }
  return activeSourceFields.value.map((item) => ({
    title: item.title,
    dataIndex: item.key,
    key: item.key,
    fieldType: item.type
  }));
});
const activeSampleJson = computed(() =>
  JSON.stringify(activeSampleRows.value.map(({ __rowKey, ...row }) => row), null, 2)
);

function getSampleColumnHeaderStyle(fieldType?: string) {
  const textAlign = getTableTextAlign(getSampleColumnDisplayType(fieldType));
  const alignItems =
    textAlign === 'right' ? 'flex-end' : textAlign === 'center' ? 'center' : 'flex-start';

  return {
    flexDirection: 'column',
    alignItems,
    gap: '2px',
    textAlign
  } satisfies CSSProperties;
}

function ensureVisiblePage(datasetId: number) {
  const index = filteredDatasetRows.value.findIndex((item) => item.id === datasetId);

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
  const target = datasetRows.value.find((item) => item.id === datasetId);
  if (target?.status === 3) {
    message.warning('已删除的数据集不能编辑。');
    return;
  }

  loadDataset(datasetId);
  editMode.value = true;
}

function handleActiveNameChange(value: string) {
  if (!activeDataset.value) {
    return;
  }

  activeDataset.value.datasetName = value;
  activeDataset.value.updateTime = nowText;
}

function handleActiveSourceChange(sourceId: number) {
  if (!activeDataset.value) {
    return;
  }

  const source = getSourceById(sourceId);
  const sourceFields = getSourceFields(source.id);

  activeDataset.value.sourceId = source.id;
  activeDataset.value.sourceType = source.sourceType;
  activeDataset.value.sourceName = source.sourceName;
  activeDataset.value.assetPath = { ...source.assetPath };
  activeDataset.value.queryMode = source.sourceType === 'db' ? 'db_sql' : 'direct_list';
  activeDataset.value.queryDefinition =
    source.sourceType === 'db' ? buildDbDefaultSql(source.sourceName) : buildDirectDefinition(source);
  activeDataset.value.fieldMappings = sourceFields.map(field => ({
    originalKey: field.key,
    displayTitle: field.title,
    originalTitle: field.title,
    fieldType: field.type
  }));

  touchDataset(activeDataset.value, source.sourceType !== 'db');
}

function handleActiveQueryChange(value: string) {
  if (!activeDataset.value) {
    return;
  }

  activeDataset.value.queryDefinition = value;

  if (activeDataset.value.sourceType === 'db') {
    touchDataset(activeDataset.value, false);
  } else {
    activeDataset.value.updateTime = nowText;
  }
}

function fetchActiveSamples() {
  if (!activeDataset.value || activeDataset.value.sourceType !== 'db') {
    return;
  }

  if (!activeDataset.value.queryDefinition.trim()) {
    touchDataset(activeDataset.value, false);
    return;
  }

  touchDataset(activeDataset.value, true);
}

function saveActiveDataset() {
  if (!activeDataset.value) {
    return;
  }

  if (activeDataset.value.sourceType === 'db' && !activeDataset.value.previewPassed) {
    return;
  }

  activeDataset.value.updateTime = nowText;
  editMode.value = false;
}

function handlePageChange(page: number) {
  currentPage.value = page;

  const visibleIds = pagedDatasetRows.value.map((item) => item.id);
  if (!visibleIds.includes(activeDatasetId.value ?? -1) && visibleIds[0]) {
    activeDatasetId.value = visibleIds[0];
  }
}

function backToListView() {
  configMode.value = false;
  editMode.value = false;
}

function enableEditMode() {
  if (!activeDataset.value) {
    return;
  }

  if (activeDataset.value.status === 3) {
    message.warning('已删除的数据集不能编辑。');
    return;
  }

  editMode.value = true;
}

function toggleDatasetStatus(datasetId: number) {
  const target = datasetRows.value.find((item) => item.id === datasetId);

  if (!target) {
    return;
  }

  if (target.status === 3) {
    message.warning('已删除的数据集不能调整启停状态。');
    return;
  }

  target.status = target.status === 1 ? 2 : 1;
  target.updateTime = nowText;

  if (activeDatasetId.value === target.id && editMode.value && target.status === 2) {
    editMode.value = false;
  }

  message.success(target.status === 1 ? `${target.datasetName} 已启用` : `${target.datasetName} 已停用`);
}

function deleteDataset(datasetId: number) {
  const target = datasetRows.value.find((item) => item.id === datasetId);

  if (!target) {
    return;
  }

  if (target.referenceCount > 0) {
    message.warning(`当前数据集已被 ${target.referenceCount} 处引用，暂不支持删除。`);
    return;
  }

  if (target.status === 3) {
    message.info('当前数据集已处于删除状态。');
    return;
  }

  Modal.confirm({
    title: '确认删除当前数据集？',
    content: '删除后数据集进入逻辑删除状态，后续仍可通过状态筛选查看。',
    okText: '确认删除',
    cancelText: '取消',
    onOk: () => {
      target.status = 3;
      target.updateTime = nowText;

      if (activeDatasetId.value === target.id) {
        editMode.value = false;
      }

      message.success(`${target.datasetName} 已删除`);
    }
  });
}

function resetFilters() {
  filterForm.value = {
    keyword: '',
    sourceId: allSourceFilterValue,
    sourceType: allTypeFilterValue,
    status: allStatusFilterValue
  };
  selectedAssetKey.value = '';
  currentPage.value = 1;
}

function handleSearchChange() {
  currentPage.value = 1;
}

function handleToggleFieldEditMode() {
  console.log('点击编辑表头按钮');
  console.log('当前 fieldEditMode:', fieldEditMode.value);

  if (!fieldEditMode.value) {
    // 进入编辑模式，初始化临时标题
    if (activeDataset.value?.fieldMappings) {
      const tempTitles: Record<string, string> = {};
      for (const mapping of activeDataset.value.fieldMappings) {
        tempTitles[mapping.originalKey] = mapping.displayTitle;
      }
      tempFieldTitles.value = tempTitles;
    }
  } else {
    // 退出编辑模式，保存所有修改
    saveAllFieldTitles();
  }

  fieldEditMode.value = !fieldEditMode.value;
  console.log('更新后 fieldEditMode:', fieldEditMode.value);
}

// 保留原函数名以保持兼容性
function toggleFieldEditMode() {
  handleToggleFieldEditMode();
}

function isTitleModified(fieldKey: string): boolean {
  if (!activeDataset.value?.fieldMappings) {
    return false;
  }
  const fieldMapping = activeDataset.value.fieldMappings.find(m => m.originalKey === fieldKey);
  return fieldMapping ? fieldMapping.displayTitle !== fieldMapping.originalTitle : false;
}

function saveAllFieldTitles() {
  if (!activeDataset.value?.fieldMappings) {
    return;
  }

  // 保存所有修改
  for (const mapping of activeDataset.value.fieldMappings) {
    if (tempFieldTitles.value[mapping.originalKey] !== undefined) {
      mapping.displayTitle = tempFieldTitles.value[mapping.originalKey];
    }
  }

  activeDataset.value.updateTime = nowText;
}

function resetFieldTitle(fieldKey: string) {
  if (!activeDataset.value?.fieldMappings) {
    return;
  }
  const fieldMapping = activeDataset.value.fieldMappings.find(m => m.originalKey === fieldKey);
  if (fieldMapping) {
    fieldMapping.displayTitle = fieldMapping.originalTitle;
    // 同时更新临时值
    tempFieldTitles.value[fieldKey] = fieldMapping.originalTitle;
    activeDataset.value.updateTime = nowText;
  }
}
</script>

<template>
  <div class="page-shell">
    <AssetTreeFilter v-model:selectedKey="selectedAssetKey" :tree-data="treeDataWithCounts" />

    <div class="page-stack">
      <section class="toolbar-card">
        <div>
          <h3>数据集管理工作台</h3>
          <p>
            {{
              configMode
                ? editMode
                  ? '当前为编辑态，可修改右侧配置并获取样本。'
                  : '当前为查看态，点击“编辑当前数据集”后才可修改配置。'
                : '默认全屏展示数据集列表，支持按分类树筛选和分页浏览。'
            }}
          </p>
        </div>
        <div class="toolbar-card__actions">
          <a-select v-model:value="filterForm.status" style="width: 140px" :options="statusFilterOptions"
            @change="handleSearchChange" />
          <a-select v-model:value="filterForm.sourceType" style="width: 140px" :options="typeFilterOptions"
            @change="handleSearchChange" />
          <a-select v-model:value="filterForm.sourceId" style="width: 180px" :options="sourceFilterOptions"
            @change="handleSearchChange" />
          <a-input v-model:value="filterForm.keyword" placeholder="搜索数据集名称或数据源名称" style="width: 220px" allow-clear
            @change="handleSearchChange" />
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

          <div v-if="total" class="dataset-list dataset-list--full">
            <article v-for="item in pagedDatasetRows" :key="item.id" class="dataset-item">
              <div class="dataset-item__top">
                <button type="button" class="dataset-select" @click="loadDataset(item.id)">
                  <strong>{{ item.datasetName }}</strong>
                </button>
                <StatusTag :value="item.status" type="dataset" />
              </div>
              <p>{{ item.sourceName }} · {{ sourceTypeLabels[item.sourceType] }} · {{ queryModeLabels[item.queryMode] }}
              </p>
              <small>{{ formatAssetPath(item.assetPath) }}</small>
              <em>输出 {{ item.outputType }} · 样本 {{ item.sampleCount }} 条 · {{ item.updateTime }}</em>
              <div class="dataset-item__actions">
                <a-button size="small" type="link" :disabled="item.status === 3" @click="editDataset(item.id)">编辑</a-button>
                <a-button size="small" type="link" :disabled="item.status === 3" @click="toggleDatasetStatus(item.id)">
                  {{ item.status === 1 ? '停用' : item.status === 3 ? '已删除' : '启用' }}
                </a-button>
                <a-button size="small" type="link" danger :disabled="item.status === 3" @click="deleteDataset(item.id)">删除</a-button>
              </div>
            </article>
          </div>
          <a-empty v-else description="当前筛选条件下暂无数据集" />

          <div v-if="total" class="pagination-wrap">
            <a-pagination size="small" :current="currentPage" :page-size="pageSize" :total="total"
              @change="handlePageChange" />
          </div>
        </a-card>
      </section>

      <section v-else class="workspace-grid">
        <a-card title="数据集列表" :bordered="false" class="glass-card list-panel">
          <template #extra>
            <span class="panel-extra">共 {{ total }} 个数据集</span>
          </template>

          <div v-if="total" class="dataset-list">
            <article v-for="item in pagedDatasetRows" :key="item.id" class="dataset-item"
              :class="{ 'is-active': item.id === activeDatasetId }">
              <div class="dataset-item__top">
                <button type="button" class="dataset-select" @click="loadDataset(item.id)">
                  <strong>{{ item.datasetName }}</strong>
                </button>
                <StatusTag :value="item.status" type="dataset" />
              </div>
              <p>{{ item.sourceName }} · {{ sourceTypeLabels[item.sourceType] }} · {{ queryModeLabels[item.queryMode] }}
              </p>
              <small>{{ formatAssetPath(item.assetPath) }}</small>
              <em>输出 {{ item.outputType }} · 样本 {{ item.sampleCount }} 条 · {{ item.updateTime }}</em>
              <div class="dataset-item__actions">
                <a-button size="small" type="link" :disabled="item.status === 3" @click="editDataset(item.id)">编辑</a-button>
                <a-button size="small" type="link" :disabled="item.status === 3" @click="toggleDatasetStatus(item.id)">
                  {{ item.status === 1 ? '停用' : item.status === 3 ? '已删除' : '启用' }}
                </a-button>
                <a-button size="small" type="link" danger :disabled="item.status === 3" @click="deleteDataset(item.id)">删除</a-button>
              </div>
            </article>
          </div>
          <a-empty v-else description="当前筛选条件下暂无数据集" />

          <div v-if="total" class="pagination-wrap">
            <a-pagination size="small" :current="currentPage" :page-size="pageSize" :total="total"
              @change="handlePageChange" />
          </div>
        </a-card>

        <div v-if="activeDataset && activeSource" class="editor-stack">
          <a-card title="数据集配置" :bordered="false" class="glass-card">
            <template #extra>
              <span class="panel-extra">{{ editMode ? '编辑态' : '查看态' }}</span>
            </template>
            <div class="config-grid">
              <a-form-item label="数据集名称" required>
                <a-input :value="activeDataset.datasetName" :disabled="!editMode" placeholder="请输入数据集名称"
                  @update:value="handleActiveNameChange" />
              </a-form-item>
              <a-form-item label="关联数据源" required>
                <a-select :value="activeDataset.sourceId" :disabled="!editMode"
                  :options="visibleSources.map((item) => ({ label: `${item.sourceName} (${sourceTypeLabels[item.sourceType]})`, value: item.id }))"
                  @change="handleActiveSourceChange" />
              </a-form-item>
            </div>

            <div class="dataset-meta">
              <div>
                <span>目录归属</span>
                <strong>{{ formatAssetPath(activeDataset.assetPath) }}</strong>
              </div>
              <div>
                <span>数据源类型</span>
                <strong>{{ sourceTypeLabels[activeDataset.sourceType] }}</strong>
              </div>
              <div>
                <span>取样模式</span>
                <strong>{{ queryModeLabels[activeDataset.queryMode] }}</strong>
              </div>
              <div>
                <span>预览状态</span>
                <strong>{{ activeDataset.previewPassed ? '已获取样本' : '待获取样本' }}</strong>
              </div>
            </div>

            <div class="detail-stack">
              <a-card v-if="activeDataset.sourceType === 'db'" title="SQL 配置" size="small">
                <div class="card-stack">
                  <a-alert message="当前数据源为 DB，必须粘贴 SQL 并获取样本。" type="info" show-icon />
                  <a-textarea :value="activeDataset.queryDefinition" :rows="10" :disabled="!editMode"
                    placeholder="请输入用于提取样本数据的 SQL" @update:value="handleActiveQueryChange" />
                  <div class="sql-actions">
                    <a-button type="primary" :disabled="!editMode" @click="fetchActiveSamples">获取样本</a-button>
                    <span>{{ activeDataset.previewMessage }}</span>
                  </div>
                </div>
              </a-card>

              <a-card v-else title="直连来源说明" size="small">
                <div class="card-stack">
                  <a-alert :message="`当前为 ${sourceTypeLabels[activeDataset.sourceType]} 直连模式，无需做字段选择、数据过滤、数据转换和输出结构加工。`"
                    type="success" show-icon />
                  <div class="detail-box">
                    <span>来源说明</span>
                    <strong>{{ activeDataset.queryDefinition }}</strong>
                  </div>
                </div>
              </a-card>

              <div class="footer-actions">
                <a-button @click="backToListView">返回列表</a-button>
                <a-button :disabled="activeDataset.status === 3" @click="toggleDatasetStatus(activeDataset.id)">
                  {{ activeDataset.status === 1 ? '停用数据集' : activeDataset.status === 3 ? '已删除' : '启用数据集' }}
                </a-button>
                <a-button danger :disabled="activeDataset.status === 3" @click="deleteDataset(activeDataset.id)">删除数据集</a-button>
                <a-button v-if="!editMode" type="primary" :disabled="activeDataset.status === 3" @click="enableEditMode">编辑当前数据集</a-button>
                <a-button v-else type="primary" @click="saveActiveDataset">保存配置</a-button>
              </div>
            </div>
          </a-card>

          <a-card title="样本列表预览" :bordered="false" class="glass-card">
            <a-alert :message="activeDataset.previewMessage" :type="activeDataset.previewPassed ? 'success' : 'warning'"
              show-icon class="mb-16" />
            <div style="margin-bottom: 16px;">
              <a-button v-if="editMode && activeDataset.previewPassed" @click="handleToggleFieldEditMode"
                :type="fieldEditMode ? 'primary' : 'default'">
                {{ fieldEditMode ? '保存表头' : '编辑表头' }}
              </a-button>
            </div>
            <a-tabs>
              <a-tab-pane key="sample-table" tab="列表预览">
                <a-table :data-source="activeSampleRows" :locale="{ emptyText: '当前暂无可预览样本' }" :pagination="false"
                  row-key="__rowKey">
                  <!-- 动态生成表格列 -->
                  <a-table-column
                    v-for="col in activeSampleColumns"
                    :key="col.key"
                    :data-index="col.key"
                    v-bind="getTableColumnProps(getSampleColumnDisplayType(col.fieldType))"
                  >
                    <!-- 自定义表头 -->
                    <template #title>
                      <div class="editable-header" :style="getSampleColumnHeaderStyle(col.fieldType)">
                        <template v-if="!fieldEditMode || !editMode">
                          <p style="margin: 0;">{{ col.title }}</p>
                          <span style="font-size: 11px; color: #999;">{{ col.key }}</span>
                        </template>
                        <template v-else>
                          <div class="header-display" :style="getSampleColumnHeaderStyle(col.fieldType)">
                            <div style="display: flex; align-items: center; gap: 4px;">
                              <a-input v-model:value="tempFieldTitles[col.key]" size="small" style="width: 150px;" />
                              <a-button v-if="isTitleModified(col.key)" size="small" type="link" danger
                                @click="resetFieldTitle(col.key)">
                                重置
                              </a-button>
                            </div>
                            <span style="font-size: 11px; color: #999;">{{ col.key }}</span>
                          </div>
                        </template>
                      </div>
                    </template>
                  </a-table-column>
                </a-table>
              </a-tab-pane>
              <a-tab-pane key="sample-json" tab="JSON 预览">
                <a-textarea :value="activeSampleJson" :rows="12" readonly />
              </a-tab-pane>
            </a-tabs>
          </a-card>
        </div>

        <a-card v-else :bordered="false" class="glass-card">
          <a-empty description="当前筛选条件下暂无可配置数据集" />
        </a-card>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.page-shell {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 20px;
}

.page-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar-card {
  display: grid;
  grid-template-columns: minmax(240px, 1fr) auto auto;
  align-items: center;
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

.toolbar-card__actions,
.toolbar-card__ops {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-card__ops {
  justify-content: flex-end;
  align-items: center;
}

.toolbar-card__meta {
  min-width: 180px;
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.72);
}

.toolbar-card__meta span {
  display: block;
  color: #6e8095;
  font-size: 12px;
}

.toolbar-card__meta strong {
  display: block;
  margin-top: 6px;
  color: #14213d;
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

.dataset-item small,
.dataset-item em {
  display: block;
  color: #8091a7;
  font-style: normal;
}

.dataset-item em {
  margin-top: 4px;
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

.editable-header {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 32px;
}

.header-display {
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.editable-header:hover .header-actions {
  opacity: 1;
}

.edit-input-group {
  display: flex;
  align-items: center;
  gap: 4px;
}

.sample-table-cell {
  padding: 8px 16px;
}

.field-edit-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-edit-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #fff;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

@media (max-width: 1320px) {

  .page-shell,
  .workspace-grid,
  .config-grid,
  .dataset-meta,
  .toolbar-card {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .toolbar-card__ops {
    justify-content: flex-start;
  }
}
</style>
