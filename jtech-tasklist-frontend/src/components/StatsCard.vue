<template>
  <v-card elevation="2" rounded="lg">
    <v-card-text class="d-flex align-center pa-4">
      <v-avatar :color="color" size="48" class="mr-4">
        <v-icon color="white">{{ icon }}</v-icon>
      </v-avatar>
      <div>
        <div class="text-caption text-medium-emphasis">{{ title }}</div>
        <div class="text-h5 font-weight-bold">{{ value }}</div>
      </div>
    </v-card-text>
  </v-card>
</template>

<script setup lang="ts">
defineProps<{
  icon: string
  title: string
  value: string | number
  color: string
}>()
</script>
