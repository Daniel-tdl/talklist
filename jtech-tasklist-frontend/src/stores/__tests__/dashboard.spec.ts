import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useDashboardStore } from '@/stores/dashboard'
import { useTaskStore } from '@/stores/task'
import { useTasklistStore } from '@/stores/tasklist'

vi.mock('@/services/taskService', () => ({
  taskService: {
    getByListId: vi.fn(),
    getById: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

vi.mock('@/services/tasklistService', () => ({
  tasklistService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

describe('useDashboardStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('computes totalTasks from taskStore', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't2', title: 'B', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't3', title: 'C', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const dashboard = useDashboardStore()

    expect(dashboard.totalTasks).toBe(3)
  })

  it('computes completedTasks from taskStore', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't2', title: 'B', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't3', title: 'C', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const dashboard = useDashboardStore()

    expect(dashboard.completedTasks).toBe(2)
  })

  it('computes pendingTasks from taskStore', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't2', title: 'B', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't3', title: 'C', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const dashboard = useDashboardStore()

    expect(dashboard.pendingTasks).toBe(2)
  })

  it('computes completionRate with mixed tasks', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't2', title: 'B', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't3', title: 'C', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't4', title: 'D', description: null, completed: false, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const dashboard = useDashboardStore()

    expect(dashboard.completionRate).toBe(50)
  })

  it('completionRate is 0 when no tasks exist', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = []
    const dashboard = useDashboardStore()

    expect(dashboard.completionRate).toBe(0)
    expect(dashboard.totalTasks).toBe(0)
    expect(dashboard.completedTasks).toBe(0)
    expect(dashboard.pendingTasks).toBe(0)
  })

  it('completionRate is 100 when all tasks completed', () => {
    const taskStore = useTaskStore()
    taskStore.tasks = [
      { id: 't1', title: 'A', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
      { id: 't2', title: 'B', description: null, completed: true, tasklistId: 'l1', createdAt: '', updatedAt: '' },
    ]
    const dashboard = useDashboardStore()

    expect(dashboard.completionRate).toBe(100)
  })
})
