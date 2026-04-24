<script setup lang="ts">
import { computed, ref } from 'vue';
import { message } from 'ant-design-vue';

import QueryChart from '@/components/QueryChart.vue';
import StatusTag from '@/components/StatusTag.vue';
import { chatSessions } from '@/mock/data';
import type { ChatSessionItem } from '@/types';

const chartModes: Array<{ label: string; value: 'auto' | ChatSessionItem['chartType'] }> = [
  { label: '自动推荐', value: 'auto' },
  { label: '柱状图', value: 'bar' },
  { label: '折线图', value: 'line' },
  { label: '环形图', value: 'pie' }
];

const quickQuestions = [
  '本周生产异常最多的工厂有哪些？',
  '最近三天闭环超时任务有多少？',
  '当前消息发送渠道占比分布如何？'
];

const chartModeText: Record<ChatSessionItem['chartType'], string> = {
  bar: '柱状图',
  line: '折线图',
  pie: '环形图'
};

const historySessions = ref<ChatSessionItem[]>(chatSessions.map((item) => ({ ...item })));
const question = ref(historySessions.value[0]?.queryText ?? '');
const activeId = ref<number>(historySessions.value[0]?.id ?? 0);
const preferredChart = ref<'auto' | ChatSessionItem['chartType']>('auto');
const asking = ref(false);

const activeSession = computed(
  () => historySessions.value.find((item) => item.id === activeId.value) ?? historySessions.value[0]
);

const totalValue = computed(() =>
  activeSession.value.chartData.reduce((sum, [, value]) => sum + value, 0)
);

const topDatum = computed(() =>
  activeSession.value.chartData.reduce(
    (winner, current) => (current[1] > winner[1] ? current : winner),
    activeSession.value.chartData[0]
  )
);

const chartSubtitle = computed(() => {
  const current = activeSession.value;

  if (current.chartType === 'pie') {
    return '按当前维度计算占比，适合查看结构和构成关系。';
  }

  if (current.chartType === 'line') {
    return '按时间顺序展示趋势变化，便于识别波峰和波谷。';
  }

  return '按维度横向比较结果，便于识别 Top N 和异常高点。';
});

const chartTitle = computed(() => `${chartModeText[activeSession.value.chartType]}结果图`);

const createBarSession = (queryText: string): Omit<ChatSessionItem, 'id' | 'sessionCode' | 'status' | 'exportUrl'> => ({
  queryText,
  queryIntent: '{"metric":"alarmCount","dimension":"factoryName","timeRange":"week"}',
  resultSummary: '芜湖工厂和大连工厂异常量最高，建议优先下钻至焊装与涂装产线。',
  chartType: 'bar',
  chartData: [
    ['芜湖工厂', 34],
    ['大连工厂', 27],
    ['青岛工厂', 18],
    ['鄂尔多斯工厂', 11]
  ]
});

const createLineSession = (queryText: string): Omit<ChatSessionItem, 'id' | 'sessionCode' | 'status' | 'exportUrl'> => ({
  queryText,
  queryIntent: '{"metric":"timeoutTicketCount","dimension":"day","timeRange":"7d"}',
  resultSummary: '近七天闭环超时数量在 04-22 出现峰值，随后已开始回落。',
  chartType: 'line',
  chartData: [
    ['04-17', 2],
    ['04-18', 3],
    ['04-19', 2],
    ['04-20', 5],
    ['04-21', 4],
    ['04-22', 7],
    ['04-23', 3]
  ]
});

const createPieSession = (queryText: string): Omit<ChatSessionItem, 'id' | 'sessionCode' | 'status' | 'exportUrl'> => ({
  queryText,
  queryIntent: '{"metric":"messageCount","dimension":"channelType","timeRange":"month"}',
  resultSummary: '当前消息主要通过飞书和邮件触达，门户待办承担闭环任务协同。',
  chartType: 'pie',
  chartData: [
    ['飞书', 48],
    ['邮件', 30],
    ['门户待办', 15],
    ['短信', 7]
  ]
});

const inferSession = (queryText: string, chartMode: 'auto' | ChatSessionItem['chartType']) => {
  if (chartMode === 'bar') {
    return createBarSession(queryText);
  }

  if (chartMode === 'line') {
    return createLineSession(queryText);
  }

  if (chartMode === 'pie') {
    return createPieSession(queryText);
  }

  if (/占比|构成|分布|渠道/.test(queryText)) {
    return createPieSession(queryText);
  }

  if (/趋势|最近|近|三天|七天|每日|每天|环比/.test(queryText)) {
    return createLineSession(queryText);
  }

  return createBarSession(queryText);
};

const selectSession = (sessionId: number) => {
  activeId.value = sessionId;
  const selected = historySessions.value.find((item) => item.id === sessionId);

  if (selected) {
    question.value = selected.queryText;
  }
};

const applyQuickQuestion = (value: string) => {
  question.value = value;
};

const exportResult = () => {
  message.success('已按当前会话生成导出任务。');
};

const handleAsk = async () => {
  const trimmed = question.value.trim();

  if (!trimmed) {
    message.warning('请输入问数内容后再发起查询。');
    return;
  }

  asking.value = true;

  await new Promise((resolve) => window.setTimeout(resolve, 680));

  const nextSeed = inferSession(trimmed, preferredChart.value);
  const nextId = Date.now();
  const nextSession: ChatSessionItem = {
    id: nextId,
    sessionCode: `CHAT-${nextId}`,
    status: 2,
    exportUrl: `https://minio.example.com/export/chat-${nextId}.xlsx`,
    ...nextSeed
  };

  historySessions.value = [nextSession, ...historySessions.value];
  activeId.value = nextSession.id;
  asking.value = false;
  message.success('问数完成，图表结果已生成。');
};
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>智能问数</h3>
        <p>支持自然语言问句、图表推荐、结果摘要和历史会话复用，发起问数后直接输出可视化结果。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-button :disabled="asking" @click="exportResult">导出结果</a-button>
        <a-button type="primary" :loading="asking" @click="handleAsk">发起问数</a-button>
      </div>
    </section>

    <section class="content-grid">
      <a-card title="问数输入" :bordered="false" class="glass-card">
        <div class="ask-stack">
          <a-textarea
            v-model:value="question"
            :rows="5"
            placeholder="例如：本周生产异常最多的工厂有哪些？"
          />
          <div class="mode-section">
            <span>图表偏好</span>
            <div class="chip-row">
              <button
                v-for="mode in chartModes"
                :key="mode.value"
                type="button"
                class="choice-chip"
                :class="{ 'is-active': preferredChart === mode.value }"
                @click="preferredChart = mode.value"
              >
                {{ mode.label }}
              </button>
            </div>
          </div>
          <div class="mode-section">
            <span>快捷提问</span>
            <div class="chip-row">
              <button
                v-for="item in quickQuestions"
                :key="item"
                type="button"
                class="choice-chip choice-chip--soft"
                @click="applyQuickQuestion(item)"
              >
                {{ item }}
              </button>
            </div>
          </div>
          <a-alert
            message="语义解析失败时需返回可理解提示，不直接暴露技术异常。"
            type="info"
            show-icon
          />
        </div>
      </a-card>

      <a-card title="历史记录" :bordered="false" class="glass-card">
        <div class="history-list">
          <button
            v-for="item in historySessions"
            :key="item.id"
            type="button"
            class="history-item"
            :class="{ 'is-active': item.id === activeId }"
            @click="selectSession(item.id)"
          >
            <div class="history-item__top">
              <strong>{{ item.queryText }}</strong>
              <StatusTag :value="item.status" type="query" />
            </div>
            <p>{{ item.resultSummary }}</p>
          </button>
        </div>
      </a-card>
    </section>

    <a-card title="问数结果" :bordered="false" class="glass-card">
      <div class="result-grid">
        <div class="result-main">
          <div class="metric-strip">
            <article class="metric-card">
              <span>结果点位</span>
              <strong>{{ activeSession.chartData.length }}</strong>
            </article>
            <article class="metric-card">
              <span>峰值维度</span>
              <strong>{{ topDatum[0] }}</strong>
            </article>
            <article class="metric-card">
              <span>汇总数值</span>
              <strong>{{ totalValue }}</strong>
            </article>
            <article class="metric-card">
              <span>推荐图表</span>
              <strong>{{ chartModeText[activeSession.chartType] }}</strong>
            </article>
          </div>

          <div class="summary-banner">
            <span>结果摘要</span>
            <p>{{ activeSession.resultSummary }}</p>
          </div>

          <QueryChart
            :title="chartTitle"
            :subtitle="chartSubtitle"
            :chart-type="activeSession.chartType"
            :chart-data="activeSession.chartData"
          />
        </div>

        <aside class="rank-panel">
          <div class="rank-panel__header">
            <h4>结果排行</h4>
            <StatusTag :value="activeSession.status" type="query" />
          </div>
          <div class="rank-list">
            <article v-for="(item, index) in activeSession.chartData" :key="item[0]" class="rank-item">
              <div class="rank-item__index">{{ index + 1 }}</div>
              <div class="rank-item__content">
                <strong>{{ item[0] }}</strong>
                <span>{{ item[1] }}</span>
              </div>
            </article>
          </div>
        </aside>
      </div>
    </a-card>

    <a-card title="会话详情" :bordered="false" class="glass-card">
      <div class="detail-grid">
        <div class="detail-panel">
          <span>语义意图</span>
          <p>{{ activeSession.queryIntent }}</p>
        </div>
        <div class="detail-panel">
          <span>当前问句</span>
          <p>{{ activeSession.queryText }}</p>
        </div>
        <div class="detail-panel">
          <span>导出地址</span>
          <p>{{ activeSession.exportUrl }}</p>
        </div>
      </div>
    </a-card>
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
  background:
    radial-gradient(circle at top right, rgba(34, 197, 94, 0.14), transparent 28%),
    linear-gradient(135deg, #edf5ff, #f5fff7);
  box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08);
}

.toolbar-card h3,
.rank-panel__header h4 {
  margin: 0;
}

.toolbar-card p,
.history-item p,
.detail-panel p,
.summary-banner p {
  margin: 8px 0 0;
  color: #5e6f84;
}

.toolbar-card__actions,
.chip-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) 400px;
  gap: 20px;
}

.ask-stack,
.history-list,
.result-main,
.rank-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.mode-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.mode-section span,
.detail-panel span,
.metric-card span,
.summary-banner span {
  color: #617286;
  font-size: 13px;
}

.choice-chip {
  padding: 9px 14px;
  border: 1px solid #c7d6e5;
  border-radius: 999px;
  background: #ffffff;
  color: #19324d;
  cursor: pointer;
  transition: 0.2s ease;
}

.choice-chip.is-active {
  border-color: #1d4ed8;
  background: linear-gradient(135deg, #eff6ff, #f0fdf4);
  color: #1d4ed8;
  box-shadow: 0 8px 20px rgba(29, 78, 216, 0.12);
}

.choice-chip--soft {
  background: #f8fbff;
}

.history-item {
  width: 100%;
  padding: 16px;
  border: 1px solid #d7e1eb;
  border-radius: 18px;
  background: #f9fbfd;
  text-align: left;
  cursor: pointer;
  transition: 0.2s ease;
}

.history-item.is-active {
  border-color: #1d4ed8;
  background: linear-gradient(135deg, #f4f7ff, #f4fcff);
  box-shadow: inset 0 0 0 1px rgba(29, 78, 216, 0.12);
}

.history-item__top,
.rank-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.result-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 20px;
}

.metric-strip,
.detail-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.metric-card,
.detail-panel,
.rank-panel,
.summary-banner {
  padding: 18px;
  border-radius: 20px;
  background: #f8fbff;
}

.metric-card strong,
.rank-item__content strong {
  display: block;
  margin-top: 10px;
  color: #14213d;
}

.metric-card strong {
  font-size: 24px;
}

.summary-banner {
  background: linear-gradient(135deg, #eef4ff, #f6fffa);
}

.rank-panel {
  border: 1px solid #e1eaf2;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 16px;
  background: #ffffff;
}

.rank-item__index {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 12px;
  background: linear-gradient(135deg, #dbeafe, #dcfce7);
  color: #1d4ed8;
  font-weight: 700;
}

.rank-item__content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 1;
  gap: 12px;
}

.rank-item__content span {
  color: #355070;
  font-weight: 700;
}

@media (max-width: 1280px) {
  .content-grid,
  .result-grid,
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .metric-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .toolbar-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .metric-strip,
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .rank-item__content {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
