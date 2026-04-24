<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  value: string | number;
  type:
    | 'dataset'
    | 'template'
    | 'task'
    | 'monitor'
    | 'source'
    | 'channel'
    | 'dispatch'
    | 'detect'
    | 'send'
    | 'read'
    | 'todo'
    | 'query';
}>();

const config = computed(() => {
  const maps: Record<string, Record<string, { color: string; text: string }>> = {
    dataset: {
      0: { color: 'default', text: '草稿' },
      1: { color: 'success', text: '启用' },
      2: { color: 'warning', text: '停用' },
      3: { color: 'error', text: '删除' }
    },
    template: {
      0: { color: 'default', text: '草稿' },
      1: { color: 'success', text: '已启用' },
      2: { color: 'warning', text: '已停用' },
      3: { color: 'error', text: '已删除' }
    },
    task: {
      0: { color: 'default', text: '草稿' },
      1: { color: 'processing', text: '待启用' },
      2: { color: 'success', text: '运行中' },
      3: { color: 'warning', text: '已停用' },
      4: { color: 'error', text: '异常' }
    },
    monitor: {
      not_hit: { color: 'default', text: '未命中' },
      hit: { color: 'error', text: '已命中' },
      fail: { color: 'warning', text: '执行失败' }
    },
    source: {
      0: { color: 'default', text: '未校验' },
      1: { color: 'success', text: '可用' },
      2: { color: 'error', text: '不可用' }
    },
    channel: {
      0: { color: 'default', text: '草稿' },
      1: { color: 'success', text: '启用' },
      2: { color: 'warning', text: '停用' }
    },
    dispatch: {
      0: { color: 'default', text: '待调度' },
      1: { color: 'processing', text: '执行中' },
      2: { color: 'success', text: '执行完成' },
      3: { color: 'error', text: '执行失败' }
    },
    detect: {
      0: { color: 'default', text: '待检测' },
      1: { color: 'default', text: '未命中' },
      2: { color: 'error', text: '已命中' }
    },
    send: {
      sending: { color: 'processing', text: '发送中' },
      success: { color: 'success', text: '发送成功' },
      fail: { color: 'error', text: '发送失败' }
    },
    read: {
      unread: { color: 'warning', text: '未读' },
      read: { color: 'success', text: '已读' }
    },
    todo: {
      0: { color: 'default', text: '未创建' },
      1: { color: 'processing', text: '已创建' },
      2: { color: 'success', text: '已完成' }
    },
    query: {
      0: { color: 'default', text: '待解析' },
      1: { color: 'processing', text: '查询中' },
      2: { color: 'success', text: '已返回' },
      3: { color: 'error', text: '执行失败' }
    }
  };

  return maps[props.type]?.[String(props.value)] ?? { color: 'default', text: String(props.value) };
});
</script>

<template>
  <a-tag :color="config.color">{{ config.text }}</a-tag>
</template>
