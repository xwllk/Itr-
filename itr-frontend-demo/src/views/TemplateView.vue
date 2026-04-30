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
import { computed, nextTick, ref, watch, type Component } from 'vue';
import { message, Modal } from 'ant-design-vue';
import { useRouter } from 'vue-router';

import StatusTag from '@/components/StatusTag.vue';
import {
  assetTreeNodes,
  dataSourceFieldCatalog,
  dataSourceSampleRows,
  dataSources,
  datasets as datasetSeed,
  tasks,
  templates as templateSeed
} from '@/mock/data';
import type {
  AssetPath,
  AssetTreeNode,
  DataSourceItem,
  DatasetItem,
  FieldMapping,
  SamplePayload,
  SampleRow,
  SourceFieldOption,
  TemplateBlock,
  TemplateItem,
  TemplateStatus
} from '@/types';
import { getSampleColumnDisplayType, getTableColumnProps } from '@/utils/table';

interface FilterState {
  keyword: string;
  templateType?: string;
  status?: TemplateStatus;
}

interface TemplateProfile {
  id: number;
  templateName: string;
  templateCode: string;
  templateDesc: string;
  assetCategoryLabel: string;
  templateType: string;
  businessDomain: string;
  deliveryType: string;
  assetLabels: string[];
  assetScopeKeys: string[];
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

interface EditorDatasetTreeNode {
  key: string;
  title: string;
  children?: EditorDatasetTreeNode[];
  dataset?: DatasetItem;
}

interface AssetCategoryTreeOption {
  title: string;
  value: string;
  key: string;
  selectable: boolean;
  disabled: boolean;
  children?: AssetCategoryTreeOption[];
}

interface AiAssistForm {
  designImageUrl: string;
  promptText: string;
  maxRound: number;
}

interface AiConversationMessage {
  id: string;
  role: 'assistant' | 'user';
  content: string;
  createdAt: string;
}

interface LibraryTreeNode extends AssetTreeNode {
  datasetCount?: number;
  statusText?: string;
  children?: LibraryTreeNode[];
}

type EditorSidebarMode = 'ai' | 'binding';
type EditorCanvasMode = 'desktop' | 'mobile' | 'raw';
type DetailPreviewMode = 'desktop' | 'mobile';

type EditorStepKey = 'base' | 'template' | 'preview';

interface EditorFieldTreeNode {
  key: string;
  title: string;
  type: 'group' | 'field';
  children?: EditorFieldTreeNode[];
  field?: EditorFieldOption;
}

interface EditorTempDraftPayload {
  savedAt: string;
  activeTab: EditorStepKey;
  form: TemplateItem;
  previewSampleText: string;
  aiDraftGenerated: boolean;
  aiAssistForm: AiAssistForm;
  imageSnapshotReady: boolean;
  aiImagePreviewUrl?: string;
  aiImageName?: string;
  aiPromptCollapsed?: boolean;
  aiFollowupPrompt?: string;
  aiConversation?: AiConversationMessage[];
}

interface CreateDatasetFormState {
  datasetName: string;
  sourceId: number;
  assetCategoryKey: string;
  queryMode: DatasetItem['queryMode'];
  queryDefinition: string;
  status: DatasetItem['status'];
  previewPassed: boolean;
  previewMessage: string;
  sampleCount: number;
  fieldMappings: FieldMapping[];
}

type CreateDatasetSampleTableRow = SampleRow & { __rowKey: string };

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
const router = useRouter();

const filters = ref<FilterState>({
  keyword: ''
});

const templates = ref(templateSeed.map((item) => cloneTemplate(item)));
const datasetLibrary = ref(datasetSeed.map((item) => cloneDataset(item)));
const activeTemplateId = ref<number>(templates.value[0]?.id ?? 0);
const selectedLibraryKey = ref<string>('');
const libraryKeyword = ref('');
const libraryExpandedKeys = ref<string[]>([]);
const templateListCurrentPage = ref(1);
const editorOpen = ref(false);
const templatePreviewVisible = ref(false);
const detailPreviewMode = ref<DetailPreviewMode>('desktop');
const editorPreviewMode = ref<DetailPreviewMode>('desktop');
const editorMode = ref<'create' | 'edit' | 'copy'>('create');
const editorActiveTab = ref<EditorStepKey>('base');
const editorTempSavedAt = ref('');
const editorCategoryKeyword = ref('');
const editorCategoryExpandedKeys = ref<string[]>([]);
const createDatasetModalVisible = ref(false);
const createDatasetForm = ref<CreateDatasetFormState>(buildCreateDatasetFormState());
const editorFieldTreeExpandedKeys = ref<string[]>([]);
const editorFieldTab = ref<'system' | 'dataset'>('system');
const editorSidebarMode = ref<EditorSidebarMode>('ai');
const editorCanvasMode = ref<EditorCanvasMode>('desktop');
const editorForm = ref<TemplateItem>(createEmptyTemplate());
const editorAiUploadRef = ref<HTMLInputElement | null>(null);
const editorRichTextRef = ref<HTMLElement | null>(null);
const editorMessageTextareaRef = ref<{
  resizableTextArea?: {
    textArea?: HTMLTextAreaElement;
  };
} | null>(null);
const editorPreviewRenderRef = ref<HTMLElement | null>(null);
const editorPreviewSampleText = ref('');
const editorPreviewHtml = ref('');
const editorPreviewWarnings = ref<string[]>([]);
const editorReviewHints = ref<string[]>([]);
const editorImageSnapshotReady = ref(false);
const editorAiDraftGenerated = ref(false);
const aiAssistImagePreviewUrl = ref('');
const aiAssistImageName = ref('');
const aiAssistForm = ref<AiAssistForm>(createDefaultAiAssistForm());
const editorAiPromptCollapsed = ref(false);
const editorAiFollowupPrompt = ref('');
const editorAiOptimizing = ref(false);
const editorAiConversation = ref<AiConversationMessage[]>([]);
const EDITOR_TEMP_DRAFT_KEY = 'itr-template-library-create-draft';
const editorStepOrder: EditorStepKey[] = ['base', 'template', 'preview'];
const editorStepItems = [
  {
    key: 'base',
    title: '基础数据',
    description: '模板名称、编码和数据集'
  },
  {
    key: 'template',
    title: '模板编辑',
    description: '渲染规则与 HTML 正文'
  },
  {
    key: 'preview',
    title: '预览校验',
    description: '样本预览与图片输出'
  }
] as const;
const templateTypeOptions = [
  { label: '文本消息模板', value: 'rich_text' },
  { label: '图表卡片模板', value: 'html' }
] as const;

const attachmentOptions = [
  { label: '无附件', value: false },
  { label: '有附件', value: true }
] as const;
const templateListPageSize = 6;

function cloneTemplate(item: TemplateItem): TemplateItem {
  const cloned = JSON.parse(JSON.stringify(item)) as TemplateItem;

  if (typeof cloned.templateDesc !== 'string') {
    cloned.templateDesc = '';
  }

  return cloned;
}

function cloneDataset(item: DatasetItem): DatasetItem {
  return JSON.parse(JSON.stringify(item)) as DatasetItem;
}

function createDefaultAiAssistForm(): AiAssistForm {
  return {
    designImageUrl: 'https://design.example.com/itr/template-demo.png',
    promptText: '生成适合 ITR 推送任务的模板页面，突出关键指标、异常明细和处置建议。',
    maxRound: 3
  };
}

function createEmptyTemplate(): TemplateItem {
  return {
    id: 0,
    templateCode: generateTemplateCode(),
    templateName: '',
    templateDesc: '',
    templateType: 'html',
    assetCategory: null,
    editorMode: 'mixed',
    datasetIds: [],
    datasetCount: 0,
    renderRule: '{\n  "layout": "hero-table-summary"\n}',
    editorSchema: '',
    status: 0,
    updateTime: '',
    blocks: [],
    htmlContent: '',
    hasAttachment: false
  };
}

function nowString(): string {
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(
    now.getHours()
  )}:${pad(now.getMinutes())}`;
}

function createAiConversationMessage(
  role: AiConversationMessage['role'],
  content: string
): AiConversationMessage {
  return {
    id: `ai-msg-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
    role,
    content,
    createdAt: nowString()
  };
}

function generateTemplateCode(): string {
  const nextSeq = String(templates.value.length + 1).padStart(3, '0');
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');
  return `TPL-${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}-${nextSeq}`;
}

function getEnabledDatasets(): DatasetItem[] {
  return datasetLibrary.value.filter((item) => item.status === 1);
}

function getDatasetsByIds(datasetIds: number[]): DatasetItem[] {
  return getEnabledDatasets().filter((item) => datasetIds.includes(item.id));
}

const enabledDatasetCount = computed(() => getEnabledDatasets().length);

function buildEditorDatasetTreeNodes(datasetItems: DatasetItem[]): EditorDatasetTreeNode[] {
  const levelOneMap = new Map<string, { key: string; title: string; children: Map<string, { key: string; title: string; children: Map<string, EditorDatasetTreeNode[]> }> }>();

  datasetItems.forEach((dataset) => {
    const { c1, c2, c3 } = dataset.assetPath;
    if (!levelOneMap.has(c1)) {
      levelOneMap.set(c1, {
        key: `asset:${c1}`,
        title: c1,
        children: new Map()
      });
    }

    const levelOne = levelOneMap.get(c1)!;
    if (!levelOne.children.has(c2)) {
      levelOne.children.set(c2, {
        key: `asset:${c1}:${c2}`,
        title: c2,
        children: new Map()
      });
    }

    const levelTwo = levelOne.children.get(c2)!;
    if (!levelTwo.children.has(c3)) {
      levelTwo.children.set(c3, []);
    }

    levelTwo.children.get(c3)!.push({
      key: `dataset:${dataset.id}`,
      title: dataset.datasetName,
      dataset
    });
  });

  return Array.from(levelOneMap.values()).map((levelOne) => ({
    key: levelOne.key,
    title: levelOne.title,
    children: Array.from(levelOne.children.values()).map((levelTwo) => ({
      key: levelTwo.key,
      title: levelTwo.title,
      children: Array.from(levelTwo.children.entries()).map(([levelThreeTitle, leafNodes]) => ({
        key: `${levelTwo.key}:${levelThreeTitle}`,
        title: levelThreeTitle,
        children: leafNodes
      }))
    }))
  }));
}

function buildAssetScopeKeys(assetPath: AssetPath): string[] {
  return [
    `c1:${assetPath.c1}`,
    `c2:${assetPath.c1}/${assetPath.c2}`,
    `c3:${assetPath.c1}/${assetPath.c2}/${assetPath.c3}`
  ];
}

function formatAssetLabel(assetPath: AssetPath): string {
  return `${assetPath.c1} / ${assetPath.c2} / ${assetPath.c3}`;
}

function getLinkedAssetPaths(template: TemplateItem): AssetPath[] {
  const pathMap = new Map<string, AssetPath>();

  if (template.assetCategory) {
    pathMap.set(formatAssetLabel(template.assetCategory), template.assetCategory);
  }

  getDatasetsByIds(template.datasetIds).forEach((dataset) => {
    const key = formatAssetLabel(dataset.assetPath);
    if (!pathMap.has(key)) {
      pathMap.set(key, dataset.assetPath);
    }
  });

  return Array.from(pathMap.values());
}

function buildTemplateLeafKey(scopeKey: string, templateId: number): string {
  return `template|${scopeKey}|${templateId}`;
}

function parseTemplateLeafId(key: string): number | null {
  if (!key.startsWith('template|')) {
    return null;
  }

  const templateId = Number(key.split('|').pop());
  return Number.isNaN(templateId) ? null : templateId;
}

function getDefaultTemplateTreeKey(templateId: number): string {
  const template = templates.value.find((item) => item.id === templateId);
  if (!template) {
    return '';
  }

  const c3ScopeKey = getLinkedAssetPaths(template)
    .flatMap((assetPath) => buildAssetScopeKeys(assetPath))
    .find((key) => key.startsWith('c3:'));

  return c3ScopeKey ? buildTemplateLeafKey(c3ScopeKey, templateId) : '';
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

const createDatasetSourceTypeLabels: Record<DataSourceItem['sourceType'], string> = {
  db: 'DB',
  api: 'API',
  bi: 'BI'
};

const createDatasetQueryModeLabels: Record<DatasetItem['queryMode'], string> = {
  db_sql: 'SQL 取样',
  direct_list: '直连列表'
};

function getSourceById(sourceId: number): DataSourceItem {
  return dataSources.find((item) => item.id === sourceId) ?? dataSources[0];
}

function getSourceFields(sourceId: number): SourceFieldOption[] {
  return JSON.parse(JSON.stringify(dataSourceFieldCatalog[sourceId] ?? [])) as SourceFieldOption[];
}

function getSampleRows(sourceId: number): SamplePayload {
  return JSON.parse(JSON.stringify(dataSourceSampleRows[sourceId] ?? [])) as SamplePayload;
}

function buildDbDefaultSql(sourceName: string): string {
  return [
    '-- 请输入用于提取样本数据的 SQL',
    `-- 数据源：${sourceName}`,
    'SELECT *',
    'FROM demo_table',
    'LIMIT 20;'
  ].join('\n');
}

function buildDirectDefinition(source: DataSourceItem): string {
  if (source.sourceType === 'api') {
    return `直连 API 来源：${source.sourceName}，直接复用上游返回的列表结果。`;
  }

  return `直连 BI 来源：${source.sourceName}，直接复用上游报表或指标列表结果。`;
}

function buildPreviewMessage(dataset: Pick<DatasetItem, 'sourceType' | 'previewPassed'>): string {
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

function buildFieldMappings(sourceId: number): FieldMapping[] {
  return getSourceFields(sourceId).map((field) => ({
    originalKey: field.key,
    displayTitle: field.title,
    originalTitle: field.title,
    fieldType: field.type
  }));
}

function touchCreateDatasetPreview(
  form: CreateDatasetFormState,
  sourceType: DataSourceItem['sourceType'],
  previewPassed = form.previewPassed
): CreateDatasetFormState {
  return {
    ...form,
    previewPassed,
    previewMessage: buildPreviewMessage({ sourceType, previewPassed }),
    sampleCount: previewPassed ? getSampleRows(form.sourceId).length : 0
  };
}

function buildCreateDatasetFormState(
  categoryKey = '',
  sourceId = dataSources[0]?.id ?? 0
): CreateDatasetFormState {
  const source = getSourceById(sourceId);
  const assetCategoryKey = categoryKey || getAssetCategoryKey(source.assetPath) || '';
  const draft = {
    datasetName:
      source.sourceType === 'db' ? '' : `未命名${createDatasetSourceTypeLabels[source.sourceType]}数据集`,
    sourceId: source.id,
    assetCategoryKey,
    queryMode: source.sourceType === 'db' ? 'db_sql' : 'direct_list',
    queryDefinition:
      source.sourceType === 'db'
        ? buildDbDefaultSql(source.sourceName)
        : buildDirectDefinition(source),
    status: 0,
    previewPassed: source.sourceType !== 'db',
    previewMessage: '',
    sampleCount: 0,
    fieldMappings: buildFieldMappings(source.id)
  } satisfies CreateDatasetFormState;

  return touchCreateDatasetPreview(draft, source.sourceType, draft.previewPassed);
}

function buildDefaultSample(datasetIds: number[]): string {
  const rows = datasetIds.flatMap((datasetId) => {
    const dataset = getDatasetsByIds(datasetIds).find((item) => item.id === datasetId);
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

function buildAssetCategoryTreeOptions(
  nodes: Array<{ key: string; title: string; level: 'c1' | 'c2' | 'c3'; children?: any[] }>
): AssetCategoryTreeOption[] {
  return nodes.map((node) => ({
    title: node.title,
    value: node.key,
    key: node.key,
    selectable: node.level === 'c3',
    disabled: node.level !== 'c3',
    children: node.children ? buildAssetCategoryTreeOptions(node.children) : undefined
  }));
}

function parseAssetCategoryKey(key?: string): AssetPath | null {
  if (!key || !key.startsWith('c3:')) {
    return null;
  }

  const path = key.slice(3).split('/');
  if (path.length !== 3) {
    return null;
  }

  return {
    c1: path[0],
    c2: path[1],
    c3: path[2]
  };
}

function getAssetCategoryKey(assetCategory: AssetPath | null | undefined): string | undefined {
  return assetCategory ? `c3:${assetCategory.c1}/${assetCategory.c2}/${assetCategory.c3}` : undefined;
}

function buildTemplateBaseFieldOptions(template: TemplateItem): EditorFieldOption[] {
  return [
    {
      key: 'templateName',
      title: '模板名称',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'templateCode',
      title: '模板编码',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'templateType',
      title: '模板类型',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'templateDesc',
      title: '模板说明',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'assetCategory',
      title: '所属分类',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'businessDomain',
      title: '业务域',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'deliveryType',
      title: '触达类型',
      type: 'string',
      datasetName: '基础信息'
    },
    {
      key: 'updateTime',
      title: '更新时间',
      type: 'string',
      datasetName: '基础信息'
    }
  ];
}

function buildTemplateBaseSample(template: TemplateItem): SampleRow {
  return {
    templateName: template.templateName || '未命名模板',
    templateCode: template.templateCode || '待生成编码',
    templateType: getTemplateTypeLabel(template.templateType),
    templateDesc: template.templateDesc || '未填写模板说明',
    assetCategory: template.assetCategory ? formatAssetLabel(template.assetCategory) : '未选择分类',
    businessDomain: inferBusinessDomain(template),
    deliveryType: inferDeliveryType(template),
    updateTime: template.updateTime || nowString()
  };
}

function mergeTemplatePreviewSample(template: TemplateItem, sample: SampleRow | null): SampleRow {
  return {
    ...buildTemplateBaseSample(template),
    ...(sample ?? {})
  };
}

function resetEditorRuntime(template: TemplateItem): void {
  editorPreviewSampleText.value = buildDefaultSample(template.datasetIds);
  editorPreviewHtml.value = '';
  editorPreviewWarnings.value = [];
  editorReviewHints.value = [];
  editorImageSnapshotReady.value = false;
  editorAiDraftGenerated.value = false;
  editorPreviewMode.value = 'desktop';
  editorSidebarMode.value = template.templateType === 'html' ? 'ai' : 'binding';
  editorCanvasMode.value = 'desktop';
  editorAiPromptCollapsed.value = false;
  editorAiFollowupPrompt.value = '';
  editorAiOptimizing.value = false;
  editorAiConversation.value =
    template.templateType === 'html' && template.htmlContent.trim()
      ? [
        createAiConversationMessage(
          'assistant',
          '当前 HTML 草稿已就绪，可以继续描述你想优化的布局、字段区块、信息层级或操作区，我会基于现有内容继续调整。'
        )
      ]
      : [];
  void nextTick(() => syncRichTextEditor());
}

function commitEditorForm(): void {
  syncRichTextContent();
  editorForm.value.editorMode = 'mixed';
  editorForm.value.datasetCount = editorForm.value.datasetIds.length;
  editorForm.value.editorSchema = buildEditorSchema(editorForm.value);
}

function syncRichTextEditor(): void {
  if (editorRichTextRef.value && editorForm.value.templateType === 'html') {
    editorRichTextRef.value.innerHTML = editorForm.value.htmlContent;
  }
}

function syncRichTextContent(): void {
  if (editorRichTextRef.value && editorForm.value.templateType === 'html') {
    editorForm.value.htmlContent = editorRichTextRef.value.innerHTML;
  }
}

function setEditorCanvasMode(mode: EditorCanvasMode): void {
  if (mode === editorCanvasMode.value) {
    return;
  }

  if (editorCanvasMode.value === 'raw') {
    editorCanvasMode.value = mode;
    void nextTick(() => syncRichTextEditor());
    return;
  }

  syncRichTextContent();
  editorCanvasMode.value = mode;
}

function applyRichTextCommand(command: string, value?: string): void {
  editorRichTextRef.value?.focus();
  document.execCommand(command, false, value);
  syncRichTextContent();
}

function applyBlockFormat(value: string): void {
  applyRichTextCommand('formatBlock', value);
}

function handleEditorTemplateTypeChange(value: TemplateItem['templateType']): void {
  syncRichTextContent();
  editorForm.value.templateType = value;
  editorSidebarMode.value = value === 'html' ? 'ai' : 'binding';
  if (value !== 'html') {
    editorCanvasMode.value = 'desktop';
    editorAiDraftGenerated.value = false;
    editorAiPromptCollapsed.value = false;
    editorAiFollowupPrompt.value = '';
    editorAiConversation.value = [];
    editorAiOptimizing.value = false;
  } else {
    editorAiPromptCollapsed.value = false;
  }

  // 当模板类型不是消息模板时，重置附件选择
  if (value !== 'rich_text') {
    editorForm.value.hasAttachment = false;
  }
}

function handleEditorTemplateTypeSelect(value: unknown): void {
  handleEditorTemplateTypeChange(String(value) as TemplateItem['templateType']);
}

function handleEditorAssetCategoryChange(value?: string): void {
  editorForm.value.assetCategory = parseAssetCategoryKey(value);
}

function handleEditorAssetCategorySelect(value: unknown): void {
  handleEditorAssetCategoryChange(typeof value === 'string' ? value : undefined);
}

function insertMessageFieldToken(fieldKey: string): void {
  const nextToken = `{{${fieldKey}}}`;
  const textarea = editorMessageTextareaRef.value?.resizableTextArea?.textArea;

  if (!textarea) {
    editorForm.value.htmlContent = editorForm.value.htmlContent.trim()
      ? `${editorForm.value.htmlContent}\n${nextToken}`
      : nextToken;
    return;
  }

  const start = textarea.selectionStart ?? 0;
  const end = textarea.selectionEnd ?? start;
  const content = editorForm.value.htmlContent;

  editorForm.value.htmlContent = `${content.slice(0, start)}${nextToken}${content.slice(end)}`;

  void nextTick(() => {
    const activeTextarea = editorMessageTextareaRef.value?.resizableTextArea?.textArea;
    if (!activeTextarea) {
      return;
    }
    const cursor = start + nextToken.length;
    activeTextarea.focus();
    activeTextarea.setSelectionRange(cursor, cursor);
  });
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

function escapeTemplateText(content: string): string {
  return content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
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
  const previewSample = mergeTemplatePreviewSample(editorForm.value, sample);

  if (!editorForm.value.datasetIds.length) {
    warnings.push('当前模板尚未绑定数据集。');
  }

  editorSelectedDatasets.value.forEach((item) => {
    if (item.status !== 1) {
      warnings.push(`${item.datasetName} 当前状态为${getDatasetStatusText(item.status)}，不建议发布。`);
    }
  });

  if (!editorForm.value.htmlContent.trim()) {
    warnings.push(
      editorForm.value.templateType === 'html'
        ? '模板内容为空，请先粘贴 HTML 或使用 AI 生成。'
        : '模板内容为空，请先补充消息正文。'
    );
    return warnings;
  }

  const allowedFieldKeys = new Set(editorFieldOptions.value.map((item) => item.key));
  const bindingKeys = extractTemplateBindings(editorForm.value.htmlContent);

  if (!bindingKeys.length) {
    warnings.push('模板内容尚未绑定数据字段，请先在数据绑定模式中插入变量。');
  }

  bindingKeys.forEach((fieldKey) => {
    if (!allowedFieldKeys.has(fieldKey)) {
      warnings.push(`绑定字段 ${fieldKey} 不在基础信息或已选数据源字段中。`);
      return;
    }
    if (!(fieldKey in previewSample)) {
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
  const previewSample = mergeTemplatePreviewSample(editorForm.value, sample);
  const resolvedHtml = editorForm.value.htmlContent.replace(
    /\{\{\s*([\w.-]+)\s*\}\}/g,
    (_, fieldKey: string) => String(previewSample[fieldKey] ?? `{{${fieldKey}}}`)
  );
  const previewContent = editorForm.value.templateType === 'html'
    ? resolvedHtml || '<div class="empty-html">当前还没有 HTML 草稿。</div>'
    : `<div class="message-template-preview">${escapeTemplateText(
      resolvedHtml || '当前还没有消息正文。'
    )}</div>`;

  return `
    <div class="editor-preview-content-shell">
      ${previewContent}
    </div>
  `;
}

function buildTemplatePreviewHtml(
  template: TemplateItem,
  sample: SampleRow | null,
  fieldOptions: EditorFieldOption[]
): string {
  const previewSample = mergeTemplatePreviewSample(template, sample);
  const resolvedHtml = template.htmlContent.replace(
    /\{\{\s*([\w.-]+)\s*\}\}/g,
    (_, fieldKey: string) => String(previewSample[fieldKey] ?? `{{${fieldKey}}}`)
  );
  const previewContent = template.templateType === 'html'
    ? resolvedHtml || '<div class="empty-html">当前模板还没有可预览的 HTML 内容。</div>'
    : `<div class="message-template-preview">${escapeTemplateText(
      resolvedHtml || '当前模板还没有可预览的消息内容。'
    )}</div>`;
  const sampleEntries = Object.entries(previewSample)
    .slice(0, 6)
    .map(([key, value]) => `<span>${key}: ${String(value)}</span>`)
    .join('')
    || '<span>暂无样本数据</span>';
  const bindingItems = extractTemplateBindings(template.htmlContent)
    .map((fieldKey) => {
      const field = fieldOptions.find((item) => item.key === fieldKey);
      const fieldLabel = field ? `${field.title} (${field.key})` : fieldKey;
      const fieldValue = String(previewSample[fieldKey] ?? '-');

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
          <span>${template.templateCode || '待生成编码'} · ${getTemplateTypeLabel(template.templateType)}</span>
        </div>
        <strong>模板预览</strong>
      </header>
      <section class="modal-render-card__sample">${sampleEntries}</section>
      <section class="modal-render-card__content">
        ${previewContent}
      </section>
      <section class="modal-render-card__blocks">
        <h4>字段绑定摘要</h4>
        <ul>${bindingItems || '<li><strong>暂无绑定</strong><span>当前模板未配置变量占位</span><em>-</em></li>'}</ul>
      </section>
    </article>
  `;
}

function inferBusinessDomain(template: TemplateItem): string {
  if (template.assetCategory?.c1) {
    return template.assetCategory.c1;
  }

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

function getTemplateTypeLabel(templateType: TemplateItem['templateType']): string {
  if (templateType === 'html') {
    return '图表卡片模板';
  }
  if (templateType === 'rich_text') {
    return '文本消息模板';
  }
  if (templateType === 'attachment') {
    return '附件模板';
  }
  if (templateType === 'link') {
    return '链接模板';
  }
  return '表单模板';
}

function buildTemplateProfile(template: TemplateItem): TemplateProfile {
  const linkedDatasets = getDatasetsByIds(template.datasetIds);
  const matchedTasks = tasks.filter((task) => task.templateName === template.templateName);
  const businessDomain = inferBusinessDomain(template);
  const deliveryType = inferDeliveryType(template);
  const assetPaths = getLinkedAssetPaths(template);
  const assetLabels = assetPaths.map((item) => formatAssetLabel(item));
  const assetScopeKeys = assetPaths.flatMap((item) => buildAssetScopeKeys(item));

  return {
    id: template.id,
    templateName: template.templateName,
    templateCode: template.templateCode,
    templateDesc: template.templateDesc || '当前模板暂未补充说明。',
    assetCategoryLabel: assetLabels[0] ?? '未选择分类',
    templateType: getTemplateTypeLabel(template.templateType),
    businessDomain,
    deliveryType,
    assetLabels,
    assetScopeKeys,
    datasetNames: linkedDatasets.map((item) => item.datasetName),
    sourceNames: linkedDatasets.map((item) => item.sourceName),
    referenceTaskCount: matchedTasks.length,
    runningTaskCount: matchedTasks.filter((task) => task.status === 2).length,
    summary: `${businessDomain} · ${linkedDatasets.length} 个数据集`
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
      if (filters.value.templateType && item.templateType !== filters.value.templateType) {
        return false;
      }
      if (keyword) {
        const searchText = [
          item.templateName,
          item.templateCode,
          item.templateDesc,
          profile.templateType,
          profile.businessDomain,
          profile.deliveryType,
          profile.assetLabels.join(' '),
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
const activeTemplateFieldOptions = computed(() => [
  ...buildTemplateBaseFieldOptions(activeTemplate.value),
  ...getTemplateFieldOptions(activeTemplate.value.datasetIds)
]);
const activeTemplatePreviewSample = computed(() =>
  parseSampleText(buildDefaultSample(activeTemplate.value.datasetIds))
);
const activeTemplatePreviewSampleText = computed(() =>
  JSON.stringify(activeTemplatePreviewSample.value ?? {}, null, 2)
);
const activeTemplatePreviewHtml = computed(() =>
  buildTemplatePreviewHtml(activeTemplate.value, activeTemplatePreviewSample.value, activeTemplateFieldOptions.value)
);
const editorSelectedDatasets = computed(() => getDatasetsByIds(editorForm.value.datasetIds));
const editorDatasetTree = computed<EditorDatasetTreeNode[]>(() => buildEditorDatasetTreeNodes(getEnabledDatasets()));

// 构建包含分类和数据集的树形结构
interface EditorCategoryTreeNode {
  key: string;
  title: string;
  level: 'c1' | 'c2' | 'c3';
  children?: (EditorCategoryTreeNode | EditorDatasetTreeNode)[];
  datasetCount?: number;
}

const editorCategoryTree = computed<EditorCategoryTreeNode[]>(() => {
  // 复制 assetTreeNodes
  const buildCategoryTree = (nodes: AssetTreeNode[]): EditorCategoryTreeNode[] => {
    return nodes.map(node => {
      const children: (EditorCategoryTreeNode | EditorDatasetTreeNode)[] = [];

      // 递归处理子分类
      if (node.children && node.children.length > 0) {
        children.push(...buildCategoryTree(node.children));
      }

      // 如果是 c3 级别，添加对应的数据集
      if (node.level === 'c3') {
        // 从 key 中提取路径
        let nodePath = '';
        if (node.key.startsWith('c3:')) {
          nodePath = node.key.slice(3);
        } else if (node.key.startsWith('c2:')) {
          nodePath = node.key.slice(3);
        } else if (node.key.startsWith('c1:')) {
          nodePath = node.key.slice(3);
        }

        const pathParts = nodePath.split('/');

        // 匹配数据集
        const targetDatasets = getEnabledDatasets().filter(dataset => {
          if (node.level === 'c3' && pathParts.length >= 3) {
            return dataset.assetPath.c1 === pathParts[0] &&
              dataset.assetPath.c2 === pathParts[1] &&
              dataset.assetPath.c3 === pathParts[2];
          }
          if (node.level === 'c2' && pathParts.length >= 2) {
            return dataset.assetPath.c1 === pathParts[0] &&
              dataset.assetPath.c2 === pathParts[1];
          }
          if (node.level === 'c1' && pathParts.length >= 1) {
            return dataset.assetPath.c1 === pathParts[0];
          }
          return false;
        });

        targetDatasets.forEach(dataset => {
          children.push({
            key: `dataset:${dataset.id}`,
            title: dataset.datasetName,
            dataset
          });
        });
      }

      // 计算该分类下的所有数据集数量（包括子分类）
      let totalDatasetCount = 0;
      const countDatasets = (nodes: (EditorCategoryTreeNode | EditorDatasetTreeNode)[]): number => {
        let count = 0;
        nodes.forEach(n => {
          if ('dataset' in n) {
            count++;
          } else if (n.children) {
            count += countDatasets(n.children);
          }
        });
        return count;
      };

      if (children.length > 0) {
        totalDatasetCount = countDatasets(children);
      }

      return {
        ...node,
        children: children.length > 0 ? children : undefined,
        datasetCount: totalDatasetCount
      };
    });
  };

  return buildCategoryTree(assetTreeNodes);
});

// 筛选分类树
const filteredEditorCategoryTree = computed(() => {
  const keyword = editorCategoryKeyword.value.trim().toLowerCase();

  if (!keyword) {
    return editorCategoryTree.value;
  }

  const filterTree = (nodes: (EditorCategoryTreeNode | EditorDatasetTreeNode)[]): (EditorCategoryTreeNode | EditorDatasetTreeNode)[] => {
    return nodes.reduce((result, node) => {
      if ('dataset' in node) {
        // 数据集节点
        const dataset = node.dataset;
        if (dataset?.datasetName.toLowerCase().includes(keyword) ||
          dataset?.sourceName.toLowerCase().includes(keyword)) {
          result.push(node);
        }
      } else {
        // 分类节点
        const children = node.children ? filterTree(node.children) : [];
        const titleMatch = node.title.toLowerCase().includes(keyword);

        if (titleMatch || children.length > 0) {
          result.push({
            ...node,
            children: children.length > 0 ? children : node.children
          });
        }
      }
      return result;
    }, [] as (EditorCategoryTreeNode | EditorDatasetTreeNode)[]);
  };

  return filterTree(editorCategoryTree.value) as EditorCategoryTreeNode[];
});

// 收集所有需要展开的 key
watch(filteredEditorCategoryTree, (tree) => {
  const collectKeys = (nodes: (EditorCategoryTreeNode | EditorDatasetTreeNode)[]): string[] => {
    return nodes.reduce((keys, node) => {
      keys.push(node.key);
      if (!('dataset' in node) && node.children) {
        keys.push(...collectKeys(node.children));
      }
      return keys;
    }, [] as string[]);
  };

  editorCategoryExpandedKeys.value = collectKeys(tree);
}, { immediate: true });

// 清除分类筛选
const clearEditorCategoryFilter = () => {
  editorCategoryKeyword.value = '';
};

const toggleFieldTreeNode = (key: string) => {
  const index = editorFieldTreeExpandedKeys.value.indexOf(key);
  if (index === -1) {
    editorFieldTreeExpandedKeys.value.push(key);
  } else {
    editorFieldTreeExpandedKeys.value.splice(index, 1);
  }
};

const createDatasetActiveSource = computed<DataSourceItem | null>(() => {
  if (!dataSources.length) {
    return null;
  }

  return dataSources.find((item) => item.id === createDatasetForm.value.sourceId) ?? dataSources[0];
});

const createDatasetSampleRows = computed<CreateDatasetSampleTableRow[]>(() => {
  if (!createDatasetForm.value.previewPassed || !createDatasetActiveSource.value) {
    return [];
  }

  return getSampleRows(createDatasetForm.value.sourceId).map((row, index) => ({
    ...row,
    __rowKey: `create-dataset-${createDatasetForm.value.sourceId}-${index}`
  }));
});

const createDatasetSampleColumns = computed(() =>
  createDatasetForm.value.fieldMappings.map((item) => ({
    title: item.displayTitle,
    dataIndex: item.originalKey,
    key: item.originalKey,
    fieldType: item.fieldType
  }))
);

const createDatasetSampleJson = computed(() =>
  JSON.stringify(createDatasetSampleRows.value.map(({ __rowKey, ...row }) => row), null, 2)
);

const createDatasetCanSave = computed(
  () =>
    !createDatasetActiveSource.value ||
    createDatasetActiveSource.value.sourceType !== 'db' ||
    createDatasetForm.value.previewPassed
);

function handleCreateDatasetSourceChange(sourceId: number): void {
  const source = getSourceById(sourceId);
  const current = createDatasetForm.value;
  const nextCategoryKey = current.assetCategoryKey || getAssetCategoryKey(source.assetPath) || '';
  const nextDatasetName =
    current.datasetName.trim() ||
    (source.sourceType === 'db' ? '' : `未命名${createDatasetSourceTypeLabels[source.sourceType]}数据集`);
  const nextDraft = {
    ...current,
    datasetName: nextDatasetName,
    sourceId: source.id,
    assetCategoryKey: nextCategoryKey,
    queryMode: source.sourceType === 'db' ? 'db_sql' : 'direct_list',
    queryDefinition:
      source.sourceType === 'db'
        ? buildDbDefaultSql(source.sourceName)
        : buildDirectDefinition(source),
    previewPassed: source.sourceType !== 'db',
    previewMessage: '',
    sampleCount: 0,
    fieldMappings: buildFieldMappings(source.id)
  } satisfies CreateDatasetFormState;

  createDatasetForm.value = touchCreateDatasetPreview(
    nextDraft,
    source.sourceType,
    nextDraft.previewPassed
  );
}

function handleCreateDatasetQueryChange(value: string): void {
  const source = createDatasetActiveSource.value;
  createDatasetForm.value.queryDefinition = value;

  if (!source) {
    return;
  }

  if (source.sourceType === 'db') {
    createDatasetForm.value = touchCreateDatasetPreview(createDatasetForm.value, source.sourceType, false);
    return;
  }

  createDatasetForm.value = touchCreateDatasetPreview(createDatasetForm.value, source.sourceType, true);
}

function fetchCreateDatasetSamples(): void {
  const source = createDatasetActiveSource.value;

  if (!source || source.sourceType !== 'db') {
    return;
  }

  const hasQuery = createDatasetForm.value.queryDefinition.trim().length > 0;
  createDatasetForm.value = touchCreateDatasetPreview(
    createDatasetForm.value,
    source.sourceType,
    hasQuery
  );
}

const openCreateDatasetModal = (categoryKey?: string) => {
  createDatasetForm.value = buildCreateDatasetFormState(categoryKey);
  createDatasetModalVisible.value = true;
};

const closeCreateDatasetModal = () => {
  createDatasetModalVisible.value = false;
};

const saveCreateDataset = () => {
  if (!createDatasetForm.value.datasetName.trim()) {
    message.warning('请输入数据集名称');
    return;
  }

  if (!createDatasetForm.value.assetCategoryKey) {
    message.warning('请选择分类');
    return;
  }

  const assetPath = parseAssetCategoryKey(createDatasetForm.value.assetCategoryKey);
  if (!assetPath) {
    message.warning('请选择有效的分类（C3级别）');
    return;
  }

  const source = createDatasetActiveSource.value;
  if (!source) {
    message.warning('请选择数据源');
    return;
  }

  if (source.sourceType === 'db' && !createDatasetForm.value.previewPassed) {
    message.warning('DB 数据源请先获取样本后再保存。');
    return;
  }

  const nextId =
    Math.max(0, ...datasetLibrary.value.map((item) => item.id)) + 1;
  const newDataset: DatasetItem = {
    id: nextId,
    sourceId: source.id,
    sourceType: source.sourceType,
    datasetName: createDatasetForm.value.datasetName.trim(),
    sourceName: source.sourceName,
    assetPath,
    queryMode: createDatasetForm.value.queryMode,
    queryDefinition: createDatasetForm.value.queryDefinition.trim(),
    outputType: 'list',
    status: createDatasetForm.value.status,
    previewPassed: createDatasetForm.value.previewPassed,
    previewMessage: createDatasetForm.value.previewMessage,
    referenceCount: 0,
    sampleCount: createDatasetForm.value.sampleCount,
    updateTime: nowString(),
    fieldMappings: createDatasetForm.value.fieldMappings.map((item) => ({ ...item }))
  };

  datasetLibrary.value = [newDataset, ...datasetLibrary.value];

  message.success('数据集新增成功');
  closeCreateDatasetModal();
};
const editorAssetCategoryTreeData = computed(() => buildAssetCategoryTreeOptions(assetTreeNodes));
const editorBaseFieldOptions = computed<EditorFieldOption[]>(() =>
  buildTemplateBaseFieldOptions(editorForm.value)
);
const editorDatasetFieldOptions = computed<EditorFieldOption[]>(() =>
  getTemplateFieldOptions(editorForm.value.datasetIds)
);
const editorFieldOptions = computed<EditorFieldOption[]>(() => [
  ...editorBaseFieldOptions.value,
  ...editorDatasetFieldOptions.value
]);
const editorFieldTree = computed<EditorFieldTreeNode[]>(() => {
  const tree: EditorFieldTreeNode[] = [];

  // 1. 系统字段（包含创建对象和推送对象）
  const systemFieldGroup: EditorFieldTreeNode = {
    key: 'system',
    title: '系统字段',
    type: 'group',
    children: [
      // 1.1 模板创建对象（子分组）
      {
        key: 'template',
        title: '模板创建对象',
        type: 'group',
        children: [
          { key: 'templateCreator', title: '创建人', type: 'field', field: { key: 'templateCreator', title: '创建人', type: 'string', datasetName: '模板创建对象' } },
          { key: 'templateCreateTime', title: '创建时间', type: 'field', field: { key: 'templateCreateTime', title: '创建时间', type: 'string', datasetName: '模板创建对象' } },
          { key: 'templateUpdater', title: '更新人', type: 'field', field: { key: 'templateUpdater', title: '更新人', type: 'string', datasetName: '模板创建对象' } },
          { key: 'templateUpdateTime', title: '更新时间', type: 'field', field: { key: 'templateUpdateTime', title: '更新时间', type: 'string', datasetName: '模板创建对象' } },
          { key: 'templateStatus', title: '模板状态', type: 'field', field: { key: 'templateStatus', title: '模板状态', type: 'string', datasetName: '模板创建对象' } },
          ...editorBaseFieldOptions.value.map(field => ({
            key: field.key,
            title: field.title,
            type: 'field' as const,
            field
          }))
        ]
      },
      // 1.2 推送对象（子分组）
      {
        key: 'push',
        title: '推送对象',
        type: 'group',
        children: [
          { key: 'pushUserName', title: '姓名', type: 'field', field: { key: 'pushUserName', title: '姓名', type: 'string', datasetName: '推送对象' } },
          { key: 'pushUserNo', title: '工号', type: 'field', field: { key: 'pushUserNo', title: '工号', type: 'string', datasetName: '推送对象' } },
          { key: 'pushEvent', title: '推送事件', type: 'field', field: { key: 'pushEvent', title: '推送事件', type: 'string', datasetName: '推送对象' } },
          { key: 'pushTime', title: '推送时间', type: 'field', field: { key: 'pushTime', title: '推送时间', type: 'string', datasetName: '推送对象' } },
          { key: 'pushChannel', title: '推送渠道', type: 'field', field: { key: 'pushChannel', title: '推送渠道', type: 'string', datasetName: '推送对象' } },
          { key: 'pushStatus', title: '推送状态', type: 'field', field: { key: 'pushStatus', title: '推送状态', type: 'string', datasetName: '推送对象' } }
        ]
      }
    ]
  };
  tree.push(systemFieldGroup);

  // 2. 数据集字段（平级，按数据集分组）
  const datasetGroup: EditorFieldTreeNode = {
    key: 'dataset',
    title: '数据集字段',
    type: 'group',
    children: []
  };

  const datasetsById = new Map<string, EditorFieldTreeNode>();
  getDatasetsByIds(editorForm.value.datasetIds).forEach(dataset => {
    const datasetNode: EditorFieldTreeNode = {
      key: `dataset-${dataset.id}`,
      title: dataset.datasetName,
      type: 'group',
      children: []
    };

    const fieldCatalog = dataSourceFieldCatalog[dataset.sourceId] ?? [];
    fieldCatalog.forEach(field => {
      datasetNode.children?.push({
        key: field.key,
        title: field.title,
        type: 'field',
        field: {
          ...field,
          datasetName: dataset.datasetName
        }
      });
    });

    if (datasetNode.children && datasetNode.children.length > 0) {
      datasetsById.set(dataset.datasetName, datasetNode);
    }
  });

  datasetGroup.children = Array.from(datasetsById.values());
  if (datasetGroup.children.length > 0) {
    tree.push(datasetGroup);
  }

  return tree;
});

// 默认展开所有分组
const expandedKeysInit = computed(() => {
  const keys: string[] = ['template', 'push'];
  // 添加所有数据集分组的 key
  if (editorFieldTree.value[1]?.children) {
    editorFieldTree.value[1].children.forEach(child => {
      if (child.type === 'group') {
        keys.push(child.key);
      }
    });
  }
  return keys;
});

// 同步展开的 keys
const syncExpandedKeys = () => {
  editorFieldTreeExpandedKeys.value = [...expandedKeysInit.value];
};
const editorPreviewPassed = computed(
  () => Boolean(editorPreviewHtml.value) && !editorPreviewWarnings.value.length
);
const isEditorHtmlTemplate = computed(() => editorForm.value.templateType === 'html');
const isEditorMessageTemplate = computed(() => editorForm.value.templateType === 'rich_text');
const editorAiDraftReady = computed(
  () => isEditorHtmlTemplate.value && Boolean(editorForm.value.htmlContent.trim())
);
const editorAiOptimizationReady = computed(
  () => isEditorHtmlTemplate.value
    && editorSidebarMode.value === 'ai'
    && (editorAiDraftGenerated.value || (editorMode.value === 'edit' && editorAiDraftReady.value))
);
const editorWorkbenchHasAssistant = computed(
  () => editorAiOptimizationReady.value
);
const isEditorSteppedMode = computed(
  () => editorMode.value === 'create' || editorMode.value === 'edit'
);
const isEditorCreateMode = computed(() => editorMode.value === 'create');
const isEditorFreeStepMode = computed(() => editorMode.value === 'edit');
const editorCurrentStepIndex = computed(() =>
  Math.max(0, editorStepOrder.indexOf(editorActiveTab.value))
);
const editorCanGoPrevious = computed(
  () => isEditorSteppedMode.value && editorCurrentStepIndex.value > 0
);
const editorCanGoNext = computed(
  () => isEditorSteppedMode.value && editorCurrentStepIndex.value < editorStepOrder.length - 1
);
const editorProgressTitle = computed(() =>
  isEditorCreateMode.value ? '新增模板进度' : '编辑模板步骤'
);
const editorProgressDescription = computed(() => {
  if (isEditorCreateMode.value) {
    return editorTempSavedAt.value
      ? `最近暂存：${editorTempSavedAt.value}`
      : '支持先暂存，再继续完成剩余步骤。';
  }

  return '编辑模式支持自由切换任一步，修改后可直接保存。';
});

function getDatasetFieldOptions(dataset: DatasetItem): EditorFieldOption[] {
  return (dataSourceFieldCatalog[dataset.sourceId] ?? []).map((field) => ({
    ...field,
    datasetName: dataset.datasetName
  }));
}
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

const editorTitle = computed(() => {
  if (editorMode.value === 'edit') {
    return '编辑模板内容';
  }
  if (editorMode.value === 'copy') {
    return '复用模板';
  }
  return '新增模板';
});
const editorDatasetDragKey = 'itr-editor-dataset-id';

function getProfilesByScope(key: string): TemplateProfile[] {
  if (!key) {
    return libraryProfiles.value;
  }

  if (key.startsWith('c1:') || key.startsWith('c2:') || key.startsWith('c3:')) {
    return libraryProfiles.value.filter((item) => item.assetScopeKeys.includes(key));
  }

  const templateId = parseTemplateLeafId(key);
  if (templateId !== null) {
    return libraryProfiles.value.filter((item) => item.id === templateId);
  }

  return libraryProfiles.value;
}

const visibleLibraryProfiles = computed(() => getProfilesByScope(selectedLibraryKey.value));
const selectedTemplateId = computed(() => parseTemplateLeafId(selectedLibraryKey.value));
const isTemplateDetailMode = computed(() => selectedTemplateId.value !== null);
const currentListProfiles = computed(() =>
  isTemplateDetailMode.value ? libraryProfiles.value : visibleLibraryProfiles.value
);
const pagedLibraryProfiles = computed(() => {
  const start = (templateListCurrentPage.value - 1) * templateListPageSize;
  return currentListProfiles.value.slice(start, start + templateListPageSize);
});

const libraryTreeData = computed<LibraryTreeNode[]>(() => {
  const buildNodes = (nodes: AssetTreeNode[]): LibraryTreeNode[] =>
    nodes.reduce<LibraryTreeNode[]>((result, node) => {
      const scopedProfiles = getProfilesByScope(node.key);
      const branchChildren = node.children ? buildNodes(node.children) : [];
      const templateChildren =
        node.level === 'c3'
          ? scopedProfiles.map((item) => ({
            title: item.templateName,
            key: buildTemplateLeafKey(node.key, item.id),
            level: 'c3' as const,
            datasetCount: item.referenceTaskCount,
            statusText: item.deliveryType
          }))
          : [];
      const children = [...branchChildren, ...templateChildren];

      if (!scopedProfiles.length && !children?.length) {
        return result;
      }

      result.push({
        ...node,
        datasetCount: scopedProfiles.length,
        children
      });

      return result;
    }, []);

  return buildNodes(assetTreeNodes);
});

function collectLibraryKeys(nodes: LibraryTreeNode[]): string[] {
  return nodes.flatMap((node) => [node.key, ...collectLibraryKeys(node.children ?? [])]);
}

function filterLibraryTreeNodes(nodes: LibraryTreeNode[], searchText: string): LibraryTreeNode[] {
  const normalized = searchText.trim().toLowerCase();

  if (!normalized) {
    return nodes;
  }

  return nodes.reduce<LibraryTreeNode[]>((result, node) => {
    const children = filterLibraryTreeNodes(node.children ?? [], normalized);
    const matched = node.title.toLowerCase().includes(normalized);
    const statusMatched = node.statusText?.toLowerCase().includes(normalized) ?? false;

    if (matched || statusMatched || children.length > 0) {
      result.push({
        ...node,
        children
      });
    }

    return result;
  }, []);
}

function findLibraryTrail(nodes: LibraryTreeNode[], key: string, parents: string[] = []): string[] {
  for (const node of nodes) {
    const label = node.statusText ? `${node.title} · ${node.statusText}` : node.title;
    const nextTrail = [...parents, label];

    if (node.key === key) {
      return nextTrail;
    }

    const nestedTrail = findLibraryTrail(node.children ?? [], key, nextTrail);
    if (nestedTrail.length > 0) {
      return nestedTrail;
    }
  }

  return [];
}

const filteredLibraryTreeData = computed(() =>
  filterLibraryTreeNodes(libraryTreeData.value, libraryKeyword.value)
);

const selectedLibraryTrail = computed(() =>
  findLibraryTrail(libraryTreeData.value, selectedLibraryKey.value)
);
const currentListTitle = computed(() =>
  selectedLibraryKey.value ? '分类模板列表' : '全部模板列表'
);

watch(
  libraryProfiles,
  (profiles) => {
    if (!profiles.length) {
      selectedLibraryKey.value = '';
      return;
    }

    const nextSelectedTemplateId = parseTemplateLeafId(selectedLibraryKey.value);
    if (nextSelectedTemplateId !== null) {
      const current = profiles.find((item) => item.id === nextSelectedTemplateId);
      if (current) {
        if (current.id !== activeTemplateId.value) {
          activeTemplateId.value = current.id;
        }
        return;
      }

      selectedLibraryKey.value = '';
    }

    if (!profiles.some((item) => item.id === activeTemplateId.value)) {
      activeTemplateId.value = profiles[0].id;
    }
  },
  { immediate: true }
);

watch(
  filteredLibraryTreeData,
  (nodes) => {
    libraryExpandedKeys.value = collectLibraryKeys(nodes);
  },
  { immediate: true }
);

watch(
  [currentListProfiles, selectedLibraryKey],
  () => {
    templateListCurrentPage.value = 1;
  },
  { immediate: true }
);

function loadTemplate(templateId: number): void {
  if (!templates.value.some((item) => item.id === templateId)) {
    return;
  }
  activeTemplateId.value = templateId;
}

function getTemplateById(templateId: number): TemplateItem | undefined {
  return templates.value.find((item) => item.id === templateId);
}

function openTemplateDetail(templateId: number): void {
  loadTemplate(templateId);
  selectedLibraryKey.value = getDefaultTemplateTreeKey(templateId);
}

function openDetailPreview(): void {
  detailPreviewMode.value = 'desktop';
  templatePreviewVisible.value = true;
}

function closeDetailPreview(): void {
  templatePreviewVisible.value = false;
}

function handleLibrarySelect(selectedKeys: Array<string | number>): void {
  const rawKey = selectedKeys[0];
  if (rawKey === undefined) {
    return;
  }

  const key = String(rawKey);
  selectedLibraryKey.value = key;

  const templateId = parseTemplateLeafId(key);
  if (templateId !== null) {
    loadTemplate(templateId);
  }
}

function handleLibraryExpand(keys: Array<string | number>): void {
  libraryExpandedKeys.value = keys.map((item) => String(item));
}

function clearLibrarySelection(): void {
  selectedLibraryKey.value = '';
}

function resetFilters(): void {
  filters.value = {
    keyword: '',
    templateType: '',
    status: undefined
  };
  libraryKeyword.value = '';
  selectedLibraryKey.value = '';
}

function handleTemplateListPageChange(page: number): void {
  templateListCurrentPage.value = page;
}

function openReferenceTasks(templateId: number): void {
  const template = getTemplateById(templateId);

  if (!template) {
    return;
  }

  void router.push({
    name: 'tasks',
    query: {
      templateId: String(templateId),
      templateName: template.templateName
    }
  });
}

function normalizeEditorForm(): TemplateItem {
  syncRichTextContent();
  const draft = cloneTemplate(editorForm.value);
  draft.templateName = draft.templateName.trim();
  draft.templateCode = draft.templateCode.trim();
  draft.templateDesc = draft.templateDesc.trim();
  draft.editorMode = 'mixed';
  draft.datasetCount = draft.datasetIds.length;
  draft.editorSchema = buildEditorSchema(draft);

  // 确保 hasAttachment 字段有默认值
  if (draft.hasAttachment === undefined) {
    draft.hasAttachment = false;
  }

  return draft;
}

function clearEditorTempDraft(showMessage = false): void {
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(EDITOR_TEMP_DRAFT_KEY);
  }
  editorTempSavedAt.value = '';
  aiAssistImagePreviewUrl.value = '';
  aiAssistImageName.value = '';
  editorAiPromptCollapsed.value = false;
  editorAiFollowupPrompt.value = '';
  editorAiConversation.value = [];
  editorAiOptimizing.value = false;
  if (showMessage) {
    message.success('新增模板暂存已清空。');
  }
}

function loadEditorTempDraft(): boolean {
  if (typeof window === 'undefined') {
    editorTempSavedAt.value = '';
    return false;
  }

  const raw = window.localStorage.getItem(EDITOR_TEMP_DRAFT_KEY);
  if (!raw) {
    editorTempSavedAt.value = '';
    return false;
  }

  try {
    const payload = JSON.parse(raw) as Partial<EditorTempDraftPayload>;
    if (!payload.form) {
      clearEditorTempDraft();
      return false;
    }

    editorForm.value = cloneTemplate(payload.form);
    editorForm.value.id = 0;
    editorForm.value.status = 0;
    editorForm.value.updateTime = '';
    editorForm.value.templateType = payload.form.templateType ?? 'html';
    editorForm.value.editorMode = 'mixed';
    editorActiveTab.value = editorStepOrder.includes(payload.activeTab as EditorStepKey)
      ? (payload.activeTab as EditorStepKey)
      : 'base';
    editorTempSavedAt.value = payload.savedAt ?? '';
    aiAssistForm.value = payload.aiAssistForm
      ? { ...payload.aiAssistForm }
      : createDefaultAiAssistForm();
    aiAssistImagePreviewUrl.value = payload.aiImagePreviewUrl ?? '';
    aiAssistImageName.value = payload.aiImageName ?? '';
    resetEditorRuntime(editorForm.value);
    editorPreviewSampleText.value =
      payload.previewSampleText || buildDefaultSample(editorForm.value.datasetIds);
    editorImageSnapshotReady.value = Boolean(payload.imageSnapshotReady);
    editorAiDraftGenerated.value = payload.aiDraftGenerated ?? false;
    editorAiPromptCollapsed.value = false;
    editorAiFollowupPrompt.value = payload.aiFollowupPrompt ?? '';
    editorAiConversation.value = payload.aiConversation?.length
      ? payload.aiConversation.map((item) => ({ ...item }))
      : editorAiConversation.value;
    syncExpandedKeys();
    message.info('已恢复上次新增模板的暂存内容。');
    return true;
  } catch {
    clearEditorTempDraft();
    return false;
  }
}

function saveEditorTempDraft(): void {
  if (!isEditorCreateMode.value) {
    message.warning('暂存仅在新增模板流程中提供。');
    return;
  }

  const draft = normalizeEditorForm();
  draft.id = 0;
  draft.status = 0;
  draft.updateTime = '';

  const payload: EditorTempDraftPayload = {
    savedAt: nowString(),
    activeTab: editorActiveTab.value,
    form: draft,
      previewSampleText: editorPreviewSampleText.value,
      aiDraftGenerated: editorAiDraftGenerated.value,
      aiAssistForm: { ...aiAssistForm.value },
    imageSnapshotReady: editorImageSnapshotReady.value,
    aiImagePreviewUrl: aiAssistImagePreviewUrl.value,
    aiImageName: aiAssistImageName.value,
    aiPromptCollapsed: editorAiPromptCollapsed.value,
    aiFollowupPrompt: editorAiFollowupPrompt.value,
    aiConversation: editorAiConversation.value.map((item) => ({ ...item }))
  };

  if (typeof window !== 'undefined') {
    window.localStorage.setItem(EDITOR_TEMP_DRAFT_KEY, JSON.stringify(payload));
  }

  editorTempSavedAt.value = payload.savedAt;
  message.success('新增模板已暂存，本地关闭后可继续编辑。');
}

function validateEditorStep(step: EditorStepKey, showMessage = true): boolean {
  const draft = normalizeEditorForm();
  editorForm.value.templateName = draft.templateName;
  editorForm.value.templateCode = draft.templateCode;
  editorForm.value.templateType = draft.templateType;
  editorForm.value.assetCategory = draft.assetCategory;
  editorForm.value.editorMode = draft.editorMode;
  editorForm.value.datasetCount = draft.datasetCount;
  editorForm.value.editorSchema = draft.editorSchema;
  editorForm.value.htmlContent = draft.htmlContent;

  if (step === 'base') {
    if (!draft.templateName) {
      if (showMessage) {
        message.warning('请先填写模板名称，再进入下一步。');
      }
      return false;
    }
    if (!draft.templateCode) {
      if (showMessage) {
        message.warning('请先填写模板编码，再进入下一步。');
      }
      return false;
    }
    if (!draft.assetCategory) {
      if (showMessage) {
        message.warning('请先选择模板所属分类，再进入下一步。');
      }
      return false;
    }
    if (!draft.datasetIds.length) {
      if (showMessage) {
        message.warning('请至少关联一个数据集，再进入下一步。');
      }
      return false;
    }

    // 当选择消息模板时，附件配置为必填
    if (draft.templateType === 'rich_text' && draft.hasAttachment === undefined) {
      if (showMessage) {
        message.warning('请选择是否有附件，再进入下一步。');
      }
      return false;
    }
  }

  if (step === 'template') {
    if (!validateEditorStep('base', showMessage)) {
      return false;
    }
    if (!draft.renderRule.trim()) {
      if (showMessage) {
        message.warning('请先维护模板渲染规则，再进入下一步。');
      }
      return false;
    }
    if (!draft.htmlContent.trim()) {
      if (showMessage) {
        message.warning(
          draft.templateType === 'html'
            ? '请先补充模板正文或生成 HTML 草稿，再进入下一步。'
            : '请先补充消息模板正文，再进入下一步。'
        );
      }
      return false;
    }
  }

  return true;
}

function handleEditorTabChange(nextKey: string): void {
  const nextTab = nextKey as EditorStepKey;
  if (!isEditorSteppedMode.value || isEditorFreeStepMode.value) {
    editorActiveTab.value = nextTab;
    return;
  }

  const currentIndex = editorStepOrder.indexOf(editorActiveTab.value);
  const nextIndex = editorStepOrder.indexOf(nextTab);

  if (nextIndex <= currentIndex) {
    editorActiveTab.value = nextTab;
    return;
  }

  for (let index = currentIndex; index < nextIndex; index += 1) {
    if (!validateEditorStep(editorStepOrder[index], true)) {
      return;
    }
  }

  editorActiveTab.value = nextTab;
}

function goToPreviousEditorStep(): void {
  const currentIndex = editorStepOrder.indexOf(editorActiveTab.value);
  if (currentIndex <= 0) {
    return;
  }
  editorActiveTab.value = editorStepOrder[currentIndex - 1];
}

function goToNextEditorStep(): void {
  const currentIndex = editorStepOrder.indexOf(editorActiveTab.value);
  if (currentIndex < 0 || currentIndex >= editorStepOrder.length - 1) {
    return;
  }
  if (isEditorCreateMode.value && !validateEditorStep(editorStepOrder[currentIndex], true)) {
    return;
  }
  editorActiveTab.value = editorStepOrder[currentIndex + 1];
}

function createTemplate(): void {
  editorMode.value = 'create';
  editorActiveTab.value = 'base';
  aiAssistForm.value = createDefaultAiAssistForm();
  if (!loadEditorTempDraft()) {
    aiAssistImagePreviewUrl.value = '';
    aiAssistImageName.value = '';
    editorForm.value = createEmptyTemplate();
    editorForm.value.blocks = [];
    editorForm.value.templateType = 'html';
    editorForm.value.editorMode = 'mixed';
    editorTempSavedAt.value = '';
    resetEditorRuntime(editorForm.value);
  }
  syncExpandedKeys();
  editorOpen.value = true;
}

function editTemplate(): void {
  editorMode.value = 'edit';
  editorActiveTab.value = 'base';
  editorTempSavedAt.value = '';
  aiAssistForm.value = createDefaultAiAssistForm();
  aiAssistImagePreviewUrl.value = '';
  aiAssistImageName.value = '';
  editorForm.value = cloneTemplate(activeTemplate.value);
  editorForm.value.templateType = activeTemplate.value.templateType ?? 'html';
  editorForm.value.editorMode = 'mixed';
  resetEditorRuntime(editorForm.value);
  syncExpandedKeys();
  editorOpen.value = true;
}

function duplicateTemplate(): void {
  const current = activeTemplate.value;
  const duplicated = cloneTemplate(current);
  duplicated.id = 0;
  duplicated.templateName = `${current.templateName} - 副本`;
  duplicated.templateCode = generateTemplateCode();
  duplicated.templateType = current.templateType ?? 'html';
  duplicated.editorMode = 'mixed';
  duplicated.status = 0;
  duplicated.updateTime = '';
  editorMode.value = 'copy';
  editorActiveTab.value = 'base';
  editorTempSavedAt.value = '';
  aiAssistForm.value = createDefaultAiAssistForm();
  aiAssistImagePreviewUrl.value = '';
  aiAssistImageName.value = '';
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

function addDatasetToEditor(datasetId: number): void {
  const dataset = datasetLibrary.value.find((item) => item.id === datasetId);

  if (!dataset) {
    return;
  }

  if (dataset.status !== 1) {
    message.warning('仅启用状态的数据集允许关联到内容模板。');
    return;
  }

  if (editorForm.value.datasetIds.includes(datasetId)) {
    return;
  }

  editorForm.value.datasetIds = [...editorForm.value.datasetIds, datasetId];
  refreshEditorSample();
  syncExpandedKeys();
  message.success('数据集已加入模板。');
}

function removeDatasetFromEditor(datasetId: number): void {
  if (!editorForm.value.datasetIds.includes(datasetId)) {
    return;
  }

  editorForm.value.datasetIds = editorForm.value.datasetIds.filter((item) => item !== datasetId);
  refreshEditorSample();
  syncExpandedKeys();
  message.success('数据集已移出模板。');
}

function handleDatasetDragStart(event: DragEvent, datasetId: number): void {
  event.dataTransfer?.setData(editorDatasetDragKey, String(datasetId));
  event.dataTransfer?.setData('text/plain', String(datasetId));
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'copy';
  }
}

function handleDatasetDrop(event: DragEvent): void {
  event.preventDefault();
  const rawDatasetId =
    event.dataTransfer?.getData(editorDatasetDragKey) || event.dataTransfer?.getData('text/plain');
  const datasetId = Number(rawDatasetId);

  if (Number.isNaN(datasetId)) {
    return;
  }

  addDatasetToEditor(datasetId);
}

function bindEditorField(fieldKey: string): void {
  const field = editorFieldOptions.value.find((item) => item.key === fieldKey);
  const label = field?.title ?? fieldKey;
  if (isEditorHtmlTemplate.value && editorCanvasMode.value !== 'raw') {
    applyRichTextCommand(
      'insertHTML',
      `<span class="template-variable" data-field="${fieldKey}">{{${fieldKey}}}</span>`
    );
  } else {
    insertMessageFieldToken(fieldKey);
  }
  createBindingBlock(fieldKey);
  message.success(`已插入字段变量：${label}`);
}

function triggerEditorAiUpload(): void {
  editorAiUploadRef.value?.click();
}

function clearEditorAiUpload(): void {
  aiAssistImagePreviewUrl.value = '';
  aiAssistImageName.value = '';
  if (editorAiUploadRef.value) {
    editorAiUploadRef.value.value = '';
  }
}

function handleEditorAiUploadChange(event: Event): void {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];

  if (!file) {
    return;
  }

  if (!file.type.startsWith('image/')) {
    message.warning('请上传图片文件。');
    input.value = '';
    return;
  }

  const reader = new FileReader();
  reader.onload = () => {
    aiAssistImagePreviewUrl.value = typeof reader.result === 'string' ? reader.result : '';
    aiAssistImageName.value = file.name;
    if (!aiAssistForm.value.designImageUrl.trim()) {
      aiAssistForm.value.designImageUrl = file.name;
    }
    message.success('设计图已载入，可用于 AI 生成 HTML。');
  };
  reader.readAsDataURL(file);
}

function generateEditorHtmlDraft(): void {
  if (!isEditorHtmlTemplate.value) {
    message.warning('仅 HTML 模板支持根据设计图生成 HTML 草稿。');
    return;
  }
  syncRichTextContent();

  if (!editorForm.value.templateName.trim()) {
    message.warning('请先填写模板名称，再生成 HTML 草稿。');
    return;
  }
  if (!aiAssistImagePreviewUrl.value && !aiAssistForm.value.designImageUrl.trim()) {
    message.warning('请先上传设计图或填写设计图地址。');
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
      <section class="ai-modal-template__intro">
        ${aiAssistImagePreviewUrl.value
      ? `<figure class="ai-modal-template__figure"><img src="${aiAssistImagePreviewUrl.value}" alt="设计图参考" /></figure>`
      : `<p>设计图参考：${aiAssistForm.value.designImageUrl}</p>`}
      </section>
      <section class="ai-modal-template__intro">${aiAssistForm.value.promptText}</section>
      <section class="ai-modal-template__datasets">${datasetBadges}</section>
      <section class="ai-modal-template__metrics">${metricBlocks}</section>
      <section class="ai-modal-template__content">${blockSections}</section>
    </section>
  `.trim();
  editorCanvasMode.value = 'desktop';
  editorAiDraftGenerated.value = true;
  editorAiPromptCollapsed.value = false;
  editorAiFollowupPrompt.value = '';
  editorAiConversation.value = [
    createAiConversationMessage('user', aiAssistForm.value.promptText.trim()),
    createAiConversationMessage(
      'assistant',
      '首版 HTML 草稿已生成。你可以继续告诉我想优化的模块，比如头部摘要、指标卡、明细表、操作按钮或字段展示顺序，我会在当前 HTML 上继续调整。'
    )
  ];
  void nextTick(() => syncRichTextEditor());

  editorReviewHints.value = [
    '核对 AI 草稿是否贴合产品设计 demo 的信息层级。',
    '检查每个组件绑定字段是否来自已关联且启用的数据集。',
    '保存或发布前执行预览，确认样本数据渲染无缺失。'
  ];
  message.success('AI 已生成 HTML 草稿，并回填到模板内容。');
}

function escapeHtml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function insertHtmlBeforeClosingSection(html: string, sectionHtml: string): string {
  const closingTag = '</section>';
  const index = html.lastIndexOf(closingTag);

  if (index === -1) {
    return `${html}\n${sectionHtml}`;
  }

  return `${html.slice(0, index)}${sectionHtml}\n${html.slice(index)}`;
}

function buildOptimizationSection(prompt: string): { sectionHtml: string; reply: string } {
  const safePrompt = escapeHtml(prompt.trim());

  if (/指标|概览|统计|卡片/.test(prompt)) {
    return {
      sectionHtml: `
        <section class="ai-modal-template__section ai-modal-template__section--followup">
          <div>
            <h3>AI 优化指标区</h3>
            <span>summary</span>
          </div>
          <p>按你的要求补充了一组更适合顶部展示的概览指标，便于首屏快速读取关键结果。</p>
          <p>优化指令：${safePrompt}</p>
        </section>
      `.trim(),
      reply: '已补强概览指标区，首屏信息会更集中，适合继续叠加字段或状态说明。'
    };
  }

  if (/表格|明细|列表|清单/.test(prompt)) {
    return {
      sectionHtml: `
        <section class="ai-modal-template__section ai-modal-template__section--followup">
          <div>
            <h3>AI 优化明细区</h3>
            <span>table</span>
          </div>
          <p>已补充面向异常明细的展示区，适合继续绑定字段并扩展为表格或分组清单。</p>
          <p>优化指令：${safePrompt}</p>
        </section>
      `.trim(),
      reply: '已补充明细承载区，后续可以继续让我把它细化成更明确的表格结构。'
    };
  }

  if (/按钮|处置|操作|动作|CTA/.test(prompt)) {
    return {
      sectionHtml: `
        <section class="ai-modal-template__section ai-modal-template__section--followup">
          <div>
            <h3>AI 优化操作区</h3>
            <span>action</span>
          </div>
          <p>已补充用于处置建议和跳转动作的区域，方便后续加入按钮、链接或闭环入口。</p>
          <p>优化指令：${safePrompt}</p>
        </section>
      `.trim(),
      reply: '已把操作区补出来了，适合继续优化按钮文案、优先级和跳转关系。'
    };
  }

  if (/头部|标题|摘要|说明|导语/.test(prompt)) {
    return {
      sectionHtml: `
        <section class="ai-modal-template__section ai-modal-template__section--followup">
          <div>
            <h3>AI 优化摘要区</h3>
            <span>header</span>
          </div>
          <p>已补充更清晰的页面导语和摘要承载位，方便展示业务背景、时间范围和关键提醒。</p>
          <p>优化指令：${safePrompt}</p>
        </section>
      `.trim(),
      reply: '已增强头部摘要区，页面开场信息会更完整。'
    };
  }

  return {
    sectionHtml: `
      <section class="ai-modal-template__section ai-modal-template__section--followup">
        <div>
          <h3>AI 优化补充区</h3>
          <span>refine</span>
        </div>
        <p>已根据你的补充要求预留新的信息承载位，当前草稿可继续迭代结构与字段映射。</p>
        <p>优化指令：${safePrompt}</p>
      </section>
    `.trim(),
    reply: '已按这轮要求继续优化 HTML 草稿，你可以再细化希望调整的是哪一块。'
  };
}

async function continueEditorHtmlOptimization(): Promise<void> {
  if (!isEditorHtmlTemplate.value) {
    message.warning('当前只有 HTML 模板支持继续 AI 优化。');
    return;
  }

  if (!editorAiOptimizationReady.value) {
    message.warning('请先点击生成 HTML 草稿，再继续 AI 优化。');
    return;
  }

  syncRichTextContent();

  if (!editorForm.value.htmlContent.trim()) {
    message.warning('请先生成或补充 HTML 草稿，再继续 AI 优化。');
    return;
  }

  const prompt = editorAiFollowupPrompt.value.trim();
  if (!prompt) {
    message.warning('请输入本轮想优化的内容。');
    return;
  }

  editorAiConversation.value = [
    ...editorAiConversation.value,
    createAiConversationMessage('user', prompt)
  ];
  editorAiFollowupPrompt.value = '';
  editorAiOptimizing.value = true;

  await new Promise((resolve) => window.setTimeout(resolve, 480));

  const { sectionHtml, reply } = buildOptimizationSection(prompt);
  editorForm.value.htmlContent = insertHtmlBeforeClosingSection(editorForm.value.htmlContent, sectionHtml);
  editorReviewHints.value = [
    '核对新增区块是否符合当前模板信息层级。',
    '继续检查新增内容使用的字段是否来自已绑定数据集。',
    `已根据本轮指令补充优化：${prompt}`
  ];
  editorAiConversation.value = [
    ...editorAiConversation.value,
    createAiConversationMessage('assistant', reply)
  ];
  editorAiPromptCollapsed.value = false;
  editorAiOptimizing.value = false;

  if (editorCanvasMode.value !== 'raw') {
    await nextTick();
    syncRichTextEditor();
  }

  message.success('AI 已继续优化当前 HTML 草稿。');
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
  if (!validateEditorStep('base', true) || !validateEditorStep('template', true)) {
    return;
  }

  const draft = normalizeEditorForm();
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

  selectedLibraryKey.value = getDefaultTemplateTreeKey(draft.id);
  if (isEditorCreateMode.value) {
    clearEditorTempDraft();
  }
  editorActiveTab.value = 'base';
  editorOpen.value = false;
}

function closeEditor(): void {
  editorActiveTab.value = 'base';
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
    <section class="library-layout">
      <aside class="library-sidebar">
        <a-card :bordered="false" class="asset-tree-card glass-card">
          <template #title>
            <div class="asset-tree-card__title">
              <span>分类筛选</span>
              <small>C1 业务域 / C2 业务主题 / C3 业务对象 / 模板</small>
            </div>
          </template>

          <div class="asset-tree-card__toolbar">
            <a-input v-model:value="libraryKeyword" placeholder="搜索分类或模板名称" allow-clear />
            <a-button size="small" @click="clearLibrarySelection">全部</a-button>
          </div>

          <div class="asset-tree-card__summary">
            <span>当前筛选</span>
            <strong>{{ selectedLibraryTrail.length ? selectedLibraryTrail.join(' / ') : '全部' }}</strong>
          </div>

          <a-tree block-node :tree-data="filteredLibraryTreeData" :expanded-keys="libraryExpandedKeys"
            :selected-keys="selectedLibraryKey ? [selectedLibraryKey] : []" @select="handleLibrarySelect"
            @expand="handleLibraryExpand">
            <template #title="{ title, key, level, datasetCount, statusText }">
              <div class="asset-tree-node asset-tree-node--template">
                <template v-if="String(key).startsWith('template|')">
                  <span class="asset-tree-node__template-mark">TPL</span>
                  <div class="asset-tree-node__template-copy">
                    <span class="asset-tree-node__label">{{ title }}</span>
                  </div>
                </template>
                <template v-else>
                  <span class="asset-tree-node__badge" :class="`asset-tree-node__badge--${level}`">
                    {{ String(level).toUpperCase() }}
                  </span>
                  <span class="asset-tree-node__label">{{ title }}</span>
                  <span class="asset-tree-node__count" v-if="datasetCount !== undefined">{{ datasetCount }}</span>
                </template>
              </div>
            </template>
          </a-tree>
        </a-card>
      </aside>

      <div class="library-content">
        <section class="library-command glass-card">
          <div class="library-command__main">
            <h3>内容模板库</h3>
            <p>模板沉淀、检索与生命周期管控</p>
          </div>

          <div class="library-command__filters">
            <a-select v-model:value="filters.templateType" allow-clear placeholder="模板类型" style="width: 150px;"
              :options="templateTypeOptions"></a-select>
            <a-select v-model:value="filters.status" allow-clear placeholder="状态" :options="statusOptions" />
            <a-input v-model:value="filters.keyword" allow-clear placeholder="搜索名称、编码、业务域、数据集" />
            <a-button @click="resetFilters">重置</a-button>
          </div>

          <div class="library-command__actions">
            <a-button type="primary" @click="createTemplate">
              <template #icon>
                <PlusOutlined />
              </template>
              新增模板
            </a-button>
          </div>
        </section>

        <div v-if="isTemplateDetailMode && activeTemplate" class="workspace-stack">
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
                <template #icon>
                  <EditOutlined />
                </template>
                编辑
              </a-button>
              <a-button @click="openDetailPreview">
                <template #icon>
                  <EyeOutlined />
                </template>
                预览
              </a-button>
              <a-button v-if="actionVisibility.canReuse" @click="duplicateTemplate">
                <template #icon>
                  <CopyOutlined />
                </template>
                复用
              </a-button>
              <a-button v-if="actionVisibility.canEnable" @click="changeStatus(1)">
                <template #icon>
                  <PlayCircleOutlined />
                </template>
                启用
              </a-button>
              <a-button v-if="actionVisibility.canDisable" @click="changeStatus(2)">
                <template #icon>
                  <PauseCircleOutlined />
                </template>
                停用
              </a-button>
              <a-button v-if="actionVisibility.canDelete" danger @click="confirmDelete">
                <template #icon>
                  <DeleteOutlined />
                </template>
                删除
              </a-button>
            </div>
              <!-- <a-alert v-if="runningReferenceTasks.length" type="warning" show-icon message="当前模板被运行中任务引用，停用和删除都会受限。"
                :description="runningReferenceTasks.map((item) => item.taskName).join('、')" /> -->
          </section>

          <section class="workspace-grid workspace-grid--top">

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
                        </div>
                        <StatusTag :value="item.status" type="dataset" />
                      </div>
                      <p>
                        {{ item.sourceName }} · {{ createDatasetSourceTypeLabels[item.sourceType] }} ·
                        {{ createDatasetQueryModeLabels[item.queryMode] }}
                      </p>
                      <small>{{ formatAssetLabel(item.assetPath) }}</small>
                      <em>输出 {{ item.outputType }} · 样本 {{ item.sampleCount }} 条 · {{ item.updateTime }}</em>
                      <div class="dataset-card__meta">
                        <span>{{ item.previewMessage }}</span>
                        <span>引用 {{ item.referenceCount }} 次</span>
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
                    <a-empty v-if="!referenceTasks.length" description="当前模板尚未被任务引用，适合作为模板库基底继续沉淀" />
                  </div>
                </div>
          </section>
        </div>

        <a-card v-else-if="currentListProfiles.length" :bordered="false" class="glass-card template-list-panel">
          <template #title>
            <div class="template-list-panel__title">
              <span>{{ currentListTitle }}</span>
              <small>{{ selectedLibraryTrail.length ? selectedLibraryTrail.join(' / ') : '当前展示全部模板' }}</small>
            </div>
          </template>
          <template #extra>
            <span class="sidebar-extra">共 {{ currentListProfiles.length }} 个模板</span>
          </template>

          <a-table class="template-list-table" :data-source="pagedLibraryProfiles" :pagination="false" row-key="id"
            size="middle">
            <a-table-column v-bind="getTableColumnProps('text')" key="templateName" title="模板名称" :width="260">
              <template #default="{ record }">
                <div class="template-list-table__name">
                  <button type="button" class="template-list-table__link" @click="openTemplateDetail(record.id)">
                    {{ record.templateName }}
                  </button>
                  <small>{{ record.templateCode }}</small>
                </div>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('text')" key="assetCategoryLabel" title="分类" :width="220">
              <template #default="{ record }">
                <span>{{ record.assetCategoryLabel }}</span>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('fixed')" key="templateType" title="模板类型" data-index="templateType" :width="120" />
            <a-table-column v-bind="getTableColumnProps('text')" key="sourceNames" title="数据集">
              <template #default="{ record }">
                <a-tooltip :title="record.datasetNames.join(' / ')">
                  <span class="template-list-table__desc">{{ record.datasetNames.join(' / ') }}</span>
                </a-tooltip>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('number')" key="referenceTaskCount" title="引用任务" :width="96">
              <template #default="{ record }">
                <a-button type="link" size="small" class="template-list-table__link-button"
                  @click="openReferenceTasks(record.id)">
                  {{ record.referenceTaskCount }}
                </a-button>
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('fixed')" key="status" title="状态" :width="100">
              <template #default="{ record }">
                <StatusTag :value="getTemplateById(record.id)?.status ?? 0" type="template" />
              </template>
            </a-table-column>
            <a-table-column v-bind="getTableColumnProps('text')" key="templateDesc" title="模板说明" :width="260">
              <template #default="{ record }">
                <a-tooltip :title="record.templateDesc">
                  <span class="template-list-table__desc">{{ record.templateDesc }}</span>
                </a-tooltip>
              </template>
            </a-table-column>
            <!-- <a-table-column key="actions" title="操作" :width="150">
              <template #default="{ record }">
                <div class="template-list-table__actions">
                  <a-button size="small" type="link" @click="openTemplateDetail(record.id)">查看详情</a-button>
                  <a-button size="small" type="link" @click="loadTemplate(record.id); editTemplate()">编辑</a-button>
                </div>
              </template>
            </a-table-column> -->
          </a-table>

          <div class="pagination-wrap">
            <a-pagination size="small" :current="templateListCurrentPage" :page-size="templateListPageSize"
              :total="currentListProfiles.length" @change="handleTemplateListPageChange" />
          </div>
        </a-card>

        <a-card v-else :bordered="false" class="glass-card workspace-empty">
          <a-empty description="当前筛选条件下暂无模板" />
        </a-card>
      </div>
    </section>

    <a-modal v-model:open="templatePreviewVisible" title="模板预览" :footer="null" :width="1120"
      destroy-on-close @cancel="closeDetailPreview">
      <section v-if="activeTemplate" class="template-preview-panel">
        <div class="template-preview-panel__meta">
          <div>
            <strong>{{ activeTemplate.templateName }}</strong>
            <span>{{ activeTemplate.templateCode }} · {{ getTemplateTypeLabel(activeTemplate.templateType) }}</span>
            <span>{{ activeProfile.businessDomain }} · {{ activeProfile.deliveryType }} · 关联 {{ selectedDatasets.length }} 个数据集</span>
          </div>
          <div class="template-preview-panel__tags">
            <StatusTag :value="activeTemplate.status" type="template" />
            <a-tag v-for="item in selectedDatasets.slice(0, 3)" :key="item.id">{{ item.datasetName }}</a-tag>
          </div>
        </div>

        <div class="editor-preview-shell">
          <div class="editor-side-card">
            <div class="editor-side-card__head">
              <strong>预览样本 JSON</strong>
              <span>默认取关联数据集首条样本</span>
            </div>
            <a-textarea :value="activeTemplatePreviewSampleText" :rows="16" readonly />
          </div>

          <div class="editor-side-card">
            <div class="editor-side-card__head">
              <strong>模板渲染结果</strong>
              <div class="editor-preview-actions">
                <div class="editor-preview-switch">
                  <a-button size="small" :type="detailPreviewMode === 'desktop' ? 'primary' : 'default'"
                    @click="detailPreviewMode = 'desktop'">
                    电脑端预览
                  </a-button>
                  <a-button size="small" :type="detailPreviewMode === 'mobile' ? 'primary' : 'default'"
                    @click="detailPreviewMode = 'mobile'">
                    手机端预览
                  </a-button>
                </div>
              </div>
            </div>
            <div class="editor-canvas-frame" :class="`is-${detailPreviewMode}`">
              <div class="editor-canvas-frame__label">
                {{ detailPreviewMode === 'mobile' ? '手机端预览' : '电脑端预览' }}
              </div>
              <div class="editor-preview-render" :class="`is-${detailPreviewMode}`" v-html="activeTemplatePreviewHtml" />
            </div>
          </div>
        </div>

        <a-alert type="info" show-icon message="详情预览基于当前模板绑定的数据集默认样本生成，可用于快速核对字段映射和渲染结果。" />
      </section>
    </a-modal>

    <a-modal v-model:open="editorOpen" :title="editorTitle" :footer="null" :closable="true" :mask-closable="false"
      width="100vw" wrap-class-name="template-editor-modal-wrap" destroy-on-close @cancel="closeEditor">
      <div class="template-editor-dialog">
        <!--        <section class="editor-capability-grid">-->
        <!--          <article v-for="card in capabilityCards" :key="card.title" class="editor-capability-card">-->
        <!--            <component :is="card.icon" />-->
        <!--            <div>-->
        <!--              <strong>{{ card.title }}</strong>-->
        <!--              <p>{{ card.desc }}</p>-->
        <!--            </div>-->
        <!--          </article>-->
        <!--        </section>-->

        <section v-if="isEditorSteppedMode" class="editor-progress-card">
          <div class="editor-progress-card__head">
            <div>
              <strong>{{ editorProgressTitle }}</strong>
              <span>{{ editorProgressDescription }}</span>
            </div>
            <div class="toolbar-card__actions">
              <a-button v-if="isEditorCreateMode && editorTempSavedAt" size="small" @click="clearEditorTempDraft(true)">
                清空暂存
              </a-button>
              <a-button @click="closeEditor">取消</a-button>
              <a-button v-if="isEditorCreateMode" @click="saveEditorTempDraft">暂存</a-button>
              <a-button v-if="editorCanGoPrevious" @click="goToPreviousEditorStep">上一步</a-button>
              <a-button v-if="editorCanGoNext" @click="goToNextEditorStep">下一步</a-button>
              <a-button v-if="!isEditorCreateMode || !editorCanGoNext" type="primary" @click="saveEditor">
                {{ isEditorCreateMode ? '保存到模板库' : '保存' }}
              </a-button>
            </div>
          </div>
          <!-- <a-steps :current="editorCurrentStepIndex" size="small">
            <a-step v-for="item in editorStepItems" :key="item.key" :title="item.title"
              :description="item.description" />
          </a-steps> -->
          <div class="editor-step-shortcuts">
            <button v-for="(item, index) in editorStepItems" :key="`${item.key}-shortcut`" type="button"
              class="editor-step-shortcuts__item" :class="{ 'is-active': editorActiveTab === item.key }"
              @click="handleEditorTabChange(item.key)">
              <span>{{ `0${index + 1}` }}</span>
              <strong>{{ item.title }}</strong>
            </button>
          </div>
        </section>

        <section v-show="!isEditorSteppedMode || editorActiveTab === 'base'" class="editor-step-panel">
          <a-form layout="vertical" class="template-editor-form">
            <div class="editor-base-layout">
              <section class="editor-asset-tree-panel">
                <div class="editor-panel-head">
                  <strong>数据集目录</strong>
                  <span>{{ enabledDatasetCount }} 个启用数据集 · 双击或拖入右侧</span>
                </div>
                <div class="asset-tree-card__toolbar">
                  <a-input v-model:value="editorCategoryKeyword" placeholder="搜索分类或数据集" allow-clear />
                  <a-button size="small" @click="clearEditorCategoryFilter">全部</a-button>
                  <a-button type="primary" size="small" @click="openCreateDatasetModal()">
                    <template #icon>
                      <PlusOutlined />
                    </template>
                    新增数据集
                  </a-button>
                </div>
                <div class="editor-asset-tree">
                  <template v-for="levelOne in filteredEditorCategoryTree" :key="levelOne.key">
                    <details class="editor-asset-tree__node editor-asset-tree__node--level1" open>
                      <summary class="editor-asset-tree__summary editor-asset-tree__summary--level1">
                        <span class="asset-tree-node__badge asset-tree-node__badge--c1">C1</span>
                        <span class="editor-asset-tree__title">{{ levelOne.title }}</span>
                        <span class="asset-tree-node__count" v-if="levelOne.datasetCount !== undefined">{{
                          levelOne.datasetCount }}</span>
                      </summary>
                      <template v-for="levelTwo in levelOne.children ?? []" :key="levelTwo.key">
                        <template v-if="'level' in levelTwo">
                          <!-- 分类节点 -->
                          <details class="editor-asset-tree__node editor-asset-tree__node--level2" open>
                            <summary class="editor-asset-tree__summary editor-asset-tree__summary--level2">
                              <span class="asset-tree-node__badge asset-tree-node__badge--c2">C2</span>
                              <span class="editor-asset-tree__subtitle">{{ levelTwo.title }}</span>
                              <span class="asset-tree-node__count"
                                v-if="(levelTwo as EditorCategoryTreeNode).datasetCount !== undefined">{{ (levelTwo as
                                  EditorCategoryTreeNode).datasetCount }}</span>
                            </summary>
                            <template v-for="levelThree in levelTwo.children ?? []" :key="levelThree.key">
                              <template v-if="'level' in levelThree">
                                <!-- C3 分类节点 -->
                                <details class="editor-asset-tree__node editor-asset-tree__node--level3" open>
                                  <summary class="editor-asset-tree__summary editor-asset-tree__summary--level3">
                                    <span class="asset-tree-node__badge asset-tree-node__badge--c3">C3</span>
                                    <span class="editor-asset-tree__leaf-title">{{ levelThree.title }}</span>
                                    <span class="asset-tree-node__count"
                                      v-if="(levelThree as EditorCategoryTreeNode).datasetCount !== undefined">{{
                                        (levelThree as EditorCategoryTreeNode).datasetCount }}</span>
                                  </summary>
                                  <div class="editor-asset-tree__leaf-group">
                                    <template v-for="leaf in levelThree.children ?? []" :key="leaf.key">
                                      <template v-if="'dataset' in leaf">
                                        <!-- 数据集节点 -->
                                        <button type="button" class="editor-asset-tree__dataset"
                                          :draggable="leaf.dataset?.status === 1" :disabled="leaf.dataset?.status !== 1"
                                          @dragstart="($event) => handleDatasetDragStart($event, leaf.dataset!.id)"
                                          @dblclick="addDatasetToEditor(leaf.dataset!.id)">
                                          <strong>{{ leaf.dataset?.datasetName }}</strong>
                                          <span>{{ leaf.dataset?.sourceName }} · {{ leaf.dataset?.status === 1 ? '可关联' :
                                            '仅启用后可关联' }}</span>
                                        </button>
                                      </template>
                                    </template>
                                  </div>
                                </details>
                              </template>
                              <template v-else-if="'dataset' in levelThree">
                                <!-- 数据集节点（直接在 C2 下） -->
                                <div class="editor-asset-tree__leaf-group">
                                  <button type="button" class="editor-asset-tree__dataset"
                                    :draggable="levelThree.dataset?.status === 1"
                                    :disabled="levelThree.dataset?.status !== 1"
                                    @dragstart="($event) => handleDatasetDragStart($event, levelThree.dataset!.id)"
                                    @dblclick="addDatasetToEditor(levelThree.dataset!.id)">
                                    <strong>{{ levelThree.dataset?.datasetName }}</strong>
                                    <span>{{ levelThree.dataset?.sourceName }} · {{ levelThree.dataset?.status === 1 ?
                                      '双击或拖入右侧' : '仅启用后可关联' }}</span>
                                  </button>
                                </div>
                              </template>
                            </template>
                          </details>
                        </template>
                        <template v-else-if="'dataset' in levelTwo">
                          <!-- 数据集节点（直接在 C1 下） -->
                          <div class="editor-asset-tree__leaf-group">
                            <button type="button" class="editor-asset-tree__dataset"
                              :draggable="levelTwo.dataset?.status === 1" :disabled="levelTwo.dataset?.status !== 1"
                              @dragstart="($event) => handleDatasetDragStart($event, levelTwo.dataset!.id)"
                              @dblclick="addDatasetToEditor(levelTwo.dataset!.id)">
                              <strong>{{ levelTwo.dataset?.datasetName }}</strong>
                              <span>{{ levelTwo.dataset?.sourceName }} · {{ levelTwo.dataset?.status === 1 ? '双击或拖入右侧' :
                                '仅启用后可关联' }}</span>
                            </button>
                          </div>
                        </template>
                      </template>
                    </details>
                  </template>
                </div>
              </section>

              <div class="editor-base-main">
                <div class="template-editor-grid">
                  <a-form-item label="模板名称" required>
                    <a-input v-model:value="editorForm.templateName" placeholder="请输入模板名称" />
                  </a-form-item>
                  <a-form-item label="模板编码" required>
                    <a-input v-model:value="editorForm.templateCode" placeholder="请输入模板编码" />
                  </a-form-item>
                  <a-form-item label="模板类型" required>
                    <a-select v-model:value="editorForm.templateType" :options="templateTypeOptions"
                      @change="handleEditorTemplateTypeSelect" />
                  </a-form-item>
                  <a-form-item v-if="isEditorMessageTemplate" label="附件配置" required>
                    <a-radio-group v-model:value="editorForm.hasAttachment" :options="attachmentOptions"
                      placeholder="请选择是否有附件" />
                  </a-form-item>
                  <a-form-item label="所属分类" required>
                    <a-tree-select :value="getAssetCategoryKey(editorForm.assetCategory)"
                      :tree-data="editorAssetCategoryTreeData" tree-default-expand-all allow-clear
                      placeholder="请选择模板所属分类" @change="handleEditorAssetCategorySelect" />
                  </a-form-item>
                </div>

                <section class="editor-dataset-dropzone" @dragover.prevent @drop="handleDatasetDrop">
                  <a-form-item label="模板说明" class="template-editor-grid__full">
                    <a-textarea v-model:value="editorForm.templateDesc" :rows="3" show-count :maxlength="200"
                      placeholder="请输入模板用途、适用场景和主要展示内容" />
                  </a-form-item>
                  <div class="editor-panel-head">
                    <strong>模板数据集</strong>
                    <span>{{ editorSelectedDatasets.length }} 个已选数据集</span>
                  </div>
                  <div class="editor-dataset-grid">
                    <a-popover v-for="item in editorSelectedDatasets" :key="item.id" trigger="hover"
                      placement="rightTop">
                      <template #content>
                        <div class="editor-dataset-field-popover">
                          <strong>{{ item.datasetName }} 字段</strong>
                          <ul>
                            <li v-for="field in getDatasetFieldOptions(item)" :key="field.key">
                              <span>{{ field.title }}</span>
                              <em>{{ field.key }} · {{ field.type }}</em>
                            </li>
                          </ul>
                        </div>
                      </template>
                      <article class="editor-dataset-card">
                        <div>
                          <strong>{{ item.datasetName }}</strong>
                          <small>{{ item.sourceName }}</small>
                        </div>
                        <div class="editor-dataset-card__actions">
                          <StatusTag :value="item.status" type="dataset" />
                          <a-button size="small" type="text" danger @click.stop="removeDatasetFromEditor(item.id)">
                            移除
                          </a-button>
                        </div>
                        <p>{{ item.previewMessage }}</p>
                      </article>
                    </a-popover>
                    <a-empty v-if="!editorSelectedDatasets.length" description="把左侧数据集拖到这里" />
                  </div>
                </section>
              </div>
            </div>
          </a-form>
        </section>

        <section v-show="!isEditorSteppedMode || editorActiveTab === 'template'" class="editor-step-panel">
          <div v-if="isEditorHtmlTemplate" class="editor-workbench"
            :class="{ 'editor-workbench--with-assistant': editorWorkbenchHasAssistant }">
            <section class="editor-workbench__sidebar">
              <div class="editor-panel-head">
                <strong>模板生成工具</strong>
                <br>
              </div>

              <a-radio-group v-model:value="editorSidebarMode" size="small">
                <a-radio-button value="ai">图片生成</a-radio-button>
                <a-radio-button value="binding">数据绑定</a-radio-button>
              </a-radio-group>
              <div v-show="editorSidebarMode === 'ai'" class="editor-sidebar-panel editor-sidebar-panel--ai">
                <div class="editor-ai-source">
                  <div v-if="editorAiDraftReady" class="editor-ai-source__hint">
                    <strong>参考信息保持展开</strong>
                    <span>生成草稿后可直接继续修改设计图、页面描述，右侧用于持续优化当前 HTML。</span>
                  </div>
                  <div class="editor-upload-card">
                    <input ref="editorAiUploadRef" type="file" accept="image/*" class="editor-upload-card__input"
                      @change="handleEditorAiUploadChange" />
                    <div class="editor-upload-card__preview">
                      <img v-if="aiAssistImagePreviewUrl" :src="aiAssistImagePreviewUrl" alt="设计图预览" />
                      <div v-else class="editor-upload-card__placeholder">
                        <span>上传设计文件，辅助 AI 生成 HTML</span>
                      </div>
                    </div>
                    <div class="editor-upload-card__actions">
                      <a-button type="primary" block @click="triggerEditorAiUpload">上传附件</a-button>
                      <a-button v-if="aiAssistImagePreviewUrl" block @click="clearEditorAiUpload">清空附件</a-button>
                    </div>
                    <small>{{ aiAssistImageName || '支持 .fig、图片、html' }}</small>
                  </div>

                  <a-form layout="vertical">
                    <a-form-item label="页面描述">
                      <a-textarea v-model:value="aiAssistForm.promptText" :rows="5" />
                    </a-form-item>
                  </a-form>
                  <a-button type="primary" block @click="generateEditorHtmlDraft">生成 HTML 草稿</a-button>
                </div>
              </div>

              <div v-show="editorSidebarMode === 'binding'" class="editor-sidebar-panel">
                <div class="editor-binding-panel editor-binding-panel--stacked">


                  <!-- Tabs -->
                  <a-tabs v-model:activeKey="editorFieldTab" size="small" class="editor-field-tabs">
                    <a-tab-pane key="system" tab="系统字段">
                      <div class="editor-field-tree editor-field-tree--no-top-group">
                        <template v-if="editorFieldTree[0]?.children">
                          <template v-for="child in editorFieldTree[0].children" :key="child.key">
                            <template v-if="child.type === 'group'">
                              <div class="editor-tree-node editor-tree-node--subgroup">
                                <div class="editor-tree-node-header editor-tree-node-header--subgroup"
                                  @click="toggleFieldTreeNode(child.key)">
                                  <span class="editor-tree-node-icon"
                                    :class="{ 'editor-tree-node-icon--expanded': editorFieldTreeExpandedKeys.includes(child.key) }">
                                    <UnorderedListOutlined />
                                  </span>
                                  <span class="editor-tree-node-title">{{ child.title }}</span>
                                  <span class="editor-tree-node-count" v-if="child.children">{{ child.children.length
                                  }}</span>
                                </div>
                                <div class="editor-tree-node-children"
                                  v-show="editorFieldTreeExpandedKeys.includes(child.key)">
                                  <template v-for="fieldNode in child.children" :key="fieldNode.key">
                                    <button v-if="fieldNode.type === 'field' && fieldNode.field" type="button"
                                      class="editor-field-chip" @click="bindEditorField(fieldNode.field.key)">
                                      <strong>{{ fieldNode.field.title }}</strong>
                                      <span>{{ fieldNode.field.key }} · {{ fieldNode.field.datasetName }}</span>
                                    </button>
                                  </template>
                                </div>
                              </div>
                            </template>
                            <template v-else-if="child.type === 'field' && child.field">
                              <button type="button" class="editor-field-chip" @click="bindEditorField(child.field.key)">
                                <strong>{{ child.field.title }}</strong>
                                <span>{{ child.field.key }} · {{ child.field.datasetName }}</span>
                              </button>
                            </template>
                          </template>
                        </template>
                      </div>
                    </a-tab-pane>

                    <a-tab-pane key="dataset" tab="数据集字段">
                      <div class="editor-field-tree editor-field-tree--no-top-group">
                        <template v-if="editorFieldTree[1]?.children">
                          <template v-for="child in editorFieldTree[1].children" :key="child.key">
                            <template v-if="child.type === 'group'">
                              <div class="editor-tree-node editor-tree-node--subgroup">
                                <div class="editor-tree-node-header editor-tree-node-header--subgroup"
                                  @click="toggleFieldTreeNode(child.key)">
                                  <span class="editor-tree-node-icon"
                                    :class="{ 'editor-tree-node-icon--expanded': editorFieldTreeExpandedKeys.includes(child.key) }">
                                    <UnorderedListOutlined />
                                  </span>
                                  <span class="editor-tree-node-title">{{ child.title }}</span>
                                  <span class="editor-tree-node-count" v-if="child.children">{{ child.children.length
                                  }}</span>
                                </div>
                                <div class="editor-tree-node-children"
                                  v-show="editorFieldTreeExpandedKeys.includes(child.key)">
                                  <template v-for="fieldNode in child.children" :key="fieldNode.key">
                                    <button v-if="fieldNode.type === 'field' && fieldNode.field" type="button"
                                      class="editor-field-chip" @click="bindEditorField(fieldNode.field.key)">
                                      <strong>{{ fieldNode.field.title }}</strong>
                                      <span>{{ fieldNode.field.key }} · {{ fieldNode.field.datasetName }}</span>
                                    </button>
                                  </template>
                                </div>
                              </div>
                            </template>
                          </template>
                        </template>
                        <a-empty v-if="!editorFieldTree[1]?.children?.length" description="请先在上一步选择数据集" />
                      </div>
                    </a-tab-pane>
                  </a-tabs>
                </div>
              </div>
            </section>

            <section class="editor-workbench__canvas">
              <div class="editor-panel-head">
                <strong>HTML 预览与编辑</strong>
                <div class="editor-preview-switch">
                  <a-button size="small" :type="editorCanvasMode === 'desktop' ? 'primary' : 'default'"
                    @click="setEditorCanvasMode('desktop')">
                    电脑端
                  </a-button>
                  <a-button size="small" :type="editorCanvasMode === 'mobile' ? 'primary' : 'default'"
                    @click="setEditorCanvasMode('mobile')">
                    手机端
                  </a-button>
                  <a-button size="small" :type="editorCanvasMode === 'raw' ? 'primary' : 'default'"
                    @click="setEditorCanvasMode('raw')">
                    原始代码
                  </a-button>
                </div>
              </div>

              <div v-show="editorCanvasMode === 'raw'" class="editor-code-panel editor-code-panel--full">
                <div class="editor-panel-head">
                  <strong>原始 HTML 代码</strong>
                  <span>适合直接粘贴、批量调整和快速替换</span>
                </div>
                <a-textarea v-model:value="editorForm.htmlContent" :rows="28" placeholder="在这里直接编辑 HTML 源码" />
              </div>

              <div v-show="editorCanvasMode !== 'raw'" class="editor-visual-panel">
                <div class="rich-editor-toolbar">
                  <a-select size="small" value="p" style="width: 112px"
                    @change="(value: unknown) => applyBlockFormat(String(value))">
                    <a-select-option value="p">正文</a-select-option>
                    <a-select-option value="h2">标题</a-select-option>
                    <a-select-option value="blockquote">引用</a-select-option>
                  </a-select>
                  <a-tooltip title="加粗">
                    <a-button size="small" @click="applyRichTextCommand('bold')">
                      <template #icon>
                        <BoldOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="斜体">
                    <a-button size="small" @click="applyRichTextCommand('italic')">
                      <template #icon>
                        <ItalicOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="无序列表">
                    <a-button size="small" @click="applyRichTextCommand('insertUnorderedList')">
                      <template #icon>
                        <UnorderedListOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="有序列表">
                    <a-button size="small" @click="applyRichTextCommand('insertOrderedList')">
                      <template #icon>
                        <OrderedListOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="左对齐">
                    <a-button size="small" @click="applyRichTextCommand('justifyLeft')">
                      <template #icon>
                        <AlignLeftOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="居中">
                    <a-button size="small" @click="applyRichTextCommand('justifyCenter')">
                      <template #icon>
                        <AlignCenterOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="右对齐">
                    <a-button size="small" @click="applyRichTextCommand('justifyRight')">
                      <template #icon>
                        <AlignRightOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="插入链接">
                    <a-button size="small" @click="insertRichTextLink">
                      <template #icon>
                        <LinkOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="插入表格">
                    <a-button size="small" @click="insertRichTextTable">
                      <template #icon>
                        <BorderlessTableOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="图片快照占位">
                    <a-button size="small" @click="insertImagePlaceholder">
                      <template #icon>
                        <PictureOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                  <a-tooltip title="源码片段">
                    <a-button size="small" @click="applyRichTextCommand('formatBlock', 'pre')">
                      <template #icon>
                        <CodeOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>
                </div>

                <div class="editor-canvas-frame" :class="`is-${editorCanvasMode}`">
                  <div class="editor-canvas-frame__label">
                    {{ editorCanvasMode === 'mobile' ? '手机端预览（可编辑）' : '电脑端预览（可编辑）' }}
                  </div>
                  <div ref="editorRichTextRef" class="rich-template-editor rich-template-editor--workbench"
                    contenteditable="true" @input="syncRichTextContent" />
                </div>
              </div>
            </section>

            <section v-if="editorWorkbenchHasAssistant" class="editor-workbench__assistant">
              <div class="editor-ai-chat">
                <div class="editor-ai-chat__head">
                  <div>
                    <strong>AI 持续优化</strong>
                    <span>继续描述你想调整的布局、模块、字段承载或交互区</span>
                  </div>
                </div>
                <div class="editor-ai-chat__messages">
                  <article v-for="item in editorAiConversation" :key="item.id" class="editor-ai-message"
                    :class="`editor-ai-message--${item.role}`">
                    <div class="editor-ai-message__meta">
                      <strong>{{ item.role === 'assistant' ? 'AI 助手' : '你' }}</strong>
                      <span>{{ item.createdAt }}</span>
                    </div>
                    <p>{{ item.content }}</p>
                  </article>
                </div>
                <div class="editor-ai-chat__composer">
                  <a-textarea v-model:value="editorAiFollowupPrompt" :rows="4"
                    placeholder="例如：把异常明细改成更紧凑的表格区，并把处置建议放到右侧操作区" />
                  <div class="editor-ai-chat__actions">
                    <a-button type="primary" :loading="editorAiOptimizing" @click="continueEditorHtmlOptimization">
                      继续优化 HTML
                    </a-button>
                  </div>
                </div>
              </div>

              <div v-if="editorReviewHints.length" class="editor-review-hints">
                <strong>AI 审查提示</strong>
                <ul>
                  <li v-for="hint in editorReviewHints" :key="hint">{{ hint }}</li>
                </ul>
              </div>
            </section>
          </div>

          <div v-else class="editor-workbench editor-workbench--message">
            <section class="editor-workbench__sidebar">
              <div class="editor-panel-head">
                <strong>数据绑定</strong>
                <span>参考图文卡片的字段树，点击变量可插入到右侧消息正文。</span>
              </div>

              <div class="editor-sidebar-panel">
                <div class="editor-binding-panel editor-binding-panel--stacked">
                  <a-tabs v-model:activeKey="editorFieldTab" size="small" class="editor-field-tabs">
                    <a-tab-pane key="system" tab="系统字段">
                      <div class="editor-field-tree editor-field-tree--no-top-group">
                        <template v-if="editorFieldTree[0]?.children">
                          <template v-for="child in editorFieldTree[0].children" :key="child.key">
                            <template v-if="child.type === 'group'">
                              <div class="editor-tree-node editor-tree-node--subgroup">
                                <div class="editor-tree-node-header editor-tree-node-header--subgroup"
                                  @click="toggleFieldTreeNode(child.key)">
                                  <span class="editor-tree-node-icon"
                                    :class="{ 'editor-tree-node-icon--expanded': editorFieldTreeExpandedKeys.includes(child.key) }">
                                    <UnorderedListOutlined />
                                  </span>
                                  <span class="editor-tree-node-title">{{ child.title }}</span>
                                  <span class="editor-tree-node-count" v-if="child.children">{{ child.children.length }}</span>
                                </div>
                                <div class="editor-tree-node-children"
                                  v-show="editorFieldTreeExpandedKeys.includes(child.key)">
                                  <template v-for="fieldNode in child.children" :key="fieldNode.key">
                                    <button v-if="fieldNode.type === 'field' && fieldNode.field" type="button"
                                      class="editor-field-chip" @click="bindEditorField(fieldNode.field.key)">
                                      <strong>{{ fieldNode.field.title }}</strong>
                                      <span>{{ fieldNode.field.key }} · {{ fieldNode.field.datasetName }}</span>
                                    </button>
                                  </template>
                                </div>
                              </div>
                            </template>
                            <template v-else-if="child.type === 'field' && child.field">
                              <button type="button" class="editor-field-chip" @click="bindEditorField(child.field.key)">
                                <strong>{{ child.field.title }}</strong>
                                <span>{{ child.field.key }} · {{ child.field.datasetName }}</span>
                              </button>
                            </template>
                          </template>
                        </template>
                      </div>
                    </a-tab-pane>

                    <a-tab-pane key="dataset" tab="数据集字段">
                      <div class="editor-field-tree editor-field-tree--no-top-group">
                        <template v-if="editorFieldTree[1]?.children">
                          <template v-for="child in editorFieldTree[1].children" :key="child.key">
                            <template v-if="child.type === 'group'">
                              <div class="editor-tree-node editor-tree-node--subgroup">
                                <div class="editor-tree-node-header editor-tree-node-header--subgroup"
                                  @click="toggleFieldTreeNode(child.key)">
                                  <span class="editor-tree-node-icon"
                                    :class="{ 'editor-tree-node-icon--expanded': editorFieldTreeExpandedKeys.includes(child.key) }">
                                    <UnorderedListOutlined />
                                  </span>
                                  <span class="editor-tree-node-title">{{ child.title }}</span>
                                  <span class="editor-tree-node-count" v-if="child.children">{{ child.children.length }}</span>
                                </div>
                                <div class="editor-tree-node-children"
                                  v-show="editorFieldTreeExpandedKeys.includes(child.key)">
                                  <template v-for="fieldNode in child.children" :key="fieldNode.key">
                                    <button v-if="fieldNode.type === 'field' && fieldNode.field" type="button"
                                      class="editor-field-chip" @click="bindEditorField(fieldNode.field.key)">
                                      <strong>{{ fieldNode.field.title }}</strong>
                                      <span>{{ fieldNode.field.key }} · {{ fieldNode.field.datasetName }}</span>
                                    </button>
                                  </template>
                                </div>
                              </div>
                            </template>
                          </template>
                        </template>
                        <a-empty v-if="!editorFieldTree[1]?.children?.length" description="请先在上一步选择数据集" />
                      </div>
                    </a-tab-pane>
                  </a-tabs>
                </div>
              </div>
            </section>

            <section class="editor-workbench__canvas">
              <div class="editor-panel-head">
                <strong>消息正文</strong>
                <span>适用于短信、站内信、摘要通知等纯文本场景。</span>
              </div>
              <div class="editor-message-panel">
                <a-textarea ref="editorMessageTextareaRef" v-model:value="editorForm.htmlContent" :rows="24"
                  placeholder="请输入消息正文，支持插入 {{fieldKey}} 变量占位" />
              </div>
            </section>
          </div>
        </section>

        <section v-show="!isEditorSteppedMode || editorActiveTab === 'preview'" class="editor-step-panel">
          <div class="editor-step-panel__head">
            <strong>{{ isEditorSteppedMode ? '步骤 3 · 预览校验' : '预览图片' }}</strong>
            <span>用样本数据检查变量绑定和图片输出效果。</span>
          </div>
          <div class="editor-preview-shell">
            <section class="editor-sample-panel">
              <div class="editor-panel-head">
                <strong>预览样本 JSON</strong>
                <a-button type="primary" @click="runEditorPreview">
                  <template #icon>
                    <EyeOutlined />
                  </template>
                  执行预览
                </a-button>
              </div>
              <a-textarea v-model:value="editorPreviewSampleText" :rows="16" />
            </section>

            <section class="editor-render-panel">
              <div class="editor-panel-head">
                <strong>渲染结果</strong>
                <div class="editor-preview-actions">
                  <div class="editor-preview-switch">
                    <a-button size="small" :type="editorPreviewMode === 'desktop' ? 'primary' : 'default'"
                      @click="editorPreviewMode = 'desktop'">
                      电脑端预览
                    </a-button>
                    <a-button size="small" :type="editorPreviewMode === 'mobile' ? 'primary' : 'default'"
                      @click="editorPreviewMode = 'mobile'">
                      手机端预览
                    </a-button>
                  </div>
                  <a-button size="small" class="editor-preview-actions__download" @click="downloadPreviewImage">
                    <template #icon>
                      <DownloadOutlined />
                    </template>
                    下载图片
                  </a-button>
                </div>
              </div>
              <div v-if="editorPreviewHtml" class="editor-canvas-frame" :class="`is-${editorPreviewMode}`">
                <div class="editor-canvas-frame__label">
                  {{ editorPreviewMode === 'mobile' ? '手机端预览' : '电脑端预览' }}
                </div>
                <div ref="editorPreviewRenderRef" class="editor-preview-render" :class="`is-${editorPreviewMode}`"
                  v-html="editorPreviewHtml" />
              </div>
              <a-empty v-else description="执行预览后在这里查看渲染结果" />
            </section>
          </div>

          <div class="editor-warning-list">
            <a-alert v-for="warning in editorPreviewWarnings" :key="warning" type="warning" show-icon
              :message="warning" />
            <a-alert v-if="editorPreviewPassed" type="success" show-icon message="模板预览通过，可以下载为图片。" />
            <a-alert v-else-if="editorPreviewHtml" type="info" show-icon message="已生成预览内容，可先下载图片；字段告警建议在发布前处理。" />
            <a-alert v-if="editorImageSnapshotReady" type="success" show-icon message="图片已生成，编辑器配置会记录本次图片输出能力。" />
          </div>
        </section>
      </div>
    </a-modal>

    <!-- 新增数据集弹窗 -->
    <a-modal v-model:open="createDatasetModalVisible" title="新增数据集" :width="1240" ok-text="确认保存"
      cancel-text="取消" :ok-button-props="{ disabled: !createDatasetCanSave }" @ok="saveCreateDataset"
      @cancel="closeCreateDatasetModal">
      <a-alert
        :message="createDatasetActiveSource?.sourceType === 'db'
          ? 'DB 数据源需要先获取样本，确认字段和列表预览后才能保存。'
          : '直连型数据源会自动带出列表样本，可直接检查字段映射和预览效果。'"
        type="info" show-icon class="create-dataset-modal__alert" />
      <div class="create-dataset-modal__grid">
        <a-card title="数据集配置" :bordered="false" class="create-dataset-modal__card">
          <a-form layout="vertical">
            <div class="create-dataset-modal__form-grid">
              <a-form-item label="数据集名称" required>
                <a-input v-model:value="createDatasetForm.datasetName" placeholder="请输入数据集名称" />
              </a-form-item>
              <a-form-item label="状态">
                <a-radio-group v-model:value="createDatasetForm.status">
                  <a-radio :value="0">草稿</a-radio>
                  <a-radio :value="1">启用</a-radio>
                </a-radio-group>
              </a-form-item>
              <a-form-item label="分类目录" required>
                <a-tree-select v-model:value="createDatasetForm.assetCategoryKey"
                  :tree-data="editorAssetCategoryTreeData" placeholder="请选择分类（C3级别）" tree-default-expand-all
                  allow-clear style="width: 100%" />
              </a-form-item>
              <a-form-item label="数据源" required>
                <a-select :value="createDatasetForm.sourceId" placeholder="请选择数据源" style="width: 100%"
                  @update:value="handleCreateDatasetSourceChange">
                  <a-select-option v-for="source in dataSources" :key="source.id" :value="source.id">
                    {{ source.sourceName }} ({{ createDatasetSourceTypeLabels[source.sourceType] }})
                  </a-select-option>
                </a-select>
              </a-form-item>
            </div>

            <div class="create-dataset-modal__summary">
              <div>
                <span>取样模式</span>
                <strong>{{ createDatasetQueryModeLabels[createDatasetForm.queryMode] }}</strong>
              </div>
              <div>
                <span>预览状态</span>
                <strong>{{ createDatasetForm.previewPassed ? '已获取样本' : '待获取样本' }}</strong>
              </div>
              <div>
                <span>样本数量</span>
                <strong>{{ createDatasetForm.sampleCount }} 条</strong>
              </div>
              <div>
                <span>来源类型</span>
                <strong>{{ createDatasetActiveSource ? createDatasetSourceTypeLabels[createDatasetActiveSource.sourceType] : '-' }}</strong>
              </div>
            </div>

            <div class="create-dataset-modal__detail-stack">
              <a-card v-if="createDatasetActiveSource?.sourceType === 'db'" title="SQL 配置" size="small">
                <div class="create-dataset-modal__stack">
                  <a-alert message="当前数据源为 DB，必须填写 SQL 并获取样本。" type="info" show-icon />
                  <a-textarea :value="createDatasetForm.queryDefinition" :rows="10"
                    placeholder="请输入用于提取样本数据的 SQL" @update:value="handleCreateDatasetQueryChange" />
                  <div class="create-dataset-modal__inline-actions">
                    <a-button type="primary" @click="fetchCreateDatasetSamples">获取样本</a-button>
                    <span>{{ createDatasetForm.previewMessage }}</span>
                  </div>
                </div>
              </a-card>

              <a-card v-else title="直连来源说明" size="small">
                <div class="create-dataset-modal__stack">
                  <a-alert :message="createDatasetForm.previewMessage" type="success" show-icon />
                  <a-textarea :value="createDatasetForm.queryDefinition" :rows="6"
                    placeholder="直连数据源会自动带出上游取数说明" @update:value="handleCreateDatasetQueryChange" />
                </div>
              </a-card>
            </div>
          </a-form>
        </a-card>

        <a-card title="样本列表预览" :bordered="false" class="create-dataset-modal__card">
          <a-alert :message="createDatasetForm.previewMessage"
            :type="createDatasetForm.previewPassed ? 'success' : 'warning'" show-icon class="create-dataset-modal__alert" />
          <a-tabs>
            <a-tab-pane key="sample-table" tab="列表预览">
              <a-table :data-source="createDatasetSampleRows" :pagination="false"
                :locale="{ emptyText: '当前暂无可预览样本' }" row-key="__rowKey" :scroll="{ x: 720 }">
                <a-table-column v-for="column in createDatasetSampleColumns" :key="column.key"
                  :title="column.title" :data-index="column.key"
                  v-bind="getTableColumnProps(getSampleColumnDisplayType(column.fieldType))">
                  <template #default="{ text }">
                    <span class="sample-table-cell">{{ text ?? '-' }}</span>
                  </template>
                </a-table-column>
              </a-table>
            </a-tab-pane>
            <a-tab-pane key="sample-json" tab="JSON 预览">
              <a-textarea :value="createDatasetSampleJson" :rows="16" readonly />
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </div>
    </a-modal>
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

.library-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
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
  grid-template-columns: minmax(220px, 0.7fr) minmax(420px, 1fr) auto;
  gap: 12px;
  align-items: center;
  padding: 14px 16px;
  background: linear-gradient(135deg, rgba(255, 250, 245, 0.92), rgba(244, 249, 255, 0.94)),
    #fff;
}

.library-command__main h3 {
  margin: 0;
  color: var(--tpl-ink);
  font-size: 20px;
  line-height: 1.25;
}

.library-command__main p {
  margin: 6px 0 0;
  color: var(--tpl-ink-soft);
  font-size: 13px;
}

.library-command__filters {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.library-command__filters :deep(.ant-input-affix-wrapper) {
  width: 250px;
}

.library-command__filters :deep(.ant-select) {
  width: 120px;
}

.library-command__actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: wrap;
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
  position: sticky;
  top: 0;
}

.asset-tree-card {
  overflow: visible;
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

.asset-tree-card :deep(.ant-card-body) {
  height: auto;
  overflow: visible;
}

.asset-tree-card :deep(.ant-tree) {
  background: transparent;
}

.asset-tree-card :deep(.ant-tree .ant-tree-title) {
  display: block;
}

.asset-tree-card :deep(.ant-tree .ant-tree-node-content-wrapper) {
  border-radius: 8px;
}

.asset-tree-card :deep(.ant-tree .ant-tree-node-selected) {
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
  min-width: 24px;
  height: 24px;
  padding: 0 0px;
  border-radius: 5px;
  color: #fff;
  font-size: 11px;
  letter-spacing: 0.02em;
  box-shadow: 0 4px 10px rgba(31, 42, 68, 0.1);
}

.asset-tree-node__badge--c1 {
  background: linear-gradient(180deg, #2f3440 0%, #2f3440 100%);
  font-size: 16px;
}

.asset-tree-node__badge--c2 {
  background: linear-gradient(180deg, #727272 0%, #727272 100%);
  font-size: 16px;
}

.asset-tree-node__badge--c3 {
  background: linear-gradient(180deg, #c2c4c3 0%, #c2c4c3 100%);
  font-size: 16px;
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

.asset-tree-node__template-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 24px;
  padding: 0 0px;
  border-radius: 5px;
  background: linear-gradient(180deg, #e9905e 0%, #bf5b2a 100%);
  color: #fff;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.asset-tree-node__template-copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 2px;
}

.asset-tree-node__template-copy small {
  color: #74839a;
  font-size: 11px;
  line-height: 1.2;
}

.dataset-list,
.task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dataset-card {
  padding: 16px;
  border: 1px solid #d6e0ea;
  border-radius: 18px;
  background: #f9fbfd;
}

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

.workspace-empty {
  min-height: 320px;
}

.workspace-empty :deep(.ant-card-body) {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 320px;
}

.template-list-panel__title {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.template-list-panel__title small {
  color: #74839a;
  font-size: 12px;
  font-weight: 400;
}

.template-list-table :deep(.ant-table-thead > tr > th) {
  background: #f7faff;
  color: #5f7392;
  font-size: 12px;
  font-weight: 600;
}

.template-list-table :deep(.ant-table-tbody > tr > td) {
  vertical-align: top;
}

.template-list-table__name {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.template-list-table__name small {
  color: #74839a;
  font-size: 12px;
}

.template-list-table__link {
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--tpl-ink);
  text-align: left;
  cursor: pointer;
  font-weight: 600;
}

.template-list-table__link-button {
  padding: 0;
}

.template-list-table__desc {
  display: -webkit-box;
  overflow: hidden;
  color: #607089;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.template-list-table__actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.workspace-banner {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(310px, 600px) auto;
  gap: 12px;
  align-items: center;
  padding: 14px;
  background: linear-gradient(135deg, rgba(255, 250, 245, 0.92), rgba(244, 249, 255, 0.92)),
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
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.workspace-banner__actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(74px, 1fr));
  gap: 8px;
}

.workspace-grid {
  display: grid;
  grid-template-columns: minmax(320px, 1fr) minmax(320px, 1fr);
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

.ant-alert+.related-columns {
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
  min-height: calc(100vh - 180px);
}

.editor-progress-card {
  padding: 12px;
  border: 1px solid rgba(23, 100, 255, 0.14);
  border-radius: 8px;
  background: linear-gradient(135deg, #f8fbff, #fff9f3);
}

.editor-progress-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.editor-progress-card__head strong {
  color: var(--tpl-ink);
}

.editor-progress-card__head span {
  display: block;
  margin-top: 4px;
  color: #74839a;
  font-size: 12px;
}

.editor-step-shortcuts {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-top: 12px;
}

.editor-step-shortcuts__item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 12px;
  border: 1px solid rgba(23, 100, 255, 0.14);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--tpl-ink);
  cursor: pointer;
  transition: all 0.2s ease;
}

.editor-step-shortcuts__item span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 999px;
  background: rgba(23, 100, 255, 0.08);
  color: var(--tpl-brand);
  font-size: 12px;
  font-weight: 700;
}

.editor-step-shortcuts__item strong {
  color: inherit;
  font-size: 13px;
}

.editor-step-shortcuts__item:hover {
  border-color: rgba(23, 100, 255, 0.28);
  transform: translateY(-1px);
}

.editor-step-shortcuts__item.is-active {
  border-color: rgba(191, 91, 42, 0.28);
  background: linear-gradient(135deg, rgba(191, 91, 42, 0.08), rgba(255, 255, 255, 0.96));
  box-shadow: 0 10px 22px rgba(20, 36, 62, 0.06);
}

.editor-capability-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

:deep(.message-template-preview) {
  margin: 0;
  padding: 14px 16px;
  border-radius: 12px;
  background: linear-gradient(180deg, #f8fbff, #ffffff);
  box-shadow: inset 0 0 0 1px rgba(23, 100, 255, 0.08);
  white-space: pre-wrap;
  word-break: break-word;
  font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
  font-size: 14px;
  line-height: 1.7;
  color: var(--tpl-ink);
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

.editor-step-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.editor-step-panel+.editor-step-panel {
  margin-top: 4px;
}

.editor-step-panel__head strong {
  color: var(--tpl-ink);
}

.editor-step-panel__head span {
  display: block;
  margin-top: 4px;
  color: #74839a;
  font-size: 12px;
}

.template-editor-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.template-editor-grid__full {
  margin-bottom: 12px;
}

.editor-base-layout {
  display: grid;
  grid-template-columns: minmax(200px, 0.48fr) minmax(0, 1.52fr);
  gap: 12px;
  margin-top: 12px;
  align-items: stretch;
}

.editor-base-main {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.editor-asset-tree-panel,
.editor-dataset-dropzone {
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fbfdff;
}

.editor-asset-tree-panel {
  display: flex;
  flex-direction: column;
}

.editor-asset-tree {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex: 1;
  min-height: 520px;
  max-height: 610px;
  overflow: auto;
}

.editor-asset-tree__node,
.editor-asset-tree__leaf-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.editor-asset-tree__node {
  padding: 10px 12px;
  border: 1px solid rgba(23, 100, 255, 0.08);
  border-radius: 8px;
  background: #fff;
}

.editor-asset-tree__node--level2,
.editor-asset-tree__node--level3 {
  margin-left: 12px;
  padding-left: 12px;
  border-left: 1px dashed rgba(23, 100, 255, 0.18);
}

.editor-asset-tree__summary {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  list-style: none;
}

.editor-asset-tree__summary::-webkit-details-marker {
  display: none;
}

.editor-asset-tree__summary::before {
  content: '';
  width: 8px;
  height: 8px;
  border-right: 2px solid #7e8da5;
  border-bottom: 2px solid #7e8da5;
  transform: rotate(-45deg);
  transition: transform 0.2s ease;
}

.editor-asset-tree__node[open]>.editor-asset-tree__summary::before {
  transform: rotate(45deg);
}

.editor-asset-tree__title,
.editor-asset-tree__subtitle,
.editor-asset-tree__leaf-title {
  color: var(--tpl-ink);
}

.editor-asset-tree__title {
  font-weight: 700;
}

.editor-asset-tree__subtitle {
  font-weight: 600;
}

.editor-asset-tree__leaf-title {
  color: #74839a;
  font-size: 12px;
}

.editor-asset-tree__leaf-group {
  margin-top: 2px;
}

.editor-asset-tree__dataset {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: linear-gradient(135deg, #fff9f3, #f7fbff);
  color: inherit;
  text-align: left;
  cursor: grab;
}

.editor-asset-tree__dataset strong {
  color: var(--tpl-ink);
}

.editor-asset-tree__dataset span {
  color: #74839a;
  font-size: 12px;
}

.editor-dataset-dropzone {
  min-height: 510px;
}

.editor-dataset-field-popover {
  min-width: 280px;
}

.editor-dataset-field-popover strong {
  display: block;
  margin-bottom: 8px;
  color: var(--tpl-ink);
}

.editor-dataset-field-popover ul {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.editor-dataset-field-popover li {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.editor-dataset-field-popover span {
  color: var(--tpl-ink);
}

.editor-dataset-field-popover em {
  color: #74839a;
  font-style: normal;
  font-size: 12px;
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
  cursor: default;
}

.editor-dataset-card p {
  grid-column: 1 / -1;
}

.editor-dataset-card__actions {
  display: flex;
  align-items: center;
  gap: 8px;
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

.editor-workbench,
.editor-preview-shell {
  display: grid;
  grid-template-columns: minmax(260px, 0.34fr) minmax(0, 1fr);
  gap: 12px;
}

.editor-workbench--message {
  align-items: stretch;
}

.editor-workbench--with-assistant {
  grid-template-columns: minmax(260px, 0.32fr) minmax(0, 1fr) minmax(280px, 0.38fr);
  align-items: start;
}

.editor-workbench__sidebar,
.editor-workbench__canvas {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.editor-workbench__assistant {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.editor-sidebar-panel,
.editor-render-rule-card,
.editor-visual-panel,
.editor-upload-card,
.editor-message-panel {
  padding: 8px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background: #fbfdff;
}

.editor-preview-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  flex-wrap: wrap;
}

.editor-preview-switch {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px;
  border: 1px solid rgba(23, 107, 248, 0.14);
  border-radius: 999px;
  background: linear-gradient(180deg, #f7fbff, #eef5ff);
}

:deep(.editor-preview-switch .ant-btn) {
  border-radius: 999px;
  border-color: transparent;
  box-shadow: none;
}

:deep(.editor-preview-switch .ant-btn-default) {
  background: transparent;
  color: #63758d;
}

.editor-preview-actions__download {
  border-color: rgba(23, 107, 248, 0.16);
  background: #fff;
}

.editor-upload-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.editor-upload-card__input {
  display: none;
}

.editor-upload-card__preview {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 160px;
  overflow: hidden;
  border: 1px dashed rgba(23, 100, 255, 0.28);
  border-radius: 8px;
  background: linear-gradient(180deg, #fff, #f5f9ff);
}

.editor-upload-card__preview img {
  display: block;
  width: 100%;
  max-height: 240px;
  object-fit: contain;
}

.editor-upload-card__placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #74839a;
  text-align: center;
}

.editor-upload-card__placeholder :deep(.anticon) {
  color: #176bf8;
  font-size: 24px;
}

.editor-upload-card__actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.editor-upload-card small {
  color: #74839a;
  font-size: 12px;
}

.editor-sidebar-panel--ai,
.editor-ai-source,
.editor-ai-chat,
.editor-ai-chat__composer {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.editor-sidebar-panel--ai {
  padding: 12px;
  border: 1px solid rgba(23, 107, 248, 0.14);
  border-radius: 12px;
  background:
    linear-gradient(180deg, rgba(248, 251, 255, 0.98), rgba(255, 250, 244, 0.92)),
    #fff;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.88),
    0 10px 24px rgba(20, 36, 62, 0.04);
}

.editor-ai-source__hint {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid rgba(23, 107, 248, 0.16);
  border-radius: 8px;
  background: linear-gradient(180deg, #f7fbff, #eef5ff);
}

.editor-ai-source__hint strong {
  color: var(--tpl-ink);
}

.editor-ai-source__hint span {
  color: #63758d;
  font-size: 12px;
  line-height: 1.6;
}

.editor-ai-brief {
  padding: 14px;
  border: 1px solid rgba(23, 107, 248, 0.16);
  border-radius: 12px;
  background:
    linear-gradient(135deg, rgba(245, 249, 255, 0.96), rgba(255, 248, 240, 0.9)),
    #fff;
  box-shadow: 0 8px 20px rgba(20, 36, 62, 0.05);
}

.editor-ai-brief__head,
.editor-ai-chat__head,
.editor-ai-message__meta,
.editor-ai-chat__actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.editor-ai-brief__head span,
.editor-ai-chat__head span,
.editor-ai-message__meta span {
  color: #74839a;
  font-size: 12px;
}

.editor-ai-brief__head strong,
.editor-ai-chat__head strong {
  color: var(--tpl-ink);
  font-size: 14px;
}

.editor-ai-brief__body {
  display: grid;
  grid-template-columns: 92px minmax(0, 1fr);
  gap: 12px;
  margin-top: 12px;
}

.editor-ai-brief__thumb {
  overflow: hidden;
  border: 1px dashed rgba(23, 100, 255, 0.24);
  border-radius: 8px;
  background: #fff;
}

.editor-ai-brief__thumb img {
  display: block;
  width: 100%;
  height: 92px;
  object-fit: cover;
}

.editor-ai-brief__thumb-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 92px;
  color: #74839a;
}

.editor-ai-brief__thumb-placeholder :deep(.anticon) {
  color: #176bf8;
  font-size: 20px;
}

.editor-ai-brief__meta {
  min-width: 0;
}

.editor-ai-brief__meta strong {
  color: var(--tpl-ink);
  font-size: 13px;
}

.editor-ai-brief__meta p,
.editor-ai-message p {
  margin: 6px 0 0;
  color: var(--tpl-ink-soft);
  line-height: 1.6;
}

.editor-ai-brief__meta p {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.editor-ai-chat {
  padding: 14px;
  border: 1px solid rgba(19, 36, 61, 0.08);
  border-radius: 14px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(247, 250, 255, 0.92)),
    #fff;
  box-shadow:
    0 12px 24px rgba(20, 36, 62, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.editor-ai-chat__head {
  padding: 0 2px 8px;
  border-bottom: 1px solid rgba(23, 107, 248, 0.12);
}

.editor-ai-chat__messages {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 360px;
  overflow: auto;
  padding: 12px;
  border: 1px solid rgba(216, 226, 238, 0.86);
  border-radius: 12px;
  background:
    linear-gradient(180deg, rgba(244, 248, 255, 0.9), rgba(255, 252, 247, 0.82)),
    #f9fbff;
}

.editor-ai-message {
  padding: 12px;
  border-radius: 12px;
  max-width: 92%;
  box-shadow: 0 8px 18px rgba(20, 36, 62, 0.05);
}

.editor-ai-message--assistant {
  align-self: flex-start;
  background: linear-gradient(135deg, #f5f9ff, #f8fbff);
  border: 1px solid rgba(23, 107, 248, 0.14);
}

.editor-ai-message--user {
  align-self: flex-end;
  background: linear-gradient(135deg, #fff9f3, #fff);
  border: 1px solid rgba(191, 91, 42, 0.14);
}

.editor-ai-message__meta strong {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.editor-ai-message--assistant .editor-ai-message__meta strong {
  background: rgba(23, 107, 248, 0.1);
  color: #176bf8;
}

.editor-ai-message--user .editor-ai-message__meta strong {
  background: rgba(191, 91, 42, 0.1);
  color: #bf5b2a;
}

.editor-ai-chat__composer {
  padding: 12px;
  border: 1px solid rgba(216, 226, 238, 0.9);
  border-radius: 12px;
  background: #fcfdff;
}

.editor-ai-chat__actions {
  justify-content: flex-end;
  padding-top: 4px;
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

.editor-binding-panel--stacked {
  margin-top: 0;
  padding-top: 0;
  border-top: 0;
}

.editor-field-list--compact {
  grid-template-columns: 1fr;
  max-height: 260px;
  overflow: auto;
}

.editor-field-tree {
  max-height: 560px;
  overflow: auto;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.editor-tree-node {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.editor-tree-node-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.15s ease;
}

.editor-tree-node-header:hover {
  background: rgba(23, 107, 248, 0.06);
}

.editor-tree-node-header--subgroup {
  padding-left: 24px;
  background: rgba(116, 131, 154, 0.04);
}

.editor-tree-node-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  transition: transform 0.2s ease;
  color: #74839a;
  font-size: 14px;
}

.editor-tree-node-icon--expanded {
  transform: rotate(90deg);
}

.editor-tree-node-title {
  flex: 1;
  font-size: 13px;
  font-weight: 500;
  color: var(--tpl-ink);
}

.editor-tree-node-count {
  padding: 2px 8px;
  border-radius: 10px;
  background: rgba(116, 131, 154, 0.12);
  color: #74839a;
  font-size: 11px;
}

.editor-tree-node-children {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-left: 12px;
}

.editor-tree-node--subgroup .editor-tree-node-children {
  padding-left: 24px;
}

.editor-field-tabs {
  margin-top: 8px;
}

.editor-field-tabs .ant-tabs-content {
  padding-top: 12px;
}

.html-source-actions {
  display: flex;
  justify-content: flex-end;
  margin: 8px 0 10px;
}

.editor-code-panel--full {
  padding: 0;
  border: 0;
  background: transparent;
}

.editor-canvas-frame {
  padding: 16px;
  border: 1px solid var(--tpl-line);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(245, 249, 255, 0.92), rgba(255, 249, 243, 0.66)),
    #fff;
}

.editor-canvas-frame__label {
  margin-bottom: 10px;
  color: #74839a;
  font-size: 12px;
}

.toolbar-card__actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}


.editor-canvas-frame.is-mobile .rich-template-editor--workbench {
  max-width: 390px;
  margin: 0 auto;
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

.rich-template-editor--workbench {
  min-height: 560px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 6px 18px rgba(20, 36, 62, 0.06);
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

.editor-canvas-frame.is-mobile .editor-preview-render {
  max-width: 390px;
  margin: 0 auto;
}

:deep(.editor-preview-content-shell) {
  min-height: 332px;
}

.editor-warning-list {
  margin-top: 12px;
}

:global(.template-editor-modal-wrap .ant-modal) {
  max-width: 100vw;
  width: 100vw !important;
  margin: 0;
  padding-bottom: 0;
  top: 0;
}

:global(.template-editor-modal-wrap .ant-modal-content) {
  display: flex;
  flex-direction: column;
  height: 100vh;
  border-radius: 0;
}

:global(.template-editor-modal-wrap .ant-modal-body) {
  flex: 1;
  overflow: auto;
}

.template-editor-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--tpl-line);
}

.template-editor-actions__meta {
  color: #74839a;
  font-size: 12px;
}

.template-editor-actions__buttons {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 12px;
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

:deep(.ai-modal-template__figure) {
  margin: 0;
  overflow: hidden;
  border-radius: 8px;
}

:deep(.ai-modal-template__figure img) {
  display: block;
  width: 100%;
  max-height: 220px;
  object-fit: cover;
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

.dataset-card p {
  margin: 8px 0 4px;
  color: #617286;
}

.dataset-card small,
.dataset-card em {
  display: block;
  color: #8091a7;
  font-style: normal;
}

.dataset-card em {
  margin-top: 4px;
}

.dataset-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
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

.create-dataset-modal__alert {
  margin-bottom: 16px;
}

.create-dataset-modal__grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr);
  gap: 16px;
}

.create-dataset-modal__card {
  background: linear-gradient(180deg, #fff, #f8fbff);
}

.create-dataset-modal__form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.create-dataset-modal__summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.create-dataset-modal__summary div {
  padding: 12px 14px;
  border: 1px solid rgba(20, 36, 62, 0.08);
  border-radius: 10px;
  background: #f7fafc;
}

.create-dataset-modal__summary span {
  display: block;
  margin-bottom: 6px;
  color: #728197;
  font-size: 12px;
}

.create-dataset-modal__summary strong {
  color: var(--tpl-ink);
}

.create-dataset-modal__detail-stack,
.create-dataset-modal__stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.create-dataset-modal__inline-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #607089;
}

.sample-table-cell {
  display: inline-block;
  min-width: 100%;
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
  .editor-base-layout,
  .editor-capability-grid,
  .editor-dataset-grid,
  .editor-field-list,
  .editor-builder-shell,
  .editor-workbench,
  .create-dataset-modal__grid,
  .editor-preview-shell {
    grid-template-columns: 1fr;
    overflow: visible;
  }

  .library-sidebar {
    position: static;
    overflow: visible;
  }

  .asset-tree-card,
  .workspace-grid>.glass-card {
    overflow: visible;
  }

  .asset-tree-card :deep(.ant-card-body),
  .workspace-grid>.glass-card :deep(.ant-card-body) {
    height: auto;
    overflow: visible;
  }
}

@media (max-width: 1180px) {

  .hero-summary,
  .editor-step-shortcuts,
  .toolbar-grid,
  .profile-matrix,
  .create-dataset-modal__form-grid,
  .create-dataset-modal__summary,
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

  .template-editor-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .template-editor-actions__buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 720px) {
  .asset-tree-card__toolbar {
    flex-direction: column;
  }

  .library-command__main h3 {
    font-size: 18px;
  }

  .workspace-banner__actions {
    grid-template-columns: 1fr;
  }

  .editor-ai-brief__body {
    grid-template-columns: 1fr;
  }

  .editor-ai-chat__actions {
    flex-direction: column;
    align-items: stretch;
  }

  .create-dataset-modal__inline-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
