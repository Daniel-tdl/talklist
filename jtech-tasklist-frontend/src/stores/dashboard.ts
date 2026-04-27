import { computed } from 'vue'
import { defineStore } from 'pinia'
import { useTaskStore } from '@/stores/task'
import { useTasklistStore } from '@/stores/tasklist'

export const useDashboardStore = defineStore('dashboard', () => {
  const taskStore = useTaskStore()
  const tasklistStore = useTasklistStore()

  const totalTasks = computed(() => taskStore.tasks.length)

  const completedTasks = computed(
    () => taskStore.tasks.filter((t) => t.completed).length,
  )

  const pendingTasks = computed(
    () => taskStore.tasks.filter((t) => !t.completed).length,
  )

  const completionRate = computed(() => {
    if (totalTasks.value === 0) return 0
    return (completedTasks.value / totalTasks.value) * 100
  })

  async function fetchMetrics() {
    await tasklistStore.fetchTasklists()
    const allTasks = await Promise.all(
      tasklistStore.tasklists.map((list) =>
        import('@/services/taskService').then((mod) =>
          mod.taskService.getByListId(list.id),
        ),
      ),
    )
    taskStore.tasks = allTasks.flat()
  }

  return {
    totalTasks,
    completedTasks,
    pendingTasks,
    completionRate,
    fetchMetrics,
  }
})
