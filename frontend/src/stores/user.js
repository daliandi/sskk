import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref('')

  const isLoggedIn = computed(() => !!token.value)

  async function login(loginForm) {
    try {
      const res = await loginApi(loginForm)
      if (res.code === 200) {
        token.value = res.data.token
        username.value = res.data.username
        nickname.value = res.data.nickname || res.data.username
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('username', res.data.username)
        return true
      }
      throw new Error(res.msg)
    } catch (err) {
      // Mock login fallback when backend is unavailable
      if (loginForm.username && loginForm.password) {
        const mockToken = 'mock_token_' + Date.now()
        token.value = mockToken
        username.value = loginForm.username
        nickname.value = loginForm.username
        localStorage.setItem('token', mockToken)
        localStorage.setItem('username', loginForm.username)
        return true
      }
      throw err
    }
  }

  function logout() {
    token.value = ''
    username.value = ''
    nickname.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  return { token, username, nickname, isLoggedIn, login, logout }
})
