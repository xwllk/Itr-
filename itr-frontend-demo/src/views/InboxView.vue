<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { inboxMessages } from '@/mock/data';

const activeId = ref<number>(inboxMessages[0].id);
const readFilter = ref<'all' | 'unread' | 'read'>('all');

const messages = ref(
  inboxMessages.map((item) => ({
    ...item
  }))
);

const filteredMessages = computed(() => {
  if (readFilter.value === 'all') {
    return messages.value;
  }
  return messages.value.filter((item) => item.readStatus === readFilter.value);
});

const activeMessage = computed(() => messages.value.find((item) => item.id === activeId.value) ?? messages.value[0]);

const markRead = () => {
  const target = messages.value.find((item) => item.id === activeId.value);
  if (target && target.readStatus === 'unread') {
    target.readStatus = 'read';
    target.readTime = '2026-04-23 10:36';
  }
};
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>ITR 消息中心</h3>
        <p>为用户提供消息列表、详情、待办映射和业务处置跳转入口。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-segmented
          v-model:value="readFilter"
          :options="[
            { label: '全部', value: 'all' },
            { label: '未读', value: 'unread' },
            { label: '已读', value: 'read' }
          ]"
        />
        <a-button type="primary" @click="markRead">标记已读</a-button>
      </div>
    </section>

    <section class="content-grid">
      <a-card title="消息列表" :bordered="false" class="glass-card">
        <div class="list-stack">
          <button
            v-for="item in filteredMessages"
            :key="item.id"
            type="button"
            class="message-item"
            :class="{ 'is-active': item.id === activeId }"
            @click="activeId = item.id"
          >
            <div class="message-item__top">
              <strong>{{ item.title }}</strong>
              <StatusTag :value="item.readStatus" type="read" />
            </div>
            <p>{{ item.summary }}</p>
            <small>{{ item.readTime || '未读，首次打开后写入已读时间' }}</small>
          </button>
        </div>
      </a-card>

      <a-card title="消息详情" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel"><span>摘要</span><p>{{ activeMessage.summary }}</p></div>
          <div class="detail-panel"><span>待办状态</span><StatusTag :value="activeMessage.todoStatus" type="todo" /></div>
          <div class="detail-panel"><span>门户待办</span><strong>{{ activeMessage.portalTodoId || '非闭环类消息，无待办映射' }}</strong></div>
          <div class="detail-panel"><span>处置链接</span><p>{{ activeMessage.actionUrl }}</p></div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #f3f8ff, #fdfbf2); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .message-item p, .detail-panel p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; gap: 12px; flex-wrap: wrap; }
.content-grid { display: grid; grid-template-columns: 360px minmax(0, 1fr); gap: 20px; }
.list-stack, .detail-stack { display: flex; flex-direction: column; gap: 12px; }
.message-item { width: 100%; padding: 16px; border: 1px solid #d7e1eb; border-radius: 18px; background: #f9fbfd; text-align: left; cursor: pointer; }
.message-item.is-active { border-color: #1d4ed8; background: linear-gradient(135deg, #f4f7ff, #f4fcff); }
.message-item__top { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.detail-panel { padding: 16px; border-radius: 18px; background: #f8fbff; }
.detail-panel span { color: #617286; display: block; margin-bottom: 8px; }
@media (max-width: 1080px) { .content-grid { grid-template-columns: 1fr; } }
</style>
