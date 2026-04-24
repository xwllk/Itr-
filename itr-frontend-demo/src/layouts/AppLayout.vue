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
  NotificationOutlined
} from '@ant-design/icons-vue';
import { computed, h } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAppStore } from '@/stores/app';

const appStore = useAppStore();
const route = useRoute();
const router = useRouter();
const pageTitle = appStore.useBreadcrumbTitle();

const menuGroups = [
  {
    key: 'overview',
    label: '总览',
    items: [{ key: '/dashboard', icon: DashboardOutlined, label: '运行总览' }]
  },
  {
    key: 'config',
    label: '配置中心',
    items: [
      { key: '/data-sources', icon: ApiOutlined, label: '数据源管理' },
      { key: '/datasets', icon: DatabaseOutlined, label: '数据集管理' },
      { key: '/channels', icon: AppstoreOutlined, label: '推送渠道管理' },
      { key: '/templates', icon: NotificationOutlined, label: '内容模板库' },
      { key: '/tasks', icon: DeploymentUnitOutlined, label: '推送任务管理' }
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
    label: '运营分析',
    items: [
      { key: '/monitor-analytics', icon: BarChartOutlined, label: '任务监控分析' },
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
    <a-layout-sider
      class="app-sider"
      :collapsed="appStore.collapsed"
      :trigger="null"
      collapsible
      width="252"
    >
      <div class="brand-panel">
        <div class="brand-panel__badge">ITR</div>
        <div v-if="!appStore.collapsed" class="brand-panel__content">
          <strong>机器人控制台</strong>
          <span>任务编排与数据监控</span>
        </div>
      </div>
      <a-menu
        theme="dark"
        mode="inline"
        :selected-keys="selectedKeys"
        :items="menuItems"
        @click="navigate"
      />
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
    radial-gradient(circle at top left, rgba(18, 151, 147, 0.12), transparent 28%),
    radial-gradient(circle at right center, rgba(23, 92, 230, 0.1), transparent 22%),
    #f4f7fb;
}

.app-sider {
  overflow: hidden;
  background: linear-gradient(180deg, #071426 0%, #0c2239 58%, #102f4c 100%);
}

.brand-panel {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 18px;
}

.brand-panel__badge {
  display: grid;
  width: 46px;
  height: 46px;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #20c997, #0ea5e9);
  color: #052338;
  font-size: 16px;
  font-weight: 800;
}

.brand-panel__content {
  display: flex;
  flex-direction: column;
  color: #f8fbff;
}

.brand-panel__content span {
  margin-top: 4px;
  color: rgba(248, 251, 255, 0.62);
  font-size: 12px;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 86px;
  padding: 0 28px;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(209, 220, 232, 0.8);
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
  color: #5f6b7c;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

h1 {
  margin: 4px 0 0;
  color: #14213d;
  font-size: 28px;
}

.ghost-button {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border: 0;
  border-radius: 14px;
  background: rgba(221, 232, 245, 0.72);
  color: #12314d;
  font-size: 18px;
  cursor: pointer;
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
