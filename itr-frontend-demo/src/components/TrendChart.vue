<script setup lang="ts">
import * as echarts from 'echarts';
import { onBeforeUnmount, onMounted, ref, watch } from 'vue';

const props = defineProps<{
  series: Array<[string, number, number, number]>;
}>();

const chartRef = ref<HTMLDivElement | null>(null);
let instance: echarts.ECharts | null = null;

const renderChart = () => {
  if (!chartRef.value) {
    return;
  }

  if (!instance) {
    instance = echarts.init(chartRef.value);
  }

  instance.setOption({
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      top: 0,
      textStyle: {
        color: '#4f5d75'
      }
    },
    grid: {
      left: 36,
      right: 16,
      top: 42,
      bottom: 28
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.series.map((item) => item[0]),
      axisLine: {
        lineStyle: {
          color: '#c3cedf'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#ebeff5'
        }
      }
    },
    series: [
      {
        name: '消息成功率',
        type: 'line',
        smooth: true,
        data: props.series.map((item) => item[1]),
        lineStyle: { color: '#0f766e', width: 3 },
        areaStyle: {
          color: 'rgba(15, 118, 110, 0.08)'
        }
      },
      {
        name: '异常命中',
        type: 'line',
        smooth: true,
        data: props.series.map((item) => item[2]),
        lineStyle: { color: '#d97706', width: 3 }
      },
      {
        name: '闭环完成',
        type: 'bar',
        barMaxWidth: 24,
        data: props.series.map((item) => item[3]),
        itemStyle: {
          color: '#1d4ed8',
          borderRadius: [8, 8, 0, 0]
        }
      }
    ]
  });
};

onMounted(() => {
  renderChart();
  window.addEventListener('resize', renderChart);
});

watch(
  () => props.series,
  () => renderChart(),
  { deep: true }
);

onBeforeUnmount(() => {
  window.removeEventListener('resize', renderChart);
  instance?.dispose();
});
</script>

<template>
  <div ref="chartRef" class="trend-chart" />
</template>

<style scoped lang="scss">
.trend-chart {
  width: 100%;
  height: 320px;
}
</style>
