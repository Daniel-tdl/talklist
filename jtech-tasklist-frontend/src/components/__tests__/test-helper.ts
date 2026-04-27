import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import { createPinia, setActivePinia } from 'pinia'
import type { Plugin } from 'vue'

export function createTestVuetify() {
  return createVuetify({ components, directives })
}

export function createTestPinia() {
  const pinia = createPinia()
  setActivePinia(pinia)
  return pinia
}

export function getTestPlugins(): Plugin[] {
  return [createTestVuetify(), createTestPinia()]
}
