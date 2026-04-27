import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import LoginView from '@/views/LoginView.vue'
import { getTestPlugins } from './test-helper'

const mockPush = vi.fn()

vi.mock('vue-router', () => ({
  useRouter: () => ({ push: mockPush }),
  useRoute: () => ({ params: {} }),
}))

vi.mock('@/stores/auth', () => ({
  useAuthStore: () => ({
    login: mockLogin,
    isAuthenticated: false,
  }),
}))

const mockLogin = vi.fn()

describe('LoginView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  function mountLogin() {
    return mount(LoginView, {
      global: {
        plugins: getTestPlugins(),
        stubs: { 'router-link': { template: '<a><slot /></a>' } },
      },
    })
  }

  it('renders the Login heading', () => {
    const wrapper = mountLogin()
    expect(wrapper.text()).toContain('Login')
  })

  it('renders email and password fields', () => {
    const wrapper = mountLogin()
    const inputs = wrapper.findAll('.v-text-field')
    expect(inputs.length).toBe(2)
    expect(wrapper.text()).toContain('E-mail')
    expect(wrapper.text()).toContain('Senha')
  })

  it('renders the submit button', () => {
    const wrapper = mountLogin()
    const btn = wrapper.find('.v-btn')
    expect(btn.exists()).toBe(true)
    expect(wrapper.text()).toContain('Entrar')
  })

  it('renders link to register page', () => {
    const wrapper = mountLogin()
    expect(wrapper.text()).toContain('Não tem conta? Cadastre-se')
  })

  it('shows error message when login fails', async () => {
    mockLogin.mockRejectedValueOnce(new Error('Credenciais inválidas'))
    const wrapper = mountLogin()

    // Set field values
    const inputs = wrapper.findAll('input')
    await inputs[0].setValue('test@test.com')
    await inputs[1].setValue('password123')

    // Submit form
    await wrapper.find('form').trigger('submit.prevent')

    // Wait for async operations to settle
    await vi.dynamicImportSettled()
    await wrapper.vm.$nextTick()
    await new Promise((r) => setTimeout(r, 100))
    await wrapper.vm.$nextTick()

    expect(wrapper.text()).toContain('Credenciais inválidas')
  })
})
