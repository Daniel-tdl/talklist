<template>
  <v-container>
    <div class="d-flex align-center mb-4">
      <h1 class="text-h4">{{ listName }}</h1>
      <v-spacer />
      <v-btn color="primary" variant="flat" prepend-icon="mdi-plus" @click="showForm = true">
        Nova Tarefa
      </v-btn>
    </div>

    <v-card v-if="showForm" variant="outlined" class="mb-4 pa-3">
      <TaskForm
        :existing-titles="existingTitles"
        @save="onCreateTask"
        @cancel="showForm = false"
      />
    </v-card>

    <v-alert
      v-if="!taskStore.loading && taskStore.tasks.length === 0 && !showForm"
      type="info"
      variant="tonal"
    >
      Nenhuma tarefa nesta lista. Clique em "Nova Tarefa" para adicionar.
    </v-alert>

    <div v-if="taskStore.loading" class="d-flex justify-center py-6">
      <v-progress-circular indeterminate color="primary" />
    </div>

    <div v-else>
      <TaskItem
        v-for="task in taskStore.tasks"
        :key="task.id"
        :task="task"
        :existing-titles="existingTitles"
      />
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useTaskStore } from '@/stores/task'
import { useTasklistStore } from '@/stores/tasklist'
import TaskForm from '@/components/TaskForm.vue'
import TaskItem from '@/components/TaskItem.vue'

const route = useRoute()
const taskStore = useTaskStore()
const tasklistStore = useTasklistStore()

const showForm = ref(false)

const listId = computed(() => route.params.id as string)

const listName = computed(() => {
  const list = tasklistStore.tasklists.find((l) => l.id === listId.value)
  return list?.name ?? 'Lista'
})

const existingTitles = computed(() => taskStore.tasks.map((t) => t.title))

async function loadTasks() {
  if (listId.value) {
    tasklistStore.selectTasklist(listId.value)
    await taskStore.fetchTasks(listId.value)
  }
}

async function onCreateTask(title: string, description: string) {
  await taskStore.createTask({
    title,
    description: description || undefined,
    tasklistId: listId.value,
  })
  showForm.value = false
}

watch(listId, () => {
  loadTasks()
})

onMounted(() => {
  loadTasks()
})
</script>
