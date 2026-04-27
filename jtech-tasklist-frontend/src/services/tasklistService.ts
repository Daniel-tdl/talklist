import api from './api'
import type { Tasklist, TasklistRequest } from '@/types/tasklist'

export const tasklistService = {
  async getAll(): Promise<Tasklist[]> {
    const response = await api.get<Tasklist[]>('/lists')
    return response.data
  },

  async create(data: TasklistRequest): Promise<Tasklist> {
    const response = await api.post<Tasklist>('/lists', data)
    return response.data
  },

  async update(id: string, data: TasklistRequest): Promise<Tasklist> {
    const response = await api.put<Tasklist>(`/lists/${id}`, data)
    return response.data
  },

  async remove(id: string): Promise<void> {
    await api.delete(`/lists/${id}`)
  },
}
