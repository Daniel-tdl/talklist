<template>
  <v-card v-if="editing" variant="outlined" class="mb-2 pa-3">
    <TaskForm
      :initial-title="task.title"
      :initial-description="task.description ?? ''"
      :existing-titles="existingTitles"
      @save="onEditSave"
      @cancel="editing = false"
    />
  </v-card>

  <v-card v-else variant="outlined" class="mb-2">
    <v-card-text class="d-flex align-center pa-3">
      <v-checkbox
        :model-value="task.completed"
        hide-details
        density="compact"
        class="flex-grow-0 mr-2"
        @update:model-value="onToggle"
      />
      <div class="flex-grow-1">
        <div
          class="text-body-1"
          :class="{ 'text-decoration-line-through text-medium-emphasis': task.completed }"
        >
          {{ task.title }}
        </div>
        <div v-if="task.description" class="text-body-2 text-medium-emphasis">
          {{ task.description }}
        </div>
      </div>
      <v-btn icon size="small" variant="text" @click="editing = true">
        <v-icon size="small">mdi-pencil</v-icon>
      </v-btn>
      <v-btn icon size="small" variant="text" color="error" @click="confirmDelete = true">
        <v-icon size="small">mdi-delete</v-icon>
      </v-btn>
    </v-card-text>
  </v-card>

  <v-dialog v-model="confirmDelete" max-width="400">
    <v-card>
      <v-card-title>Excluir tarefa</v-card-title>
      <v-card-text>
        Tem certeza que deseja excluir "{{ task.title }}"?
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" @click="confirmDelete = false">Cancelar</v-btn>
        <v-btn color="error" variant="flat" @click="onDelete">Excluir</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useTaskStore } from '@/stores/task'
import type { Task } from '@/types/task'
import TaskForm from '@/components/TaskForm.vue'

const props = defineProps<{
  task: Task
  existingTitles: string[]
}>()

const taskStore = useTaskStore()

const editing = ref(false)
const confirmDelete = ref(false)

async function onToggle() {
  await taskStore.toggleComplete(props.task.id)
}

async function onEditSave(title: string, description: string) {
  await taskStore.updateTask(props.task.id, {
    title,
    description: description || undefined,
    completed: props.task.completed,
    tasklistId: props.task.tasklistId,
  })
  editing.value = false
}

async function onDelete() {
  await taskStore.deleteTask(props.task.id)
  confirmDelete.value = false
}
</script>
