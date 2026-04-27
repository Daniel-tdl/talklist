import { vi } from 'vitest'

// Polyfill ResizeObserver for jsdom (used by Vuetify components)
global.ResizeObserver = class ResizeObserver {
  observe() {}
  unobserve() {}
  disconnect() {}
} as unknown as typeof ResizeObserver

// Suppress Vue warnings about router-link in tests
vi.stubGlobal('console', {
  ...console,
  warn: (...args: unknown[]) => {
    const msg = typeof args[0] === 'string' ? args[0] : ''
    if (msg.includes('Failed to resolve component: router-link')) return
    console.info(...args)
  },
})
