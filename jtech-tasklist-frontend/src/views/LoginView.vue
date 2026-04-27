<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="4">
        <v-card class="pa-4" elevation="8">
          <v-card-title class="text-h5 text-center mb-4">Login</v-card-title>

          <v-alert v-if="errorMessage" type="error" class="mb-4" closable @click:close="errorMessage = ''">
            {{ errorMessage }}
          </v-alert>

          <v-form ref="formRef" @submit.prevent="handleLogin">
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

            <v-btn
              type="submit"
              color="primary"
              block
              size="large"
              :loading="loading"
              class="mt-2"
            >
              Entrar
            </v-btn>
          </v-form>

          <v-card-text class="text-center mt-4">
            <router-link to="/register">Não tem conta? Cadastre-se</router-link>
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
const email = ref('')
const password = ref('')
const loading = ref(false)
const errorMessage = ref('')

const emailRules = [
  (v: string) => !!v || 'E-mail é obrigatório',
]

const passwordRules = [
  (v: string) => !!v || 'Senha é obrigatória',
]

async function handleLogin() {
  const { valid } = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  errorMessage.value = ''

  try {
    await authStore.login({ email: email.value, password: password.value })
    router.push('/')
  } catch (error: unknown) {
    if (error instanceof Error) {
      errorMessage.value = error.message || 'Credenciais inválidas'
    } else {
      errorMessage.value = 'Credenciais inválidas'
    }
  } finally {
    loading.value = false
  }
}
</script>
