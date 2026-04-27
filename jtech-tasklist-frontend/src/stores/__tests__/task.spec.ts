import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useTaskStore } from '@/stores/task'

vi.mock('@/services/taskService', () => ({
  taskService: {
    getByListId: vi.fn(),
    getById: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

import { taskService } from '@/services/taskService'

const mockTask1 = {
  id: 't1',
  title: 'Task 1',
  description: 'Desc 1',
  completed: false,
  tasklistId: 'l1',
  createdAt: '2024-01-01',
  updatedAt: '2024-01-01',
}
const mockTask2 = {
  id: 't2',
  title: 'Task 2',
  description: null,
  completed: true,
  tasklistId: 'l1',
  createdAt: '2024-01-02',
  updatedAt: '2024-01-02',
}

describe('useTaskStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchTasks calls service and updates state', async () => {
    vi.mocked(taskService.getByListId).mockResolvedValue([mockTask1, mockTask2])
    const store = useTaskStore()

    await store.fetchTasks('l1')

    expect(taskService.getByListId).toHaveBeenCalledWith('l1')
    expect(store.tasks).toEqual([mockTask1, mockTask2])
    expect(store.loading).toBe(false)
  })

  it('createTask calls service and adds to array', async () => {
    vi.mocked(taskService.create).mockResolvedValue(mockTask1)
    const store = useTaskStore()
    const data = { title: 'Task 1', description: 'Desc 1', tasklistId: 'l1' }

    const result = await store.createTask(data)

    expect(taskService.create).toHaveBeenCalledWith(data)
    expect(store.tasks).toContainEqual(mockTask1)
    expect(result).toEqual(mockTask1)
  })

  it('updateTask calls service and updates in array', async () => {
    vi.mocked(taskService.getByListId).mockResolvedValue([mockTask1])
    const store = useTaskStore()
    await store.fetchTasks('l1')

    const updated = { ...mockTask1, title: 'Updated Task' }
    vi.mocked(taskService.update).mockResolvedValue(updated)
    const data = { title: 'Updated Task', description: 'Desc 1', tasklistId: 'l1' }

    const result = await store.updateTask('t1', data)

    expect(taskService.update).toHaveBeenCalledWith('t1', data)
    expect(store.tasks[0].title).toBe('Updated Task')
    expect(result).toEqual(updated)
  })

  it('deleteTask calls service and removes from array', async () => {
    vi.mocked(taskService.getByListId).mockResolvedValue([mockTask1, mockTask2])
    const store = useTaskStore()
    await store.fetchTasks('l1')

    vi.mocked(taskService.remove).mockResolvedValue(undefined)

    await store.deleteTask('t1')

    expect(taskService.remove).toHaveBeenCalledWith('t1')
    expect(store.tasks).toHaveLength(1)
    expect(store.tasks[0].id).toBe('t2')
  })

  it('toggleComplete flips completed and calls updateTask', async () => {
    vi.mocked(taskService.getByListId).mockResolvedValue([mockTask1])
    const store = useTaskStore()
    await store.fetchTasks('l1')

    const toggled = { ...mockTask1, completed: true }
    vi.mocked(taskService.update).mockResolvedValue(toggled)

    await store.toggleComplete('t1')

    expect(taskService.update).toHaveBeenCalledWith('t1', {
      title: 'Task 1',
      description: 'Desc 1',
      completed: true,
      tasklistId: 'l1',
    })
    expect(store.tasks[0].completed).toBe(true)
  })

  it('toggleComplete does nothing for non-existent task', async () => {
    const store = useTaskStore()

    await store.toggleComplete('nonexistent')

    expect(taskService.update).not.toHaveBeenCalled()
  })
})
