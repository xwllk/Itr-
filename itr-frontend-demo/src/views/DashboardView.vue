<script setup lang="ts">
import { dashboardMetrics, monitorResults, tasks, trendSeries } from '@/mock/data';
import StatCard from '@/components/StatCard.vue';
import StatusTag from '@/components/StatusTag.vue';
import TrendChart from '@/components/TrendChart.vue';

const hitTasks = monitorResults.filter((item) => item.monitorStatus === 'hit');
</script>

<template>
  <div class="page-stack">
    <section class="hero-banner">
      <div>
        <p class="hero-banner__eyebrow">ITR · Intelligent Task Response</p>
        <h2>把任务编排、数据监控、模板编排和闭环追踪放进同一个操作面。</h2>
        <p class="hero-banner__summary">
          当前演示页围绕需求规格与详细设计生成，适合继续接后端接口或扩展为正式控制台。
        </p>
      </div>
      <div class="hero-banner__meta">
        <span>今日任务调度 64 次</span>
        <span>异常升级 3 次</span>
        <span>闭环回检成功率 91.7%</span>
      </div>
    </section>

    <section class="metric-grid">
      <StatCard
        v-for="metric in dashboardMetrics"
        :key="metric.label"
        :label="metric.label"
        :value="metric.value"
        :trend="metric.trend"
        :status="metric.status"
      />
    </section>

    <section class="content-grid">
      <a-card title="运行趋势" :bordered="false" class="glass-card">
        <TrendChart :series="trendSeries" />
      </a-card>
      <a-card title="命中任务关注区" :bordered="false" class="glass-card">
        <div class="attention-list">
          <article v-for="item in hitTasks" :key="item.id" class="attention-item">
            <div class="attention-item__header">
              <strong>{{ item.taskName }}</strong>
              <StatusTag :value="item.monitorStatus" type="monitor" />
            </div>
            <p>{{ item.datasetName }} · {{ item.baselineSnapshot }}</p>
            <small>{{ item.monitorTime }} · 命中级别 {{ item.hitLevel }}</small>
          </article>
        </div>
      </a-card>
    </section>

    <section class="content-grid">
      <a-card title="任务发布节奏" :bordered="false" class="glass-card">
        <a-timeline>
          <a-timeline-item v-for="item in tasks" :key="item.id">
            <div class="timeline-card">
              <div class="timeline-card__top">
                <strong>{{ item.taskName }}</strong>
                <StatusTag :value="item.status" type="task" />
              </div>
              <p>{{ item.triggerSummary }}</p>
              <small>模板：{{ item.templateName }} ｜ SLA：{{ item.slaLevel }}</small>
            </div>
          </a-timeline-item>
        </a-timeline>
      </a-card>

      <a-card title="今日编排建议" :bordered="false" class="glass-card">
        <div class="suggestion-list">
          <article>
            <strong>DB 类型数据集应作为 SQL 预览前置校验</strong>
            <p>任务发布前建议确认 DB 数据集已填写 SQL 并完成样本预览，API/BI 数据集则校验直连来源可用性。</p>
          </article>
          <article>
            <strong>模板编辑器建议突出列表字段摘要</strong>
            <p>数据集统一输出列表结果后，模板侧更适合展示来源说明、样本字段和最近一次预览时间。</p>
          </article>
          <article>
            <strong>ML 监控失败需突出补跑入口</strong>
            <p>数据监控引擎只负责结果沉淀，补跑入口建议仍由任务调度侧承接。</p>
          </article>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero-banner {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 20px;
  padding: 28px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.18), transparent 28%),
    linear-gradient(135deg, #10233f, #0b6670 52%, #1f4fd1);
  color: #f8fbff;
}

.hero-banner__eyebrow {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  opacity: 0.7;
}

.hero-banner h2 {
  margin: 16px 0 12px;
  font-size: 30px;
  line-height: 1.3;
}

.hero-banner__summary {
  max-width: 680px;
  margin: 0;
  color: rgba(248, 251, 255, 0.8);
}

.hero-banner__meta {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 14px;
}

.hero-banner__meta span {
  padding: 16px 18px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.08);
}

.metric-grid,
.content-grid {
  display: grid;
  gap: 20px;
}

.metric-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.content-grid {
  grid-template-columns: minmax(0, 1.45fr) minmax(320px, 1fr);
}

.glass-card :deep(.ant-card-body) {
  padding: 18px 20px 20px;
}

.attention-list,
.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.attention-item,
.suggestion-list article,
.timeline-card {
  padding: 16px;
  border-radius: 18px;
  background: #f8fbff;
}

.attention-item__header,
.timeline-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.attention-item p,
.timeline-card p,
.suggestion-list p {
  margin: 10px 0 6px;
  color: #53657d;
}

.attention-item small,
.timeline-card small {
  color: #8091a7;
}

@media (max-width: 1200px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .content-grid,
  .hero-banner {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .metric-grid {
    grid-template-columns: 1fr;
  }

  .hero-banner {
    padding: 20px;
  }

  .hero-banner h2 {
    font-size: 24px;
  }
}
</style>
