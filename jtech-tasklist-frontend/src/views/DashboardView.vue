<template>
  <v-container>
    <h1 class="text-h4 mb-6">Dashboard</h1>

    <v-alert
      v-if="dashboardStore.totalTasks === 0"
      type="info"
      variant="tonal"
      class="mb-6"
    >
      Nenhuma tarefa cadastrada. Crie uma lista e adicione tarefas para ver suas métricas.
    </v-alert>

    <v-row>
      <v-col cols="12" sm="6" md="3">
        <StatsCard
          icon="mdi-format-list-checks"
          title="Total de Tarefas"
          :value="dashboardStore.totalTasks"
          color="primary"
        />
      </v-col>
      <v-col cols="12" sm="6" md="3">
        <StatsCard
          icon="mdi-check-circle"
          title="Concluídas"
          :value="dashboardStore.completedTasks"
          color="success"
        />
      </v-col>
      <v-col cols="12" sm="6" md="3">
        <StatsCard
          icon="mdi-clock-outline"
          title="Pendentes"
          :value="dashboardStore.pendingTasks"
          color="warning"
        />
      </v-col>
      <v-col cols="12" sm="6" md="3">
        <StatsCard
          icon="mdi-percent"
          title="Taxa de Conclusão"
          :value="`${Math.round(dashboardStore.completionRate)}%`"
          color="info"
        />
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useDashboardStore } from '@/stores/dashboard'
import StatsCard from '@/components/StatsCard.vue'

const dashboardStore = useDashboardStore()

onMounted(() => {
  dashboardStore.fetchMetrics()
})
</script>
