// Axios HTTP请求封装工具
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建axios实例，配置基础URL和超时时间
const service = axios.create({
  baseURL: '/api',  // API基础路径，Vite代理会转发到后端
  timeout: 30000,  // 请求超时30秒
  headers: {
    'Content-Type': 'application/json'  // 默认JSON格式
  }
})

// 请求拦截器 - 在请求发送前处理
service.interceptors.request.use(
  (config) => {
    // 从localStorage获取Token
    const token = localStorage.getItem('aiot_token')
    // 如果存在Token，添加到请求头
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    // 请求错误处理
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器 - 在响应返回后处理
service.interceptors.response.use(
  (response) => {
    // 获取响应数据
    const res = response.data

    // 根据业务状态码判断请求是否成功
    if (res.code === 200 || res.code === 0) {
      return res.data
    }

    // 业务错误处理
    ElMessage.error(res.message || '请求失败')

    // Token过期或无效
    if (res.code === 401 || res.code === 403) {
      ElMessage.warning('登录已过期，请重新登录')
      // 清除本地存储的Token和用户信息
      localStorage.removeItem('aiot_token')
      localStorage.removeItem('aiot_user')
      // 跳转到登录页面
      router.push('/login')
    }

    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    // HTTP错误处理
    console.error('响应错误：', error)

    // 处理不同类型的错误
    if (error.response) {
      // 服务器返回错误状态码
      switch (error.response.status) {
        case 400:
          ElMessage.error('请求参数错误')
          break
        case 401:
          ElMessage.error('未授权，请登录')
          // 清除Token并跳转登录页
          localStorage.removeItem('aiot_token')
          localStorage.removeItem('aiot_user')
          router.push('/login')
          break
        case 403:
          ElMessage.error('拒绝访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        case 502:
          ElMessage.error('网关错误')
          break
        case 503:
          ElMessage.error('服务不可用')
          break
        case 504:
          ElMessage.error('网关超时')
          break
        default:
          ElMessage.error('网络错误，请稍后重试')
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络连接失败，请检查网络')
    } else {
      // 请求配置出错
      ElMessage.error('请求配置错误')
    }

    return Promise.reject(error)
  }
)

// 导出axios实例供其他模块使用
export default service