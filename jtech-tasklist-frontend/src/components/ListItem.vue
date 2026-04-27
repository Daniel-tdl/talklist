<template>
  <div v-if="editing">
    <ListForm
      :initial-name="tasklist.name"
      @save="onRename"
      @cancel="editing = false"
    />
  </div>
  <v-list-item
    v-else
    :active="isSelected"
    color="primary"
    @click="navigateToList"
  >
    <v-list-item-title>{{ tasklist.name }}</v-list-item-title>

    <template #append>
      <v-btn icon size="x-small" variant="text" @click.stop="editing = true">
        <v-icon size="small">mdi-pencil</v-icon>
      </v-btn>
      <v-btn icon size="x-small" variant="text" color="error" @click.stop="confirmDelete = true">
        <v-icon size="small">mdi-delete</v-icon>
      </v-btn>
    </template>
  </v-list-item>

  <v-dialog v-model="confirmDelete" max-width="400">
    <v-card>
      <v-card-title>Excluir lista</v-card-title>
      <v-card-text>
        Tem certeza que deseja excluir "{{ tasklist.name }}"? Todas as tarefas associadas serão removidas.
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
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useTasklistStore } from '@/stores/tasklist'
import type { Tasklist } from '@/types/tasklist'
import ListForm from '@/components/ListForm.vue'

const props = defineProps<{
  tasklist: Tasklist
}>()

const router = useRouter()
const tasklistStore = useTasklistStore()

const editing = ref(false)
const confirmDelete = ref(false)

const isSelected = computed(() => tasklistStore.selectedTasklistId === props.tasklist.id)

function navigateToList() {
  tasklistStore.selectTasklist(props.tasklist.id)
  router.push(`/lists/${props.tasklist.id}`)
}

async function onRename(name: string) {
  await tasklistStore.updateTasklist(props.tasklist.id, name)
  editing.value = false
}

async function onDelete() {
  await tasklistStore.deleteTasklist(props.tasklist.id)
  confirmDelete.value = false
}
</script>
