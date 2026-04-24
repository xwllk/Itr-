<script setup lang="ts">
import * as echarts from 'echarts';
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue';

import type { ChatSessionItem } from '@/types';

const props = defineProps<{
  title: string;
  subtitle: string;
  chartType: ChatSessionItem['chartType'];
  chartData: ChatSessionItem['chartData'];
}>();

const chartRef = ref<HTMLDivElement | null>(null);
let instance: echarts.ECharts | null = null;

const option = computed(() => {
  const labels = props.chartData.map((item) => item[0]);
  const values = props.chartData.map((item) => item[1]);
  const palette = ['#1d4ed8', '#0f766e', '#f97316', '#7c3aed', '#0891b2', '#e11d48'];

  if (props.chartType === 'pie') {
    return {
      color: palette,
      tooltip: {
        trigger: 'item'
      },
      legend: {
        bottom: 0,
        icon: 'circle',
        textStyle: {
          color: '#54657b'
        }
      },
      series: [
        {
          type: 'pie',
          radius: ['48%', '74%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          itemStyle: {
            borderColor: '#ffffff',
            borderWidth: 4
          },
          label: {
            color: '#304256',
            formatter: '{b}\n{d}%'
          },
          data: props.chartData.map(([name, value]) => ({
            name,
            value
          }))
        }
      ]
    };
  }

  return {
    color: palette,
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: 18,
      right: 18,
      top: 46,
      bottom: 22,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: labels,
      boundaryGap: props.chartType === 'bar',
      axisTick: {
        show: false
      },
      axisLine: {
        lineStyle: {
          color: '#d6e0ea'
        }
      },
      axisLabel: {
        color: '#607286'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#edf2f7'
        }
      },
      axisLabel: {
        color: '#607286'
      }
    },
    series: [
      props.chartType === 'line'
        ? {
            name: props.title,
            type: 'line',
            data: values,
            smooth: true,
            symbol: 'circle',
            symbolSize: 10,
            lineStyle: {
              width: 4,
              color: '#1d4ed8'
            },
            itemStyle: {
              color: '#1d4ed8',
              borderColor: '#ffffff',
              borderWidth: 2
            },
            areaStyle: {
              color: 'rgba(29, 78, 216, 0.12)'
            }
          }
        : {
            name: props.title,
            type: 'bar',
            data: values,
            barMaxWidth: 36,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#38bdf8' },
                { offset: 1, color: '#1d4ed8' }
              ]),
              borderRadius: [12, 12, 4, 4]
            }
          }
    ]
  };
});

const renderChart = () => {
  if (!chartRef.value || props.chartData.length === 0) {
    return;
  }

  if (!instance) {
    instance = echarts.init(chartRef.value);
  }

  instance.setOption(option.value, true);
  instance.resize();
};

const resizeChart = () => {
  instance?.resize();
};

onMounted(() => {
  renderChart();
  window.addEventListener('resize', resizeChart);
});

watch(
  () => [props.chartType, props.chartData],
  () => renderChart(),
  { deep: true }
);

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart);
  instance?.dispose();
});
</script>

<template>
  <section class="query-chart">
    <header class="query-chart__header">
      <div>
        <h4>{{ title }}</h4>
        <p>{{ subtitle }}</p>
      </div>
    </header>
    <div ref="chartRef" class="query-chart__canvas" />
  </section>
</template>

<style scoped lang="scss">
.query-chart {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.query-chart__header h4 {
  margin: 0;
  color: #14213d;
  font-size: 18px;
}

.query-chart__header p {
  margin: 6px 0 0;
  color: #607286;
}

.query-chart__canvas {
  width: 100%;
  height: 360px;
}

@media (max-width: 768px) {
  .query-chart__canvas {
    height: 300px;
  }
}
</style>
