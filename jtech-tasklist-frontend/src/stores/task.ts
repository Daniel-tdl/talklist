import { ref } from 'vue'
import { defineStore } from 'pinia'
import { taskService } from '@/services/taskService'
import type { Task, TaskRequest } from '@/types/task'

export const useTaskStore = defineStore(
  'task',
  () => {
    const tasks = ref<Task[]>([])
    const loading = ref(false)

    async function fetchTasks(listId: string) {
      loading.value = true
      try {
        tasks.value = await taskService.getByListId(listId)
      } finally {
        loading.value = false
      }
    }

    async function createTask(data: TaskRequest) {
      loading.value = true
      try {
        const created = await taskService.create(data)
        tasks.value.push(created)
        return created
      } finally {
        loading.value = false
      }
    }

    async function updateTask(id: string, data: TaskRequest) {
      loading.value = true
      try {
        const updated = await taskService.update(id, data)
        const index = tasks.value.findIndex((t) => t.id === id)
        if (index !== -1) {
          tasks.value[index] = updated
        }
        return updated
      } finally {
        loading.value = false
      }
    }

    async function deleteTask(id: string) {
      loading.value = true
      try {
        await taskService.remove(id)
        tasks.value = tasks.value.filter((t) => t.id !== id)
      } finally {
        loading.value = false
      }
    }

    async function toggleComplete(id: string) {
      const task = tasks.value.find((t) => t.id === id)
      if (!task) return
      const data: TaskRequest = {
        title: task.title,
        description: task.description ?? undefined,
        completed: !task.completed,
        tasklistId: task.tasklistId,
      }
      return await updateTask(id, data)
    }

    return {
      tasks,
      loading,
      fetchTasks,
      createTask,
      updateTask,
      deleteTask,
      toggleComplete,
    }
  },
  {
    persist: true,
  },
)
