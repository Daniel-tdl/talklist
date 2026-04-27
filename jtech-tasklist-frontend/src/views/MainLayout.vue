<template>
  <div>
    <AppBar @toggle-drawer="drawer = !drawer" />
    <SideNav v-model="drawer" />
    <v-main>
      <v-container fluid>
        <RouterView />
      </v-container>
    </v-main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useDisplay } from 'vuetify'
import { RouterView } from 'vue-router'
import AppBar from '@/components/AppBar.vue'
import SideNav from '@/components/SideNav.vue'
import { useTasklistStore } from '@/stores/tasklist'
import { useDashboardStore } from '@/stores/dashboard'

const { mdAndUp } = useDisplay()
const drawer = ref(mdAndUp.value)

const tasklistStore = useTasklistStore()
const dashboardStore = useDashboardStore()

onMounted(async () => {
  await tasklistStore.fetchTasklists()
  await dashboardStore.fetchMetrics()
})
</script>
