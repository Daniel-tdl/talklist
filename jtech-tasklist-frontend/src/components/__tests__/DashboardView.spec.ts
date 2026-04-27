import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import DashboardView from '@/views/DashboardView.vue'
import { getTestPlugins } from './test-helper'
import { useDashboardStore } from '@/stores/dashboard'
import { useTaskStore } from '@/stores/task'

vi.mock('@/services/taskService', () => ({
  taskService: {
    getByListId: vi.fn().mockResolvedValue([]),
    getById: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

vi.mock('@/services/tasklistService', () => ({
  tasklistService: {
    getAll: vi.fn().mockResolvedValue([]),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

describe('DashboardView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  function mountDashboard() {
    const plugins = getTestPlugins()
    return mount(DashboardView, {
      global: { plugins },
    })
  }

  it('renders the Dashboard heading', () => {
    const wrapper = mountDashboard()
    expect(wrapper.text()).toContain('Dashboard')
  })

  it('renders 4 StatsCard components', () => {
    const wrapper = mountDashboard()
    const cards = wrapper.findAll('.v-card')
    expect(cards.length).toBeGreaterThanOrEqual(4)
  })

  it('shows empty state alert when no tasks', () => {
    const wrapper = mountDashboard()
    const dashboardStore = useDashboardStore()
    // totalTasks is computed from taskStore.tasks which defaults to []
    expect(dashboardStore.totalTasks).toBe(0)
    expect(wrapper.text()).toContain('Nenhuma tarefa cadastrada')
  })

  it('hides empty state alert when tasks exist', async () => {
    const plugins = getTestPlugins()
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const wrapper = mount(DashboardView, { global: { plugins } })
    expect(wrapper.text()).not.toContain('Nenhuma tarefa cadastrada')
  })

  it('displays metric labels', () => {
    const wrapper = mountDashboard()
    expect(wrapper.text()).toContain('Total de Tarefas')
    expect(wrapper.text()).toContain('Concluídas')
    expect(wrapper.text()).toContain('Pendentes')
    expect(wrapper.text()).toContain('Taxa de Conclusão')
  })
})
