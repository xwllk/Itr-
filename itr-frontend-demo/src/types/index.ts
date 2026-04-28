export interface DashboardMetric {
  label: string;
  value: string;
  trend: string;
  status: 'up' | 'down' | 'steady';
}

export interface AssetPath {
  c1: string;
  c2: string;
  c3: string;
}

export interface AssetTreeNode {
  key: string;
  title: string;
  level: 'c1' | 'c2' | 'c3';
  children?: AssetTreeNode[];
}

export interface DbSpecificProps {
  dbType: string;
  host: string;
  port: number;
  database: string;
  user: string;
  charset: string;
}

export interface ApiSpecificProps {
  apiUrl: string;
  method: string;
  authType: string;
  timeout: number;
  headers: string;
}

export interface BiSpecificProps {
  biPlatform: string;
  dashboardId: string;
  workspace: string;
  refreshInterval: string;
}

export interface DataSourceItem {
  id: number;
  sourceCode: string;
  sourceName: string;
  assetPath: AssetPath;
  sourceType: 'db' | 'api' | 'bi';
  connectivityStatus: 0 | 1 | 2;
  lastTestTime: string;
  durationMs: number;
  failReason: string;
  dbProps?: DbSpecificProps;
  apiProps?: ApiSpecificProps;
  biProps?: BiSpecificProps;
}

export type SampleScalar = string | number | boolean | null;
export type SampleRow = Record<string, SampleScalar>;
export type SamplePayload = SampleRow[];

export interface SourceFieldOption {
  key: string;
  title: string;
  type: string;
}

export type DatasetQueryMode = 'db_sql' | 'direct_list';

export interface FieldMapping {
  originalKey: string;
  displayTitle: string;
  originalTitle: string;
  fieldType: string;
}

export interface DatasetItem {
  id: number;
  sourceId: number;
  sourceType: DataSourceItem['sourceType'];
  datasetName: string;
  sourceName: string;
  assetPath: AssetPath;
  queryMode: DatasetQueryMode;
  queryDefinition: string;
  outputType: 'list';
  status: number;
  previewPassed: boolean;
  previewMessage: string;
  referenceCount: number;
  sampleCount: number;
  updateTime: string;
  fieldMappings?: FieldMapping[];
}

export type ChannelType = 'feishu' | 'mail' | 'sms' | 'portal';

export interface ChannelItem {
  id: number;
  channelCode: string;
  channelName: string;
  channelType: ChannelType;
  channelStatus: 0 | 1 | 2;
  owner: string;
  endpoint: string;
  secretMasked: string;
  lastVerifyTime: string;
  verifyResult: string;
  routingScope: string;
  retryPolicy: string;
  timeoutSeconds: number;
  successRate: string;
  referencedTaskCount: number;
  lastMessageTime: string;
  remark: string;
}

export interface TemplateBlock {
  id: string;
  component: 'hero' | 'table' | 'summary' | 'header' | 'chart' | 'text' | 'button';
  title: string;
  binding: string;
  style: string;
}

export type TemplateType = 'form' | 'rich_text' | 'link' | 'attachment' | 'html';
export type TemplateEditorMode = 'visual' | 'code' | 'mixed';
export type TemplateStatus = 0 | 1 | 2 | 3;

export interface TemplateItem {
  id: number;
  templateCode: string;
  templateName: string;
  templateDesc: string;
  templateType: TemplateType;
  assetCategory: AssetPath | null;
  editorMode: TemplateEditorMode;
  datasetIds: number[];
  datasetCount: number;
  renderRule: string;
  editorSchema: string;
  status: TemplateStatus;
  updateTime: string;
  blocks: TemplateBlock[];
  htmlContent: string;
  hasAttachment?: boolean;
}

export type TaskTriggerType = 'schedule' | 'event' | 'api';

export interface TaskEventRule {
  id: string;
  datasetId: number;
  fieldKey: string;
  fieldTitle: string;
  fieldType: string;
  operator: 'gt' | 'gte' | 'lt' | 'lte' | 'eq' | 'neq' | 'contains' | 'between';
  compareValue: string;
}

export interface TaskItem {
  id: number;
  taskCode: string;
  taskName: string;
  taskType: 'single_push' | 'closed_loop';
  creator: string;
  createTime: string;
  updateTime: string;
  remark: string;
  templateId: number;
  templateName: string;
  templateDatasetIds?: number[];
  status: number;
  effectiveTime: string;
  slaLevel: string;
  channelIds: number[];
  triggerTypes: TaskTriggerType[];
  triggerLogic: 'AND' | 'OR';
  eventRules: TaskEventRule[];
  cronExpression: string;
  retryPolicy: string;
  excludeHoliday: boolean;
  lastTestPassed: boolean;
  lastTestTime: string;
  lastRunTime: string;
  nextRunTime: string;
  successRate: string;
  exceptionCount: number;
  receiverMode: 'manual' | 'upload';
  receivers: string[];
  triggerSummary: string;
}

export interface DispatchRunItem {
  id: number;
  scheduleInstanceCode: string;
  taskName: string;
  triggerSource: 'cron' | 'event' | 'api' | 'retry';
  runStatus: 0 | 1 | 2 | 3;
  retryCount: number;
  executionLog: string;
  createdTime: string;
}

export interface MonitorResultItem {
  id: number;
  monitorCode: string;
  taskName: string;
  datasetName: string;
  monitorType: 'rule' | 'stat' | 'ml';
  monitorStatus: 'not_hit' | 'hit' | 'fail';
  hitLevel: 'low' | 'medium' | 'high';
  baselineSnapshot: string;
  sampleSnapshot: string;
  monitorTime: string;
}

export interface AnomalyItem {
  id: number;
  taskName: string;
  datasetName: string;
  detectType: 'rule' | 'stat' | 'ml';
  anomalyLevel: 'low' | 'medium' | 'high';
  detectStatus: 0 | 1 | 2;
  anomalyContext: string;
  createdTime: string;
}

export interface MessageRecordItem {
  id: number;
  ticketCode: string;
  taskName: string;
  channelType: ChannelType;
  receiverKey: string;
  sendResult: 'sending' | 'success' | 'fail';
  retryCount: number;
  contentSummary: string;
  closedLoop: boolean;
  ticketStatus: '待推送' | '已推送' | '已读' | '处理中' | '已催办' | '已闭环';
}

export interface InboxMessageItem {
  id: number;
  ticketId: number;
  title: string;
  summary: string;
  readStatus: 'unread' | 'read';
  readTime: string;
  portalTodoId: string;
  actionUrl: string;
  todoStatus: 0 | 1 | 2;
}

export interface MonitorTaskItem {
  taskId: number;
  taskName: string;
  taskStatus: number;
  latestRunStatus: number;
  latestMetricStatus: number;
  lastRunTime: string;
}

export interface ChatSessionItem {
  id: number;
  sessionCode: string;
  queryText: string;
  queryIntent: string;
  resultSummary: string;
  chartType: 'bar' | 'line' | 'pie';
  chartData: Array<[string, number]>;
  status: 0 | 1 | 2 | 3;
  exportUrl: string;
}
