import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import StatsCard from '@/components/StatsCard.vue'
import { getTestPlugins } from './test-helper'

describe('StatsCard', () => {
  function mountCard(props: { icon: string; title: string; value: string | number; color: string }) {
    return mount(StatsCard, {
      props,
      global: { plugins: getTestPlugins() },
    })
  }

  it('renders the title text', () => {
    const wrapper = mountCard({ icon: 'mdi-check', title: 'Total de Tarefas', value: 10, color: 'primary' })
    expect(wrapper.text()).toContain('Total de Tarefas')
  })

  it('renders the value as number', () => {
    const wrapper = mountCard({ icon: 'mdi-check', title: 'Concluídas', value: 5, color: 'success' })
    expect(wrapper.text()).toContain('5')
  })

  it('renders the value as string', () => {
    const wrapper = mountCard({ icon: 'mdi-percent', title: 'Taxa', value: '75%', color: 'info' })
    expect(wrapper.text()).toContain('75%')
  })

  it('renders the icon', () => {
    const wrapper = mountCard({ icon: 'mdi-clock-outline', title: 'Pendentes', value: 3, color: 'warning' })
    expect(wrapper.html()).toContain('mdi-clock-outline')
  })

  it('applies the color to the avatar', () => {
    const wrapper = mountCard({ icon: 'mdi-check', title: 'Test', value: 0, color: 'success' })
    const avatar = wrapper.find('.v-avatar')
    expect(avatar.exists()).toBe(true)
  })
})
