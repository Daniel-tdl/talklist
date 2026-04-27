import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import TaskForm from '@/components/TaskForm.vue'
import { getTestPlugins } from './test-helper'

describe('TaskForm', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  function mountForm(props: Record<string, unknown> = {}) {
    return mount(TaskForm, {
      props,
      global: { plugins: getTestPlugins() },
    })
  }

  it('renders title and description fields', () => {
    const wrapper = mountForm()
    expect(wrapper.text()).toContain('Título')
    expect(wrapper.text()).toContain('Descrição (opcional)')
  })

  it('renders save and cancel buttons', () => {
    const wrapper = mountForm()
    expect(wrapper.text()).toContain('Salvar')
    expect(wrapper.text()).toContain('Cancelar')
  })

  it('emits cancel when cancel button is clicked', async () => {
    const wrapper = mountForm()
    const cancelBtn = wrapper.findAll('.v-btn').find((b) => b.text() === 'Cancelar')
    expect(cancelBtn).toBeDefined()
    await cancelBtn!.trigger('click')
    expect(wrapper.emitted('cancel')).toBeTruthy()
  })

  it('pre-fills title and description from props', () => {
    const wrapper = mountForm({
      initialTitle: 'My Task',
      initialDescription: 'Some description',
    })
    const inputs = wrapper.findAll('input')
    const titleInput = inputs.find((i) => (i.element as HTMLInputElement).value === 'My Task')
    expect(titleInput).toBeDefined()
  })
})
