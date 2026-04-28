<script setup lang="ts">
import { computed, ref, watch } from 'vue';

import type { AssetTreeNode } from '@/types';

const props = withDefaults(
  defineProps<{
    treeData: AssetTreeNode[];
    selectedKey?: string;
    title?: string;
  }>(),
  {
    selectedKey: '',
    title: '分类筛选'
  }
);

const emit = defineEmits<{
  'update:selectedKey': [value: string];
}>();

const keyword = ref('');
const expandedKeys = ref<string[]>([]);

function collectKeys(nodes: AssetTreeNode[]): string[] {
  return nodes.flatMap((node) => [node.key, ...collectKeys(node.children ?? [])]);
}

function filterNodes(nodes: AssetTreeNode[], searchText: string): AssetTreeNode[] {
  const normalized = searchText.trim().toLowerCase();

  if (!normalized) {
    return nodes;
  }

  return nodes.reduce<AssetTreeNode[]>((result, node) => {
    const children = filterNodes(node.children ?? [], normalized);
    const matched = node.title.toLowerCase().includes(normalized);

    if (matched || children.length > 0) {
      result.push({
        ...node,
        children
      });
    }

    return result;
  }, []);
}

function findTrail(nodes: AssetTreeNode[], key: string, parents: string[] = []): string[] {
  for (const node of nodes) {
    const nextTrail = [...parents, node.title];

    if (node.key === key) {
      return nextTrail;
    }

    const nestedTrail = findTrail(node.children ?? [], key, nextTrail);
    if (nestedTrail.length > 0) {
      return nestedTrail;
    }
  }

  return [];
}

const filteredTreeData = computed(() => filterNodes(props.treeData, keyword.value));
const selectedTrail = computed(() => findTrail(props.treeData, props.selectedKey));

watch(
  filteredTreeData,
  (nodes) => {
    expandedKeys.value = collectKeys(nodes);
  },
  { immediate: true }
);

function handleSelect(keys: string[]) {
  emit('update:selectedKey', keys[0] ?? '');
}

function handleExpand(keys: string[]) {
  expandedKeys.value = keys;
}

function clearSelection() {
  emit('update:selectedKey', '');
}
</script>

<template>
  <a-card :bordered="false" class="asset-tree-card glass-card">
    <template #title>
      <div class="asset-tree-card__title">
        <span>{{ title }}</span>
        <small>C1 业务域 / C2 业务主题 / C3 业务对象</small>
      </div>
    </template>

    <div class="asset-tree-card__toolbar">
      <a-input
        v-model:value="keyword"
        placeholder="搜索业务域、主题或对象"
        allow-clear
      />
      <a-button size="small" @click="clearSelection">全部</a-button>
    </div>

    <div class="asset-tree-card__summary">
      <span>当前筛选</span>
      <strong>{{ selectedTrail.length ? selectedTrail.join(' / ') : '全部' }}</strong>
    </div>

    <a-tree
      block-node
      default-expand-all
      :tree-data="filteredTreeData"
      :expanded-keys="expandedKeys"
      :selected-keys="selectedKey ? [selectedKey] : []"
      @select="handleSelect"
      @expand="handleExpand"
    >
      <template #title="{ title, level, datasetCount }">
        <div class="asset-tree-node">
          <span class="asset-tree-node__badge" :class="`asset-tree-node__badge--${level}`">
            {{ String(level).toUpperCase() }}
          </span>
          <span class="asset-tree-node__label">{{ title }}</span>
          <span class="asset-tree-node__count" v-if="datasetCount !== undefined">{{ datasetCount }}</span>
        </div>
      </template>
    </a-tree>
  </a-card>
</template>

<style scoped lang="scss">
.asset-tree-card {
  height: 100%;
}

.asset-tree-card__title {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.asset-tree-card__title small {
  color: #7b8aa0;
  font-size: 12px;
  font-weight: 400;
}

.asset-tree-card__toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.asset-tree-card__summary {
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 14px;
  background: #f7faff;
}

.asset-tree-card__summary span {
  display: block;
  color: #7a8ba1;
  font-size: 12px;
}

.asset-tree-card__summary strong {
  display: block;
  margin-top: 6px;
  color: #14213d;
}

:deep(.ant-tree) {
  background: transparent;
}

:deep(.ant-tree .ant-tree-title) {
  display: block;
}

:deep(.ant-tree .ant-tree-node-content-wrapper) {
  border-radius: 8px;
}

:deep(.ant-tree .ant-tree-node-selected) {
  background: rgba(23, 107, 248, 0.12) !important;
  color: #176bf8;
}

.asset-tree-node {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.asset-tree-node__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 28px;
  padding: 0 6px;
  border-radius: 8px;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.02em;
  box-shadow: 0 4px 10px rgba(31, 42, 68, 0.1);
}

.asset-tree-node__badge--c1 {
  background: linear-gradient(180deg, #2f3440 0%, #222733 100%);
  font-size: 12px;
  font-weight: 800;
}

.asset-tree-node__badge--c2 {
  background: linear-gradient(180deg, #4c5466 0%, #3f4657 100%);
  font-size: 11px;
  font-weight: 700;
}

.asset-tree-node__badge--c3 {
  background: linear-gradient(180deg, #6a7288 0%, #5b6479 100%);
  font-size: 10px;
  font-weight: 600;
}

.asset-tree-node__label {
  min-width: 0;
  color: #1a1a38;
  font-weight: 500;
}

.asset-tree-node__count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 10px;
  background: #e6f4ff;
  color: #1890ff;
  font-size: 11px;
  font-weight: 600;
}

@media (max-width: 720px) {
  .asset-tree-card__toolbar {
    flex-direction: column;
  }
}
</style>
