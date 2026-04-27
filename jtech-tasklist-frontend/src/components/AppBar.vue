<template>
  <v-app-bar color="primary" prominent>
    <v-app-bar-nav-icon class="d-md-none" @click="emit('toggleDrawer')" />

    <v-app-bar-title>JTech Tasklist</v-app-bar-title>

    <template #append>
      <span v-if="authStore.user" class="text-body-2 mr-2 d-none d-sm-inline">
        {{ authStore.user.name }}
      </span>
      <v-btn icon @click="onLogout">
        <v-icon>mdi-logout</v-icon>
      </v-btn>
    </template>
  </v-app-bar>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const emit = defineEmits<{
  toggleDrawer: []
}>()

const router = useRouter()
const authStore = useAuthStore()

async function onLogout() {
  authStore.logout()
  router.push('/login')
}
</script>
