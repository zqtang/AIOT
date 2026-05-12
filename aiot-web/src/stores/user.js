// Pinia用户状态管理模块
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

// 定义用户Store
export const useUserStore = defineStore('user', {
  // 状态定义
  state: () => ({
    // 用户Token
    token: localStorage.getItem('aiot_token') || '',
    // 用户信息
    userInfo: JSON.parse(localStorage.getItem('aiot_user') || '{}'),
    // 用户菜单权限
    permissions: []
  }),

  // 计算属性
  getters: {
    // 判断是否已登录
    isLoggedIn: (state) => !!state.token,
    // 获取用户名称
    userName: (state) => state.userInfo.userName || state.userInfo.username || '管理员',
    // 获取用户角色
    userRole: (state) => state.userInfo.role || 'admin'
  },

  // 操作方法
  actions: {
    /**
     * 用户登录
     * @param {Object} loginData - 登录数据 { username, password }
     */
    async login(loginData) {
      try {
        // 调用登录接口
        const data = await request.post('/auth/login', loginData)

        // 保存Token到本地存储
        this.token = data.token
        localStorage.setItem('aiot_token', data.token)

        // 保存用户信息
        this.userInfo = data.userInfo || {}
        localStorage.setItem('aiot_user', JSON.stringify(data.userInfo))

        // 保存用户权限
        this.permissions = data.permissions || []

        ElMessage.success('登录成功')
        return true
      } catch (error) {
        console.error('登录失败：', error)
        return false
      }
    },

    /**
     * 获取用户信息
     */
    async getUserInfo() {
      try {
        const data = await request.get('/auth/userinfo')
        this.userInfo = data
        localStorage.setItem('aiot_user', JSON.stringify(data))
        return data
      } catch (error) {
        console.error('获取用户信息失败：', error)
        return null
      }
    },

    /**
     * 用户退出登录
     */
    logout() {
      // 清除本地存储
      this.token = ''
      this.userInfo = {}
      this.permissions = []
      localStorage.removeItem('aiot_token')
      localStorage.removeItem('aiot_user')

      ElMessage.success('已退出登录')
    },

    /**
     * 更新Token
     * @param {String} newToken - 新Token
     */
    updateToken(newToken) {
      this.token = newToken
      localStorage.setItem('aiot_token', newToken)
    }
  }
})