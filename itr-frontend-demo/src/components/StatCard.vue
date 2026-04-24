<script setup lang="ts">
defineProps<{
  label: string;
  value: string;
  trend: string;
  status: 'up' | 'down' | 'steady';
}>();

const trendClass = {
  up: 'is-up',
  down: 'is-down',
  steady: 'is-steady'
};
</script>

<template>
  <section class="stat-card">
    <div class="stat-card__label">{{ label }}</div>
    <div class="stat-card__value">{{ value }}</div>
    <div class="stat-card__trend" :class="trendClass[status]">{{ trend }}</div>
  </section>
</template>

<style scoped lang="scss">
.stat-card {
  padding: 22px;
  border-radius: 20px;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.18), transparent 36%),
    linear-gradient(135deg, rgba(17, 38, 74, 0.95), rgba(9, 93, 123, 0.9));
  color: #fff;
  box-shadow: 0 16px 40px rgba(11, 29, 58, 0.18);
}

.stat-card__label {
  font-size: 13px;
  opacity: 0.78;
}

.stat-card__value {
  margin-top: 14px;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.stat-card__trend {
  margin-top: 10px;
  font-size: 13px;
}

.is-up {
  color: #8ff7b7;
}

.is-down {
  color: #ffd48f;
}

.is-steady {
  color: #d8e7ff;
}
</style>
