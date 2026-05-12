// Vue3应用入口文件
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import elementPlus from './plugins/element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 创建Vue应用实例
const app = createApp(App)

// 创建Pinia状态管理实例
const pinia = createPinia()

// 注册Element Plus图标全局组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用插件
app.use(pinia)  // 使用Pinia状态管理
app.use(router)  // 使用Vue Router路由管理
app.use(elementPlus)  // 使用Element Plus UI组件库

// 挂载应用到DOM
app.mount('#app')