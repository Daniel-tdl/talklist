import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useTasklistStore } from '@/stores/tasklist'

vi.mock('@/services/tasklistService', () => ({
  tasklistService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

import { tasklistService } from '@/services/tasklistService'

const mockTasklist1 = { id: 'l1', name: 'Work', createdAt: '2024-01-01', updatedAt: '2024-01-01' }
const mockTasklist2 = { id: 'l2', name: 'Personal', createdAt: '2024-01-02', updatedAt: '2024-01-02' }

describe('useTasklistStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchTasklists calls service and updates state', async () => {
    vi.mocked(tasklistService.getAll).mockResolvedValue([mockTasklist1, mockTasklist2])
    const store = useTasklistStore()

    await store.fetchTasklists()

    expect(tasklistService.getAll).toHaveBeenCalled()
    expect(store.tasklists).toEqual([mockTasklist1, mockTasklist2])
    expect(store.loading).toBe(false)
  })

  it('createTasklist calls service and adds to array', async () => {
    vi.mocked(tasklistService.create).mockResolvedValue(mockTasklist1)
    const store = useTasklistStore()

    const result = await store.createTasklist('Work')

    expect(tasklistService.create).toHaveBeenCalledWith({ name: 'Work' })
    expect(store.tasklists).toContainEqual(mockTasklist1)
    expect(result).toEqual(mockTasklist1)
  })

  it('updateTasklist calls service and updates in array', async () => {
    vi.mocked(tasklistService.getAll).mockResolvedValue([mockTasklist1])
    const store = useTasklistStore()
    await store.fetchTasklists()

    const updated = { ...mockTasklist1, name: 'Updated Work' }
    vi.mocked(tasklistService.update).mockResolvedValue(updated)

    const result = await store.updateTasklist('l1', 'Updated Work')

    expect(tasklistService.update).toHaveBeenCalledWith('l1', { name: 'Updated Work' })
    expect(store.tasklists[0].name).toBe('Updated Work')
    expect(result).toEqual(updated)
  })

  it('deleteTasklist calls service and removes from array', async () => {
    vi.mocked(tasklistService.getAll).mockResolvedValue([mockTasklist1, mockTasklist2])
    const store = useTasklistStore()
    await store.fetchTasklists()

    vi.mocked(tasklistService.remove).mockResolvedValue(undefined)

    await store.deleteTasklist('l1')

    expect(tasklistService.remove).toHaveBeenCalledWith('l1')
    expect(store.tasklists).toHaveLength(1)
    expect(store.tasklists[0].id).toBe('l2')
  })

  it('deleteTasklist clears selectedTasklistId if deleted list was selected', async () => {
    vi.mocked(tasklistService.getAll).mockResolvedValue([mockTasklist1, mockTasklist2])
    const store = useTasklistStore()
    await store.fetchTasklists()
    store.selectTasklist('l1')

    vi.mocked(tasklistService.remove).mockResolvedValue(undefined)

    await store.deleteTasklist('l1')

    expect(store.selectedTasklistId).toBeNull()
  })

  it('deleteTasklist does not clear selectedTasklistId if different list deleted', async () => {
    vi.mocked(tasklistService.getAll).mockResolvedValue([mockTasklist1, mockTasklist2])
    const store = useTasklistStore()
    await store.fetchTasklists()
    store.selectTasklist('l1')

    vi.mocked(tasklistService.remove).mockResolvedValue(undefined)

    await store.deleteTasklist('l2')

    expect(store.selectedTasklistId).toBe('l1')
  })
})
