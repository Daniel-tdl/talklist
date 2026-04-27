import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import RegisterView from '@/views/RegisterView.vue'
import { getTestPlugins } from './test-helper'

const mockPush = vi.fn()

vi.mock('vue-router', () => ({
  useRouter: () => ({ push: mockPush }),
  useRoute: () => ({ params: {} }),
}))

vi.mock('@/stores/auth', () => ({
  useAuthStore: () => ({
    register: mockRegister,
    isAuthenticated: false,
  }),
}))

const mockRegister = vi.fn()

describe('RegisterView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  function mountRegister() {
    return mount(RegisterView, {
      global: {
        plugins: getTestPlugins(),
        stubs: { 'router-link': { template: '<a><slot /></a>' } },
      },
    })
  }

  it('renders the Cadastro heading', () => {
    const wrapper = mountRegister()
    expect(wrapper.text()).toContain('Cadastro')
  })

  it('renders all 4 input fields (name, email, password, confirm password)', () => {
    const wrapper = mountRegister()
    const inputs = wrapper.findAll('.v-text-field')
    expect(inputs.length).toBe(4)
    expect(wrapper.text()).toContain('Nome')
    expect(wrapper.text()).toContain('E-mail')
    expect(wrapper.text()).toContain('Senha')
    expect(wrapper.text()).toContain('Confirmar Senha')
  })

  it('renders the submit button', () => {
    const wrapper = mountRegister()
    expect(wrapper.text()).toContain('Cadastrar')
  })

  it('renders link to login page', () => {
    const wrapper = mountRegister()
    expect(wrapper.text()).toContain('Já tem conta? Faça login')
  })
})
