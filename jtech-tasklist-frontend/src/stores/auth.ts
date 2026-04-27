import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { authService } from '@/services/authService'
import type { LoginRequest, RegisterRequest, User } from '@/types/auth'

export const useAuthStore = defineStore(
  'auth',
  () => {
    const accessToken = ref<string | null>(null)
    const refreshToken = ref<string | null>(null)
    const user = ref<User | null>(null)

    const isAuthenticated = computed(() => !!accessToken.value)

    async function login(data: LoginRequest) {
      const response = await authService.login(data)
      accessToken.value = response.accessToken
      refreshToken.value = response.refreshToken
      user.value = response.user
      localStorage.setItem('accessToken', response.accessToken)
      localStorage.setItem('refreshToken', response.refreshToken)
      localStorage.setItem('user', JSON.stringify(response.user))
    }

    async function register(data: RegisterRequest): Promise<User> {
      return await authService.register(data)
    }

    async function refresh() {
      if (!refreshToken.value) return
      const response = await authService.refresh(refreshToken.value)
      accessToken.value = response.accessToken
      refreshToken.value = response.refreshToken
      localStorage.setItem('accessToken', response.accessToken)
      localStorage.setItem('refreshToken', response.refreshToken)
    }

    function logout() {
      accessToken.value = null
      refreshToken.value = null
      user.value = null
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
    }

    function loadFromStorage() {
      const storedAccessToken = localStorage.getItem('accessToken')
      const storedRefreshToken = localStorage.getItem('refreshToken')
      const storedUser = localStorage.getItem('user')
      if (storedAccessToken) accessToken.value = storedAccessToken
      if (storedRefreshToken) refreshToken.value = storedRefreshToken
      if (storedUser) {
        try {
          user.value = JSON.parse(storedUser) as User
        } catch {
          user.value = null
        }
      }
    }

    return {
      accessToken,
      refreshToken,
      user,
      isAuthenticated,
      login,
      register,
      refresh,
      logout,
      loadFromStorage,
    }
  },
  {
    persist: true,
  },
)
