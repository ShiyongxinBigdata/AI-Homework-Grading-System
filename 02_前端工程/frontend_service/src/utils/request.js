import axios from 'axios'
import { showNotify } from 'vant'
import router from '../router' // 稍后创建

const service = axios.create({
  baseURL: '/api', // 走 Vite 代理
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['satoken'] = token // 注意: 后端配置的是 satoken
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果是二进制数据则直接返回
    if (response.config.responseType === 'blob' || response.config.responseType === 'arraybuffer') {
      return res
    }

    if (res.code !== 200) {
      // 401: 未登录
      if (res.code === 401) {
        showNotify({ type: 'warning', message: '请先登录' })
        router.push('/login')
        return Promise.reject(new Error('未登录'))
      }
      
      showNotify({ type: 'danger', message: res.message || 'Error' })
      return Promise.reject(new Error(res.message || 'Error'))
    } else {
      return res.data
    }
  },
  error => {
    console.log('err' + error)
    showNotify({ type: 'danger', message: error.message })
    return Promise.reject(error)
  }
)

export default service

