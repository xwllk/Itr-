<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

import StatusTag from '@/components/StatusTag.vue';
import TrendChart from '@/components/TrendChart.vue';
import {
  anomalies,
  channels,
  dispatchRuns,
  inboxMessages,
  messageRecords,
  monitorResults,
  tasks,
  trendSeries
} from '@/mock/data';
import type { AnomalyItem, DispatchRunItem, InboxMessageItem, MessageRecordItem, MonitorResultItem, TaskItem } from '@/types';

type MonitorLane = 'running' | 'abnormal' | 'timeout' | 'unread';
type RecordState = 'ok' | 'risk' | 'pending';

interface TaskActionRecord {
  id: string;
  category: string;
  title: string;
  description: string;
  state: RecordState;
}

interface TaskMonitorCard {
  task: TaskItem;
  latestRun?: DispatchRunItem;
  latestMonitor?: MonitorResultItem;
  relatedMessages: MessageRecordItem[];
  relatedInbox: InboxMessageItem[];
  relatedAnomalies: AnomalyItem[];
  channelNames: string[];
  unreadCount: number;
  readRate: number;
  openClosedLoopCount: number;
  successRate: number;
  pushCount: number;
  alarmCount: number;
  isRunning: boolean;
  isAbnormal: boolean;
  isTimeout: boolean;
  insight: string;
  actionRecords: TaskActionRecord[];
}

interface MonitorLaneCard {
  lane: MonitorLane;
  title: string;
  subtitle: string;
  accent: 'blue' | 'gold' | 'red' | 'emerald';
  count: number;
  metricLabel: string;
  metricValue: string;
}

const router = useRouter();

const statusDrawerOpen = ref(false);
const activeLane = ref<MonitorLane>('abnormal');

const latestTrendPoint = trendSeries[trendSeries.length - 1] ?? ['-', 0, 0, 0];
const previousTrendPoint = trendSeries[trendSeries.length - 2] ?? latestTrendPoint;

function parseRate(value: string) {
  return Number.parseFloat(value.replace('%', '')) || 0;
}

function sortByTimeDesc<T>(items: T[], getter: (item: T) => string) {
  return [...items].sort((a, b) => getter(b).localeCompare(getter(a)));
}

function getLatestRun(taskName: string) {
  return sortByTimeDesc(
    dispatchRuns.filter((item) => item.taskName === taskName),
    (item) => item.createdTime
  )[0];
}

function getLatestMonitor(taskName: string) {
  return sortByTimeDesc(
    monitorResults.filter((item) => item.taskName === taskName),
    (item) => item.monitorTime
  )[0];
}

function getRelatedAnomalies(taskName: string) {
  return sortByTimeDesc(
    anomalies.filter((item) => item.taskName === taskName),
    (item) => item.createdTime
  );
}

function buildTaskTokens(taskName: string) {
  return taskName
    .replace(/任务|推送|草稿/g, '')
    .split(/[\s-]/)
    .map((item) => item.trim())
    .filter((item) => item.length >= 2);
}

function matchInboxToTask(taskName: string) {
  const tokens = buildTaskTokens(taskName);
  return inboxMessages.filter((item) => {
    const content = `${item.title}${item.summary}`;
    return tokens.some((token) => content.includes(token));
  });
}

function formatDelta(current: number, previous: number, unit = '') {
  const delta = current - previous;

  if (delta === 0) {
    return `较上一周期持平${unit}`;
  }

  const prefix = delta > 0 ? '+' : '';
  return `较上一周期 ${prefix}${delta}${unit}`;
}

function formatPercent(value: number) {
  return `${value.toFixed(1)}%`;
}

function resolveRecordStateBySendResult(sendResult: MessageRecordItem['sendResult']): RecordState {
  if (sendResult === 'fail') {
    return 'risk';
  }

  if (sendResult === 'sending') {
    return 'pending';
  }

  return 'ok';
}

function resolveReadRecordState(readStatus: InboxMessageItem['readStatus']): RecordState {
  return readStatus === 'read' ? 'ok' : 'pending';
}

function resolveAnomalyRecordState(detectStatus: AnomalyItem['detectStatus']): RecordState {
  return detectStatus === 2 ? 'risk' : 'ok';
}

const taskMonitorCards = computed<TaskMonitorCard[]>(() =>
  tasks
    .map((task) => {
      const latestRun = getLatestRun(task.taskName);
      const latestMonitor = getLatestMonitor(task.taskName);
      const relatedMessages = messageRecords.filter((item) => item.taskName === task.taskName);
      const relatedInbox = matchInboxToTask(task.taskName);
      const relatedAnomalies = getRelatedAnomalies(task.taskName);
      const unreadCount = relatedInbox.filter((item) => item.readStatus === 'unread').length;
      const readRate = relatedInbox.length
        ? Math.round(((relatedInbox.length - unreadCount) / relatedInbox.length) * 100)
        : 100;
      const openClosedLoopCount = relatedMessages.filter(
        (item) => item.closedLoop && item.ticketStatus !== '已闭环'
      ).length;
      const pushCount = relatedMessages.length;
      const alarmCount =
        relatedAnomalies.filter((item) => item.detectStatus === 2).length +
        monitorResults.filter((item) => item.taskName === task.taskName && item.monitorStatus === 'fail').length;
      const hasMetricRisk =
        latestMonitor?.monitorStatus === 'hit' || latestMonitor?.monitorStatus === 'fail';
      const hasRunRisk = latestRun?.runStatus === 3;
      const isAbnormal = task.status === 4 || task.exceptionCount > 0 || hasMetricRisk || hasRunRisk;
      const isTimeout = task.taskType === 'closed_loop' && openClosedLoopCount > 0;
      const isRunning = task.status === 2 || latestRun?.runStatus === 1;
      const anomalyText = relatedAnomalies[0]?.anomalyContext;
      const monitorText = latestMonitor
        ? `${latestMonitor.datasetName} · ${latestMonitor.sampleSnapshot}`
        : '当前未发现监控快照异常';
      const actionRecords: TaskActionRecord[] = [
        ...relatedMessages.map((item) => ({
          id: `message-${item.id}`,
          category: item.closedLoop ? '处置记录' : '推送记录',
          title: `${item.receiverKey} · ${item.ticketStatus}`,
          description: item.contentSummary,
          state: resolveRecordStateBySendResult(item.sendResult)
        })),
        ...relatedInbox.map((item) => ({
          id: `inbox-${item.id}`,
          category: '阅读记录',
          title: item.title,
          description: item.readStatus === 'read' ? `已读于 ${item.readTime}` : '消息尚未阅读',
          state: resolveReadRecordState(item.readStatus)
        })),
        ...relatedAnomalies.map((item) => ({
          id: `anomaly-${item.id}`,
          category: '异常原因',
          title: item.datasetName,
          description: item.anomalyContext,
          state: resolveAnomalyRecordState(item.detectStatus)
        }))
      ];

      return {
        task,
        latestRun,
        latestMonitor,
        relatedMessages,
        relatedInbox,
        relatedAnomalies,
        channelNames: task.channelIds
          .map((channelId) => channels.find((item) => item.id === channelId)?.channelName)
          .filter(Boolean) as string[],
        unreadCount,
        readRate,
        openClosedLoopCount,
        successRate: parseRate(task.successRate),
        pushCount,
        alarmCount,
        isRunning,
        isAbnormal,
        isTimeout,
        insight: anomalyText || monitorText,
        actionRecords
      };
    })
    .sort((a, b) => {
      const scoreA =
        Number(a.isAbnormal) * 3 +
        Number(a.isTimeout) * 2 +
        Number(a.unreadCount > 0) +
        Number(a.isRunning);
      const scoreB =
        Number(b.isAbnormal) * 3 +
        Number(b.isTimeout) * 2 +
        Number(b.unreadCount > 0) +
        Number(b.isRunning);

      if (scoreA !== scoreB) {
        return scoreB - scoreA;
      }

      return b.task.updateTime.localeCompare(a.task.updateTime);
    })
);

const totalTaskCount = computed(() => taskMonitorCards.value.length);
const totalPushCount = computed(() => messageRecords.length);
const totalAlarmCount = computed(
  () =>
    anomalies.filter((item) => item.detectStatus === 2).length +
    monitorResults.filter((item) => item.monitorStatus === 'fail').length
);
const abnormalTaskCount = computed(() => taskMonitorCards.value.filter((item) => item.isAbnormal).length);
const runningTaskCount = computed(() => taskMonitorCards.value.filter((item) => item.isRunning).length);
const timeoutTaskCount = computed(() => taskMonitorCards.value.filter((item) => item.isTimeout).length);
const readCompletionRate = computed(() => {
  if (!inboxMessages.length) {
    return 100;
  }

  const readCount = inboxMessages.filter((item) => item.readStatus === 'read').length;
  return Math.round((readCount / inboxMessages.length) * 100);
});

const avgSuccessRate = computed(() => {
  if (!taskMonitorCards.value.length) {
    return 0;
  }

  return (
    taskMonitorCards.value.reduce((sum, item) => sum + item.successRate, 0) / taskMonitorCards.value.length
  );
});

const overviewCards = computed(() => [
  {
    label: '纳管任务',
    value: String(totalTaskCount.value),
    helper: `${runningTaskCount.value} 个任务处于实时运行视角`,
    accent: 'navy'
  },
  {
    label: '推送工单',
    value: String(totalPushCount.value),
    helper: '覆盖消息回执、待办工单与补发队列',
    accent: 'cyan'
  },
  {
    label: '告警事件',
    value: String(totalAlarmCount.value),
    helper: `${abnormalTaskCount.value} 个任务需重点关注`,
    accent: 'gold'
  },
  {
    label: '实时执行实例',
    value: String(dispatchRuns.filter((item) => item.runStatus === 1).length),
    helper: '调度实例按运行状态实时刷新',
    accent: 'blue'
  },
  {
    label: '平均推送成功率',
    value: formatPercent(avgSuccessRate.value),
    helper: formatDelta(latestTrendPoint[1], previousTrendPoint[1], '%'),
    accent: 'emerald'
  },
  {
    label: '消息阅读完成率',
    value: `${readCompletionRate.value}%`,
    helper: `${inboxMessages.filter((item) => item.readStatus === 'unread').length} 条消息待阅读`,
    accent: 'green'
  }
]);

const pushBoardCards = computed(() => [
  {
    label: '推送大盘',
    value: `${totalPushCount.value} 条`,
    note: '汇总当前任务相关推送工单与待办创建情况'
  },
  {
    label: '告警命中',
    value: `${totalAlarmCount.value} 条`,
    note: '包含规则命中、监控失败和已生成的异常事件'
  },
  {
    label: '任务覆盖',
    value: `${totalTaskCount.value} 个`,
    note: '覆盖单向推送与闭环任务两类运行场景'
  }
]);

const trendSignals = computed(() => [
  {
    title: '推送成功率波动',
    value: `${latestTrendPoint[1]}%`,
    note: formatDelta(latestTrendPoint[1], previousTrendPoint[1], '%')
  },
  {
    title: '告警数量波动',
    value: String(latestTrendPoint[2]),
    note: formatDelta(latestTrendPoint[2], previousTrendPoint[2], ' 条')
  },
  {
    title: '闭环处置完成',
    value: String(latestTrendPoint[3]),
    note: formatDelta(latestTrendPoint[3], previousTrendPoint[3], ' 条')
  }
]);

const filterTabs = computed(() => [
  { label: '运行中', value: 'running' as const, count: runningTaskCount.value },
  { label: '异常关注', value: 'abnormal' as const, count: abnormalTaskCount.value },
  { label: '待闭环', value: 'timeout' as const, count: timeoutTaskCount.value },
  {
    label: '待阅读',
    value: 'unread' as const,
    count: taskMonitorCards.value.filter((item) => item.unreadCount > 0).length
  }
]);

const monitorLaneCards = computed<MonitorLaneCard[]>(() => [
  {
    lane: 'running',
    title: '实时执行',
    subtitle: '当前执行中的任务实例',
    accent: 'blue',
    count: runningTaskCount.value,
    metricLabel: '执行日志',
    metricValue: `${dispatchRuns.filter((item) => item.runStatus === 1).length} 条`
  },
  {
    lane: 'abnormal',
    title: '异常任务',
    subtitle: '优先查看异常原因和处置记录',
    accent: 'red',
    count: abnormalTaskCount.value,
    metricLabel: '告警事件',
    metricValue: `${totalAlarmCount.value} 条`
  },
  {
    lane: 'unread',
    title: '消息待阅读',
    subtitle: '阅读状态直接影响闭环推进',
    accent: 'gold',
    count: taskMonitorCards.value.filter((item) => item.unreadCount > 0).length,
    metricLabel: '未读消息',
    metricValue: `${inboxMessages.filter((item) => item.readStatus === 'unread').length} 条`
  },
  {
    lane: 'timeout',
    title: '待闭环事项',
    subtitle: '已创建处置事项但尚未完成闭环',
    accent: 'emerald',
    count: timeoutTaskCount.value,
    metricLabel: '处理中工单',
    metricValue: `${messageRecords.filter((item) => item.ticketStatus === '处理中').length} 条`
  }
]);

const drawerTaskList = computed(() =>
  taskMonitorCards.value.filter((item) => {
    switch (activeLane.value) {
      case 'running':
        return item.isRunning;
      case 'abnormal':
        return item.isAbnormal;
      case 'timeout':
        return item.isTimeout;
      case 'unread':
        return item.unreadCount > 0;
      default:
        return false;
    }
  })
);

const activeLaneCard = computed(
  () => monitorLaneCards.value.find((item) => item.lane === activeLane.value) ?? monitorLaneCards.value[0]
);

function viewTaskConfig(taskId?: number) {
  router.push({
    name: 'tasks',
    query: taskId ? { taskId: String(taskId) } : undefined
  });
}

function openLaneDrawer(lane: MonitorLane) {
  activeLane.value = lane;
  statusDrawerOpen.value = true;
}
</script>

<template>
  <div class="page-stack monitor-redesign">
    <section class="overview-grid">
      <article
        v-for="card in overviewCards"
        :key="card.label"
        class="overview-card"
        :class="`overview-card--${card.accent}`"
      >
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <p>{{ card.helper }}</p>
      </article>
    </section>

    <section class="content-grid">
      <a-card :bordered="false" class="glass-card board-panel">
        <template #title>
          <div class="panel-heading">
            <div>
              <strong>推送大盘与趋势分析</strong>
            </div>
          </div>
        </template>

        <!-- <div class="board-summary">
          <article v-for="card in pushBoardCards" :key="card.label" class="board-summary__item">
            <span>{{ card.label }}</span>
            <strong>{{ card.value }}</strong>
            <p>{{ card.note }}</p>
          </article>
        </div> -->

        <TrendChart :series="trendSeries" />

        <div class="signal-grid">
          <article v-for="item in trendSignals" :key="item.title" class="signal-card">
            <span>{{ item.title }}</span>
            <strong>{{ item.value }}</strong>
            <p>{{ item.note }}</p>
          </article>
        </div>
      </a-card>

      <a-card :bordered="false" class="glass-card monitor-panel">
        <template #title>
          <div class="panel-heading">
            <div>
              <strong>实时监控大盘</strong>
            </div>
          </div>
        </template>

        <div class="lane-grid">
          <article
            v-for="lane in monitorLaneCards"
            :key="lane.lane"
            class="lane-card"
            :class="`lane-card--${lane.accent}`"
          >
            <div class="lane-card__head">
              <div>
                <span>{{ lane.title }}</span>
                <strong>{{ lane.count }}</strong>
              </div>
              <a-button type="link" @click="openLaneDrawer(lane.lane)">更多</a-button>
            </div>
            <p>{{ lane.subtitle }}</p>
            <div class="lane-card__footer">
              <span>{{ lane.metricLabel }}</span>
              <strong>{{ lane.metricValue }}</strong>
            </div>
          </article>
        </div>
      </a-card>
    </section>

    <a-drawer
      v-model:open="statusDrawerOpen"
      :title="`${activeLaneCard.title} · 更多查看`"
      width="520"
      placement="right"
    >
      <div class="drawer-header">
        <strong>{{ activeLaneCard.count }} 个任务命中当前状态</strong>
      </div>

      <div class="drawer-list">
        <article v-for="item in drawerTaskList" :key="item.task.id" class="drawer-task">
          <div class="drawer-task__head">
            <div>
              <span>{{ item.task.taskCode }}</span>
              <strong>{{ item.task.taskName }}</strong>
            </div>
            <StatusTag :value="item.task.status" type="task" />
          </div>
          <p>{{ item.insight }}</p>
          <div class="drawer-task__metrics">
            <div>
              <span>任务配置</span>
              <strong>{{ item.task.triggerSummary }}</strong>
            </div>
            <div>
              <span>最新日志</span>
              <strong>{{ item.latestRun?.executionLog ?? '暂无' }}</strong>
            </div>
            <div>
              <span>异常原因</span>
              <strong>{{ item.relatedAnomalies[0]?.anomalyContext ?? item.latestMonitor?.sampleSnapshot ?? '暂无' }}</strong>
            </div>
            <div>
              <span>处置记录</span>
              <strong>{{ item.actionRecords[0]?.description ?? '暂无' }}</strong>
            </div>
          </div>
          <div class="drawer-task__actions">
            <a-button type="link" @click="viewTaskConfig(item.task.id)">查看任务配置</a-button>
          </div>
        </article>
        <a-empty v-if="!drawerTaskList.length" :image="null" description="当前状态下暂无任务" />
      </div>
    </a-drawer>
  </div>
</template>

<style scoped lang="scss">
.page-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.monitor-redesign {
  padding-bottom: 12px;
  --panel-border: rgba(214, 223, 235, 0.82);
  --panel-shadow: 0 16px 42px rgba(19, 42, 73, 0.08);
}

.panel-heading p,
.overview-card p,
.board-summary__item p,
.signal-card p,
.lane-card p,
.focus-task p,
.dimension-card p,
.task-card__desc,
.event-list p,
.event-list span,
.timeline-list span,
.detail-metric span,
.progress-card span,
.record-item p,
.drawer-header p,
.drawer-task p {
  margin: 0;
  color: #5e7186;
}

.drawer-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-hero__tags,
.panel-heading strong,
.overview-card strong,
.board-summary__item strong,
.signal-card strong,
.lane-card strong,
.dimension-card strong,
.task-card strong,
.event-list strong,
.timeline-list strong,
.detail-metric strong,
.progress-card strong,
.record-item strong,
.drawer-task strong {
  color: #14213d;
}

.overview-grid,
.content-grid,
.workspace-grid,
.board-summary,
.signal-grid,
.lane-grid,
.detail-grid,
.progress-grid {
  display: grid;
  gap: 18px;
}

.overview-grid {
  grid-template-columns: repeat(6, minmax(0, 1fr));
}

.overview-card,
.board-summary__item,
.signal-card,
.lane-card,
.focus-task,
.dimension-card,
.task-card,
.detail-metric,
.progress-card,
.record-item,
.drawer-task {
  border: 1px solid var(--panel-border);
  box-shadow: var(--panel-shadow);
}

.overview-card {
  padding: 18px;
  border-radius: 22px;
  background: #fff;
}

.overview-card span,
.board-summary__item span,
.signal-card span,
.lane-card span,
.dimension-card__head span,
.dimension-card__metrics span,
.task-card span,
.task-card__metrics span,
.task-card__footer span,
.detail-hero span,
.drawer-task span {
  color: #72839a;
  font-size: 12px;
}

.overview-card strong {
  display: block;
  margin: 10px 0 8px;
  font-size: 28px;
}

.overview-card--navy {
  background: linear-gradient(160deg, #f8fbff, #eef4ff);
}

.overview-card--cyan {
  background: linear-gradient(160deg, #f3fbff, #effaf8);
}

.overview-card--gold {
  background: linear-gradient(160deg, #fff8ed, #fffdf7);
}

.overview-card--blue {
  background: linear-gradient(160deg, #eef5ff, #f8fbff);
}

.overview-card--emerald {
  background: linear-gradient(160deg, #eefcf6, #f8fffb);
}

.overview-card--green {
  background: linear-gradient(160deg, #f2fff7, #fbfffd);
}

.content-grid {
  grid-template-columns: minmax(0, 1.45fr) minmax(340px, 0.65fr);
}

.glass-card :deep(.ant-card-head) {
  min-height: auto;
  padding: 18px 20px 0;
  border-bottom: 0;
}

.glass-card :deep(.ant-card-body) {
  padding: 18px 20px 20px;
}

.glass-card {
  border-radius: 24px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(248, 251, 255, 0.98)),
    #fff;
  box-shadow: 0 18px 48px rgba(19, 42, 73, 0.08);
}

.panel-heading {
  display: flex;
  align-items: center;
}

.panel-extra {
  color: #72839a;
  font-size: 12px;
}

.board-summary {
  grid-template-columns: repeat(3, minmax(0, 1fr));
  margin-bottom: 6px;
}

.board-summary__item,
.signal-card,
.detail-metric,
.progress-card {
  padding: 16px;
  border-radius: 18px;
  background: #f7fbff;
}

.board-summary__item strong,
.signal-card strong {
  display: block;
  margin: 8px 0;
  font-size: 24px;
}

.signal-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.lane-grid {
  grid-template-columns: 1fr;
}

.lane-card {
  padding: 16px;
  border-radius: 20px;
  background: #fff;
}

.lane-card--blue {
  background: linear-gradient(160deg, #edf5ff, #ffffff);
}

.lane-card--red {
  background: linear-gradient(160deg, #fff4f0, #ffffff);
}

.lane-card--gold {
  background: linear-gradient(160deg, #fff9ee, #ffffff);
}

.lane-card--emerald {
  background: linear-gradient(160deg, #effcf6, #ffffff);
}

.lane-card__head,
.focus-task__top,
.dimension-card__head,
.task-card__head,
.detail-hero__top,
.drawer-task__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.lane-card__footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 10px;
}
.drawer-task__metrics {
  display: grid;
  gap: 12px;
}

.drawer-header strong {
  color: #14213d;
}

.drawer-task {
  padding: 16px;
  border-radius: 20px;
  background: linear-gradient(160deg, #ffffff, #f8fbff);
}

.drawer-task__metrics {
  grid-template-columns: 1fr;
  margin-top: 12px;
}

.drawer-task__actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

@media (max-width: 1480px) {
  .overview-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1080px) {
  .board-summary,
  .signal-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .overview-grid,
  .board-summary,
  .signal-grid {
    grid-template-columns: 1fr;
  }

  .drawer-task__head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
