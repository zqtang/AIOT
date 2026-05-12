// Vue Router路由配置
import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 静态导入路由组件
import MainLayout from '@/layouts/MainLayout.vue'
import Login from '@/views/login/index.vue'
import Home from '@/views/home/index.vue'

// 懒加载视图组件
const DeviceList = () => import('@/views/device/list.vue')
const DeviceDetail = () => import('@/views/device/detail.vue')
const MonitorScreen = () => import('@/views/monitor/screen.vue')
const MonitorRealTime = () => import('@/views/monitor/real-time.vue')
const RuleList = () => import('@/views/rule/list.vue')
const RuleCreate = () => import('@/views/rule/create.vue')
const ReportIndex = () => import('@/views/report/index.vue')
const ReportDevice = () => import('@/views/report/device.vue')
const SystemUser = () => import('@/views/system/user.vue')
const SystemRole = () => import('@/views/system/role.vue')
const SystemMenu = () => import('@/views/system/menu.vue')
const SystemConfig = () => import('@/views/system/config.vue')
const AIAnalysis = () => import('@/views/ai/analysis.vue')
const AIPrediction = () => import('@/views/ai/prediction.vue')
const EdgeNodeList = () => import('@/views/edge/node-list.vue')
const EdgeNodeDetail = () => import('@/views/edge/node-detail.vue')
const EdgeSync = () => import('@/views/edge/sync-config.vue')

// 定义路由规则
const routes = [
  {
    path: '/login',  // 登录页面
    name: '登录',
    component: Login,
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',  // 主布局路由
    component: MainLayout,
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: '/home',
        name: '首页',
        component: Home,
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      // 设备管理路由
      {
        path: '/device',
        name: '设备管理',
        meta: { title: '设备管理', icon: 'Monitor' },
        children: [
          {
            path: 'list',
            name: '设备列表',
            component: DeviceList,
            meta: { title: '设备列表', icon: 'List' }
          },
          {
            path: 'detail/:id',
            name: '设备详情',
            component: DeviceDetail,
            meta: { title: '设备详情', hidden: true }
          }
        ]
      },
      // 监控大屏路由
      {
        path: '/monitor',
        name: '监控大屏',
        meta: { title: '监控大屏', icon: 'DataLine' },
        children: [
          {
            path: 'screen',
            name: '监控大屏',
            component: MonitorScreen,
            meta: { title: '监控大屏', icon: 'Monitor' }
          },
          {
            path: 'real-time',
            name: '实时监控',
            component: MonitorRealTime,
            meta: { title: '实时监控', icon: 'VideoPlay' }
          }
        ]
      },
      // 规则引擎路由
      {
        path: '/rule',
        name: '规则引擎',
        meta: { title: '规则引擎', icon: 'Setting' },
        children: [
          {
            path: 'list',
            name: '规则列表',
            component: RuleList,
            meta: { title: '规则列表', icon: 'DocumentCopy' }
          },
          {
            path: 'create',
            name: '创建规则',
            component: RuleCreate,
            meta: { title: '创建规则', hidden: true }
          }
        ]
      },
      // 报表中心路由
      {
        path: '/report',
        name: '报表中心',
        meta: { title: '报表中心', icon: 'DataAnalysis' },
        children: [
          {
            path: 'index',
            name: '报表概览',
            component: ReportIndex,
            meta: { title: '报表概览', icon: 'PieChart' }
          },
          {
            path: 'device',
            name: '设备报表',
            component: ReportDevice,
            meta: { title: '设备报表', icon: 'Document' }
          }
        ]
      },
      // 系统管理路由
      {
        path: '/system',
        name: '系统管理',
        meta: { title: '系统管理', icon: 'Tools' },
        children: [
          {
            path: 'user',
            name: '用户管理',
            component: SystemUser,
            meta: { title: '用户管理', icon: 'User' }
          },
          {
            path: 'role',
            name: '角色管理',
            component: SystemRole,
            meta: { title: '角色管理', icon: 'Key' }
          },
          {
            path: 'menu',
            name: '菜单管理',
            component: SystemMenu,
            meta: { title: '菜单管理', icon: 'Menu' }
          },
          {
            path: 'config',
            name: '系统配置',
            component: SystemConfig,
            meta: { title: '系统配置', icon: 'Tools' }
          }
        ]
      },
      // AI分析路由
      {
        path: '/ai',
        name: 'AI分析',
        meta: { title: 'AI分析', icon: 'Cpu' },
        children: [
          {
            path: 'analysis',
            name: '智能分析',
            component: AIAnalysis,
            meta: { title: '智能分析', icon: 'Search' }
          },
          {
            path: 'prediction',
            name: '设备预测',
            component: AIPrediction,
            meta: { title: '设备预测', icon: 'TrendCharts' }
          }
        ]
      },
      // 边缘协同路由
      {
        path: '/edge',
        name: '边缘协同',
        meta: { title: '边缘协同', icon: 'Network' },
        children: [
          {
            path: 'nodes',
            name: '边缘节点',
            component: EdgeNodeList,
            meta: { title: '边缘节点', icon: 'Server' }
          },
          {
            path: 'detail/:id',
            name: '节点详情',
            component: EdgeNodeDetail,
            meta: { title: '节点详情', hidden: true }
          },
          {
            path: 'sync',
            name: '配置同步',
            component: EdgeSync,
            meta: { title: '配置同步', icon: 'Refresh' }
          }
        ]
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

// 创建路由实例
const router = createRouter({
  // 使用HTML5 History模式
  history: createWebHistory(),
  routes
})

// 路由前置守卫 - 进行登录拦截和权限验证
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - AIOT工业物联网平台` : 'AIOT工业物联网平台'

  // 判断路由是否需要登录验证
  if (to.meta.requiresAuth !== false) {
    // 从localStorage检查Token
    const token = localStorage.getItem('aiot_token')

    if (!token) {
      // 未登录，跳转到登录页
      ElMessage.warning('请先登录')
      next({ path: '/login' })
    } else {
      // 已登录，允许访问
      next()
    }
  } else {
    // 不需要登录验证的页面，直接放行
    // 如果已登录且访问登录页，跳转到首页
    if (to.path === '/login' && localStorage.getItem('aiot_token')) {
      next({ path: '/' })
    } else {
      next()
    }
  }
})

// 路由后置守卫
router.afterEach((to, from) => {
  // 可以在这里添加页面访问日志等操作
})

export default router