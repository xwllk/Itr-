<script setup lang="ts">
import {
  AppstoreOutlined,
  CopyOutlined,
  DatabaseOutlined,
  EditOutlined,
  EyeOutlined,
  FileTextOutlined,
  FolderOpenOutlined,
  PauseCircleOutlined,
  PlayCircleOutlined,
  PlusOutlined,
  RocketOutlined
} from '@ant-design/icons-vue';
import { computed, ref, watch } from 'vue';
import { message, Modal } from 'ant-design-vue';
import { useRoute, useRouter } from 'vue-router';

import StatusTag from '@/components/StatusTag.vue';
import {
  dataSourceFieldCatalog,
  dataSourceSampleRows,
  datasets,
  tasks,
  templates as templateSeed
} from '@/mock/data';
import type {
  DatasetItem,
  SampleRow,
  TemplateBlock,
  TemplateEditorMode,
  TemplateItem,
  TemplateStatus,
  TemplateType
} from '@/types';

interface AiGenerateForm {
  designImageUrl: string;
  promptText: string;
  maxRound: number;
}

interface TemplateProfile {
  id: number;
  templateName: string;
  templateCode: string;
  businessDomain: string;
  deliveryType: string;
  summary: string;
}

const router = useRouter();
const route = useRoute();

const typeOptions = [
  { label: 'HTML 模板', value: 'html' },
  { label: '富文本模板', value: 'rich_text' },
  { label: '表单模板', value: 'form' },
  { label: '链接模板', value: 'link' },
  { label: '附件模板', value: 'attachment' }
];

const editorModeOptions = [
  { label: '可视化', value: 'visual' },
  { label: '代码模式', value: 'code' },
  { label: '混合模式', value: 'mixed' }
];

const blockPalette = [
  { label: '概览卡', value: 'hero' },
  { label: '表格区', value: 'table' },
  { label: '结论区', value: 'summary' },
  { label: '标题区', value: 'header' },
  { label: '图表区', value: 'chart' },
  { label: '正文区', value: 'text' },
  { label: '按钮区', value: 'button' }
] as const;

const templates = ref(templateSeed.map((item) => cloneTemplate(item)));
const activeTemplateId = ref<number>(resolveInitialTemplateId());
const templateForm = ref<TemplateItem>(createEmptyTemplate());
const editorBlocks = ref<TemplateBlock[]>([]);
const htmlContent = ref('');
const previewSampleText = ref('');
const previewHtml = ref('');
const previewWarnings = ref<string[]>([]);
const reviewHints = ref<string[]>([]);
const selectedBlockId = ref<string>('');
const aiForm = ref<AiGenerateForm>({
  designImageUrl: 'https://design.example.com/templates/studio-board.png',
  promptText: '生成适合 ITR 推送任务的模板编辑工作台，强调数据绑定、结构编排、关键指标和处置建议。',
  maxRound: 3
});

function resolveInitialTemplateId(): number {
  const queryValue = Number(route.query.templateId);
  if (!Number.isNaN(queryValue) && templateSeed.some((item) => item.id === queryValue)) {
    return queryValue;
  }
  return templateSeed[0]?.id ?? 0;
}

function cloneTemplate(item: TemplateItem): TemplateItem {
  const cloned = JSON.parse(JSON.stringify(item)) as TemplateItem;

  if (typeof cloned.templateDesc !== 'string') {
    cloned.templateDesc = '';
  }

  return cloned;
}

function createEmptyTemplate(): TemplateItem {
  return {
    id: 0,
    templateCode: '',
    templateName: '',
    templateDesc: '',
    templateType: 'html',
    assetCategory: null,
    editorMode: 'visual',
    datasetIds: [],
    datasetCount: 0,
    renderRule: '{\n  "layout": "hero-table-summary"\n}',
    editorSchema: '',
    status: 0,
    updateTime: '',
    blocks: [],
    htmlContent: ''
  };
}

function nowString(): string {
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(
    now.getHours()
  )}:${pad(now.getMinutes())}`;
}

function generateTemplateCode(): string {
  const nextSeq = String(templates.value.length + 1).padStart(3, '0');
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');
  return `TPL-${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}-${nextSeq}`;
}

function getDatasetsByIds(datasetIds: number[]): DatasetItem[] {
  return datasets.filter((item) => datasetIds.includes(item.id));
}

function inferBusinessDomain(template: TemplateItem): string {
  const datasetText = getDatasetsByIds(template.datasetIds)
    .map((item) => `${item.datasetName} ${item.sourceName}`)
    .join(' ');
  const text = `${template.templateName} ${datasetText}`;

  if (text.includes('生产') || text.includes('制造') || text.includes('质量')) {
    return '制造运营';
  }
  if (text.includes('售后') || text.includes('服务')) {
    return '售后服务';
  }
  if (text.includes('经营') || text.includes('分析')) {
    return '经营分析';
  }
  return '通用资产';
}

function inferDeliveryType(template: TemplateItem): string {
  const matchedTasks = tasks.filter((task) => task.templateName === template.templateName);

  if (matchedTasks.some((task) => task.taskType === 'closed_loop')) {
    return '闭环验证';
  }
  if (matchedTasks.some((task) => task.taskType === 'single_push')) {
    return '单向推送';
  }
  if (template.templateType === 'attachment') {
    return '附件分发';
  }
  if (template.templateType === 'link') {
    return '链接触达';
  }
  return '资产沉淀';
}

function buildTemplateProfile(template: TemplateItem): TemplateProfile {
  const businessDomain = inferBusinessDomain(template);
  const deliveryType = inferDeliveryType(template);
  return {
    id: template.id,
    templateName: template.templateName,
    templateCode: template.templateCode,
    businessDomain,
    deliveryType,
    summary: `${businessDomain} · ${deliveryType} · ${template.datasetIds.length} 个数据集`
  };
}

function getDatasetStatusText(status: DatasetItem['status']): string {
  if (status === 1) {
    return '启用';
  }
  if (status === 2) {
    return '停用';
  }
  return '草稿';
}

function buildDefaultSample(datasetIds: number[]): string {
  const rows = datasetIds.flatMap((datasetId) => {
    const dataset = datasets.find((item) => item.id === datasetId);
    if (!dataset) {
      return [];
    }
    return dataSourceSampleRows[dataset.sourceId] ?? [];
  });

  if (!rows.length) {
    return '{\n  "factoryName": "芜湖工厂",\n  "alarmCount": 12,\n  "reportDate": "2026-04-23"\n}';
  }

  return JSON.stringify(rows[0], null, 2);
}

function buildEditorSchema(): string {
  return JSON.stringify(
    {
      version: '1.1',
      editorMode: templateForm.value.editorMode,
      datasetIds: templateForm.value.datasetIds,
      blocks: editorBlocks.value.map((item, index) => ({
        order: index + 1,
        component: item.component,
        title: item.title,
        binding: item.binding,
        style: item.style
      }))
    },
    null,
    2
  );
}

function syncForm(template: TemplateItem): void {
  templateForm.value = cloneTemplate(template);
  editorBlocks.value = template.blocks.map((item) => ({ ...item }));
  htmlContent.value = template.htmlContent;
  previewSampleText.value = buildDefaultSample(template.datasetIds);
  previewHtml.value = '';
  previewWarnings.value = [];
  reviewHints.value = [];
  selectedBlockId.value = editorBlocks.value[0]?.id ?? '';
}

function updateRouteQuery(templateId: number): void {
  if (String(route.query.templateId ?? '') === String(templateId)) {
    return;
  }
  void router.replace({
    path: route.path,
    query: {
      ...route.query,
      templateId: String(templateId)
    }
  });
}

function loadTemplate(templateId: number): void {
  const current = templates.value.find((item) => item.id === templateId);
  if (!current) {
    return;
  }
  activeTemplateId.value = templateId;
  syncForm(current);
  updateRouteQuery(templateId);
}

function createTemplate(): void {
  activeTemplateId.value = 0;
  templateForm.value = createEmptyTemplate();
  editorBlocks.value = [
    {
      id: `block-${Date.now()}`,
      component: 'hero',
      title: '概览卡片',
      binding: '',
      style: '主标题 + 关键数值'
    }
  ];
  htmlContent.value = '';
  previewSampleText.value = buildDefaultSample([]);
  previewHtml.value = '';
  previewWarnings.value = [];
  reviewHints.value = [];
  selectedBlockId.value = editorBlocks.value[0]?.id ?? '';
  void router.replace({ path: route.path, query: {} });
}

function copyTemplate(): void {
  if (!templateForm.value.id) {
    message.warning('请先选择一个已保存模板，再执行复用。');
    return;
  }

  commitEditorState();

  const duplicated = cloneTemplate(templateForm.value);
  duplicated.id = Math.max(...templates.value.map((item) => item.id), 40000) + 1;
  duplicated.templateName = `${templateForm.value.templateName} - 副本`;
  duplicated.templateCode = generateTemplateCode();
  duplicated.status = 0;
  duplicated.updateTime = nowString();

  templates.value = [duplicated, ...templates.value];
  loadTemplate(duplicated.id);
  message.success('已复制为新的模板草稿。');
}

const templateProfiles = computed(() => templates.value.filter((item) => item.status !== 3).map(buildTemplateProfile));
const selectedDatasets = computed(() => getDatasetsByIds(templateForm.value.datasetIds));
const fieldOptions = computed(() => {
  const uniqueFields = new Map<string, { key: string; title: string; type: string; datasetName: string }>();

  selectedDatasets.value.forEach((dataset) => {
    const fieldCatalog = dataSourceFieldCatalog[dataset.sourceId] ?? [];
    fieldCatalog.forEach((field) => {
      if (!uniqueFields.has(field.key)) {
        uniqueFields.set(field.key, {
          ...field,
          datasetName: dataset.datasetName
        });
      }
    });
  });

  return Array.from(uniqueFields.values());
});

const referenceTasks = computed(() =>
  tasks.filter((task) => task.templateName === templateForm.value.templateName)
);
const runningReferenceTasks = computed(() =>
  referenceTasks.value.filter((task) => task.status === 2)
);
const selectedProfile = computed(() => buildTemplateProfile(templateForm.value));
const selectedBlock = computed(() =>
  editorBlocks.value.find((item) => item.id === selectedBlockId.value) ?? editorBlocks.value[0]
);
const previewPassed = computed(() => Boolean(previewHtml.value) && !previewWarnings.value.length);
const canPublish = computed(() => templateForm.value.status !== 1);
const canDisable = computed(() => templateForm.value.status === 1);

const summaryCards = computed(() => [
  {
    label: '结构组件',
    value: String(editorBlocks.value.length),
    desc: editorBlocks.value.length ? '当前画布已编排模板结构' : '请先添加至少一个组件'
  },
  {
    label: '绑定数据集',
    value: String(selectedDatasets.value.length),
    desc: selectedDatasets.value.length ? '数据绑定已接入编辑器' : '尚未完成数据集关联'
  },
  {
    label: '任务引用',
    value: String(referenceTasks.value.length),
    desc: referenceTasks.value.length ? '已有任务依赖当前模板' : '当前仍处于沉淀阶段'
  },
  {
    label: '预览状态',
    value: previewPassed.value ? '通过' : previewHtml.value ? '待修正' : '未执行',
    desc: previewPassed.value ? '可进入发布流程' : '请先执行预览并处理告警'
  }
]);

const lifecycleItems = computed(() => [
  {
    label: '发布门槛',
    value: previewPassed.value ? '预览通过' : '仍需校验',
    tone: previewPassed.value ? 'success' : 'warning'
  },
  {
    label: '数据集状态',
    value: selectedDatasets.value.every((item) => item.status === 1) ? '全部可用' : '存在不可用数据集',
    tone: selectedDatasets.value.every((item) => item.status === 1) ? 'success' : 'warning'
  },
  {
    label: '运行中锁定',
    value: runningReferenceTasks.value.length ? `${runningReferenceTasks.value.length} 个任务锁定` : '未锁定',
    tone: runningReferenceTasks.value.length ? 'danger' : 'success'
  }
]);

function addBlock(component: TemplateBlock['component']): void {
  const block: TemplateBlock = {
    id: `block-${Date.now()}`,
    component,
    title: `${blockPalette.find((item) => item.value === component)?.label ?? '组件'}${editorBlocks.value.length + 1}`,
    binding: fieldOptions.value[0]?.key ?? '',
    style: '默认样式'
  };
  editorBlocks.value = [...editorBlocks.value, block];
  selectedBlockId.value = block.id;
}

function moveBlock(index: number, offset: number): void {
  const targetIndex = index + offset;
  if (targetIndex < 0 || targetIndex >= editorBlocks.value.length) {
    return;
  }
  const next = [...editorBlocks.value];
  const [current] = next.splice(index, 1);
  next.splice(targetIndex, 0, current);
  editorBlocks.value = next;
}

function removeBlock(index: number): void {
  const current = editorBlocks.value[index];
  editorBlocks.value.splice(index, 1);
  if (selectedBlockId.value === current?.id) {
    selectedBlockId.value = editorBlocks.value[0]?.id ?? '';
  }
}

function bindField(fieldKey: string): void {
  const current = editorBlocks.value.find((item) => item.id === selectedBlockId.value);
  if (!current) {
    message.warning('请先选中一个组件，再绑定变量。');
    return;
  }
  current.binding = fieldKey;
}

function commitEditorState(): void {
  templateForm.value.blocks = editorBlocks.value.map((item) => ({ ...item }));
  templateForm.value.datasetCount = templateForm.value.datasetIds.length;
  templateForm.value.htmlContent = htmlContent.value;
  templateForm.value.editorSchema = buildEditorSchema();
}

function validateDraft(options?: { forPublish?: boolean }): boolean {
  commitEditorState();

  if (!templateForm.value.templateName.trim()) {
    message.error('模板名称不能为空。');
    return false;
  }
  if (!templateForm.value.templateCode.trim()) {
    templateForm.value.templateCode = generateTemplateCode();
  }
  if (!templateForm.value.datasetIds.length) {
    message.error('模板至少需要绑定一个数据集。');
    return false;
  }

  const unavailableDataset = selectedDatasets.value.find((item) => item.status !== 1);
  if (unavailableDataset) {
    message.error(`关联数据集不可用，请先处理：${unavailableDataset.datasetName}`);
    return false;
  }

  if (templateForm.value.editorMode === 'visual' && !editorBlocks.value.length) {
    message.error('可视化模式下至少需要保留一个组件。');
    return false;
  }

  if (!templateForm.value.renderRule.trim()) {
    message.error('请补充渲染规则。');
    return false;
  }

  if (options?.forPublish) {
    if (!previewHtml.value) {
      message.error('发布前请先执行一次模板预览。');
      return false;
    }
    if (previewWarnings.value.length) {
      message.error('当前模板仍存在预览告警，处理后再发布。');
      return false;
    }
  }

  return true;
}

function parsePreviewSample(): SampleRow | null {
  try {
    const payload = JSON.parse(previewSampleText.value);
    if (Array.isArray(payload)) {
      return (payload[0] ?? {}) as SampleRow;
    }
    if (payload && typeof payload === 'object') {
      return payload as SampleRow;
    }
    previewWarnings.value = ['预览样本需要是 JSON 对象或对象数组。'];
    return null;
  } catch (error) {
    previewWarnings.value = ['预览样本 JSON 解析失败，请检查格式。'];
    return null;
  }
}

function collectWarnings(sample: SampleRow | null): string[] {
  const warnings: string[] = [];

  if (!templateForm.value.datasetIds.length) {
    warnings.push('当前模板尚未绑定数据集。');
  }

  selectedDatasets.value.forEach((item) => {
    if (item.status !== 1) {
      warnings.push(`${item.datasetName} 当前状态为${getDatasetStatusText(item.status)}，不建议发布。`);
    }
  });

  const allowedFieldKeys = new Set(fieldOptions.value.map((item) => item.key));
  editorBlocks.value.forEach((block) => {
    if (!block.binding) {
      warnings.push(`组件「${block.title}」尚未绑定变量。`);
      return;
    }
    if (!allowedFieldKeys.has(block.binding)) {
      warnings.push(`组件「${block.title}」绑定字段 ${block.binding} 不在已选数据集中。`);
      return;
    }
    if (sample && !(block.binding in sample)) {
      warnings.push(`预览样本中缺少字段 ${block.binding}，组件「${block.title}」无法完整渲染。`);
    }
  });

  if (!htmlContent.value.trim()) {
    warnings.push('HTML 草稿为空，建议先走 AI 生成或人工编辑。');
  }

  return warnings;
}

function buildPreviewHtml(sample: SampleRow | null): string {
  const resolvedBlocks = editorBlocks.value
    .map((block) => {
      const field = fieldOptions.value.find((item) => item.key === block.binding);
      const fieldLabel = field ? `${field.title} (${field.key})` : block.binding || '未绑定';
      const fieldValue = sample && block.binding ? String(sample[block.binding] ?? '-') : '-';
      return `
        <li>
          <strong>${block.title}</strong>
          <span>${fieldLabel}</span>
          <em>${fieldValue}</em>
        </li>
      `;
    })
    .join('');

  const sampleEntries = sample
    ? Object.entries(sample)
        .slice(0, 6)
        .map(([key, value]) => `<span>${key}: ${String(value)}</span>`)
        .join('')
    : '<span>暂无样本数据</span>';

  return `
    <article class="render-preview-card">
      <header>
        <div>
          <p class="render-preview-eyebrow">${selectedProfile.value.businessDomain} · ${selectedProfile.value.deliveryType}</p>
          <h3>${templateForm.value.templateName || '未命名模板'}</h3>
          <p>${templateForm.value.templateCode || '待生成编码'} · ${templateForm.value.editorMode} 模式</p>
        </div>
        <span class="render-preview-status">实时预览</span>
      </header>
      <section class="render-preview-sample">${sampleEntries}</section>
      <section class="render-preview-html">
        ${htmlContent.value || '<div class="empty-html">当前还没有 HTML 草稿。</div>'}
      </section>
      <section class="render-preview-blocks">
        <h4>组件变量绑定</h4>
        <ul>${resolvedBlocks || '<li><strong>暂无组件</strong><span>请先添加组件</span><em>-</em></li>'}</ul>
      </section>
    </article>
  `;
}

function runPreview(): void {
  if (!validateDraft()) {
    return;
  }

  const sample = parsePreviewSample();
  const warnings = collectWarnings(sample);
  previewWarnings.value = warnings;
  previewHtml.value = buildPreviewHtml(sample);

  if (warnings.length) {
    message.warning(`预览完成，发现 ${warnings.length} 条待处理提示。`);
    return;
  }
  message.success('模板预览通过，可以继续发布。');
}

function saveTemplate(): void {
  if (!validateDraft()) {
    return;
  }

  templateForm.value.updateTime = nowString();
  templateForm.value.status = templateForm.value.id ? templateForm.value.status : 0;

  if (!templateForm.value.id) {
    templateForm.value.id = Math.max(...templates.value.map((item) => item.id), 40000) + 1;
    templates.value = [cloneTemplate(templateForm.value), ...templates.value];
    activeTemplateId.value = templateForm.value.id;
    message.success('模板草稿已创建。');
  } else {
    templates.value = templates.value.map((item) =>
      item.id === templateForm.value.id ? cloneTemplate(templateForm.value) : item
    );
    message.success('模板草稿已保存。');
  }

  syncForm(templateForm.value);
  updateRouteQuery(templateForm.value.id);
}

function saveEditorSchema(): void {
  if (!validateDraft()) {
    return;
  }

  if (!templateForm.value.id) {
    saveTemplate();
    return;
  }

  templateForm.value.updateTime = nowString();
  templates.value = templates.value.map((item) =>
    item.id === templateForm.value.id ? cloneTemplate(templateForm.value) : item
  );
  message.success('编辑器工作台已保存。');
}

function generateHtmlDraft(): void {
  if (!templateForm.value.templateName.trim()) {
    message.warning('请先填写模板名称，再生成 HTML 草稿。');
    return;
  }
  if (!aiForm.value.promptText.trim()) {
    message.warning('请补充页面描述。');
    return;
  }

  const metricTiles = editorBlocks.value
    .slice(0, 3)
    .map((block) => {
      const field = fieldOptions.value.find((item) => item.key === block.binding);
      return `
        <article class="ai-template-shell__metric">
          <span>${block.title}</span>
          <strong>${field?.title ?? block.binding ?? '待绑定字段'}</strong>
          <small>${block.style}</small>
        </article>
      `;
    })
    .join('');

  const blockSections = editorBlocks.value.length
    ? editorBlocks.value
        .map(
          (block) => `
            <section class="tpl-section tpl-section--${block.component}">
              <div class="tpl-section__head">
                <h3>${block.title}</h3>
                <span>${block.component}</span>
              </div>
              <p>绑定字段：${block.binding || '待绑定'}</p>
              <p>样式说明：${block.style}</p>
            </section>
          `
        )
        .join('')
    : '<section class="tpl-section"><h3>模板主体</h3><p>待补充组件内容。</p></section>';

  const datasetBadges = selectedDatasets.value.length
    ? selectedDatasets.value
        .map((item) => `<span class="ai-template-shell__dataset">${item.datasetName}</span>`)
        .join('')
    : '<span class="ai-template-shell__dataset">待绑定数据集</span>';

  htmlContent.value = `
    <section class="ai-template-shell">
      <header class="ai-template-shell__header">
        <div>
          <p class="ai-template-shell__eyebrow">${selectedProfile.value.businessDomain} · ${selectedProfile.value.deliveryType}</p>
          <h2>${templateForm.value.templateName}</h2>
          <p>${aiForm.value.promptText}</p>
        </div>
        <div class="ai-template-shell__round">第 ${aiForm.value.maxRound} 轮草稿</div>
      </header>
      <section class="ai-template-shell__datasets">${datasetBadges}</section>
      <section class="ai-template-shell__metrics">${metricTiles}</section>
      <section class="ai-template-shell__content">${blockSections}</section>
    </section>
  `.trim();

  reviewHints.value = [
    '检查信息层级是否先突出关键指标，再展开明细区。',
    '确认每个组件都绑定到已选数据集中的字段，避免运行时空值。',
    '发布前再次执行预览，核对任务引用限制和数据集可用状态。'
  ];
  message.success('AI 已生成 HTML 草稿，并回填到编辑区。');
}

function changeStatus(status: TemplateStatus): void {
  if (!templateForm.value.id) {
    message.warning('请先保存模板草稿。');
    return;
  }

  if (status === 1 && !validateDraft({ forPublish: true })) {
    return;
  }

  if (status === 2 && runningReferenceTasks.value.length) {
    message.error(`当前模板被运行中任务引用：${runningReferenceTasks.value.map((item) => item.taskName).join('、')}`);
    return;
  }

  if (status === 3 && referenceTasks.value.length) {
    message.error('当前模板仍存在任务引用，不能删除。');
    return;
  }

  templateForm.value.status = status;
  templateForm.value.updateTime = nowString();
  templates.value = templates.value.map((item) =>
    item.id === templateForm.value.id ? cloneTemplate(templateForm.value) : item
  );

  message.success(
    status === 1 ? '模板已发布启用。' : status === 2 ? '模板已停用。' : '模板已删除。'
  );

  if (status === 3) {
    const nextTemplate = templates.value.find((item) => item.status !== 3);
    if (nextTemplate) {
      loadTemplate(nextTemplate.id);
    } else {
      createTemplate();
    }
    return;
  }

  syncForm(templateForm.value);
}

function confirmDelete(): void {
  Modal.confirm({
    title: '确认删除当前模板？',
    content: '删除前会校验是否还有任务引用，删除后模板将进入逻辑删除状态。',
    okText: '确认删除',
    cancelText: '取消',
    onOk: () => changeStatus(3)
  });
}

watch(
  () => [...templateForm.value.datasetIds],
  (datasetIds) => {
    previewSampleText.value = buildDefaultSample(datasetIds);
  }
);

watch(
  () => route.query.templateId,
  (value) => {
    const templateId = Number(value);
    if (!Number.isNaN(templateId) && templateId !== activeTemplateId.value) {
      loadTemplate(templateId);
    }
  }
);

if (route.query.mode === 'create') {
  createTemplate();
} else {
  loadTemplate(activeTemplateId.value);
}
</script>

<template>
  <div class="template-studio-page">
    <section class="studio-hero glass-card">
      <div class="studio-hero__content">
        <span class="hero-eyebrow">模版任务管理 / 模板编辑器</span>
        <h2>把模板结构编排、数据绑定和实时预览放进同一个工作台</h2>
        <p>
          这里专门承接模板编辑器与模板预览能力。页面围绕“模板选择、组件编排、属性检查、AI 草稿生成、样本预览、发布校验”重新组织，避免和模板库资产页混在一起。
        </p>
      </div>

      <div class="hero-actions">
        <a-button @click="createTemplate">
          <template #icon><PlusOutlined /></template>
          新建模板
        </a-button>
        <a-button @click="copyTemplate">
          <template #icon><CopyOutlined /></template>
          复制模板
        </a-button>
        <a-button @click="saveEditorSchema">
          <template #icon><AppstoreOutlined /></template>
          保存工作台
        </a-button>
        <a-button type="primary" @click="saveTemplate">
          <template #icon><RocketOutlined /></template>
          保存模板草稿
        </a-button>
      </div>
    </section>

    <section class="summary-grid">
      <a-card
        v-for="card in summaryCards"
        :key="card.label"
        :bordered="false"
        class="glass-card summary-card"
      >
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <small>{{ card.desc }}</small>
      </a-card>
    </section>

    <section class="studio-layout">
      <aside class="studio-rail">
        <a-card :bordered="false" class="glass-card" title="模板切换">
          <div class="template-switch-list">
            <button
              v-for="profile in templateProfiles"
              :key="profile.id"
              type="button"
              class="template-switch-card"
              :class="{ 'is-active': profile.id === activeTemplateId }"
              @click="loadTemplate(profile.id)"
            >
              <div class="template-switch-card__top">
                <strong>{{ profile.templateName }}</strong>
                <StatusTag
                  :value="templates.find((item) => item.id === profile.id)?.status ?? 0"
                  type="template"
                />
              </div>
              <p>{{ profile.summary }}</p>
              <small>{{ profile.templateCode }}</small>
            </button>
          </div>
        </a-card>

        <a-card :bordered="false" class="glass-card" title="数据集与字段">
          <div class="dataset-list">
            <article v-for="item in selectedDatasets" :key="item.id" class="dataset-card">
              <div class="dataset-card__top">
                <div>
                  <strong>{{ item.datasetName }}</strong>
                  <small>{{ item.sourceName }} · {{ item.queryMode }}</small>
                </div>
                <StatusTag :value="item.status" type="dataset" />
              </div>
              <p>{{ item.previewMessage }}</p>
            </article>
            <a-empty v-if="!selectedDatasets.length" description="请先绑定数据集" />
          </div>

          <div class="field-panel">
            <div class="field-panel__header">
              <strong>字段绑定库</strong>
              <a-button size="small" @click="previewSampleText = buildDefaultSample(templateForm.datasetIds)">
                刷新样本
              </a-button>
            </div>
            <div class="field-chip-list">
              <button
                v-for="field in fieldOptions"
                :key="field.key"
                type="button"
                class="field-chip"
                @click="bindField(field.key)"
              >
                <strong>{{ field.title }}</strong>
                <span>{{ field.key }} · {{ field.datasetName }}</span>
              </button>
            </div>
          </div>
        </a-card>
      </aside>

      <div class="studio-main">
        <section class="studio-banner glass-card">
          <div class="studio-banner__title">
            <span class="studio-banner__eyebrow">当前编辑模板</span>
            <h3>{{ templateForm.templateName || '未命名模板' }}</h3>
            <p>{{ selectedProfile.summary }}</p>
          </div>
          <div class="studio-banner__meta">
            <a-tag color="blue">{{ selectedProfile.businessDomain }}</a-tag>
            <a-tag color="gold">{{ selectedProfile.deliveryType }}</a-tag>
            <StatusTag :value="templateForm.status" type="template" />
          </div>
          <div class="studio-banner__actions">
            <a-button type="primary" :disabled="!canPublish" @click="changeStatus(1)">
              <template #icon><PlayCircleOutlined /></template>
              发布启用
            </a-button>
            <a-button :disabled="!canDisable" @click="changeStatus(2)">
              <template #icon><PauseCircleOutlined /></template>
              停用模板
            </a-button>
            <a-button @click="runPreview">
              <template #icon><EyeOutlined /></template>
              执行预览
            </a-button>
          </div>
        </section>

        <a-card :bordered="false" class="glass-card" title="模板编辑工作台">
          <div class="editor-shell">
            <aside class="palette-panel">
              <div class="panel-title">组件面板</div>
              <div class="palette-actions">
                <a-button
                  v-for="item in blockPalette"
                  :key="item.value"
                  block
                  @click="addBlock(item.value)"
                >
                  新增{{ item.label }}
                </a-button>
              </div>
            </aside>

            <section class="canvas-panel">
              <div class="panel-title">画布编排</div>

              <div class="base-form-grid">
                <a-input v-model:value="templateForm.templateName" addon-before="模板名称" />
                <a-input v-model:value="templateForm.templateCode" addon-before="模板编码" />
                <a-select v-model:value="templateForm.templateType" :options="typeOptions" />
                <a-select v-model:value="templateForm.editorMode" :options="editorModeOptions" />
              </div>

              <div class="canvas-stage">
                <article
                  v-for="(block, index) in editorBlocks"
                  :key="block.id"
                  class="stage-card"
                  :class="{ 'is-selected': block.id === selectedBlockId }"
                  @click="selectedBlockId = block.id"
                >
                  <div class="stage-card__head">
                    <div>
                      <strong>{{ block.title }}</strong>
                      <small>{{ block.component }} · {{ block.binding || '待绑定字段' }}</small>
                    </div>
                    <div class="stage-card__actions">
                      <a-button size="small" @click.stop="moveBlock(index, -1)">上移</a-button>
                      <a-button size="small" @click.stop="moveBlock(index, 1)">下移</a-button>
                      <a-button size="small" danger @click.stop="removeBlock(index)">删除</a-button>
                    </div>
                  </div>
                  <p>{{ block.style }}</p>
                </article>
                <a-empty v-if="!editorBlocks.length" description="请先添加组件" />
              </div>

              <div class="rule-box">
                <div class="rule-box__head">
                  <strong>渲染规则</strong>
                  <FileTextOutlined />
                </div>
                <a-textarea v-model:value="templateForm.renderRule" :rows="5" />
              </div>
            </section>

            <aside class="inspector-panel">
              <div class="panel-title">属性检查器</div>

              <div class="inspector-card">
                <div class="inspector-card__head">
                  <strong>选中组件</strong>
                  <span>{{ selectedBlock?.component ?? '-' }}</span>
                </div>
                <a-input
                  v-if="selectedBlock"
                  v-model:value="selectedBlock.title"
                  addon-before="标题"
                />
                <a-select
                  v-if="selectedBlock"
                  v-model:value="selectedBlock.component"
                  :options="blockPalette.map((item) => ({ label: item.label, value: item.value }))"
                />
                <a-input
                  v-if="selectedBlock"
                  v-model:value="selectedBlock.binding"
                  addon-before="字段绑定"
                />
                <a-input
                  v-if="selectedBlock"
                  v-model:value="selectedBlock.style"
                  addon-before="样式说明"
                />
                <a-empty v-if="!selectedBlock" description="请选择一个组件" />
              </div>

              <div class="inspector-card">
                <div class="inspector-card__head">
                  <strong>AI 草稿生成</strong>
                  <EditOutlined />
                </div>
                <a-form layout="vertical">
                  <a-form-item label="设计图地址">
                    <a-input v-model:value="aiForm.designImageUrl" />
                  </a-form-item>
                  <a-form-item label="页面描述">
                    <a-textarea v-model:value="aiForm.promptText" :rows="4" />
                  </a-form-item>
                  <a-form-item label="生成轮次">
                    <a-input-number v-model:value="aiForm.maxRound" :min="1" :max="10" style="width: 100%" />
                  </a-form-item>
                </a-form>
                <a-button type="primary" block @click="generateHtmlDraft">AI 生成 HTML 草稿</a-button>
              </div>

              <div class="inspector-card">
                <div class="inspector-card__head">
                  <strong>发布约束</strong>
                  <FolderOpenOutlined />
                </div>
                <div class="lifecycle-list">
                  <article
                    v-for="item in lifecycleItems"
                    :key="item.label"
                    class="lifecycle-item"
                    :data-tone="item.tone"
                  >
                    <span>{{ item.label }}</span>
                    <strong>{{ item.value }}</strong>
                  </article>
                </div>
              </div>
            </aside>
          </div>

          <div class="code-panel">
            <div class="code-panel__header">
              <strong>HTML 草稿</strong>
              <span>当前内容会跟随“保存模板草稿 / 保存工作台”一起持久化</span>
            </div>
            <a-textarea v-model:value="htmlContent" :rows="12" />
          </div>
        </a-card>

        <a-card :bordered="false" class="glass-card" title="模板预览与校验">
          <div class="preview-grid">
            <div class="sample-panel">
              <div class="sample-panel__header">
                <strong>预览样本 JSON</strong>
                <a-button type="primary" @click="runPreview">
                  <template #icon><EyeOutlined /></template>
                  执行预览
                </a-button>
              </div>
              <a-textarea v-model:value="previewSampleText" :rows="14" />
            </div>
            <div class="preview-result-panel">
              <div class="preview-result-panel__header">
                <strong>渲染结果</strong>
                <span>发布前请确认字段映射、数据集状态和任务引用限制都已处理</span>
              </div>
              <div v-if="previewHtml" class="preview-render" v-html="previewHtml" />
              <a-empty v-else description="执行预览后在这里查看渲染结果" />
            </div>
          </div>

          <div class="warning-section">
            <a-alert
              v-for="warning in previewWarnings"
              :key="warning"
              type="warning"
              show-icon
              :message="warning"
            />
            <a-alert
              v-if="previewHtml && !previewWarnings.length"
              type="success"
              show-icon
              message="模板预览通过，可以进入发布流程。"
            />
          </div>

          <div v-if="reviewHints.length" class="review-hints">
            <strong>AI 审查提示</strong>
            <ul>
              <li v-for="hint in reviewHints" :key="hint">{{ hint }}</li>
            </ul>
          </div>
        </a-card>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.template-studio-page {
  --studio-ink: #13243d;
  --studio-ink-soft: #607089;
  --studio-line: #d8e2ee;
  --studio-surface: #f7fafc;
  --studio-brand: #bf5b2a;
  --studio-mint: #0e9f8f;
  --studio-ocean: #1764ff;
  --studio-danger: #d14343;

  display: flex;
  flex-direction: column;
  gap: 20px;
}

.studio-hero {
  padding: 28px;
  background:
    radial-gradient(circle at top right, rgba(23, 100, 255, 0.14), transparent 24%),
    radial-gradient(circle at left center, rgba(191, 91, 42, 0.16), transparent 30%),
    linear-gradient(135deg, #fff8f0 0%, #eef4ff 52%, #effbf7 100%);
}

.hero-eyebrow,
.studio-banner__eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.78);
  color: #8a4520;
  font-size: 12px;
  letter-spacing: 0.06em;
}

.studio-hero h2,
.studio-banner h3 {
  margin: 14px 0 10px;
  color: var(--studio-ink);
}

.studio-hero h2 {
  max-width: 760px;
  font-size: 34px;
  line-height: 1.2;
}

.studio-hero p,
.summary-card small,
.template-switch-card p,
.dataset-card p,
.stage-card p,
.preview-result-panel__header span,
.code-panel__header span {
  margin: 0;
  color: var(--studio-ink-soft);
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.summary-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.summary-card span,
.template-switch-card small,
.dataset-card__top small,
.field-chip span,
.stage-card small,
.lifecycle-item span {
  color: #74839a;
  font-size: 12px;
}

.summary-card strong {
  color: var(--studio-ink);
  font-size: 28px;
}

.studio-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.studio-rail {
  position: sticky;
  top: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.template-switch-list,
.dataset-list,
.field-chip-list,
.warning-section,
.lifecycle-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.template-switch-card,
.dataset-card,
.inspector-card,
.lifecycle-item,
.stage-card,
.rule-box {
  padding: 14px 16px;
  border: 1px solid var(--studio-line);
  border-radius: 18px;
  background: #fbfdff;
}

.template-switch-card {
  text-align: left;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.template-switch-card:hover {
  transform: translateY(-1px);
  border-color: rgba(23, 100, 255, 0.28);
}

.template-switch-card.is-active {
  border-color: rgba(191, 91, 42, 0.42);
  box-shadow: inset 0 0 0 1px rgba(191, 91, 42, 0.1);
  background: linear-gradient(135deg, #fff9f3, #f7fbff);
}

.template-switch-card__top,
.dataset-card__top,
.field-panel__header,
.sample-panel__header,
.preview-result-panel__header,
.code-panel__header,
.stage-card__head,
.rule-box__head,
.inspector-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.field-panel {
  margin-top: 16px;
}

.field-chip {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 14px;
  border: 1px solid var(--studio-line);
  border-radius: 16px;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.studio-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.studio-banner {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto auto;
  gap: 18px;
  padding: 24px;
  background:
    linear-gradient(135deg, rgba(255, 250, 245, 0.92), rgba(244, 249, 255, 0.92)),
    #fff;
}

.studio-banner__title h3 {
  font-size: 30px;
}

.studio-banner__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.studio-banner__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: flex-start;
  justify-content: flex-end;
}

.editor-shell {
  display: grid;
  grid-template-columns: 170px minmax(0, 1fr) 320px;
  gap: 16px;
}

.palette-panel,
.canvas-panel,
.inspector-panel,
.sample-panel,
.preview-result-panel {
  padding: 18px;
  border-radius: 22px;
  background: var(--studio-surface);
}

.panel-title {
  margin-bottom: 12px;
  color: var(--studio-ink);
  font-weight: 700;
}

.palette-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.base-form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.canvas-stage {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 340px;
  padding: 18px;
  border-radius: 22px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(247, 250, 252, 0.95)),
    #fff;
  border: 1px dashed rgba(23, 100, 255, 0.24);
}

.stage-card {
  cursor: pointer;
}

.stage-card.is-selected {
  border-color: rgba(23, 100, 255, 0.4);
  box-shadow: 0 0 0 1px rgba(23, 100, 255, 0.12);
  background: linear-gradient(135deg, #fff9f3, #f5f9ff);
}

.stage-card__actions {
  display: flex;
  gap: 8px;
}

.stage-card__head {
  align-items: flex-start;
}

.stage-card p {
  margin-top: 10px;
}

.rule-box {
  margin-top: 16px;
}

.rule-box__head {
  margin-bottom: 10px;
}

.inspector-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.inspector-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.inspector-card__head span {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(23, 100, 255, 0.08);
  color: var(--studio-ocean);
  font-size: 12px;
}

.lifecycle-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.lifecycle-item strong {
  color: var(--studio-ink);
  font-size: 15px;
}

.lifecycle-item[data-tone='success'] {
  border-color: rgba(14, 159, 143, 0.26);
  background: rgba(14, 159, 143, 0.05);
}

.lifecycle-item[data-tone='warning'] {
  border-color: rgba(191, 91, 42, 0.26);
  background: rgba(191, 91, 42, 0.05);
}

.lifecycle-item[data-tone='danger'] {
  border-color: rgba(209, 67, 67, 0.26);
  background: rgba(209, 67, 67, 0.05);
}

.code-panel {
  margin-top: 18px;
}

.code-panel__header {
  margin-bottom: 10px;
}

.preview-grid {
  display: grid;
  grid-template-columns: minmax(320px, 0.8fr) minmax(0, 1.2fr);
  gap: 20px;
  margin-bottom: 16px;
}

.preview-render {
  min-height: 420px;
  padding: 18px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fff, #f7fbff);
}

.review-hints {
  padding: 16px 18px;
  border-radius: 18px;
  background: #f8fbff;
  color: #596b80;
}

.review-hints ul {
  margin: 8px 0 0;
  padding-left: 18px;
}

:deep(.render-preview-card) {
  display: flex;
  flex-direction: column;
  gap: 16px;
  color: var(--studio-ink);
}

:deep(.render-preview-card header) {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

:deep(.render-preview-eyebrow) {
  margin: 0 0 8px;
  color: var(--studio-brand);
  font-size: 12px;
  letter-spacing: 0.05em;
}

:deep(.render-preview-card h3) {
  margin: 0 0 6px;
}

:deep(.render-preview-card p) {
  margin: 0;
  color: #64748b;
}

:deep(.render-preview-status) {
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(23, 100, 255, 0.12);
  color: var(--studio-ocean);
  font-size: 12px;
}

:deep(.render-preview-sample) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

:deep(.render-preview-sample span) {
  padding: 6px 10px;
  border-radius: 999px;
  background: #edf4ff;
  color: #3d5875;
  font-size: 12px;
}

:deep(.render-preview-html) {
  padding: 16px;
  border: 1px solid var(--studio-line);
  border-radius: 16px;
  background: #fff;
}

:deep(.render-preview-blocks h4) {
  margin: 0 0 10px;
}

:deep(.render-preview-blocks ul) {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 0;
  margin: 0;
  list-style: none;
}

:deep(.render-preview-blocks li) {
  display: grid;
  grid-template-columns: 160px minmax(0, 1fr) 120px;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #dde7f1;
}

:deep(.render-preview-blocks em) {
  color: var(--studio-mint);
  font-style: normal;
  text-align: right;
}

:deep(.ai-template-shell) {
  display: flex;
  flex-direction: column;
  gap: 16px;
  color: var(--studio-ink);
}

:deep(.ai-template-shell__header) {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 18px;
  border-radius: 20px;
  background: linear-gradient(135deg, #0f2744, #154f7c);
  color: #fff;
}

:deep(.ai-template-shell__eyebrow) {
  margin: 0 0 8px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
  letter-spacing: 0.06em;
}

:deep(.ai-template-shell__header h2) {
  margin: 0 0 6px;
  color: #fff;
}

:deep(.ai-template-shell__header p) {
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
}

:deep(.ai-template-shell__round) {
  align-self: flex-start;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  font-size: 12px;
}

:deep(.ai-template-shell__datasets) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

:deep(.ai-template-shell__dataset) {
  padding: 8px 12px;
  border-radius: 999px;
  background: #f3f7fb;
  color: #47607e;
  font-size: 12px;
}

:deep(.ai-template-shell__metrics) {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

:deep(.ai-template-shell__metric) {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fff8f1, #fff);
  border: 1px solid rgba(191, 91, 42, 0.14);
}

:deep(.ai-template-shell__metric span) {
  color: #7a614f;
  font-size: 12px;
}

:deep(.ai-template-shell__metric strong) {
  display: block;
  margin: 8px 0 6px;
  font-size: 18px;
}

:deep(.ai-template-shell__metric small) {
  color: #7c8ba0;
}

:deep(.ai-template-shell__content) {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

:deep(.tpl-section) {
  padding: 16px;
  border-radius: 18px;
  background: #fff;
  border: 1px solid var(--studio-line);
}

:deep(.tpl-section__head) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

:deep(.tpl-section__head h3) {
  margin: 0;
}

:deep(.tpl-section__head span) {
  padding: 4px 10px;
  border-radius: 999px;
  background: #eef4ff;
  color: #3a5a82;
  font-size: 12px;
}

:deep(.tpl-section p) {
  margin: 10px 0 0;
  color: #617286;
}

@media (max-width: 1680px) {
  .studio-banner {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1480px) {
  .studio-layout,
  .editor-shell,
  .preview-grid {
    grid-template-columns: 1fr;
  }

  .studio-rail {
    position: static;
  }
}

@media (max-width: 1180px) {
  .summary-grid,
  .base-form-grid,
  :deep(.ai-template-shell__metrics),
  :deep(.ai-template-shell__content) {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .studio-hero h2 {
    font-size: 28px;
  }

  .hero-actions,
  .studio-banner__actions {
    flex-direction: column;
    align-items: stretch;
  }

  :deep(.render-preview-blocks li) {
    grid-template-columns: 1fr;
  }
}
</style>
