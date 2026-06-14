import axios from 'axios'

// Create axios instance with default config
const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor - add JWT token and handle loading
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    // Add timestamp to prevent cache
    if (config.method === 'get') {
      config.params = { ...config.params, _t: Date.now() }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Response interceptor - handle common errors
request.interceptors.response.use(
  response => {
    const res = response.data
    // Handle 401 unauthorized
    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      window.location.href = '/login'
    }
    return res
  },
  error => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 400:
          console.error('请求参数错误')
          break
        case 401:
          localStorage.removeItem('token')
          localStorage.removeItem('username')
          window.location.href = '/login'
          break
        case 403:
          console.error('没有权限访问该资源')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error(`请求失败: ${response.status}`)
      }
    } else if (error.request) {
      console.error('网络请求失败，请检查网络连接')
    } else {
      console.error('请求配置错误:', error.message)
    }
    return Promise.reject(error)
  }
)

// Wrapper functions for common HTTP methods with better error handling
export const http = {
  get(url, params = {}, config = {}) {
    return request.get(url, { params, ...config })
  },
  post(url, data = {}, config = {}) {
    return request.post(url, data, config)
  },
  put(url, data = {}, config = {}) {
    return request.put(url, data, config)
  },
  delete(url, config = {}) {
    return request.delete(url, config)
  }
}

export default request
