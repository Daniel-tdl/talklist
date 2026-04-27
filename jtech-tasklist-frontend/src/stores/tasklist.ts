import { ref } from 'vue'
import { defineStore } from 'pinia'
import { tasklistService } from '@/services/tasklistService'
import type { Tasklist } from '@/types/tasklist'

export const useTasklistStore = defineStore(
  'tasklist',
  () => {
    const tasklists = ref<Tasklist[]>([])
    const selectedTasklistId = ref<string | null>(null)
    const loading = ref(false)

    async function fetchTasklists() {
      loading.value = true
      try {
        tasklists.value = await tasklistService.getAll()
      } finally {
        loading.value = false
      }
    }

    async function createTasklist(name: string) {
      loading.value = true
      try {
        const created = await tasklistService.create({ name })
        tasklists.value.push(created)
        return created
      } finally {
        loading.value = false
      }
    }

    async function updateTasklist(id: string, name: string) {
      loading.value = true
      try {
        const updated = await tasklistService.update(id, { name })
        const index = tasklists.value.findIndex((t) => t.id === id)
        if (index !== -1) {
          tasklists.value[index] = updated
        }
        return updated
      } finally {
        loading.value = false
      }
    }

    async function deleteTasklist(id: string) {
      loading.value = true
      try {
        await tasklistService.remove(id)
        tasklists.value = tasklists.value.filter((t) => t.id !== id)
        if (selectedTasklistId.value === id) {
          selectedTasklistId.value = null
        }
      } finally {
        loading.value = false
      }
    }

    function selectTasklist(id: string | null) {
      selectedTasklistId.value = id
    }

    return {
      tasklists,
      selectedTasklistId,
      loading,
      fetchTasklists,
      createTasklist,
      updateTasklist,
      deleteTasklist,
      selectTasklist,
    }
  },
  {
    persist: true,
  },
)
