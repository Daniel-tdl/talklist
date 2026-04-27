import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import TaskItem from '@/components/TaskItem.vue'
import { getTestPlugins } from './test-helper'
import type { Task } from '@/types/task'

vi.mock('@/stores/task', () => ({
  useTaskStore: () => ({
    toggleComplete: mockToggleComplete,
    updateTask: mockUpdateTask,
    deleteTask: mockDeleteTask,
    tasks: [],
    loading: false,
  }),
}))

const mockToggleComplete = vi.fn()
const mockUpdateTask = vi.fn()
const mockDeleteTask = vi.fn()

describe('TaskItem', () => {
  const sampleTask: Task = {
    id: 't1',
    title: 'Test Task',
    description: 'A description',
    completed: false,
    tasklistId: 'l1',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01',
  }

  beforeEach(() => {
    vi.clearAllMocks()
  })

  function mountItem(task: Task = sampleTask, existingTitles: string[] = []) {
    return mount(TaskItem, {
      props: { task, existingTitles },
      global: { plugins: getTestPlugins() },
    })
  }

  it('renders the task title', () => {
    const wrapper = mountItem()
    expect(wrapper.text()).toContain('Test Task')
  })

  it('renders the task description', () => {
    const wrapper = mountItem()
    expect(wrapper.text()).toContain('A description')
  })

  it('renders a checkbox', () => {
    const wrapper = mountItem()
    const checkbox = wrapper.find('.v-checkbox')
    expect(checkbox.exists()).toBe(true)
  })

  it('renders edit and delete icon buttons', () => {
    const wrapper = mountItem()
    const html = wrapper.html()
    expect(html).toContain('mdi-pencil')
    expect(html).toContain('mdi-delete')
  })

  it('applies line-through style when task is completed', () => {
    const completedTask: Task = { ...sampleTask, completed: true }
    const wrapper = mountItem(completedTask)
    const titleEl = wrapper.find('.text-decoration-line-through')
    expect(titleEl.exists()).toBe(true)
  })

  it('does not show description when it is null', () => {
    const noDescTask: Task = { ...sampleTask, description: null }
    const wrapper = mountItem(noDescTask)
    // Should only show title, not a description div
    expect(wrapper.text()).toContain('Test Task')
    expect(wrapper.text()).not.toContain('A description')
  })
})
