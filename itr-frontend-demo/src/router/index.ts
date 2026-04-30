import { createRouter, createWebHistory } from 'vue-router';

import AppLayout from '@/layouts/AppLayout.vue';
import DataSourceView from '@/views/DataSourceView.vue';
import DashboardView from '@/views/DashboardView.vue';
import DatasetView from '@/views/DatasetView.vue';
import ChannelView from '@/views/ChannelView.vue';
import TemplateView from '@/views/TemplateView.vue';
import TaskView from '@/views/TaskView.vue';
import TaskInstanceView from '@/views/TaskInstanceView.vue';
import MessagePushRecordView from '@/views/MessagePushRecordView.vue';
import DispatchView from '@/views/DispatchView.vue';
import DataMonitorView from '@/views/DataMonitorView.vue';
import AnomalyView from '@/views/AnomalyView.vue';
import MessageTouchView from '@/views/MessageTouchView.vue';
import InboxView from '@/views/InboxView.vue';
import ItrTaskMonitorView from '@/views/ItrTaskMonitorView.vue';
import MonitorAnalyticsView from '@/views/MonitorAnalyticsView.vue';
import ChatView from '@/views/ChatView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: AppLayout,
      redirect: '/itr-task-monitor',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: DashboardView,
          meta: {
            title: '运行总览'
          }
        },
        {
          path: 'data-sources',
          name: 'data-sources',
          component: DataSourceView,
          meta: {
            title: '数据源管理'
          }
        },
        {
          path: 'datasets',
          name: 'datasets',
          component: DatasetView,
          meta: {
            title: '数据集管理'
          }
        },
        {
          path: 'channels',
          name: 'channels',
          component: ChannelView,
          meta: {
            title: '推送渠道管理'
          }
        },
        {
          path: 'templates',
          name: 'templates',
          component: TemplateView,
          meta: {
            title: '内容模板库'
          }
        },
        {
          path: 'tasks',
          name: 'tasks',
          component: TaskView,
          meta: {
            title: '推送任务管理'
          }
        },
        {
          path: 'task-instances',
          name: 'task-instances',
          component: TaskInstanceView,
          meta: {
            title: '任务实例列表'
          }
        },
        {
          path: 'message-push-records',
          name: 'message-push-records',
          component: MessagePushRecordView,
          meta: {
            title: '消息推送记录'
          }
        },
        {
          path: 'dispatch',
          name: 'dispatch',
          component: DispatchView,
          meta: {
            title: '任务调度引擎'
          }
        },
        {
          path: 'data-monitor',
          name: 'data-monitor',
          component: DataMonitorView,
          meta: {
            title: '数据监控引擎'
          }
        },
        {
          path: 'anomalies',
          name: 'anomalies',
          component: AnomalyView,
          meta: {
            title: '异常检测引擎'
          }
        },
        {
          path: 'message-touch',
          name: 'message-touch',
          component: MessageTouchView,
          meta: {
            title: '消息触达中心'
          }
        },
        {
          path: 'inbox',
          name: 'inbox',
          component: InboxView,
          meta: {
            title: 'ITR消息中心'
          }
        },
        {
          path: 'itr-task-monitor',
          name: 'itr-task-monitor',
          component: ItrTaskMonitorView,
          meta: {
            title: 'ITR任务监控'
          }
        },
        {
          path: 'monitor-analytics',
          name: 'monitor-analytics',
          component: MonitorAnalyticsView,
          meta: {
            title: '任务监控分析'
          }
        },
        {
          path: 'chat',
          name: 'chat',
          component: ChatView,
          meta: {
            title: '智能问数'
          }
        }
      ]
    }
  ]
});

export default router;
