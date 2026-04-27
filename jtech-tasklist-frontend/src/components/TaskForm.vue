<template>
  <v-form ref="formRef" @submit.prevent="onSave">
    <v-text-field
      v-model="title"
      :rules="titleRules"
      label="Título"
      variant="outlined"
      density="compact"
      hide-details="auto"
      class="mb-2"
      autofocus
      @keydown.esc="emit('cancel')"
    />
    <v-textarea
      v-model="description"
      label="Descrição (opcional)"
      variant="outlined"
      density="compact"
      hide-details="auto"
      rows="2"
      class="mb-2"
    />
    <div class="d-flex ga-2">
      <v-btn color="primary" variant="flat" size="small" type="submit">
        Salvar
      </v-btn>
      <v-btn variant="text" size="small" @click="emit('cancel')">
        Cancelar
      </v-btn>
    </div>
  </v-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = withDefaults(
  defineProps<{
    initialTitle?: string
    initialDescription?: string
    existingTitles?: string[]
  }>(),
  {
    initialTitle: '',
    initialDescription: '',
    existingTitles: () => [],
  },
)

const emit = defineEmits<{
  save: [title: string, description: string]
  cancel: []
}>()

const formRef = ref()
const title = ref(props.initialTitle)
const description = ref(props.initialDescription)

const titleRules = [
  (v: string) => !!v.trim() || 'Título é obrigatório',
  (v: string) => v.length <= 255 || 'Máximo de 255 caracteres',
  (v: string) => {
    const trimmed = v.trim().toLowerCase()
    const isDuplicate = props.existingTitles.some(
      (t) => t.toLowerCase() === trimmed && t.toLowerCase() !== props.initialTitle.toLowerCase(),
    )
    return !isDuplicate || 'Já existe uma tarefa com este título na lista'
  },
]

async function onSave() {
  const { valid } = await formRef.value.validate()
  if (valid) {
    emit('save', title.value.trim(), description.value.trim())
  }
}
</script>
