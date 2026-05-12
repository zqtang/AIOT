// 全局菜单配置 - 中文菜单
export const menus = [
  {
    path: '/device',
    name: '设备管理',
    icon: 'Monitor',
    children: [
      {
        path: '/device/list',
        name: '设备列表',
        icon: 'List'
      },
      {
        path: '/device/detail/:id',
        name: '设备详情',
        icon: 'View',
        hidden: true
      }
    ]
  },
  {
    path: '/monitor',
    name: '监控大屏',
    icon: 'DataLine',
    children: [
      {
        path: '/monitor/screen',
        name: '监控大屏',
        icon: 'Monitor'
      },
      {
        path: '/monitor/real-time',
        name: '实时监控',
        icon: 'VideoPlay'
      }
    ]
  },
  {
    path: '/rule',
    name: '规则引擎',
    icon: 'Setting',
    children: [
      {
        path: '/rule/list',
        name: '规则列表',
        icon: 'DocumentCopy'
      },
      {
        path: '/rule/create',
        name: '创建规则',
        icon: 'Plus',
        hidden: true
      }
    ]
  },
  {
    path: '/report',
    name: '报表中心',
    icon: 'DataAnalysis',
    children: [
      {
        path: '/report/index',
        name: '报表概览',
        icon: 'PieChart'
      },
      {
        path: '/report/device',
        name: '设备报表',
        icon: 'Document'
      }
    ]
  },
  {
    path: '/system',
    name: '系统管理',
    icon: 'Tools',
    children: [
      {
        path: '/system/user',
        name: '用户管理',
        icon: 'User'
      },
      {
        path: '/system/role',
        name: '角色管理',
        icon: 'Key'
      },
      {
        path: '/system/menu',
        name: '菜单管理',
        icon: 'Menu'
      },
      {
        path: '/system/config',
        name: '系统配置',
        icon: 'Tools'
      }
    ]
  },
  {
    path: '/ai',
    name: 'AI分析',
    icon: 'Cpu',
    children: [
      {
        path: '/ai/analysis',
        name: '智能分析',
        icon: 'Search'
      },
      {
        path: '/ai/prediction',
        name: '设备预测',
        icon: 'TrendCharts'
      }
    ]
  }
]

// 导出默认菜单配置
export default menus