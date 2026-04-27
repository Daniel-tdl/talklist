<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="5">
        <v-card class="pa-4" elevation="8">
          <v-card-title class="text-h5 text-center mb-4">Cadastro</v-card-title>

          <v-alert v-if="errorMessage" type="error" class="mb-4" closable @click:close="errorMessage = ''">
            {{ errorMessage }}
          </v-alert>

          <v-alert v-if="successMessage" type="success" class="mb-4">
            {{ successMessage }}
          </v-alert>

          <v-form ref="formRef" @submit.prevent="handleRegister">
            <v-text-field
              v-model="name"
              label="Nome"
              :rules="nameRules"
              variant="outlined"
              class="mb-2"
            />

            <v-text-field
              v-model="email"
              label="E-mail"
              type="email"
              :rules="emailRules"
              variant="outlined"
              class="mb-2"
            />

            <v-text-field
              v-model="password"
              label="Senha"
              type="password"
              :rules="passwordRules"
              variant="outlined"
              class="mb-2"
            />

            <v-text-field
              v-model="confirmPassword"
              label="Confirmar Senha"
              type="password"
              :rules="confirmPasswordRules"
              variant="outlined"
              class="mb-2"
            />

            <v-btn
              type="submit"
              color="primary"
              block
              size="large"
              :loading="loading"
              class="mt-2"
            >
              Cadastrar
            </v-btn>
          </v-form>

          <v-card-text class="text-center mt-4">
            <router-link to="/login">Já tem conta? Faça login</router-link>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const name = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const nameRules = [
  (v: string) => !!v || 'Nome é obrigatório',
  (v: string) => v.length >= 2 || 'Nome deve ter no mínimo 2 caracteres',
  (v: string) => v.length <= 100 || 'Nome deve ter no máximo 100 caracteres',
]

const emailRules = [
  (v: string) => !!v || 'E-mail é obrigatório',
  (v: string) => /.+@.+\..+/.test(v) || 'E-mail deve ter um formato válido',
]

const passwordRules = [
  (v: string) => !!v || 'Senha é obrigatória',
  (v: string) => v.length >= 6 || 'Senha deve ter no mínimo 6 caracteres',
]

const confirmPasswordRules = [
  (v: string) => !!v || 'Confirmação de senha é obrigatória',
  (v: string) => v === password.value || 'As senhas não coincidem',
]

async function handleRegister() {
  const { valid } = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await authStore.register({
      name: name.value,
      email: email.value,
      password: password.value,
    })
    successMessage.value = 'Cadastro realizado com sucesso! Redirecionando...'
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (error: unknown) {
    if (error instanceof Error) {
      errorMessage.value = error.message || 'E-mail já cadastrado'
    } else {
      errorMessage.value = 'E-mail já cadastrado'
    }
  } finally {
    loading.value = false
  }
}
</script>
