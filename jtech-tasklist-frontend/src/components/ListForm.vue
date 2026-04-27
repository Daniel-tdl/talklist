<template>
  <v-form ref="formRef" @submit.prevent="onSave" class="d-flex align-center ga-2">
    <v-text-field
      v-model="name"
      :rules="nameRules"
      density="compact"
      variant="outlined"
      hide-details="auto"
      placeholder="Nome da lista"
      autofocus
      @keydown.esc="emit('cancel')"
    />
    <v-btn icon size="small" color="primary" type="submit">
      <v-icon>mdi-check</v-icon>
    </v-btn>
    <v-btn icon size="small" @click="emit('cancel')">
      <v-icon>mdi-close</v-icon>
    </v-btn>
  </v-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
  initialName?: string
}>()

const emit = defineEmits<{
  save: [name: string]
  cancel: []
}>()

const formRef = ref()
const name = ref(props.initialName ?? '')

const nameRules = [
  (v: string) => !!v.trim() || 'Nome é obrigatório',
  (v: string) => v.length <= 100 || 'Máximo de 100 caracteres',
]

async function onSave() {
  const { valid } = await formRef.value.validate()
  if (valid) {
    emit('save', name.value.trim())
  }
}
</script>
