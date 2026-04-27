import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'

vi.mock('@/services/authService', () => ({
  authService: {
    login: vi.fn(),
    register: vi.fn(),
    refresh: vi.fn(),
  },
}))

import { authService } from '@/services/authService'

const mockUser = { id: 'u1', name: 'Test User', email: 'test@email.com' }
const mockAuthResponse = {
  accessToken: 'access-token-123',
  refreshToken: 'refresh-token-456',
  user: mockUser,
}

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    localStorage.clear()
  })

  it('login calls service and stores tokens and user', async () => {
    vi.mocked(authService.login).mockResolvedValue(mockAuthResponse)
    const store = useAuthStore()

    await store.login({ email: 'test@email.com', password: 'pass123' })

    expect(authService.login).toHaveBeenCalledWith({ email: 'test@email.com', password: 'pass123' })
    expect(store.accessToken).toBe('access-token-123')
    expect(store.refreshToken).toBe('refresh-token-456')
    expect(store.user).toEqual(mockUser)
  })

  it('register calls service and returns user', async () => {
    vi.mocked(authService.register).mockResolvedValue(mockUser)
    const store = useAuthStore()

    const result = await store.register({ name: 'Test User', email: 'test@email.com', password: 'pass123' })

    expect(authService.register).toHaveBeenCalledWith({ name: 'Test User', email: 'test@email.com', password: 'pass123' })
    expect(result).toEqual(mockUser)
  })

  it('logout clears all state and localStorage', async () => {
    vi.mocked(authService.login).mockResolvedValue(mockAuthResponse)
    const store = useAuthStore()
    await store.login({ email: 'test@email.com', password: 'pass123' })

    store.logout()

    expect(store.accessToken).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.user).toBeNull()
    expect(localStorage.getItem('accessToken')).toBeNull()
    expect(localStorage.getItem('refreshToken')).toBeNull()
    expect(localStorage.getItem('user')).toBeNull()
  })

  it('refresh calls service with current refreshToken and updates tokens', async () => {
    vi.mocked(authService.login).mockResolvedValue(mockAuthResponse)
    const newAuthResponse = {
      accessToken: 'new-access-token',
      refreshToken: 'new-refresh-token',
      user: mockUser,
    }
    vi.mocked(authService.refresh).mockResolvedValue(newAuthResponse)
    const store = useAuthStore()
    await store.login({ email: 'test@email.com', password: 'pass123' })

    await store.refresh()

    expect(authService.refresh).toHaveBeenCalledWith('refresh-token-456')
    expect(store.accessToken).toBe('new-access-token')
    expect(store.refreshToken).toBe('new-refresh-token')
  })

  it('refresh does nothing when no refreshToken exists', async () => {
    const store = useAuthStore()

    await store.refresh()

    expect(authService.refresh).not.toHaveBeenCalled()
  })

  it('isAuthenticated is true when accessToken exists', async () => {
    vi.mocked(authService.login).mockResolvedValue(mockAuthResponse)
    const store = useAuthStore()

    expect(store.isAuthenticated).toBe(false)

    await store.login({ email: 'test@email.com', password: 'pass123' })

    expect(store.isAuthenticated).toBe(true)
  })

  it('isAuthenticated is false after logout', async () => {
    vi.mocked(authService.login).mockResolvedValue(mockAuthResponse)
    const store = useAuthStore()
    await store.login({ email: 'test@email.com', password: 'pass123' })

    store.logout()

    expect(store.isAuthenticated).toBe(false)
  })
})
