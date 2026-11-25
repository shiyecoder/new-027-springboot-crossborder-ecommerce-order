import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 统一请求封装
 * - baseURL /api，开发环境由 vite 代理到 8080
 * - 自动带 Bearer 令牌
 * - 后端统一返回 { code, message, data }，这里直接解包 data
 * - 401 清登录态跳登录页，403 提示无权限
 */
const request = axios.create({ baseURL: '/api', timeout: 20000 })

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 200) return body.data
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    const resp = error.response
    if (resp) {
      const msg = (resp.data && resp.data.message) || `请求失败（${resp.status}）`
      if (resp.status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        if (router.currentRoute.value.path !== '/login') {
          router.push('/login')
        }
        ElMessage.error('登录已过期，请重新登录')
      } else if (resp.status === 403) {
        ElMessage.warning(msg)
      } else {
        ElMessage.error(msg)
      }
    } else {
      ElMessage.error('网络异常，请检查后端服务是否启动')
    }
    return Promise.reject(error)
  }
)

export default request
