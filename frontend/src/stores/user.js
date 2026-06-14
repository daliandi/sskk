import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref('')

  const isLoggedIn = computed(() => !!token.value)

  async function login(loginForm) {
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
