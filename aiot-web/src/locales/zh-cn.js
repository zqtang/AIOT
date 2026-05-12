/**
 * AIOT 平台中文界面文案库
 * AIOT Platform Chinese Interface Copy Library
 */

export default {
  // ============================================
  // 一、系统标题与品牌
  // ============================================
  system: {
    name: 'AIOT 工业物联网平台',
    logo: 'AIOT',
    version: 'V2.0',
    copyright: '© 2026 AIOT 保留所有权利',
  },

  // ============================================
  // 二、导航菜单
  // ============================================
  menu: {
    // 一级菜单
    dashboard: '监控大屏',
    deviceManagement: '设备管理',
    ruleEngine: '规则引擎',
    reportCenter: '报表中心',
    systemManagement: '系统管理',

    // 设备管理子菜单
    deviceList: '设备列表',
    deviceGroup: '设备分组',
    deviceType: '设备类型',
    deviceModel: '设备型号',
    deviceMapping: '设备映射',

    // 规则引擎子菜单
    ruleList: '规则列表',
    ruleTemplate: '规则模板',
    ruleLog: '规则日志',
    alarmRule: '告警规则',

    // 报表中心子菜单
    reportOverview: '报表概览',
    reportDevice: '设备报表',
    reportAlarm: '告警报表',
    reportOperation: '操作报表',
    reportCustom: '自定义报表',

    // 系统管理子菜单
    userManagement: '用户管理',
    roleManagement: '角色管理',
    departmentManagement: '部门管理',
    permissionManagement: '权限管理',
    systemConfig: '系统配置',
    systemLog: '系统日志',
    dictionaryManagement: '字典管理',
  },

  // ============================================
  // 三、通用按钮
  // ============================================
  button: {
    // 操作按钮
    add: '新增',
    create: '创建',
    edit: '编辑',
    update: '修改',
    delete: '删除',
    remove: '移除',
    save: '保存',
    submit: '提交',
    cancel: '取消',
    close: '关闭',
    confirm: '确认',
    apply: '应用',
    reset: '重置',
    search: '查询',
    query: '查询',
    refresh: '刷新',
    export: '导出',
    import: '导入',
    download: '下载',
    upload: '上传',
    backup: '备份',
    restore: '恢复',

    // 状态按钮
    enable: '启用',
    disable: '禁用',
    start: '启动',
    stop: '停止',
    pause: '暂停',
    resume: '恢复',
    approve: '审批',
    reject: '审批拒绝',

    // 详情按钮
    view: '查看',
    detail: '详情',
    viewDetail: '查看详情',
    copy: '复制',
    duplicate: '复制',
    rename: '重命名',

    // 其他操作
    login: '登录',
    logout: '退出登录',
    register: '注册',
    changePassword: '修改密码',
    forgotPassword: '忘记密码',
    bind: '绑定',
    unbind: '解绑',
    send: '发送',
    test: '测试',
    retry: '重试',
    more: '更多',
    collapse: '收起',
    expand: '展开',
    filter: '筛选',
    clear: '清空',
    selectAll: '全选',
    deselectAll: '取消全选',
    batchDelete: '批量删除',
    batchEnable: '批量启用',
    batchDisable: '批量禁用',
  },

  // ============================================
  // 四、表格列名
  // ============================================
  table: {
    // 通用列
    index: '序号',
    id: '编号',
    uuid: '唯一标识',
    name: '名称',
    fullName: '全称',
    code: '编码',
    type: '类型',
    category: '类别',
    status: '状态',
    state: '状态',
    level: '级别',
    priority: '优先级',
    sort: '排序',
    sortOrder: '排序号',
    order: '排序',
    description: '描述',
    remark: '备注',
    remark2: '备注信息',
    createTime: '创建时间',
    updateTime: '更新时间',
    createBy: '创建人',
    updateBy: '更新人',
    createDate: '创建日期',
    updateDate: '更新日期',
    operation: '操作',
    action: '操作',
    actions: '操作',
    operate: '操作',

    // 设备相关列
    deviceName: '设备名称',
    deviceCode: '设备编码',
    deviceType: '设备类型',
    deviceModel: '设备型号',
    deviceGroup: '设备分组',
    deviceGroupName: '分组名称',
    deviceStatus: '设备状态',
    deviceOnline: '设备在线',
    deviceOffline: '设备离线',
    deviceLocation: '设备位置',
    deviceIp: '设备IP',
    deviceMac: '设备MAC',
    manufacturer: '制造商',
    productionDate: '生产日期',
    installDate: '安装日期',
    lastOnlineTime: '最后在线时间',
    lastOfflineTime: '最后离线时间',
    protocol: '通信协议',
    protocolType: '协议类型',
    ipAddress: 'IP地址',
    macAddress: 'MAC地址',
    firmwareVersion: '固件版本',
    hardwareVersion: '硬件版本',
    softwareVersion: '软件版本',

    // 告警相关列
    alarmTime: '告警时间',
    alarmType: '告警类型',
    alarmLevel: '告警级别',
    alarmSource: '告警来源',
    alarmContent: '告警内容',
    alarmStatus: '告警状态',
    alarmValue: '告警值',
    threshold: '阈值',
    currentValue: '当前值',

    // 用户相关列
    userName: '用户名',
    realName: '真实姓名',
    nickName: '昵称',
    email: '邮箱',
    phone: '手机号',
    telephone: '电话',
    mobile: '手机',
    department: '部门',
    departmentName: '部门名称',
    role: '角色',
    roleName: '角色名称',
    post: '岗位',
    postName: '岗位名称',

    // 规则相关列
    ruleName: '规则名称',
    ruleCode: '规则编码',
    ruleType: '规则类型',
    triggerType: '触发类型',
    condition: '条件',
    action: '动作',
    executionTime: '执行时间',
    lastExecutionTime: '上次执行时间',
    nextExecutionTime: '下次执行时间',
    executionCount: '执行次数',
    successCount: '成功次数',
    failureCount: '失败次数',

    // 报表相关列
    reportName: '报表名称',
    reportType: '报表类型',
    reportPeriod: '报表周期',
    reportDate: '报表日期',
    reportStatus: '报表状态',
    generateTime: '生成时间',
    totalCount: '总数',
    onlineCount: '在线数量',
    offlineCount: '离线数量',
    alarmCount: '告警数量',
  },

  // ============================================
  // 五、表单标签
  // ============================================
  form: {
    // 基础字段
    basicInfo: '基本信息',
    basicInformation: '基本信息',
    extendedInfo: '扩展信息',
    contactInfo: '联系信息',
    companyInfo: '公司信息',

    // 设备字段
    deviceName: '设备名称',
    deviceCode: '设备编码',
    deviceType: '设备类型',
    deviceModel: '设备型号',
    deviceGroup: '设备分组',
    deviceLocation: '安装位置',
    deviceDescription: '设备描述',
    manufacturerName: '制造商',

    // 用户字段
    userName: '用户名',
    password: '密码',
    confirmPassword: '确认密码',
    oldPassword: '旧密码',
    newPassword: '新密码',
    realName: '真实姓名',
    nickName: '昵称',
    email: '邮箱',
    phone: '手机号',
    phoneNumber: '手机号码',
    department: '部门',
    role: '角色',
    position: '职位',
    avatar: '头像',

    // 规则字段
    ruleName: '规则名称',
    ruleCode: '规则编码',
    ruleType: '规则类型',
    ruleDescription: '规则描述',
    triggerCondition: '触发条件',
    triggerType: '触发类型',
    conditionExpression: '条件表达式',
    actionType: '动作类型',
    actionConfig: '动作配置',
    timeExpression: '时间表达式',
    cronExpression: 'Cron表达式',

    // 告警字段
    alarmName: '告警名称',
    alarmType: '告警类型',
    alarmLevel: '告警级别',
    alarmSource: '告警来源',
    alarmContent: '告警内容',
    alarmThreshold: '告警阈值',
    alarmValue: '告警值',

    // 通用字段
    name: '名称',
    fullName: '全称',
    code: '编码',
    type: '类型',
    category: '类别',
    status: '状态',
    level: '级别',
    priority: '优先级',
    sort: '排序',
    order: '排序',
    description: '描述',
    remark: '备注',

    // 时间字段
    startTime: '开始时间',
    endTime: '结束时间',
    effectiveTime: '生效时间',
    expiryTime: '失效时间',
    validFrom: '有效期起',
    validTo: '有效期止',

    // 其他字段
    url: '地址',
    link: '链接',
    icon: '图标',
    color: '颜色',
    size: '尺寸',
    width: '宽度',
    height: '高度',
    limit: '限制',
    quantity: '数量',
    amount: '金额',
    price: '价格',
    currency: '货币',
    language: '语言',
    timezone: '时区',
    format: '格式',
  },

  // ============================================
  // 六、提示信息
  // ============================================
  message: {
    // 通用提示
    loading: '加载中，请稍候...',
    saving: '保存中，请稍候...',
    processing: '处理中，请稍候...',
    submitting: '提交中，请稍候...',
    executing: '执行中，请稍候...',
    confirming: '确认中，请稍候...',

    // 成功提示
    success: '操作成功',
    saveSuccess: '保存成功',
    createSuccess: '创建成功',
    updateSuccess: '更新成功',
    deleteSuccess: '删除成功',
    submitSuccess: '提交成功',
    enableSuccess: '启用成功',
    disableSuccess: '禁用成功',
    startSuccess: '启动成功',
    stopSuccess: '停止成功',
    exportSuccess: '导出成功',
    importSuccess: '导入成功',
    copySuccess: '复制成功',
    sendSuccess: '发送成功',

    // 失败提示
    failed: '操作失败',
    saveFailed: '保存失败',
    createFailed: '创建失败',
    updateFailed: '更新失败',
    deleteFailed: '删除失败',
    submitFailed: '提交失败',
    enableFailed: '启用失败',
    disableFailed: '禁用失败',
    startFailed: '启动失败',
    stopFailed: '停止失败',
    exportFailed: '导出失败',
    importFailed: '导入失败',
    sendFailed: '发送失败',
    requestFailed: '请求失败',
    networkError: '网络错误，请检查网络连接',

    // 确认提示
    confirmDelete: '确认删除吗？',
    confirmDeleteTip: '删除后数据将无法恢复，请谨慎操作',
    confirmEnable: '确认启用吗？',
    confirmDisable: '确认禁用吗？',
    confirmStop: '确认停止吗？',
    confirmStart: '确认启动吗？',
    confirmSubmit: '确认提交吗？',
    confirmReset: '确认重置吗？',
    confirmLogout: '确认退出登录吗？',
    confirmExit: '确认退出吗？',

    // 警告提示
    warning: '警告',
    confirmWarning: '操作确认',
    deleteWarning: '删除警告',
    importantWarning: '重要提醒',

    // 错误提示
    error: '错误',
    systemError: '系统错误',
    serverError: '服务器错误，请稍后重试',
    paramError: '参数错误',
    dataError: '数据错误',
    notFound: '未找到相关数据',
    unauthorized: '未授权，请先登录',
    forbidden: '无权限访问',
    forbiddenTip: '您没有权限访问此功能，请联系管理员',
    timeout: '请求超时，请重试',
    unknownError: '未知错误',

    // 信息提示
    info: '提示',
    notice: '通知',
    tips: '温馨提示',
    tip: '提示',
    attention: '请注意',
    reminder: '友情提醒',

    // 状态提示
    noData: '暂无数据',
    noRecords: '暂无记录',
    noResults: '未搜索到结果',
    noDevices: '暂无设备',
    noUsers: '暂无用户',
    noRules: '暂无规则',
    noAlarms: '暂无告警',
    loadingData: '正在加载数据...',
    emptyData: '数据为空',
    emptyList: '列表为空',

    // 输入提示
    inputName: '请输入名称',
    inputCode: '请输入编码',
    inputPassword: '请输入密码',
    inputNewPassword: '请输入新密码',
    inputPhone: '请输入手机号',
    inputEmail: '请输入邮箱',
    inputUrl: '请输入地址',
    selectType: '请选择类型',
    selectStatus: '请选择状态',
    selectRole: '请选择角色',
    selectDepartment: '请选择部门',
    chooseFile: '请选择文件',
  },

  // ============================================
  // 七、状态标签
  // ============================================
  status: {
    // 通用状态
    normal: '正常',
    enabled: '已启用',
    disabled: '已禁用',
    active: '激活',
    inactive: '未激活',
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    failed: '失败',
    success: '成功',
    error: '错误',
    warning: '警告',

    // 设备状态
    online: '在线',
    offline: '离线',
    running: '运行中',
    stopped: '已停止',
    fault: '故障',
    alarm: '告警',
    maintenance: '维护中',

    // 告警级别
    critical: '紧急',
    serious: '严重',
    major: '重要',
    minor: '一般',
    info: '提示',

    // 审批状态
    draft: '草稿',
    submitted: '已提交',
    approved: '已审批',
    rejected: '已拒绝',
    recalled: '已撤回',

    // 执行状态
    waiting: '等待中',
    executing: '执行中',
    executed: '已执行',
    timeout: '超时',
    cancelled: '已取消',
  },

  // ============================================
  // 八、页面标题
  // ============================================
  pageTitle: {
    // 通用页面
    dashboard: '监控大屏',
    deviceList: '设备列表',
    deviceDetail: '设备详情',
    deviceAdd: '新增设备',
    deviceEdit: '编辑设备',
    userList: '用户列表',
    userDetail: '用户详情',
    userAdd: '新增用户',
    userEdit: '编辑用户',
    roleList: '角色列表',
    roleDetail: '角色详情',
    roleAdd: '新增角色',
    roleEdit: '编辑角色',

    // 规则引擎
    ruleList: '规则列表',
    ruleDetail: '规则详情',
    ruleAdd: '新增规则',
    ruleEdit: '编辑规则',

    // 报表
    reportOverview: '报表概览',
    reportDevice: '设备报表',
    reportAlarm: '告警报表',

    // 系统
    systemConfig: '系统配置',
    systemLog: '系统日志',
    dictionary: '字典管理',
  },

  // ============================================
  // 九、占位符与空状态
  // ============================================
  placeholder: {
    // 输入框占位符
    inputSearch: '请输入搜索关键词',
    inputName: '请输入名称',
    inputCode: '请输入编码',
    inputPassword: '请输入密码',
    inputPhone: '请输入手机号',
    inputEmail: '请输入邮箱',
    inputUrl: '请输入地址',
    inputDescription: '请输入描述',

    // 选择框占位符
    selectPlease: '请选择',
    selectType: '请选择类型',
    selectStatus: '请选择状态',
    selectRole: '请选择角色',

    // 空状态
    noData: '暂无数据',
    noRecords: '暂无记录',
    noResults: '未搜索到结果',
    noDevices: '暂无设备',
    noUsers: '暂无用户',
    noRules: '暂无规则',
    noAlarms: '暂无告警',
    noLogs: '暂无日志',

    // 空状态提示
    noDataTip: '当前没有数据，请先添加数据',
    noResultTip: '未找到匹配的结果，请尝试其他关键词',
    noDeviceTip: '当前没有设备，请先添加设备',
    noUserTip: '当前没有用户，请先添加用户',
  },

  // ============================================
  // 十、验证消息
  // ============================================
  validation: {
    // 必填验证
    required: '此字段为必填项',
    nameRequired: '名称不能为空',
    codeRequired: '编码不能为空',
    passwordRequired: '密码不能为空',
    phoneRequired: '手机号不能为空',
    emailRequired: '邮箱不能为空',
    roleRequired: '角色不能为空',

    // 格式验证
    emailFormat: '邮箱格式不正确',
    phoneFormat: '手机号格式不正确',
    urlFormat: '地址格式不正确',
    codeFormat: '编码格式不正确，只能包含字母、数字、下划线',

    // 长度验证
    nameLength: '名称长度应为2-50个字符',
    codeLength: '编码长度应为1-30个字符',
    passwordLength: '密码长度应为6-20个字符',
    descriptionLength: '描述长度应为0-500个字符',

    // 一致性验证
    passwordMismatch: '两次输入的密码不一致',
    passwordSame: '新密码不能与旧密码相同',

    // 唯一性验证
    codeExists: '该编码已存在',
    nameExists: '该名称已存在',
    phoneExists: '该手机号已被使用',
    emailExists: '该邮箱已被使用',

    // 业务规则验证
    cannotDelete: '该数据正在使用，无法删除',
    cannotDisable: '该数据正在使用，无法禁用',
    confirmOperation: '此操作需二次确认',
  },

  // ============================================
  // 十一、日期时间格式
  // ============================================
  dateTime: {
    // 格式模板
    dateFormat: 'YYYY-MM-DD',
    timeFormat: 'HH:mm:ss',
    dateTimeFormat: 'YYYY-MM-DD HH:mm:ss',
    monthFormat: 'YYYY-MM',
    yearFormat: 'YYYY',

    // 快捷选项
    today: '今天',
    yesterday: '昨天',
    tomorrow: '明天',
    thisWeek: '本周',
    lastWeek: '上周',
    nextWeek: '下周',
    thisMonth: '本月',
    lastMonth: '上月',
    nextMonth: '下月',
    thisYear: '今年',
    lastYear: '去年',
    nextYear: '明年',
    last7Days: '最近7天',
    last30Days: '最近30天',
    last90Days: '最近90天',
  },

  // ============================================
  // 十二、计量单位
  // ============================================
  unit: {
    // 通用单位
    count: '个',
    piece: '件',
    item: '项',
    row: '条',
    page: '页',

    // 设备单位
    device: '台',
    sensor: '个',
    controller: '个',

    // 时间单位
    second: '秒',
    minute: '分钟',
    hour: '小时',
    day: '天',
    week: '周',
    month: '月',
    year: '年',

    // 数据单位
    bit: '比特',
    byte: '字节',
    kb: 'KB',
    mb: 'MB',
    gb: 'GB',
    tb: 'TB',

    // 温度单位
    celsius: '°C',
    fahrenheit: '°F',

    // 长度单位
    mm: '毫米',
    cm: '厘米',
    m: '米',
    km: '千米',

    // 电流单位
    ma: '毫安',
    ampere: '安培',

    // 电压单位
    mv: '毫伏',
    volt: '伏特',

    // 其他单位
    percent: '%',
    ppm: 'PPM',
    lux: '勒克斯',
    db: '分贝',
    hz: '赫兹',
    rpm: '转/分',
  },

  // ============================================
  // 十三、面包屑
  // ============================================
  breadcrumb: {
    home: '首页',
    dashboard: '监控大屏',
    deviceManagement: '设备管理',
    deviceList: '设备列表',
    deviceGroup: '设备分组',
    ruleEngine: '规则引擎',
    ruleList: '规则列表',
    reportCenter: '报表中心',
    reportOverview: '报表概览',
    systemManagement: '系统管理',
    userManagement: '用户管理',
    roleManagement: '角色管理',
  },

  // ============================================
  // 十四、搜索与筛选
  // ============================================
  search: {
    search: '搜索',
    searchPlaceholder: '请输入搜索关键词',
    advancedSearch: '高级搜索',
    simpleSearch: '简单搜索',
    searchResult: '搜索结果',
    searchResults: '搜索结果',
    noResults: '未找到结果',
    filter: '筛选',
    filterBy: '按筛选',
    sort: '排序',
    sortBy: '按排序',
    sortAsc: '升序',
    sortDesc: '降序',
    orderBy: '排序方式',
    groupBy: '分组方式',
    all: '全部',
    total: '共',
    records: '条记录',
  },

  // ============================================
  // 十五、登录页面
  // ============================================
  login: {
    title: 'AIOT 工业物联网平台',
    subtitle: '智能工业物联网管理平台',
    username: '用户名',
    password: '密码',
    verificationCode: '验证码',
    rememberMe: '记住我',
    forgotPassword: '忘记密码？',
    loginButton: '登 录',
    loggingIn: '登录中...',
    loginSuccess: '登录成功',
    loginFailed: '登录失败',
    usernamePlaceholder: '请输入用户名',
    passwordPlaceholder: '请输入密码',
    verificationCodePlaceholder: '请输入验证码',
    thirdPartyLogin: '第三方登录',
    register: '注册账号',
  },

  // ============================================
  // 十六、设备相关
  // ============================================
  device: {
    addDevice: '新增设备',
    editDevice: '编辑设备',
    deleteDevice: '删除设备',
    viewDevice: '查看设备',
    deviceDetail: '设备详情',
    deviceList: '设备列表',
    deviceStatus: '设备状态',
    deviceOnline: '在线',
    deviceOffline: '离线',
    deviceRunning: '运行中',
    deviceFault: '故障',
    deviceAlarm: '告警',
    deviceMaintenance: '维护中',
    onlineCount: '在线数',
    offlineCount: '离线数',
    alarmCount: '告警数',
    faultCount: '故障数',
    totalDevice: '设备总数',
    startDevice: '启动设备',
    stopDevice: '停止设备',
    restartDevice: '重启设备',
    configDevice: '配置设备',
    transferDevice: '移交设备',
    batchDelete: '批量删除',
    batchEnable: '批量启用',
    batchDisable: '批量禁用',
    importDevice: '导入设备',
    exportDevice: '导出设备',
    deviceMap: '设备映射',
    deviceType: '设备类型',
    deviceModel: '设备型号',
    deviceGroup: '设备分组',
    deviceProtocol: '通信协议',
    connectionStatus: '连接状态',
    lastHeartbeat: '最后心跳',
  },

  // ============================================
  // 十七、告警相关
  // ============================================
  alarm: {
    alarmList: '告警列表',
    alarmDetail: '告警详情',
    alarmHistory: '告警历史',
    alarmStatistics: '告警统计',
    currentAlarm: '当前告警',
    historicalAlarm: '历史告警',
    alarmLevel: '告警级别',
    alarmType: '告警类型',
    alarmSource: '告警来源',
    alarmContent: '告警内容',
    alarmTime: '告警时间',
    alarmStatus: '告警状态',
    alarmValue: '告警值',
    threshold: '阈值',
    handleAlarm: '处理告警',
    confirmAlarm: '确认告警',
    clearAlarm: '清除告警',
    ignoreAlarm: '忽略告警',
    processAlarm: '处理告警',
    processResult: '处理结果',
    processComment: '处理意见',
    processTime: '处理时间',
    processPerson: '处理人',
    criticalAlarm: '紧急告警',
    seriousAlarm: '严重告警',
    majorAlarm: '重要告警',
    minorAlarm: '一般告警',
    infoAlarm: '提示告警',
    unprocessed: '未处理',
    processed: '已处理',
    acknowledged: '已确认',
    cleared: '已清除',
    ignored: '已忽略',
  },

  // ============================================
  // 十八、规则引擎相关
  // ============================================
  rule: {
    ruleList: '规则列表',
    ruleDetail: '规则详情',
    addRule: '新增规则',
    editRule: '编辑规则',
    deleteRule: '删除规则',
    copyRule: '复制规则',
    enableRule: '启用规则',
    disableRule: '禁用规则',
    startRule: '启动规则',
    stopRule: '停止规则',
    ruleTemplate: '规则模板',
    ruleLog: '规则日志',
    ruleExecution: '规则执行',
    triggerType: '触发类型',
    condition: '条件',
    action: '动作',
    expression: '表达式',
    cronExpression: 'Cron表达式',
    executionCount: '执行次数',
    successCount: '成功次数',
    failureCount: '失败次数',
    lastExecutionTime: '上次执行时间',
    nextExecutionTime: '下次执行时间',
    executionStatus: '执行状态',
    executionResult: '执行结果',
    timeTrigger: '时间触发',
    eventTrigger: '事件触发',
    dataTrigger: '数据触发',
    alarmRule: '告警规则',
    dataProcessingRule: '数据处理规则',
    linkageRule: '联动规则',
  },

  // ============================================
  // 十九、报表相关
  // ============================================
  report: {
    reportList: '报表列表',
    reportDetail: '报表详情',
    addReport: '新增报表',
    editReport: '编辑报表',
    deleteReport: '删除报表',
    viewReport: '查看报表',
    exportReport: '导出报表',
    printReport: '打印报表',
    reportOverview: '报表概览',
    deviceReport: '设备报表',
    alarmReport: '告警报表',
    operationReport: '操作报表',
    customReport: '自定义报表',
    reportTemplate: '报表模板',
    reportPeriod: '报表周期',
    dailyReport: '日报',
    weeklyReport: '周报',
    monthlyReport: '月报',
    yearlyReport: '年报',
    generateReport: '生成报表',
    reportName: '报表名称',
    reportType: '报表类型',
    reportStatus: '报表状态',
    generated: '已生成',
    notGenerated: '未生成',
    generating: '生成中',
  },
}
