import api from './api'
import type { Task, TaskRequest } from '@/types/task'

export const taskService = {
  async getByListId(listId: string): Promise<Task[]> {
    const response = await api.get<Task[]>('/tasks', { params: { listId } })
    return response.data
  },

  async getById(id: string): Promise<Task> {
    const response = await api.get<Task>(`/tasks/${id}`)
    return response.data
  },

  async create(data: TaskRequest): Promise<Task> {
    const response = await api.post<Task>('/tasks', data)
    return response.data
  },

  async update(id: string, data: TaskRequest): Promise<Task> {
    const response = await api.put<Task>(`/tasks/${id}`, data)
    return response.data
  },

  async remove(id: string): Promise<void> {
    await api.delete(`/tasks/${id}`)
  },
}
