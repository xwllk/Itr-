<script setup lang="ts">
import {
  AlignCenterOutlined,
  AlignLeftOutlined,
  AlignRightOutlined,
  BoldOutlined,
  BorderlessTableOutlined,
  CodeOutlined,
  CopyOutlined,
  DatabaseOutlined,
  DeleteOutlined,
  DownloadOutlined,
  EditOutlined,
  EyeOutlined,
  FolderOpenOutlined,
  ItalicOutlined,
  LinkOutlined,
  OrderedListOutlined,
  PauseCircleOutlined,
  PictureOutlined,
  PlayCircleOutlined,
  PlusOutlined,
  RocketOutlined,
  UnorderedListOutlined
} from '@ant-design/icons-vue';
import { computed, nextTick, ref, type Component } from 'vue';
import { message, Modal } from 'ant-design-vue';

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
  TemplateItem,
  TemplateStatus
} from '@/types';

interface FilterState {
  keyword: string;
  status?: TemplateStatus;
}

interface TemplateProfile {
  id: number;
  templateName: string;
  templateCode: string;
  businessDomain: string;
  deliveryType: string;
  datasetNames: string[];
  sourceNames: string[];
  referenceTaskCount: number;
  runningTaskCount: number;
  summary: string;
}

interface EditorFieldOption {
  key: string;
  title: string;
  type: string;
  datasetName: string;
}

interface CapabilityCard {
  title: string;
  desc: string;
  icon: Component;
}

interface AiAssistForm {
  designImageUrl: string;
  promptText: string;
  maxRound: number;
}

const capabilityCards: CapabilityCard[] = [
  {
    title: '设计 demo 输出',
    desc: '按产品经理提供的设计图与描述生成 HTML 草稿，并允许继续人工调整。',
    icon: FolderOpenOutlined
  },
  {
    title: '数据自动绑定',
    desc: '从已关联数据集中提取字段，组件可直接绑定变量并保存到编辑器配置。',
    icon: DatabaseOutlined
  },
  {
    title: '加载数据转图片',
    desc: '先执行样本预览，再生成图片快照任务，便于飞书、邮件或门户场景复用。',
    icon: PictureOutlined
  },
  {
    title: 'AI + 人工干预',
    desc: 'AI 只做草稿和绑定建议，最终结构、样式、变量都保留人工可编辑入口。',
    icon: RocketOutlined
  }
];

const statusOptions = [
  { label: '草稿', value: 0 },
  { label: '已启用', value: 1 },
  { label: '已停用', value: 2 },
  { label: '已删除', value: 3 }
];

const filters = ref<FilterState>({
  keyword: ''
});

const templates = ref(templateSeed.map((item) => cloneTemplate(item)));
const activeTemplateId = ref<number>(templates.value[0]?.id ?? 0);
const selectedLibraryKey = ref<string>('all');
const editorOpen = ref(false);
const editorMode = ref<'create' | 'edit' | 'copy'>('create');
const editorForm = ref<TemplateItem>(createEmptyTemplate());
const editorRichTextRef = ref<HTMLElement | null>(null);
const editorPreviewRenderRef = ref<HTMLElement | null>(null);
const editorPreviewSampleText = ref('');
const editorPreviewHtml = ref('');
const editorPreviewWarnings = ref<string[]>([]);
const editorReviewHints = ref<string[]>([]);
const editorImageSnapshotReady = ref(false);
const aiAssistForm = ref<AiAssistForm>({
  designImageUrl: 'https://design.example.com/itr/template-demo.png',
  promptText: '生成适合 ITR 推送任务的模板页面，突出关键指标、异常明细和处置建议。',
  maxRound: 3
});

function cloneTemplate(item: TemplateItem): TemplateItem {
  return JSON.parse(JSON.stringify(item)) as TemplateItem;
}

function createEmptyTemplate(): TemplateItem {
  return {
    id: 0,
    templateCode: generateTemplateCode(),
    templateName: '',
    templateType: 'rich_text',
    editorMode: 'mixed',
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

function buildEditorSchema(template: TemplateItem): string {
  const bindings = extractTemplateBindings(template.htmlContent);

  return JSON.stringify(
    {
      version: '1.1',
      editorMode: template.editorMode,
      datasetIds: template.datasetIds,
      output: {
        html: Boolean(template.htmlContent.trim()),
        richText: true,
        supportsAllTemplateTypes: true,
        supportsAllEditorModes: true,
        imageSnapshot: editorImageSnapshotReady.value
      },
      bindings,
      blocks: template.blocks.map((item, index) => ({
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

function resetEditorRuntime(template: TemplateItem): void {
  editorPreviewSampleText.value = buildDefaultSample(template.datasetIds);
  editorPreviewHtml.value = '';
  editorPreviewWarnings.value = [];
  editorReviewHints.value = [];
  editorImageSnapshotReady.value = false;
  void nextTick(() => syncRichTextEditor());
}

function commitEditorForm(): void {
  syncRichTextContent();
  editorForm.value.templateType = 'rich_text';
  editorForm.value.editorMode = 'mixed';
  editorForm.value.datasetCount = editorForm.value.datasetIds.length;
  editorForm.value.editorSchema = buildEditorSchema(editorForm.value);
}

function syncRichTextEditor(): void {
  if (editorRichTextRef.value) {
    editorRichTextRef.value.innerHTML = editorForm.value.htmlContent;
  }
}

function syncRichTextContent(): void {
  if (editorRichTextRef.value) {
    editorForm.value.htmlContent = editorRichTextRef.value.innerHTML;
  }
}

function applyRichTextCommand(command: string, value?: string): void {
  editorRichTextRef.value?.focus();
  document.execCommand(command, false, value);
  syncRichTextContent();
}

function applyBlockFormat(value: string): void {
  applyRichTextCommand('formatBlock', value);
}

function insertRichTextLink(): void {
  const url = 'https://portal.example.com/todo/detail';
  applyRichTextCommand('createLink', url);
}

function insertRichTextTable(): void {
  applyRichTextCommand(
    'insertHTML',
    '<table class="rich-template-table"><thead><tr><th>指标</th><th>当前值</th><th>处置建议</th></tr></thead><tbody><tr><td>{{metricName}}</td><td>{{metricValue}}</td><td>{{actionAdvice}}</td></tr></tbody></table>'
  );
}

function insertImagePlaceholder(): void {
  applyRichTextCommand(
    'insertHTML',
    '<figure class="rich-template-image"><div>图片快照区域</div><figcaption>预览通过后可生成模板图片快照</figcaption></figure>'
  );
}

function applyHtmlSourceToEditor(): void {
  syncRichTextEditor();
  message.success('HTML 已回填到模板编辑器。');
}

function extractTemplateBindings(htmlContent: string): string[] {
  const bindings = new Set<string>();
  const mustacheReg = /\{\{\s*([\w.-]+)\s*\}\}/g;
  let matched = mustacheReg.exec(htmlContent);

  while (matched) {
    bindings.add(matched[1]);
    matched = mustacheReg.exec(htmlContent);
  }

  editorFieldOptions.value.forEach((field) => {
    if (htmlContent.includes(`data-field="${field.key}"`)) {
      bindings.add(field.key);
    }
  });

  return Array.from(bindings);
}

function createBindingBlock(fieldKey: string): void {
  if (editorForm.value.blocks.some((block) => block.binding === fieldKey)) {
    return;
  }

  const field = editorFieldOptions.value.find((item) => item.key === fieldKey);
  editorForm.value.blocks = [
    ...editorForm.value.blocks,
    {
      id: `binding-${Date.now()}-${fieldKey}`,
      component: 'text',
      title: field?.title ?? fieldKey,
      binding: fieldKey,
      style: '富文本变量绑定'
    }
  ];
}

function parseSampleText(sampleText: string): SampleRow | null {
  try {
    const payload = JSON.parse(sampleText);
    if (Array.isArray(payload)) {
      return (payload[0] ?? {}) as SampleRow;
    }
    if (payload && typeof payload === 'object') {
      return payload as SampleRow;
    }
    return null;
  } catch {
    return null;
  }
}

function parsePreviewSample(): SampleRow | null {
  const sample = parseSampleText(editorPreviewSampleText.value);

  if (sample) {
    return sample;
  }

  try {
    JSON.parse(editorPreviewSampleText.value);
    editorPreviewWarnings.value = ['预览样本需要是 JSON 对象或对象数组。'];
  } catch {
    editorPreviewWarnings.value = ['预览样本 JSON 解析失败，请检查格式。'];
  }

  return null;
}

function getTemplateFieldOptions(datasetIds: number[]): EditorFieldOption[] {
  const uniqueFields = new Map<string, EditorFieldOption>();

  getDatasetsByIds(datasetIds).forEach((dataset) => {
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
}

function collectEditorWarnings(sample: SampleRow | null): string[] {
  const warnings: string[] = [];

  if (!editorForm.value.datasetIds.length) {
    warnings.push('当前模板尚未绑定数据集。');
  }

  editorSelectedDatasets.value.forEach((item) => {
    if (item.status !== 1) {
      warnings.push(`${item.datasetName} 当前状态为${getDatasetStatusText(item.status)}，不建议发布。`);
    }
  });

  if (!editorForm.value.htmlContent.trim()) {
    warnings.push('模板内容为空，请先粘贴 HTML 或使用 AI 生成。');
    return warnings;
  }

  const allowedFieldKeys = new Set(editorFieldOptions.value.map((item) => item.key));
  const bindingKeys = extractTemplateBindings(editorForm.value.htmlContent);

  if (!bindingKeys.length) {
    warnings.push('模板内容尚未绑定数据字段，请从字段绑定库插入变量。');
  }

  bindingKeys.forEach((fieldKey) => {
    if (!allowedFieldKeys.has(fieldKey)) {
      warnings.push(`绑定字段 ${fieldKey} 不在已选数据集中。`);
      return;
    }
    if (sample && !(fieldKey in sample)) {
      warnings.push(`预览样本中缺少字段 ${fieldKey}，模板无法完整渲染。`);
    }
  });

  const unboundFields = editorForm.value.htmlContent.match(/\{\{\s*[\w.-]+\s*\}\}/g) ?? [];
  if (unboundFields.length > bindingKeys.length) {
    warnings.push('模板中存在无法识别的变量占位，请检查变量格式。');
  }

  return warnings;
}

function buildEditorPreviewHtml(sample: SampleRow | null): string {
  const resolvedHtml = editorForm.value.htmlContent.replace(
    /\{\{\s*([\w.-]+)\s*\}\}/g,
    (_, fieldKey: string) => String(sample?.[fieldKey] ?? `{{${fieldKey}}}`)
  );
  const sampleEntries = sample
    ? Object.entries(sample)
        .slice(0, 8)
        .map(([key, value]) => `<span>${key}: ${String(value)}</span>`)
        .join('')
    : '<span>暂无样本数据</span>';

  const bindingItems = extractTemplateBindings(editorForm.value.htmlContent)
    .map((fieldKey) => {
      const field = editorFieldOptions.value.find((item) => item.key === fieldKey);
      const fieldLabel = field ? `${field.title} (${field.key})` : fieldKey;
      const fieldValue = sample ? String(sample[fieldKey] ?? '-') : '-';

      return `
        <li>
          <strong>${fieldLabel}</strong>
          <span>基础数据绑定</span>
          <em>${fieldValue}</em>
        </li>
      `;
    })
    .join('');

  return `
    <article class="modal-render-card">
      <header>
        <div>
          <p>${inferBusinessDomain(editorForm.value)} · ${inferDeliveryType(editorForm.value)}</p>
          <h3>${editorForm.value.templateName || '未命名模板'}</h3>
          <span>${editorForm.value.templateCode || '待生成编码'} · 富文本全模式</span>
        </div>
        <strong>样本预览</strong>
      </header>
      <section class="modal-render-card__sample">${sampleEntries}</section>
      <section class="modal-render-card__content">
        ${resolvedHtml || '<div class="empty-html">当前还没有 HTML 草稿。</div>'}
      </section>
      <section class="modal-render-card__blocks">
        <h4>数据字段绑定</h4>
        <ul>${bindingItems || '<li><strong>暂无绑定</strong><span>请在模板编辑页插入变量</span><em>-</em></li>'}</ul>
      </section>
    </article>
  `;
}

function buildTemplatePreviewHtml(
  template: TemplateItem,
  sample: SampleRow | null,
  fieldOptions: EditorFieldOption[]
): string {
  const resolvedHtml = template.htmlContent.replace(
    /\{\{\s*([\w.-]+)\s*\}\}/g,
    (_, fieldKey: string) => String(sample?.[fieldKey] ?? `{{${fieldKey}}}`)
  );
  const sampleEntries = sample
    ? Object.entries(sample)
        .slice(0, 6)
        .map(([key, value]) => `<span>${key}: ${String(value)}</span>`)
        .join('')
    : '<span>暂无样本数据</span>';
  const bindingItems = extractTemplateBindings(template.htmlContent)
    .map((fieldKey) => {
      const field = fieldOptions.find((item) => item.key === fieldKey);
      const fieldLabel = field ? `${field.title} (${field.key})` : fieldKey;
      const fieldValue = sample ? String(sample[fieldKey] ?? '-') : '-';

      return `
        <li>
          <strong>${fieldLabel}</strong>
          <span>${field?.datasetName ?? '模板变量'}</span>
          <em>${fieldValue}</em>
        </li>
      `;
    })
    .join('');

  return `
    <article class="modal-render-card">
      <header>
        <div>
          <p>${inferBusinessDomain(template)} · ${inferDeliveryType(template)}</p>
          <h3>${template.templateName || '未命名模板'}</h3>
          <span>${template.templateCode || '待生成编码'} · 模板样本预览</span>
        </div>
        <strong>模板预览</strong>
      </header>
      <section class="modal-render-card__sample">${sampleEntries}</section>
      <section class="modal-render-card__content">
        ${resolvedHtml || '<div class="empty-html">当前模板还没有可预览的 HTML 内容。</div>'}
      </section>
      <section class="modal-render-card__blocks">
        <h4>字段绑定摘要</h4>
        <ul>${bindingItems || '<li><strong>暂无绑定</strong><span>当前模板未配置变量占位</span><em>-</em></li>'}</ul>
      </section>
    </article>
  `;
}

function inferBusinessDomain(template: TemplateItem): string {
  const text = [
    template.templateName,
    ...getDatasetsByIds(template.datasetIds).map((item) => `${item.datasetName} ${item.sourceName}`)
  ].join(' ');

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
  const linkedDatasets = getDatasetsByIds(template.datasetIds);
  const matchedTasks = tasks.filter((task) => task.templateName === template.templateName);
  const businessDomain = inferBusinessDomain(template);
  const deliveryType = inferDeliveryType(template);

  return {
    id: template.id,
    templateName: template.templateName,
    templateCode: template.templateCode,
    businessDomain,
    deliveryType,
    datasetNames: linkedDatasets.map((item) => item.datasetName),
    sourceNames: linkedDatasets.map((item) => item.sourceName),
    referenceTaskCount: matchedTasks.length,
    runningTaskCount: matchedTasks.filter((task) => task.status === 2).length,
    summary: `${businessDomain} · ${deliveryType} · ${linkedDatasets.length} 个数据集`
  };
}

const libraryProfiles = computed(() => {
  return templates.value
    .filter((item) => {
      const keyword = filters.value.keyword.trim().toLowerCase();
      const profile = buildTemplateProfile(item);

      if (filters.value.status === undefined && item.status === 3) {
        return false;
      }
      if (filters.value.status !== undefined && item.status !== filters.value.status) {
        return false;
      }
      if (keyword) {
        const searchText = [
          item.templateName,
          item.templateCode,
          profile.businessDomain,
          profile.deliveryType,
          profile.datasetNames.join(' '),
          profile.sourceNames.join(' ')
        ]
          .join(' ')
          .toLowerCase();

        if (!searchText.includes(keyword)) {
          return false;
        }
      }
      return true;
    })
    .map((item) => buildTemplateProfile(item));
});

const activeTemplate = computed(
  () => templates.value.find((item) => item.id === activeTemplateId.value) ?? templates.value[0]
);

const activeProfile = computed(() => buildTemplateProfile(activeTemplate.value));
const selectedDatasets = computed(() => getDatasetsByIds(activeTemplate.value.datasetIds));
const activeTemplateFieldOptions = computed(() => getTemplateFieldOptions(activeTemplate.value.datasetIds));
const activeTemplatePreviewSample = computed(() =>
  parseSampleText(buildDefaultSample(activeTemplate.value.datasetIds))
);
const activeTemplatePreviewHtml = computed(() =>
  buildTemplatePreviewHtml(activeTemplate.value, activeTemplatePreviewSample.value, activeTemplateFieldOptions.value)
);
const datasetOptions = computed(() =>
  datasets.map((item) => ({
    label: `${item.datasetName} / ${item.sourceName}`,
    value: item.id
  }))
);
const editorSelectedDatasets = computed(() => getDatasetsByIds(editorForm.value.datasetIds));
const editorFieldOptions = computed<EditorFieldOption[]>(() => getTemplateFieldOptions(editorForm.value.datasetIds));
const editorPreviewPassed = computed(
  () => Boolean(editorPreviewHtml.value) && !editorPreviewWarnings.value.length
);
const referenceTasks = computed(() =>
  tasks.filter((task) => task.templateName === activeTemplate.value.templateName)
);
const runningReferenceTasks = computed(() =>
  referenceTasks.value.filter((task) => task.status === 2)
);
const actionVisibility = computed(() => {
  const status = activeTemplate.value.status;

  return {
    canEdit: status === 2,
    canReuse: status === 0 || status === 1 || status === 2 || status === 3,
    canEnable: status === 0 || status === 2,
    canDisable: status === 1,
    canDelete: status === 0 || status === 2
  };
});

const summaryCards = computed(() => {
  const allTemplates = templates.value.filter((item) => item.status !== 3);
  const enabledCount = allTemplates.filter((item) => item.status === 1).length;
  const historyCount = allTemplates.filter((item) =>
    tasks.some((task) => task.templateName === item.templateName)
  ).length;

  return [
    { label: '模板资产数', value: String(allTemplates.length), desc: '纳入模板库的全部模板' },
    { label: '可直接复用', value: String(enabledCount), desc: '启用后可供任务直接关联' },
    { label: '代表模板', value: String(historyCount), desc: '已在历史任务中验证过' }
  ];
});
const editorTitle = computed(() => {
  if (editorMode.value === 'edit') {
    return '编辑模板内容';
  }
  if (editorMode.value === 'copy') {
    return '复用模板';
  }
  return '新增模板';
});
const editorDrawerWidth = 'min(92vw, 1240px)';

function getProfilesByScope(key: string): TemplateProfile[] {
  if (key === 'all' || key.startsWith('template:all:')) {
    return libraryProfiles.value;
  }

  if (key.startsWith('domain:')) {
    const domain = key.slice('domain:'.length);
    return libraryProfiles.value.filter((item) => item.businessDomain === domain);
  }

  if (key.startsWith('template:domain:')) {
    const [, , domain] = key.split(':');
    return libraryProfiles.value.filter((item) => item.businessDomain === domain);
  }

  if (key.startsWith('delivery:')) {
    const delivery = key.slice('delivery:'.length);
    return libraryProfiles.value.filter((item) => item.deliveryType === delivery);
  }

  if (key.startsWith('template:delivery:')) {
    const [, , delivery] = key.split(':');
    return libraryProfiles.value.filter((item) => item.deliveryType === delivery);
  }

  if (key.startsWith('template:')) {
    const templateId = Number(key.split(':').pop());
    return libraryProfiles.value.filter((item) => item.id === templateId);
  }

  return libraryProfiles.value;
}

const libraryTreeData = computed(() => {
  const domainNodes = Array.from(new Set(libraryProfiles.value.map((item) => item.businessDomain))).map(
    (domain) => {
      const scoped = libraryProfiles.value.filter((item) => item.businessDomain === domain);
      return {
        title: `${domain} (${scoped.length})`,
        key: `domain:${domain}`,
        children: scoped.map((item) => ({
          title: item.templateName,
          key: `template:domain:${domain}:${item.id}`,
          isLeaf: true
        }))
      };
    }
  );

  const deliveryNodes = Array.from(new Set(libraryProfiles.value.map((item) => item.deliveryType))).map(
    (delivery) => {
      const scoped = libraryProfiles.value.filter((item) => item.deliveryType === delivery);
      return {
        title: `${delivery} (${scoped.length})`,
        key: `delivery:${delivery}`,
        children: scoped.map((item) => ({
          title: item.templateName,
          key: `template:delivery:${delivery}:${item.id}`,
          isLeaf: true
        }))
      };
    }
  );

  return [
    {
      title: `全部模板 (${libraryProfiles.value.length})`,
      key: 'all',
      children: libraryProfiles.value.map((item) => ({
        title: `${item.templateName} · ${item.templateCode}`,
        key: `template:all:${item.id}`,
        isLeaf: true
      }))
    },
    {
      title: '按业务域分类',
      key: 'group-domain',
      selectable: false,
      children: domainNodes
    },
    // {
    //   title: '按推送类型分类',
    //   key: 'group-delivery',
    //   selectable: false,
    //   children: deliveryNodes
    // }
  ];
});

function loadTemplate(templateId: number): void {
  if (!templates.value.some((item) => item.id === templateId)) {
    return;
  }
  activeTemplateId.value = templateId;
}

function handleLibrarySelect(selectedKeys: Array<string | number>): void {
  const rawKey = selectedKeys[0];
  if (rawKey === undefined) {
    return;
  }

  const key = String(rawKey);
  selectedLibraryKey.value = key;

  const templateId = Number(key.split(':').pop());
  if (key.startsWith('template:') && !Number.isNaN(templateId)) {
    loadTemplate(templateId);
    return;
  }

  const next = getProfilesByScope(key)[0];
  if (next) {
    loadTemplate(next.id);
  }
}

function resetFilters(): void {
  filters.value = {
    keyword: ''
  };
  selectedLibraryKey.value = 'all';
}

function createTemplate(): void {
  editorMode.value = 'create';
  editorForm.value = createEmptyTemplate();
  editorForm.value.blocks = [];
  editorForm.value.templateType = 'rich_text';
  editorForm.value.editorMode = 'mixed';
  resetEditorRuntime(editorForm.value);
  editorOpen.value = true;
}

function editTemplate(): void {
  editorMode.value = 'edit';
  editorForm.value = cloneTemplate(activeTemplate.value);
  editorForm.value.templateType = 'rich_text';
  editorForm.value.editorMode = 'mixed';
  resetEditorRuntime(editorForm.value);
  editorOpen.value = true;
}

function duplicateTemplate(): void {
  const current = activeTemplate.value;
  const duplicated = cloneTemplate(current);
  duplicated.id = 0;
  duplicated.templateName = `${current.templateName} - 副本`;
  duplicated.templateCode = generateTemplateCode();
  duplicated.templateType = 'rich_text';
  duplicated.editorMode = 'mixed';
  duplicated.status = 0;
  duplicated.updateTime = '';
  editorMode.value = 'copy';
  editorForm.value = duplicated;
  resetEditorRuntime(editorForm.value);
  editorOpen.value = true;
}

function refreshEditorSample(): void {
  editorPreviewSampleText.value = buildDefaultSample(editorForm.value.datasetIds);

  const firstField = editorFieldOptions.value[0]?.key ?? '';
  if (!firstField) {
    return;
  }

  editorForm.value.blocks = editorForm.value.blocks.map((block) =>
    block.binding
      ? block
      : {
          ...block,
          binding: firstField
        }
  );
}

function bindEditorField(fieldKey: string): void {
  const field = editorFieldOptions.value.find((item) => item.key === fieldKey);
  const label = field?.title ?? fieldKey;
  applyRichTextCommand(
    'insertHTML',
    `<span class="template-variable" data-field="${fieldKey}">{{${fieldKey}}}</span>`
  );
  createBindingBlock(fieldKey);
  message.success(`已插入字段变量：${label}`);
}

function generateEditorHtmlDraft(): void {
  syncRichTextContent();

  if (!editorForm.value.templateName.trim()) {
    message.warning('请先填写模板名称，再生成 HTML 草稿。');
    return;
  }
  if (!aiAssistForm.value.promptText.trim()) {
    message.warning('请补充页面描述。');
    return;
  }

  const datasetBadges = editorSelectedDatasets.value.length
    ? editorSelectedDatasets.value
        .map((item) => `<span class="ai-modal-template__dataset">${item.datasetName}</span>`)
        .join('')
    : '<span class="ai-modal-template__dataset">待绑定数据集</span>';
  const metricBlocks = editorForm.value.blocks
    .slice(0, 3)
    .map((block) => {
      const field = editorFieldOptions.value.find((item) => item.key === block.binding);
      return `
        <article>
          <span>${block.title}</span>
          <strong>${field?.title ?? block.binding ?? '待绑定字段'}</strong>
          <small>${block.style}</small>
        </article>
      `;
    })
    .join('');
  const blockSections = editorForm.value.blocks
    .map(
      (block) => `
        <section class="ai-modal-template__section">
          <div>
            <h3>${block.title}</h3>
            <span>${block.component}</span>
          </div>
          <p>绑定字段：${block.binding || '待绑定'}</p>
          <p>样式说明：${block.style}</p>
        </section>
      `
    )
    .join('');

  editorForm.value.htmlContent = `
    <section class="ai-modal-template">
      <header>
        <p>${inferBusinessDomain(editorForm.value)} · ${inferDeliveryType(editorForm.value)}</p>
        <h2>${editorForm.value.templateName}</h2>
        <span>第 ${aiAssistForm.value.maxRound} 轮 AI 草稿</span>
      </header>
      <section class="ai-modal-template__intro">${aiAssistForm.value.promptText}</section>
      <section class="ai-modal-template__datasets">${datasetBadges}</section>
      <section class="ai-modal-template__metrics">${metricBlocks}</section>
      <section class="ai-modal-template__content">${blockSections}</section>
    </section>
  `.trim();
  void nextTick(() => syncRichTextEditor());

  editorReviewHints.value = [
    '核对 AI 草稿是否贴合产品设计 demo 的信息层级。',
    '检查每个组件绑定字段是否来自已关联且启用的数据集。',
    '保存或发布前执行预览，确认样本数据渲染无缺失。'
  ];
  message.success('AI 已生成 HTML 草稿，并回填到模板内容。');
}

function runEditorPreview(): void {
  commitEditorForm();

  if (!editorForm.value.templateName.trim()) {
    message.warning('请先填写模板名称。');
    return;
  }

  const sample = parsePreviewSample();
  const warnings = collectEditorWarnings(sample);
  editorPreviewWarnings.value = warnings;
  editorPreviewHtml.value = buildEditorPreviewHtml(sample);
  editorImageSnapshotReady.value = false;

  if (warnings.length) {
    message.warning(`预览完成，发现 ${warnings.length} 条待处理提示。`);
    return;
  }
  message.success('模板预览通过，可以生成图片快照或保存。');
}

function downloadPreviewImage(): void {
  if (!editorPreviewHtml.value || !editorPreviewRenderRef.value) {
    message.warning('请先执行模板预览，再下载图片。');
    return;
  }

  const width = Math.max(editorPreviewRenderRef.value.scrollWidth, 900);
  const height = Math.max(editorPreviewRenderRef.value.scrollHeight, 520);
  const html = editorPreviewRenderRef.value.innerHTML;
  const svg = `
    <svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}">
      <foreignObject width="100%" height="100%">
        <div xmlns="http://www.w3.org/1999/xhtml" style="box-sizing:border-box;width:${width}px;min-height:${height}px;padding:20px;background:#f7fbff;font-family:Arial,'Microsoft YaHei',sans-serif;color:#14243e;">
          ${html}
        </div>
      </foreignObject>
    </svg>
  `.trim();
  const image = new Image();
  const svgBlob = new Blob([svg], { type: 'image/svg+xml;charset=utf-8' });
  const url = URL.createObjectURL(svgBlob);

  image.onload = () => {
    const canvas = document.createElement('canvas');
    canvas.width = width;
    canvas.height = height;
    const context = canvas.getContext('2d');

    if (!context) {
      URL.revokeObjectURL(url);
      message.error('当前浏览器无法生成图片。');
      return;
    }

    context.fillStyle = '#f7fbff';
    context.fillRect(0, 0, width, height);
    context.drawImage(image, 0, 0);
    URL.revokeObjectURL(url);

    const link = document.createElement('a');
    link.download = `${editorForm.value.templateName || '模板预览'}.png`;
    link.href = canvas.toDataURL('image/png');
    link.click();
    editorImageSnapshotReady.value = true;
    commitEditorForm();
    message.success('模板预览图片已下载。');
  };

  image.onerror = () => {
    URL.revokeObjectURL(url);
    message.error('图片生成失败，请检查模板内容。');
  };

  image.src = url;
}

function saveEditor(): void {
  syncRichTextContent();
  const draft = cloneTemplate(editorForm.value);
  draft.templateName = draft.templateName.trim();
  draft.templateCode = draft.templateCode.trim();
  draft.templateType = 'rich_text';
  draft.editorMode = 'mixed';

  if (!draft.templateName) {
    message.warning('请填写模板名称。');
    return;
  }
  if (!draft.templateCode) {
    message.warning('请填写模板编码。');
    return;
  }
  if (!draft.datasetIds.length) {
    message.warning('请至少关联一个数据集。');
    return;
  }
  if (!draft.renderRule.trim()) {
    message.warning('请维护模板渲染规则。');
    return;
  }

  draft.datasetCount = draft.datasetIds.length;
  draft.editorSchema = buildEditorSchema(draft);
  draft.updateTime = nowString();

  if (draft.id && templates.value.some((item) => item.id === draft.id)) {
    templates.value = templates.value.map((item) => (item.id === draft.id ? draft : item));
    loadTemplate(draft.id);
    message.success('模板内容已保存。');
  } else {
    draft.id = Math.max(...templates.value.map((item) => item.id), 40000) + 1;
    draft.status = 0;
    templates.value = [draft, ...templates.value];
    loadTemplate(draft.id);
    message.success(editorMode.value === 'copy' ? '模板副本已保存。' : '模板已新增。');
  }

  selectedLibraryKey.value = `template:all:${draft.id}`;
  editorOpen.value = false;
}

function closeEditor(): void {
  editorOpen.value = false;
}

function changeStatus(status: TemplateStatus): void {
  if (status === 2 && runningReferenceTasks.value.length) {
    message.error(`当前模板被运行中任务引用：${runningReferenceTasks.value.map((item) => item.taskName).join('、')}`);
    return;
  }

  if (status === 3 && referenceTasks.value.length) {
    message.error('当前模板仍存在任务引用，不能删除。');
    return;
  }

  templates.value = templates.value.map((item) =>
    item.id === activeTemplate.value.id
      ? {
          ...item,
          status,
          updateTime: '2026-04-23 18:40'
        }
      : item
  );

  message.success(
    status === 1 ? '模板已启用。' : status === 2 ? '模板已停用。' : '模板已删除。'
  );

  if (status === 3) {
    const next = templates.value.find((item) => item.status !== 3);
    if (next) {
      loadTemplate(next.id);
    }
  }
}

function confirmDelete(): void {
  Modal.confirm({
    title: '确认删除当前模板？',
    content: '删除前会校验任务引用关系，删除后模板进入逻辑删除状态。',
    okText: '确认删除',
    cancelText: '取消',
    onOk: () => changeStatus(3)
  });
}
</script>

<template>
  <div class="template-library-page">
    <section class="library-command glass-card">
      <div class="library-command__main">
        <span class="hero-eyebrow">模版任务管理 / 内容模板库</span>
        <h2>模板沉淀、检索与生命周期管控</h2>
      </div>

      <div class="hero-summary">
        <article v-for="card in summaryCards" :key="card.label" class="hero-summary__card">
          <span>{{ card.label }}</span>
          <strong>{{ card.value }}</strong>
        </article>
      </div>

      <div class="library-command__actions">
        <a-button type="primary" @click="createTemplate">
          <template #icon><PlusOutlined /></template>
          新增模板
        </a-button>
      </div>

      <div class="toolbar-grid">
        <a-input
          v-model:value="filters.keyword"
          allow-clear
          placeholder="搜索名称、编码、业务域、数据集"
        />
        <a-select
          v-model:value="filters.status"
          allow-clear
          placeholder="状态"
          :options="statusOptions"
        />
        <a-button @click="resetFilters">重置</a-button>
      </div>
    </section>

    <section class="library-layout">
      <aside class="library-sidebar">
        <a-card :bordered="false" class="glass-card sidebar-card" title="模板结构树">
          <template #extra>
            <span class="sidebar-extra">{{ libraryProfiles.length }} 条资产</span>
          </template>
          <a-tree
            block-node
            :default-expanded-keys="['all']"
            :selected-keys="[selectedLibraryKey]"
            :tree-data="libraryTreeData"
            @select="handleLibrarySelect"
          />
        </a-card>
      </aside>

      <div class="workspace-stack">
        <section class="workspace-banner glass-card">
          <div class="workspace-banner__main">
            <div class="workspace-banner__title">
              <span class="workspace-banner__eyebrow">模板详情</span>
              <h3>{{ activeTemplate.templateName }}</h3>
              <p>{{ activeProfile.summary }}</p>
            </div>
            <div class="workspace-banner__tags">
              <a-tag color="blue">{{ activeProfile.businessDomain }}</a-tag>
              <a-tag color="gold">{{ activeProfile.deliveryType }}</a-tag>
              <StatusTag :value="activeTemplate.status" type="template" />
            </div>
          </div>

          <div class="workspace-banner__metrics">
            <article>
              <span>模板编码</span>
              <strong>{{ activeTemplate.templateCode }}</strong>
            </article>
            <article>
              <span>编辑能力</span>
              <strong>富文本全模式</strong>
            </article>
            <article>
              <span>引用任务</span>
              <strong>{{ referenceTasks.length }}</strong>
            </article>
            <article>
              <span>最近更新</span>
              <strong>{{ activeTemplate.updateTime }}</strong>
            </article>
          </div>

          <div class="workspace-banner__actions">
            <a-button v-if="actionVisibility.canEdit" type="primary" @click="editTemplate">
              <template #icon><EditOutlined /></template>
              编辑
            </a-button>
            <a-button v-if="actionVisibility.canReuse" @click="duplicateTemplate">
              <template #icon><CopyOutlined /></template>
              复用
            </a-button>
            <a-button v-if="actionVisibility.canEnable" @click="changeStatus(1)">
              <template #icon><PlayCircleOutlined /></template>
              启用
            </a-button>
            <a-button v-if="actionVisibility.canDisable" @click="changeStatus(2)">
              <template #icon><PauseCircleOutlined /></template>
              停用
            </a-button>
            <a-button v-if="actionVisibility.canDelete" danger @click="confirmDelete">
              <template #icon><DeleteOutlined /></template>
              删除
            </a-button>
          </div>
        </section>

        <section class="workspace-grid workspace-grid--top">
          <a-card :bordered="false" class="glass-card" title="模板预览">
            <div class="template-preview-panel">
              <div class="template-preview-panel__meta">
                <span>当前使用默认样本数据渲染模板内容，便于快速查看实际展示效果。</span>
                <div class="template-preview-panel__tags">
                  <a-tag color="blue">{{ activeProfile.businessDomain }}</a-tag>
                  <a-tag color="gold">{{ activeProfile.deliveryType }}</a-tag>
                  <a-tag>{{ activeProfile.sourceNames.join(' / ') || '待补齐数据源' }}</a-tag>
                </div>
              </div>
              <div class="template-preview-panel__render" v-html="activeTemplatePreviewHtml" />
            </div>
          </a-card>

          <a-card :bordered="false" class="glass-card" title="关联资源与引用任务">
            <a-alert
              v-if="runningReferenceTasks.length"
              type="warning"
              show-icon
              message="当前模板被运行中任务引用，停用和删除都会受限。"
              :description="runningReferenceTasks.map((item) => item.taskName).join('、')"
            />
            <div class="related-columns">
              <div class="related-block">
                <div class="related-block__head">
                  <strong>关联数据集</strong>
                  <span>{{ selectedDatasets.length }} 个</span>
                </div>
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
                    <div class="dataset-card__meta">
                      <span>样本 {{ item.sampleCount }} 条</span>
                      <span>引用 {{ item.referenceCount }} 次</span>
                      <span>更新于 {{ item.updateTime }}</span>
                    </div>
                  </article>
                  <a-empty v-if="!selectedDatasets.length" description="当前模板未绑定数据集" />
                </div>
              </div>

              <div class="related-block">
                <div class="related-block__head">
                  <strong>引用任务</strong>
                  <span>{{ referenceTasks.length }} 个</span>
                </div>
                <div class="task-list">
                  <article v-for="task in referenceTasks" :key="task.id" class="task-card">
                    <div class="task-card__top">
                      <strong>{{ task.taskName }}</strong>
                      <span>{{ task.slaLevel }}</span>
                    </div>
                    <p>{{ task.triggerSummary }}</p>
                    <small>{{ task.taskCode }} · 生效时间 {{ task.effectiveTime }}</small>
                  </article>
                  <a-empty
                    v-if="!referenceTasks.length"
                    description="当前模板尚未被任务引用，适合作为模板库基底继续沉淀"
                  />
                  </div>
              </div>
            </div>
          </a-card>
        </section>
      </div>
    </section>

    <a-drawer
      v-model:open="editorOpen"
      :title="editorTitle"
      placement="right"
      :width="editorDrawerWidth"
      class="template-editor-drawer"
      destroy-on-close
    >
      <div class="template-editor-dialog">
        <section class="editor-capability-grid">
          <article v-for="card in capabilityCards" :key="card.title" class="editor-capability-card">
            <component :is="card.icon" />
            <div>
              <strong>{{ card.title }}</strong>
              <p>{{ card.desc }}</p>
            </div>
          </article>
        </section>

        <a-tabs class="template-editor-tabs">
          <a-tab-pane key="base" tab="基础数据">
            <a-form layout="vertical" class="template-editor-form">
              <div class="template-editor-grid">
                <a-form-item label="模板名称" required>
                  <a-input v-model:value="editorForm.templateName" placeholder="请输入模板名称" />
                </a-form-item>
                <a-form-item label="模板编码" required>
                  <a-input v-model:value="editorForm.templateCode" placeholder="请输入模板编码" />
                </a-form-item>
              </div>

              <div class="editor-unified-editor-note">
                <RocketOutlined />
                <div>
                  <strong>统一富文本编辑器</strong>
                  <p>表单、富文本、链接、附件、HTML 输出和源码微调都在同一个编辑器里完成。</p>
                </div>
              </div>

              <a-form-item label="关联数据集" required>
                <a-select
                  v-model:value="editorForm.datasetIds"
                  mode="multiple"
                  allow-clear
                  placeholder="选择模板内容需要绑定的数据集"
                  :options="datasetOptions"
                  @change="refreshEditorSample"
                />
              </a-form-item>

              <div class="editor-dataset-grid">
                <article v-for="item in editorSelectedDatasets" :key="item.id" class="editor-dataset-card">
                  <div>
                    <strong>{{ item.datasetName }}</strong>
                    <small>{{ item.sourceName }} · {{ item.queryMode }}</small>
                  </div>
                  <StatusTag :value="item.status" type="dataset" />
                  <p>{{ item.previewMessage }}</p>
                </article>
                <a-empty v-if="!editorSelectedDatasets.length" description="请先选择模板关联数据集" />
              </div>

              <div class="editor-field-panel">
                <div class="editor-panel-head">
                  <strong>字段绑定库</strong>
                  <a-button size="small" @click="refreshEditorSample">刷新样本</a-button>
                </div>
                <div class="editor-field-list">
                  <button
                    v-for="field in editorFieldOptions"
                    :key="field.key"
                    type="button"
                    class="editor-field-chip"
                    @click="bindEditorField(field.key)"
                  >
                    <strong>{{ field.title }}</strong>
                    <span>{{ field.key }} · {{ field.datasetName }} · {{ field.type }}</span>
                  </button>
                  <a-empty v-if="!editorFieldOptions.length" description="暂无可绑定字段" />
                </div>
              </div>
            </a-form>
          </a-tab-pane>

          <a-tab-pane key="template" tab="模板编辑">
            <div class="editor-ai-shell">
              <section class="editor-ai-panel">
                <div class="editor-panel-head">
                  <strong>AI 生成 HTML</strong>
                  <RocketOutlined />
                </div>
                <a-form layout="vertical">
                  <a-form-item label="设计图地址">
                    <a-input v-model:value="aiAssistForm.designImageUrl" />
                  </a-form-item>
                  <a-form-item label="页面描述">
                    <a-textarea v-model:value="aiAssistForm.promptText" :rows="4" />
                  </a-form-item>
                  <a-form-item label="生成轮次">
                    <a-input-number v-model:value="aiAssistForm.maxRound" :min="1" :max="10" style="width: 100%" />
                  </a-form-item>
                </a-form>
                <a-button type="primary" block @click="generateEditorHtmlDraft">AI 生成 HTML 草稿</a-button>

                <div v-if="editorReviewHints.length" class="editor-review-hints">
                  <strong>AI 审查提示</strong>
                  <ul>
                    <li v-for="hint in editorReviewHints" :key="hint">{{ hint }}</li>
                  </ul>
                </div>

                <div class="editor-binding-panel">
                  <div class="editor-panel-head">
                    <strong>基础数据绑定</strong>
                    <DatabaseOutlined />
                  </div>
                  <div class="editor-field-list editor-field-list--compact">
                    <button
                      v-for="field in editorFieldOptions"
                      :key="field.key"
                      type="button"
                      class="editor-field-chip"
                      @click="bindEditorField(field.key)"
                    >
                      <strong>{{ field.title }}</strong>
                      <span>{{ field.key }} · {{ field.datasetName }}</span>
                    </button>
                    <a-empty v-if="!editorFieldOptions.length" description="请先在基础数据中选择数据集" />
                  </div>
                </div>
              </section>

              <section class="editor-code-panel">
                <div class="editor-panel-head">
                  <strong>HTML 粘贴与模板正文</strong>
                  <span>可直接粘贴 HTML，也可用 AI 生成后继续插入基础数据变量</span>
                </div>

                <a-textarea
                  v-model:value="editorForm.htmlContent"
                  :rows="8"
                  placeholder="在这里粘贴产品经理提供的 HTML 模板，点击“应用 HTML”后进入可视化编辑区"
                />
                <div class="html-source-actions">
                  <a-button @click="applyHtmlSourceToEditor">
                    <template #icon><CodeOutlined /></template>
                    应用 HTML
                  </a-button>
                </div>

                <div class="rich-editor-toolbar">
                  <a-select
                    size="small"
                    value="p"
                    style="width: 112px"
                    @change="(value: unknown) => applyBlockFormat(String(value))"
                  >
                    <a-select-option value="p">正文</a-select-option>
                    <a-select-option value="h2">标题</a-select-option>
                    <a-select-option value="blockquote">引用</a-select-option>
                  </a-select>
                  <a-tooltip title="加粗">
                    <a-button size="small" @click="applyRichTextCommand('bold')">
                      <template #icon><BoldOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="斜体">
                    <a-button size="small" @click="applyRichTextCommand('italic')">
                      <template #icon><ItalicOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="无序列表">
                    <a-button size="small" @click="applyRichTextCommand('insertUnorderedList')">
                      <template #icon><UnorderedListOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="有序列表">
                    <a-button size="small" @click="applyRichTextCommand('insertOrderedList')">
                      <template #icon><OrderedListOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="左对齐">
                    <a-button size="small" @click="applyRichTextCommand('justifyLeft')">
                      <template #icon><AlignLeftOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="居中">
                    <a-button size="small" @click="applyRichTextCommand('justifyCenter')">
                      <template #icon><AlignCenterOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="右对齐">
                    <a-button size="small" @click="applyRichTextCommand('justifyRight')">
                      <template #icon><AlignRightOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="插入链接">
                    <a-button size="small" @click="insertRichTextLink">
                      <template #icon><LinkOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="插入表格">
                    <a-button size="small" @click="insertRichTextTable">
                      <template #icon><BorderlessTableOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="图片快照占位">
                    <a-button size="small" @click="insertImagePlaceholder">
                      <template #icon><PictureOutlined /></template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="源码片段">
                    <a-button size="small" @click="applyRichTextCommand('formatBlock', 'pre')">
                      <template #icon><CodeOutlined /></template>
                    </a-button>
                  </a-tooltip>
                </div>

                <div
                  ref="editorRichTextRef"
                  class="rich-template-editor"
                  contenteditable="true"
                  @input="syncRichTextContent"
                />
              </section>
            </div>
          </a-tab-pane>

          <a-tab-pane key="preview" tab="预览图片">
            <div class="editor-preview-shell">
              <section class="editor-sample-panel">
                <div class="editor-panel-head">
                  <strong>预览样本 JSON</strong>
                  <a-button type="primary" @click="runEditorPreview">
                    <template #icon><EyeOutlined /></template>
                    执行预览
                  </a-button>
                </div>
                <a-textarea v-model:value="editorPreviewSampleText" :rows="16" />
              </section>

              <section class="editor-render-panel">
                <div class="editor-panel-head">
                  <strong>渲染结果</strong>
                  <a-button @click="downloadPreviewImage">
                    <template #icon><DownloadOutlined /></template>
                    下载图片
                  </a-button>
                </div>
                <div
                  v-if="editorPreviewHtml"
                  ref="editorPreviewRenderRef"
                  class="editor-preview-render"
                  v-html="editorPreviewHtml"
                />
                <a-empty v-else description="执行预览后在这里查看渲染结果" />
              </section>
            </div>

            <div class="editor-warning-list">
              <a-alert
                v-for="warning in editorPreviewWarnings"
                :key="warning"
                type="warning"
                show-icon
                :message="warning"
              />
              <a-alert
                v-if="editorPreviewPassed"
                type="success"
                show-icon
                message="模板预览通过，可以下载为图片。"
              />
              <a-alert
                v-else-if="editorPreviewHtml"
                type="info"
                show-icon
                message="已生成预览内容，可先下载图片；字段告警建议在发布前处理。"
              />
              <a-alert
                v-if="editorImageSnapshotReady"
                type="success"
                show-icon
                message="图片已生成，编辑器配置会记录本次图片输出能力。"
              />
            </div>
          </a-tab-pane>
        </a-tabs>

        <div class="template-editor-actions">
          <a-button @click="closeEditor">取消</a-button>
          <a-button type="primary" @click="saveEditor">保存</a-button>
        </div>
      </div>
    </a-drawer>
  </div>
</template>

<style scoped lang="scss">
.template-library-page {
  --tpl-ink: #14243e;
  --tpl-ink-soft: #607089;
  --tpl-line: #d9e3ee;
  --tpl-surface: #f7fafc;
  --tpl-brand: #bf5b2a;
  --tpl-danger: #d14343;

  display: flex;
  flex-direction: column;
  gap: 12px;
}

.template-library-page :deep(.glass-card) {
  border-radius: 10px !important;
}

.template-library-page :deep(.ant-card-head) {
  min-height: 38px;
  padding: 10px 14px 0;
}

.template-library-page :deep(.ant-card-head-title) {
  font-size: 15px;
}

.template-library-page :deep(.ant-card-body) {
  padding: 12px 14px 14px;
}

.library-command {
  display: grid;
  grid-template-columns: minmax(250px, 0.9fr) minmax(360px, 1fr) auto;
  gap: 12px;
  align-items: center;
  padding: 14px 16px;
  background:
    linear-gradient(135deg, rgba(255, 250, 245, 0.92), rgba(244, 249, 255, 0.94)),
    #fff;
}

.library-command__actions {
  display: flex;
  justify-content: flex-end;
}

.library-command__main h2 {
  margin: 8px 0 0;
  color: var(--tpl-ink);
  font-size: 20px;
  line-height: 1.25;
}

.hero-eyebrow,
.workspace-banner__eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.76);
  color: #8a4520;
  font-size: 12px;
  letter-spacing: 0.06em;
}

.workspace-banner h3 {
  margin: 8px 0 6px;
  color: var(--tpl-ink);
}

.workspace-banner p,
.dataset-card p,
.task-card p {
  margin: 0;
  color: var(--tpl-ink-soft);
}

.hero-summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
  margin: 0;
}

.hero-summary__card,
.workspace-banner__metrics article,
.profile-matrix article {
  padding: 10px 12px;
  border: 1px solid rgba(255, 255, 255, 0.68);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.76);
}

.hero-summary__card span,
.workspace-banner__metrics span,
.profile-matrix span,
.dataset-card__meta span,
.sidebar-extra {
  color: #74839a;
  font-size: 12px;
}

.hero-summary__card strong,
.workspace-banner__metrics strong,
.profile-matrix strong {
  display: block;
  margin-top: 4px;
  color: var(--tpl-ink);
  font-size: 18px;
  line-height: 1.2;
}

.toolbar-grid {
  display: grid;
  grid-template-columns: minmax(240px, 1fr) minmax(0, 180px) auto;
  grid-column: 1 / -1;
  gap: 10px;
}

.library-layout {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 12px;
  align-items: start;
}

.library-sidebar {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sidebar-card {
  overflow: visible;
}

.sidebar-card :deep(.ant-card-body) {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dataset-list,
.task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dataset-card,
.task-card,
.render-rule-box {
  padding: 10px 12px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fbfdff;
}

.dataset-card__top,
.task-card__top,
.render-rule-box__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.task-card__top span {
  padding: 4px 10px;
  border-radius: 8px;
  background: rgba(23, 100, 255, 0.08);
  color: #1d5fd1;
  font-size: 12px;
}

.workspace-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.workspace-banner {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(310px, 360px) auto;
  gap: 12px;
  align-items: center;
  padding: 14px;
  background:
    linear-gradient(135deg, rgba(255, 250, 245, 0.92), rgba(244, 249, 255, 0.92)),
    #fff;
}

.workspace-banner__main {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.workspace-banner__title h3 {
  font-size: 20px;
  line-height: 1.25;
}

.workspace-banner__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.workspace-banner__metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.workspace-banner__actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(74px, 1fr));
  gap: 8px;
}

.workspace-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(320px, 0.9fr);
  gap: 12px;
}

.profile-matrix {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin-bottom: 10px;
}

.template-preview-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.template-preview-panel__meta {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fbfdff;
}

.template-preview-panel__meta span {
  color: #63758d;
  font-size: 12px;
  line-height: 1.6;
}

.template-preview-panel__tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.template-preview-panel__render {
  min-height: 360px;
  padding: 14px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: linear-gradient(180deg, #fff, #f7fbff);
}

.render-rule-box__head {
  margin-bottom: 10px;
}

.render-rule-box pre {
  margin: 0;
  color: #45607d;
  white-space: pre-wrap;
  word-break: break-word;
}

.related-columns {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.ant-alert + .related-columns {
  margin-top: 10px;
}

.related-block {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.related-block__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.related-block__head strong {
  color: var(--tpl-ink);
}

.related-block__head span {
  color: #74839a;
  font-size: 12px;
}

.template-editor-form {
  padding-top: 6px;
}

.template-editor-dialog {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}

.editor-capability-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.editor-capability-card,
.editor-dataset-card,
.editor-field-chip,
.editor-palette,
.editor-canvas-panel,
.editor-inspector,
.editor-ai-panel,
.editor-code-panel,
.editor-sample-panel,
.editor-render-panel,
.editor-stage-card,
.editor-rule-panel,
.editor-lifecycle-item,
.editor-review-hints {
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fbfdff;
}

.editor-capability-card {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 10px;
  padding: 12px;
}

.editor-capability-card :deep(.anticon) {
  margin-top: 2px;
  color: var(--tpl-brand);
  font-size: 18px;
}

.editor-capability-card strong,
.editor-panel-head strong,
.editor-dataset-card strong,
.editor-field-chip strong,
.editor-stage-card strong,
.editor-lifecycle-item strong {
  color: var(--tpl-ink);
}

.editor-capability-card p,
.editor-dataset-card p,
.editor-stage-card p,
.editor-review-hints,
.editor-lifecycle-item span {
  margin: 4px 0 0;
  color: var(--tpl-ink-soft);
  font-size: 12px;
  line-height: 1.5;
}

.template-editor-tabs :deep(.ant-tabs-nav) {
  margin-bottom: 12px;
}

.template-editor-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.editor-unified-editor-note {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 10px;
  padding: 12px;
  border: 1px solid rgba(23, 100, 255, 0.18);
  border-radius: 8px;
  background: #f5f9ff;
}

.editor-unified-editor-note :deep(.anticon) {
  margin-top: 2px;
  color: #1764ff;
  font-size: 18px;
}

.editor-unified-editor-note strong {
  color: var(--tpl-ink);
}

.editor-unified-editor-note p {
  margin: 4px 0 0;
  color: var(--tpl-ink-soft);
}

.editor-dataset-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.editor-dataset-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 8px 10px;
  padding: 10px 12px;
}

.editor-dataset-card p {
  grid-column: 1 / -1;
}

.editor-dataset-card small,
.editor-stage-card span,
.editor-panel-head span,
.editor-field-chip span,
.editor-code-panel span {
  color: #74839a;
  font-size: 12px;
}

.editor-field-panel,
.editor-rule-panel {
  margin-top: 12px;
}

.editor-panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.editor-field-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.editor-field-chip {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  text-align: left;
  cursor: pointer;
}

.editor-builder-shell {
  display: grid;
  grid-template-columns: 170px minmax(0, 1fr) 290px;
  gap: 12px;
}

.editor-palette,
.editor-canvas-panel,
.editor-inspector,
.editor-ai-panel,
.editor-code-panel,
.editor-sample-panel,
.editor-render-panel {
  padding: 12px;
}

.editor-palette-actions,
.editor-canvas-stage,
.editor-inspector-stack,
.editor-lifecycle-list,
.editor-warning-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.editor-canvas-stage {
  min-height: 320px;
  padding: 12px;
  border: 1px dashed rgba(23, 100, 255, 0.25);
  border-radius: 8px;
  background: #fff;
}

.editor-stage-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 8px 12px;
  padding: 10px 12px;
  cursor: pointer;
}

.editor-stage-card.is-selected {
  border-color: rgba(191, 91, 42, 0.45);
  background: linear-gradient(135deg, #fff9f3, #f7fbff);
}

.editor-stage-card p {
  grid-column: 1 / -1;
}

.editor-stage-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.editor-lifecycle-list {
  margin-top: 12px;
}

.editor-lifecycle-item {
  padding: 10px 12px;
}

.editor-lifecycle-item[data-tone='success'] {
  border-color: rgba(14, 159, 143, 0.28);
  background: rgba(14, 159, 143, 0.05);
}

.editor-lifecycle-item[data-tone='warning'] {
  border-color: rgba(191, 91, 42, 0.28);
  background: rgba(191, 91, 42, 0.05);
}

.editor-ai-shell,
.editor-preview-shell {
  display: grid;
  grid-template-columns: minmax(280px, 0.8fr) minmax(0, 1.2fr);
  gap: 12px;
}

.editor-review-hints {
  margin-top: 12px;
  padding: 12px;
}

.editor-review-hints ul {
  margin: 8px 0 0;
  padding-left: 18px;
}

.editor-binding-panel {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--tpl-line);
}

.editor-field-list--compact {
  grid-template-columns: 1fr;
  max-height: 260px;
  overflow: auto;
}

.html-source-actions {
  display: flex;
  justify-content: flex-end;
  margin: 8px 0 10px;
}

.rich-editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 8px;
  border: 1px solid var(--tpl-line);
  border-bottom: 0;
  border-radius: 8px 8px 0 0;
  background: #f7fafc;
}

.rich-template-editor {
  min-height: 410px;
  padding: 16px;
  border: 1px solid var(--tpl-line);
  border-radius: 0 0 8px 8px;
  background: #fff;
  color: var(--tpl-ink);
  outline: none;
  overflow: auto;
}

.rich-template-editor:focus {
  border-color: rgba(23, 100, 255, 0.42);
  box-shadow: 0 0 0 2px rgba(23, 100, 255, 0.08);
}

.rich-template-editor:empty::before {
  content: '在这里编辑模板正文，可插入标题、列表、链接、表格、变量占位和图片快照区域。';
  color: #9aa8ba;
}

.rich-template-editor :deep(table),
:deep(.rich-template-table) {
  width: 100%;
  border-collapse: collapse;
  margin: 12px 0;
}

.rich-template-editor :deep(th),
.rich-template-editor :deep(td),
:deep(.rich-template-table th),
:deep(.rich-template-table td) {
  padding: 8px 10px;
  border: 1px solid #dbe5ef;
  text-align: left;
}

.rich-template-editor :deep(th),
:deep(.rich-template-table th) {
  background: #f3f7fb;
}

.rich-template-editor :deep(.rich-template-image),
:deep(.rich-template-image) {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 12px 0;
  padding: 14px;
  border: 1px dashed rgba(23, 100, 255, 0.34);
  border-radius: 8px;
  background: #f7fbff;
  text-align: center;
}

.rich-template-editor :deep(.rich-template-image div),
:deep(.rich-template-image div) {
  padding: 22px;
  border-radius: 8px;
  background: #edf4ff;
  color: #3d5875;
  font-weight: 700;
}

.rich-template-editor :deep(pre) {
  padding: 10px 12px;
  border-radius: 8px;
  background: #101828;
  color: #f8fafc;
  white-space: pre-wrap;
}

:deep(.template-variable) {
  display: inline-flex;
  align-items: center;
  padding: 2px 6px;
  border-radius: 999px;
  background: #edf4ff;
  color: #1764ff;
  font-weight: 700;
}

.editor-preview-render {
  min-height: 360px;
  padding: 14px;
  border-radius: 8px;
  background: linear-gradient(180deg, #fff, #f7fbff);
}

.editor-warning-list {
  margin-top: 12px;
}

:global(.template-editor-drawer .ant-drawer-body) {
  padding-bottom: 24px;
  max-height: calc(100vh - 120px);
  overflow: auto;
}

.template-editor-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--tpl-line);
}

:deep(.modal-render-card),
:deep(.ai-modal-template) {
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: var(--tpl-ink);
}

:deep(.modal-render-card header),
:deep(.ai-modal-template header) {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px;
  border-radius: 8px;
  background: linear-gradient(135deg, #14365a, #1764a8);
  color: #fff;
}

:deep(.modal-render-card header p),
:deep(.ai-modal-template header p) {
  margin: 0 0 6px;
  color: rgba(255, 255, 255, 0.75);
  font-size: 12px;
}

:deep(.modal-render-card h3),
:deep(.ai-modal-template h2) {
  margin: 0 0 6px;
  color: #fff;
}

:deep(.modal-render-card header span),
:deep(.modal-render-card header strong),
:deep(.ai-modal-template header span) {
  color: rgba(255, 255, 255, 0.84);
  font-size: 12px;
}

:deep(.modal-render-card__sample),
:deep(.ai-modal-template__datasets) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

:deep(.modal-render-card__sample span),
:deep(.ai-modal-template__dataset) {
  padding: 6px 10px;
  border-radius: 999px;
  background: #edf4ff;
  color: #3d5875;
  font-size: 12px;
}

:deep(.modal-render-card__content),
:deep(.ai-modal-template__intro),
:deep(.ai-modal-template__section) {
  padding: 12px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fff;
}

:deep(.modal-render-card__blocks h4) {
  margin: 0 0 8px;
}

:deep(.modal-render-card__blocks ul) {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0;
  margin: 0;
  list-style: none;
}

:deep(.modal-render-card__blocks li) {
  display: grid;
  grid-template-columns: 140px minmax(0, 1fr) 110px;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fff;
}

:deep(.modal-render-card__blocks em) {
  color: #0e9f8f;
  font-style: normal;
  text-align: right;
}

:deep(.ai-modal-template__metrics),
:deep(.ai-modal-template__content) {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

:deep(.ai-modal-template__metrics article) {
  padding: 12px;
  border: 1px solid rgba(191, 91, 42, 0.16);
  border-radius: 8px;
  background: #fff8f1;
}

:deep(.ai-modal-template__metrics span),
:deep(.ai-modal-template__metrics small),
:deep(.ai-modal-template__section p) {
  color: #65758a;
}

:deep(.ai-modal-template__metrics strong) {
  display: block;
  margin: 6px 0;
  color: var(--tpl-ink);
}

:deep(.ai-modal-template__section div) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

:deep(.ai-modal-template__section h3),
:deep(.ai-modal-template__section p) {
  margin: 0;
}

:deep(.ai-modal-template__section p + p) {
  margin-top: 6px;
}

.dataset-card__top small,
.task-card small {
  color: #79879c;
}

.dataset-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 8px;
}

.dataset-card p,
.task-card p {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

:deep(.ant-tree) {
  background: transparent;
}

:deep(.ant-tree .ant-tree-treenode) {
  padding: 2px 0;
}

:deep(.ant-tree .ant-tree-node-content-wrapper.ant-tree-node-selected) {
  background: rgba(191, 91, 42, 0.1);
  color: #8a4421;
  border-radius: 10px;
}

@media (max-width: 1600px) {
  .workspace-banner {
    grid-template-columns: 1fr;
  }

  .workspace-banner__actions {
    grid-template-columns: repeat(4, minmax(74px, 1fr));
  }
}

@media (max-width: 1440px) {
  .template-library-page {
    height: auto;
    min-height: 0;
    overflow: visible;
  }

  .library-command {
    grid-template-columns: 1fr;
  }

  .library-layout,
  .workspace-grid,
  .related-columns,
  .template-editor-grid,
  .editor-capability-grid,
  .editor-dataset-grid,
  .editor-field-list,
  .editor-builder-shell,
  .editor-ai-shell,
  .editor-preview-shell {
    grid-template-columns: 1fr;
    overflow: visible;
  }

  .library-sidebar {
    overflow: visible;
  }

  .sidebar-card,
  .workspace-grid > .glass-card {
    overflow: visible;
  }

  .sidebar-card :deep(.ant-card-body),
  .workspace-grid > .glass-card :deep(.ant-card-body) {
    height: auto;
    overflow: visible;
  }
}

@media (max-width: 1180px) {
  .hero-summary,
  .toolbar-grid,
  .profile-matrix,
  .workspace-banner__metrics,
  :deep(.ai-modal-template__metrics),
  :deep(.ai-modal-template__content),
  :deep(.modal-render-card__blocks li) {
    grid-template-columns: 1fr;
  }

  .template-preview-panel__meta,
  .template-preview-panel__tags {
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 720px) {
  .library-command__main h2 {
    font-size: 18px;
  }

  .workspace-banner__actions {
    grid-template-columns: 1fr;
  }
}
</style>
