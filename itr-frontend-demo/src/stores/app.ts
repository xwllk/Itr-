import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import { useRoute } from 'vue-router';

export const useAppStore = defineStore('app', () => {
  const collapsed = ref(false);

  const toggleCollapsed = () => {
    collapsed.value = !collapsed.value;
  };

  const useBreadcrumbTitle = () => {
    const route = useRoute();

    return computed(() => {
      return (route.meta.title as string) || 'ITR 机器人';
    });
  };

  return {
    collapsed,
    toggleCollapsed,
    useBreadcrumbTitle
  };
});
