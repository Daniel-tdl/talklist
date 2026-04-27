<template>
  <v-navigation-drawer :model-value="modelValue" @update:model-value="emit('update:modelValue', $event)">
    <v-list density="compact" nav>
      <v-list-item
        prepend-icon="mdi-view-dashboard"
        title="Dashboard"
        to="/"
        color="primary"
      />

      <v-divider class="my-2" />

      <v-list-subheader>Listas</v-list-subheader>

      <v-btn
        v-if="!creatingList"
        block
        variant="tonal"
        color="primary"
        prepend-icon="mdi-plus"
        class="mb-2"
        @click="creatingList = true"
      >
        Nova Lista
      </v-btn>

      <div v-if="creatingList" class="px-2 mb-2">
        <ListForm @save="onCreateList" @cancel="creatingList = false" />
      </div>

      <ListItem
        v-for="list in tasklistStore.tasklists"
        :key="list.id"
        :tasklist="list"
      />
    </v-list>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useTasklistStore } from '@/stores/tasklist'
import ListItem from '@/components/ListItem.vue'
import ListForm from '@/components/ListForm.vue'

defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const tasklistStore = useTasklistStore()
const creatingList = ref(false)

async function onCreateList(name: string) {
  await tasklistStore.createTasklist(name)
  creatingList.value = false
}
</script>
