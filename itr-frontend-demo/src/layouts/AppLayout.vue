<script setup lang="ts">
import {
  AlertOutlined,
  ApiOutlined,
  AppstoreOutlined,
  BarChartOutlined,
  BellOutlined,
  CommentOutlined,
  ControlOutlined,
  DashboardOutlined,
  DatabaseOutlined,
  DeploymentUnitOutlined,
  InboxOutlined,
  MailOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  MonitorOutlined,
  NotificationOutlined,
  ThunderboltOutlined
} from '@ant-design/icons-vue';
import { computed, h } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAppStore } from '@/stores/app';

const appStore = useAppStore();
const route = useRoute();
const router = useRouter();
const pageTitle = appStore.useBreadcrumbTitle();

const menuGroups = [
  // {
  //   key: 'overview',
  //   label: '总览',
  //   items: [{ key: '/dashboard', icon: DashboardOutlined, label: '运行总览' }]
  // },
  {
    key: 'config',
    label: '基础配置中心',
    items: [
      { key: '/data-sources', icon: ApiOutlined, label: '数据源管理' },
      { key: '/datasets', icon: DatabaseOutlined, label: '数据集管理' },
      { key: '/channels', icon: AppstoreOutlined, label: '推送渠道管理' }
    ]
  },{
    key: 'config',
    label: '模版任务管理',
    items: [
      { key: '/templates', icon: NotificationOutlined, label: '内容模板库' },
      { key: '/tasks', icon: DeploymentUnitOutlined, label: '推送任务管理' },
      { key: '/task-instances', icon: ControlOutlined, label: '任务实例列表' },
      { key: '/message-push-records', icon: ThunderboltOutlined, label: '消息推送记录' }
    ]
  },
  // {
  //   key: 'execution',
  //   label: '执行中心',
  //   items: [
  //     { key: '/dispatch', icon: ControlOutlined, label: '任务调度引擎' },
  //     { key: '/data-monitor', icon: MonitorOutlined, label: '数据监控引擎' },
  //     { key: '/anomalies', icon: AlertOutlined, label: '异常检测引擎' },
  //     { key: '/message-touch', icon: MailOutlined, label: '消息触达中心' },
  //     { key: '/inbox', icon: InboxOutlined, label: 'ITR消息中心' }
  //   ]
  // },
  {
    key: 'analysis',
    label: '任务监控与分析',
    items: [
      { key: '/monitor-analytics', icon: BarChartOutlined, label: '任务监控分析' },
      { key: '/itr-task-monitor', icon: MonitorOutlined, label: 'ITR任务监控' },
      { key: '/chat', icon: CommentOutlined, label: '智能问数' }
    ]
  }
];

const selectedKeys = computed(() => [route.path]);
const menuItems = computed(() =>
  menuGroups.map((group) => ({
    type: 'group' as const,
    key: group.key,
    label: group.label,
    children: group.items.map((item) => ({
      key: item.key,
      icon: h(item.icon),
      label: item.label
    }))
  }))
);

const navigate = ({ key }: { key: string }) => {
  void router.push(key);
};
</script>

<template>
  <a-layout class="app-shell">
    <a-layout-sider class="app-sider" :collapsed="appStore.collapsed" :trigger="null" collapsible width="252">
      <div class="brand-panel">
        <div class="brand-panel__badge">ITR</div>
        <div v-if="!appStore.collapsed" class="brand-panel__content">
          <strong>机器人控制台</strong>
          <span>任务编排与数据监控</span>
        </div>
      </div>
      <a-menu theme="light" mode="inline" :selected-keys="selectedKeys" :items="menuItems" @click="navigate" />
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="app-header">
        <div class="header-main">
          <button class="ghost-button" type="button" @click="appStore.toggleCollapsed">
            <component :is="appStore.collapsed ? MenuUnfoldOutlined : MenuFoldOutlined" />
          </button>
          <div>
            <!-- <div class="page-eyebrow">ITR 机器人服务</div> -->
            <h1>{{ pageTitle }}</h1>
          </div>
        </div>
        <div class="header-side">
          <a-badge :count="12" size="small">
            <button class="ghost-button" type="button">
              <BellOutlined />
            </button>
          </a-badge>
          <!-- <div class="operator-panel">
            <div class="operator-panel__avatar">C</div>
            <div>
              <strong>Codex</strong>
              <span>产品配置管理员</span>
            </div>
          </div> -->
        </div>
      </a-layout-header>
      <a-layout-content class="app-content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<style scoped lang="scss">
.app-shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(23, 107, 248, 0.09), transparent 26%),
    radial-gradient(circle at right top, rgba(77, 192, 244, 0.12), transparent 20%),
    linear-gradient(180deg, #f8faff 0%, #eef0fa 100%);
}

.app-sider {
  overflow: hidden;
  background: linear-gradient(180deg, #fdfefe 0%, #f6f8fe 100%);
  border-right: 1px solid #dbe3ef;
  box-shadow: 4px 0 20px rgba(19, 42, 73, 0.04);
}

.brand-panel {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 18px;
  border-bottom: 1px solid rgba(219, 223, 241, 0.9);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(245, 248, 255, 0.96));
}

.brand-panel__badge {
  display: grid;
  width: 46px;
  height: 46px;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #408cff, #176bf8 68%, #064bd1 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 800;
  box-shadow: 0 10px 22px rgba(23, 107, 248, 0.22);
}

.brand-panel__content {
  display: flex;
  flex-direction: column;
  color: #1a1a38;
}

.brand-panel__content span {
  margin-top: 4px;
  color: #6a6a9f;
  font-size: 12px;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 86px;
  padding: 0 28px;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(18px);
  border-bottom: 1px solid #dbe3ef;
}

.header-main,
.header-side,
.operator-panel {
  display: flex;
  align-items: center;
}

.header-main {
  gap: 16px;
}

.header-side {
  gap: 18px;
}

.page-eyebrow {
  color: #6a6a9f;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

h1 {
  margin: 4px 0 0;
  color: #1a1a38;
  font-size: 28px;
}

.ghost-button {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border: 0;
  border-radius: 12px;
  background: #eef4ff;
  color: #176bf8;
  font-size: 18px;
  cursor: pointer;
  transition:
    background-color 0.2s ease,
    color 0.2s ease,
    transform 0.2s ease;
}

.ghost-button:hover {
  background: #dfeaff;
  color: #064bd1;
  transform: translateY(-1px);
}

.operator-panel {
  gap: 12px;
  min-width: 176px;
  padding: 9px 12px;
  border-radius: 16px;
  background: #fff;
}

.operator-panel__avatar {
  display: grid;
  width: 38px;
  height: 38px;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #183153, #0c8fb5);
  color: #fff;
  font-weight: 700;
}

.operator-panel span {
  display: block;
  color: #718198;
  font-size: 12px;
}

.app-content {
  padding: 24px 28px 28px;
}

.app-sider :deep(.ant-layout-sider-children) {
  display: flex;
  flex-direction: column;
}

.app-sider :deep(.ant-menu) {
  flex: 1;
  padding: 14px 10px 18px;
  background: transparent;
  color: #6a6a9f;
  border-inline-end: 0 !important;
}

.app-sider :deep(.ant-menu-item-group-title) {
  padding: 8px 14px 10px !important;
  color: #9797b5 !important;
  font-size: 12px;
}

.app-sider :deep(.ant-menu-item) {
  height: 44px;
  margin: 4px 0 !important;
  border-radius: 10px;
  color: #6a6a9f !important;
}

.app-sider :deep(.ant-menu-item .ant-menu-title-content) {
  font-weight: 500;
}

.app-sider :deep(.ant-menu-item .anticon) {
  color: #8da2c0;
}

.app-sider :deep(.ant-menu-item:hover) {
  background: #f1f5ff !important;
  color: #176bf8 !important;
}

.app-sider :deep(.ant-menu-item:hover .anticon) {
  color: #176bf8 !important;
}

.app-sider :deep(.ant-menu-item-selected) {
  background: linear-gradient(90deg, rgba(23, 107, 248, 0.14), rgba(64, 140, 255, 0.06)) !important;
  color: #176bf8 !important;
  box-shadow: inset 3px 0 0 #176bf8;
}

.app-sider :deep(.ant-menu-item-selected .anticon),
.app-sider :deep(.ant-menu-item-selected .ant-menu-title-content) {
  color: #176bf8 !important;
}

@media (max-width: 960px) {
  .app-header {
    height: auto;
    padding: 18px;
  }

  .header-side {
    display: none;
  }

  .app-content {
    padding: 16px;
  }
}
</style>
