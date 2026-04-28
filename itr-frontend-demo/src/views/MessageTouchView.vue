<script setup lang="ts">
import { computed, ref } from 'vue';

import StatusTag from '@/components/StatusTag.vue';
import { messageRecords } from '@/mock/data';
import { getTableColumnProps } from '@/utils/table';

const activeId = ref<number>(messageRecords[0].id);
const sendFilter = ref<'all' | 'sending' | 'success' | 'fail'>('all');

const filteredRecords = computed(() => {
  if (sendFilter.value === 'all') {
    return messageRecords;
  }
  return messageRecords.filter((item) => item.sendResult === sendFilter.value);
});

const activeRecord = computed(() => messageRecords.find((item) => item.id === activeId.value) ?? messageRecords[0]);
</script>

<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div>
        <h3>消息触达中心</h3>
        <p>统一承接工单生成、模板渲染、多渠道发送、催办升级和闭环通知。</p>
      </div>
      <div class="toolbar-card__actions">
        <a-segmented
          v-model:value="sendFilter"
          :options="[
            { label: '全部', value: 'all' },
            { label: '发送中', value: 'sending' },
            { label: '成功', value: 'success' },
            { label: '失败', value: 'fail' }
          ]"
        />
        <a-button>催办升级</a-button>
        <a-button type="primary">发送闭环通知</a-button>
      </div>
    </section>

    <section class="content-grid">
      <a-card title="消息记录" :bordered="false" class="glass-card">
        <a-table :data-source="filteredRecords" :pagination="false" row-key="id">
          <a-table-column v-bind="getTableColumnProps('text')" title="工单编码" key="ticketCode">
            <template #default="{ record }">
              <button class="link-button" type="button" @click="activeId = record.id">{{ record.ticketCode }}</button>
            </template>
          </a-table-column>
          <a-table-column v-bind="getTableColumnProps('text')" title="任务" data-index="taskName" key="taskName" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="渠道" data-index="channelType" key="channelType" />
          <a-table-column v-bind="getTableColumnProps('fixed')" title="发送结果" key="sendResult">
            <template #default="{ record }">
              <StatusTag :value="record.sendResult" type="send" />
            </template>
          </a-table-column>
        </a-table>
      </a-card>

      <a-card title="发送详情" :bordered="false" class="glass-card">
        <div class="detail-stack">
          <div class="detail-panel"><span>接收对象</span><strong>{{ activeRecord.receiverKey }}</strong></div>
          <div class="detail-panel"><span>内容摘要</span><p>{{ activeRecord.contentSummary }}</p></div>
          <div class="detail-panel"><span>重试次数</span><strong>{{ activeRecord.retryCount }}</strong></div>
          <div class="detail-panel"><span>工单状态</span><strong>{{ activeRecord.ticketStatus }}</strong></div>
        </div>
      </a-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.page-stack { display: flex; flex-direction: column; gap: 20px; }
.toolbar-card { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 24px; border-radius: 24px; background: linear-gradient(135deg, #eef9ff, #fff8ef); box-shadow: 0 18px 46px rgba(19, 42, 73, 0.08); }
.toolbar-card h3 { margin: 0 0 8px; }
.toolbar-card p, .detail-panel p { margin: 8px 0 0; color: #5e6f84; }
.toolbar-card__actions { display: flex; gap: 12px; flex-wrap: wrap; }
.content-grid { display: grid; grid-template-columns: minmax(0, 1.2fr) 360px; gap: 20px; }
.detail-stack { display: flex; flex-direction: column; gap: 12px; }
.detail-panel { padding: 16px; border-radius: 18px; background: #f8fbff; }
.detail-panel span { color: #617286; }
.link-button { padding: 0; border: 0; background: transparent; color: #1d4ed8; cursor: pointer; }
@media (max-width: 1080px) { .content-grid { grid-template-columns: 1fr; } }
</style>
