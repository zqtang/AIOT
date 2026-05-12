/**
 * AIOT 平台页面结构与路由定义
 * AIOT Platform Page Structure and Router Definition
 */

// ============================================
// 一、页面布局结构
// ============================================

/**
 * 主布局配置
 * 采用经典的后台管理系统布局：侧边栏 + 头部 + 内容区
 */
export const layoutConfig = {
  // 整体布局类型
  type: 'sidebar-header-content', // 侧边栏-头部-内容区

  // 侧边栏配置
  sidebar: {
    width: 208, // 展开状态宽度
    collapsedWidth: 64, // 折叠状态宽度
    backgroundColor: '#001529', // 深色背景
    textColor: 'rgba(255, 255, 255, 0.85)', // 文字颜色
    activeTextColor: '#ffffff', // 选中文字颜色
    hoverBackgroundColor: 'rgba(255, 255, 255, 0.08)', // 悬停背景色
    showLogo: true, // 显示Logo
    showCollapse: true, // 显示折叠按钮
    showMenuSearch: true, // 显示菜单搜索
  },

  // 头部配置
  header: {
    height: 56, // 头部高度
    backgroundColor: '#ffffff', // 头部背景色
    borderBottom: '1px solid #e5e7eb', // 底部边框
    showBreadcrumb: true, // 显示面包屑
    showFullscreen: true, // 显示全屏按钮
    showNotifications: true, // 显示通知按钮
    showUserMenu: true, // 显示用户菜单
  },

  // 内容区配置
  content: {
    backgroundColor: '#f7f8fa', // 内容区背景色
    padding: 24, // 内容区内边距
    showPageHeader: true, // 显示页面标题区
    pageHeaderPadding: '16px 24px', // 页面标题区内边距
  },
}

// ============================================
// 二、响应式断点配置
// ============================================

/**
 * 响应式断点定义
 * 与 Element Plus 的响应式断点保持一致
 */
export const breakpoints = {
  // 超小屏（手机竖屏）
  xs: {
    minWidth: 0,
    maxWidth: 575,
    name: '超小屏',
    sidebarCollapsed: true,
    sidebarVisible: true,
    headerSearchVisible: false,
    headerFullscreenVisible: false,
  },

  // 小屏（手机横屏、平板竖屏）
  sm: {
    minWidth: 576,
    maxWidth: 767,
    name: '小屏',
    sidebarCollapsed: true,
    sidebarVisible: true,
    headerSearchVisible: false,
    headerFullscreenVisible: true,
  },

  // 中屏（平板横屏、小型笔记本）
  md: {
    minWidth: 768,
    maxWidth: 991,
    name: '中屏',
    sidebarCollapsed: false,
    sidebarVisible: true,
    headerSearchVisible: true,
    headerFullscreenVisible: true,
  },

  // 大屏（标准笔记本）
  lg: {
    minWidth: 992,
    maxWidth: 1199,
    name: '大屏',
    sidebarCollapsed: false,
    sidebarVisible: true,
    headerSearchVisible: true,
    headerFullscreenVisible: true,
  },

  // 超大屏（桌面显示器）
  xl: {
    minWidth: 1200,
    maxWidth: 1599,
    name: '超大屏',
    sidebarCollapsed: false,
    sidebarVisible: true,
    headerSearchVisible: true,
    headerFullscreenVisible: true,
  },

  // 巨屏（超大屏工作站）
  xxl: {
    minWidth: 1600,
    maxWidth: Infinity,
    name: '巨屏',
    sidebarCollapsed: false,
    sidebarVisible: true,
    headerSearchVisible: true,
    headerFullscreenVisible: true,
  },
}

// ============================================
// 三、路由结构定义
// ============================================

/**
 * 路由结构树
 * 完整的菜单路由配置
 */
export const routeStructure = [
  // ----------------------------------------
  // 1. 监控大屏
  // ----------------------------------------
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: 'Layout',
    meta: {
      title: '监控大屏',
      icon: 'Monitor',
      order: 1,
    },
    children: [
      {
        path: '/dashboard/overview',
        name: 'DashboardOverview',
        component: () => import('@/views/dashboard/Overview'),
        meta: {
          title: '监控大屏首页',
          icon: 'Odometer',
        },
      },
      {
        path: '/dashboard/realtime',
        name: 'DashboardRealtime',
        component: () => import('@/views/dashboard/Realtime'),
        meta: {
          title: '实时监控',
          icon: 'VideoPlay',
        },
      },
      {
        path: '/dashboard/map',
        name: 'DashboardMap',
        component: () => import('@/views/dashboard/Map'),
        meta: {
          title: '设备地图',
          icon: 'MapLocation',
        },
      },
    ],
  },

  // ----------------------------------------
  // 2. 设备管理
  // ----------------------------------------
  {
    path: '/device',
    name: 'Device',
    component: 'Layout',
    redirect: '/device/list',
    meta: {
      title: '设备管理',
      icon: 'Box',
      order: 2,
    },
    children: [
      {
        path: '/device/list',
        name: 'DeviceList',
        component: () => import('@/views/device/List'),
        meta: {
          title: '设备列表',
          icon: 'List',
        },
      },
      {
        path: '/device/group',
        name: 'DeviceGroup',
        component: () => import('@/views/device/Group'),
        meta: {
          title: '设备分组',
          icon: 'FolderOpened',
        },
      },
      {
        path: '/device/type',
        name: 'DeviceType',
        component: () => import('@/views/device/Type'),
        meta: {
          title: '设备类型',
          icon: 'Grid',
        },
      },
      {
        path: '/device/model',
        name: 'DeviceModel',
        component: () => import('@/views/device/Model'),
        meta: {
          title: '设备型号',
          icon: 'Coin',
        },
      },
      {
        path: '/device/mapping',
        name: 'DeviceMapping',
        component: () => import('@/views/device/Mapping'),
        meta: {
          title: '设备映射',
          icon: 'Connection',
        },
      },
      // 设备详情页（无菜单）
      {
        path: '/device/detail/:id',
        name: 'DeviceDetail',
        component: () => import('@/views/device/Detail'),
        meta: {
          title: '设备详情',
          showInMenu: false,
        },
      },
      // 新增设备页（无菜单）
      {
        path: '/device/add',
        name: 'DeviceAdd',
        component: () => import('@/views/device/Add'),
        meta: {
          title: '新增设备',
          showInMenu: false,
        },
      },
      // 编辑设备页（无菜单）
      {
        path: '/device/edit/:id',
        name: 'DeviceEdit',
        component: () => import('@/views/device/Edit'),
        meta: {
          title: '编辑设备',
          showInMenu: false,
        },
      },
    ],
  },

  // ----------------------------------------
  // 3. 规则引擎
  // ----------------------------------------
  {
    path: '/rule',
    name: 'Rule',
    component: 'Layout',
    redirect: '/rule/list',
    meta: {
      title: '规则引擎',
      icon: 'SetUp',
      order: 3,
    },
    children: [
      {
        path: '/rule/list',
        name: 'RuleList',
        component: () => import('@/views/rule/List'),
        meta: {
          title: '规则列表',
          icon: 'Document',
        },
      },
      {
        path: '/rule/template',
        name: 'RuleTemplate',
        component: () => import('@/views/rule/Template'),
        meta: {
          title: '规则模板',
          icon: 'Tickets',
        },
      },
      {
        path: '/rule/log',
        name: 'RuleLog',
        component: () => import('@/views/rule/Log'),
        meta: {
          title: '规则日志',
          icon: 'Clock',
        },
      },
      {
        path: '/rule/alarm',
        name: 'AlarmRule',
        component: () => import('@/views/rule/Alarm'),
        meta: {
          title: '告警规则',
          icon: 'Bell',
        },
      },
      // 规则详情页（无菜单）
      {
        path: '/rule/detail/:id',
        name: 'RuleDetail',
        component: () => import('@/views/rule/Detail'),
        meta: {
          title: '规则详情',
          showInMenu: false,
        },
      },
      // 新增规则页（无菜单）
      {
        path: '/rule/add',
        name: 'RuleAdd',
        component: () => import('@/views/rule/Add'),
        meta: {
          title: '新增规则',
          showInMenu: false,
        },
      },
      // 编辑规则页（无菜单）
      {
        path: '/rule/edit/:id',
        name: 'RuleEdit',
        component: () => import('@/views/rule/Edit'),
        meta: {
          title: '编辑规则',
          showInMenu: false,
        },
      },
    ],
  },

  // ----------------------------------------
  // 4. 报表中心
  // ----------------------------------------
  {
    path: '/report',
    name: 'Report',
    component: 'Layout',
    redirect: '/report/overview',
    meta: {
      title: '报表中心',
      icon: 'DataAnalysis',
      order: 4,
    },
    children: [
      {
        path: '/report/overview',
        name: 'ReportOverview',
        component: () => import('@/views/report/Overview'),
        meta: {
          title: '报表概览',
          icon: 'DataBoard',
        },
      },
      {
        path: '/report/device',
        name: 'ReportDevice',
        component: () => import('@/views/report/Device'),
        meta: {
          title: '设备报表',
          icon: 'Box',
        },
      },
      {
        path: '/report/alarm',
        name: 'ReportAlarm',
        component: () => import('@/views/report/Alarm'),
        meta: {
          title: '告警报表',
          icon: 'Bell',
        },
      },
      {
        path: '/report/operation',
        name: 'ReportOperation',
        component: () => import('@/views/report/Operation'),
        meta: {
          title: '操作报表',
          icon: 'Operation',
        },
      },
      {
        path: '/report/custom',
        name: 'ReportCustom',
        component: () => import('@/views/report/Custom'),
        meta: {
          title: '自定义报表',
          icon: 'Edit',
        },
      },
    ],
  },

  // ----------------------------------------
  // 5. 系统管理
  // ----------------------------------------
  {
    path: '/system',
    name: 'System',
    component: 'Layout',
    redirect: '/system/user',
    meta: {
      title: '系统管理',
      icon: 'Setting',
      order: 5,
    },
    children: [
      {
        path: '/system/user',
        name: 'UserManagement',
        component: () => import('@/views/system/User'),
        meta: {
          title: '用户管理',
          icon: 'User',
        },
      },
      {
        path: '/system/role',
        name: 'RoleManagement',
        component: () => import('@/views/system/Role'),
        meta: {
          title: '角色管理',
          icon: 'UserFilled',
        },
      },
      {
        path: '/system/department',
        name: 'DepartmentManagement',
        component: () => import('@/views/system/Department'),
        meta: {
          title: '部门管理',
          icon: 'OfficeBuilding',
        },
      },
      {
        path: '/system/permission',
        name: 'PermissionManagement',
        component: () => import('@/views/system/Permission'),
        meta: {
          title: '权限管理',
          icon: 'Key',
        },
      },
      {
        path: '/system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/Config'),
        meta: {
          title: '系统配置',
          icon: 'Tools',
        },
      },
      {
        path: '/system/log',
        name: 'SystemLog',
        component: () => import('@/views/system/Log'),
        meta: {
          title: '系统日志',
          icon: 'DocumentCopy',
        },
      },
      {
        path: '/system/dictionary',
        name: 'DictionaryManagement',
        component: () => import('@/views/system/Dictionary'),
        meta: {
          title: '字典管理',
          icon: 'Collection',
        },
      },
    ],
  },
]

// ============================================
// 四、路由元信息配置
// ============================================

/**
 * 路由元信息默认值
 */
export const defaultRouteMeta = {
  title: '', // 页面标题
  icon: '', // 菜单图标
  order: 99, // 菜单排序
  showInMenu: true, // 是否在菜单中显示
  showBreadcrumb: true, // 是否显示面包屑
  keepAlive: false, // 是否缓存
  requireAuth: true, // 是否需要登录
  permission: [], // 权限标识数组
}

// ============================================
// 五、页面结构模板
// ============================================

/**
 * 标准列表页结构
 */
export const standardListPageStructure = {
  name: '标准列表页',
  sections: [
    {
      name: '页面标题区',
      component: 'PageHeader',
      show: true,
      slots: ['title', 'content', 'extra'],
    },
    {
      name: '搜索筛选区',
      component: 'SearchForm',
      show: true,
      cols: 4, // 一行4个表单项
      collapsible: true,
    },
    {
      name: '操作按钮区',
      component: 'ActionBar',
      show: true,
      slots: ['buttons'],
    },
    {
      name: '数据表格区',
      component: 'Table',
      show: true,
      showPagination: true,
      showSelection: true,
      showIndex: true,
    },
  ],
}

/**
 * 标准详情页结构
 */
export const standardDetailPageStructure = {
  name: '标准详情页',
  sections: [
    {
      name: '页面标题区',
      component: 'PageHeader',
      show: true,
      slots: ['title', 'tabs', 'actions'],
    },
    {
      name: '基本信息区块',
      component: 'DescriptionList',
      show: true,
      cols: 3, // 一行3列
      title: '基本信息',
    },
    {
      name: '扩展信息区块',
      component: 'DescriptionList',
      show: false,
      cols: 3,
      title: '扩展信息',
    },
    {
      name: '相关数据区',
      component: 'Tabs',
      show: true,
      tabs: ['关联设备', '操作日志', '历史记录'],
    },
  ],
}

/**
 * 标准表单页结构
 */
export const standardFormPageStructure = {
  name: '标准表单页',
  sections: [
    {
      name: '页面标题区',
      component: 'PageHeader',
      show: true,
      slots: ['title', 'description'],
    },
    {
      name: '基本信息区块',
      component: 'Form',
      show: true,
      cols: 2, // 一行2列
      title: '基本信息',
    },
    {
      name: '扩展信息区块',
      component: 'Form',
      show: false,
      cols: 2,
      title: '扩展信息',
    },
    {
      name: '表单按钮区',
      component: 'FormActions',
      show: true,
      buttons: ['save', 'cancel'],
    },
  ],
}

// ============================================
// 六、导航菜单图标配置
// ============================================

/**
 * 菜单图标映射
 * 使用 Element Plus Icons
 */
export const menuIcons = {
  // 一级菜单
  dashboard: 'Monitor',
  deviceManagement: 'Box',
  ruleEngine: 'SetUp',
  reportCenter: 'DataAnalysis',
  systemManagement: 'Setting',

  // 设备管理子菜单
  deviceList: 'List',
  deviceGroup: 'FolderOpened',
  deviceType: 'Grid',
  deviceModel: 'Coin',
  deviceMapping: 'Connection',

  // 监控大屏子菜单
  overview: 'Odometer',
  realtime: 'VideoPlay',
  map: 'MapLocation',

  // 规则引擎子菜单
  ruleList: 'Document',
  ruleTemplate: 'Tickets',
  ruleLog: 'Clock',
  alarmRule: 'Bell',

  // 报表中心子菜单
  reportOverview: 'DataBoard',
  reportDevice: 'Box',
  reportAlarm: 'Bell',
  reportOperation: 'Operation',
  reportCustom: 'Edit',

  // 系统管理子菜单
  userManagement: 'User',
  roleManagement: 'UserFilled',
  departmentManagement: 'OfficeBuilding',
  permissionManagement: 'Key',
  systemConfig: 'Tools',
  systemLog: 'DocumentCopy',
  dictionaryManagement: 'Collection',
}

// ============================================
// 七、布局常量
// ============================================

/**
 * 布局相关常量
 */
export const layoutConstants = {
  // 侧边栏
  SIDEBAR_WIDTH: 208,
  SIDEBAR_COLLAPSED_WIDTH: 64,
  SIDEBAR_BACKGROUND: '#001529',
  SIDEBAR_TEXT_COLOR: 'rgba(255, 255, 255, 0.85)',
  SIDEBAR_ACTIVE_TEXT_COLOR: '#ffffff',
  SIDEBAR_HOVER_BG_COLOR: 'rgba(255, 255, 255, 0.08)',

  // 头部
  HEADER_HEIGHT: 56,
  HEADER_BACKGROUND: '#ffffff',
  HEADER_BORDER_COLOR: '#e5e7eb',

  // 内容区
  CONTENT_BACKGROUND: '#f7f8fa',
  CONTENT_PADDING: 24,

  // 页面标题区
  PAGE_HEADER_PADDING: '16px 24px',
  PAGE_HEADER_BORDER_BOTTOM: '1px solid #e5e7eb',

  // 卡片
  CARD_BORDER_RADIUS: 8,
  CARD_PADDING: 16,

  // 表格
  TABLE_CELL_PADDING: '12px 16px',
  TABLE_HEADER_BG: '#fafafa',

  // 按钮
  BUTTON_BORDER_RADIUS: 4,

  // 输入框
  INPUT_BORDER_RADIUS: 4,
  INPUT_HEIGHT: 32,

  // 间距
  FORM_ITEM_MARGIN_BOTTOM: 24,
  CARD_GUTTER: 16,
}

// ============================================
// 八、面包屑配置
// ============================================

/**
 * 面包屑映射
 * 用于快速查找页面面包屑路径
 */
export const breadcrumbMap = {
  '/dashboard': ['首页', '监控大屏'],
  '/dashboard/overview': ['首页', '监控大屏', '监控大屏首页'],
  '/dashboard/realtime': ['首页', '监控大屏', '实时监控'],
  '/dashboard/map': ['首页', '监控大屏', '设备地图'],

  '/device': ['首页', '设备管理'],
  '/device/list': ['首页', '设备管理', '设备列表'],
  '/device/group': ['首页', '设备管理', '设备分组'],
  '/device/type': ['首页', '设备管理', '设备类型'],
  '/device/model': ['首页', '设备管理', '设备型号'],
  '/device/mapping': ['首页', '设备管理', '设备映射'],
  '/device/detail': ['首页', '设备管理', '设备详情'],
  '/device/add': ['首页', '设备管理', '新增设备'],
  '/device/edit': ['首页', '设备管理', '编辑设备'],

  '/rule': ['首页', '规则引擎'],
  '/rule/list': ['首页', '规则引擎', '规则列表'],
  '/rule/template': ['首页', '规则引擎', '规则模板'],
  '/rule/log': ['首页', '规则引擎', '规则日志'],
  '/rule/alarm': ['首页', '规则引擎', '告警规则'],
  '/rule/detail': ['首页', '规则引擎', '规则详情'],
  '/rule/add': ['首页', '规则引擎', '新增规则'],
  '/rule/edit': ['首页', '规则引擎', '编辑规则'],

  '/report': ['首页', '报表中心'],
  '/report/overview': ['首页', '报表中心', '报表概览'],
  '/report/device': ['首页', '报表中心', '设备报表'],
  '/report/alarm': ['首页', '报表中心', '告警报表'],
  '/report/operation': ['首页', '报表中心', '操作报表'],
  '/report/custom': ['首页', '报表中心', '自定义报表'],

  '/system': ['首页', '系统管理'],
  '/system/user': ['首页', '系统管理', '用户管理'],
  '/system/role': ['首页', '系统管理', '角色管理'],
  '/system/department': ['首页', '系统管理', '部门管理'],
  '/system/permission': ['首页', '系统管理', '权限管理'],
  '/system/config': ['首页', '系统管理', '系统配置'],
  '/system/log': ['首页', '系统管理', '系统日志'],
  '/system/dictionary': ['首页', '系统管理', '字典管理'],
}

// ============================================
// 九、导出所有配置
// ============================================

export default {
  layoutConfig,
  breakpoints,
  routeStructure,
  defaultRouteMeta,
  standardListPageStructure,
  standardDetailPageStructure,
  standardFormPageStructure,
  menuIcons,
  layoutConstants,
  breadcrumbMap,
}
