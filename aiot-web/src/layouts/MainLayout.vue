<template>
  <el-container class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <!-- Logo和系统名称 -->
        <div class="logo">
          <el-icon class="logo-icon"><DataLine /></el-icon>
          <span class="system-name">AIOT工业物联网平台</span>
        </div>
      </div>

      <div class="header-right">
        <!-- 当前时间显示 -->
        <div class="current-time">
          <el-icon><Clock /></el-icon>
          <span>{{ currentTime }}</span>
        </div>

        <!-- 用户信息 -->
        <el-dropdown @command="handleUserCommand" trigger="click">
          <span class="user-info">
            <el-avatar :size="32" icon="UserFilled" />
            <span class="username">{{ userStore.userName }}</span>
            <el-icon class="arrow"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="password">
                <el-icon><Lock /></el-icon>
                修改密码
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="main-container">
      <!-- 左侧菜单栏 -->
      <el-aside class="aside" :width="isCollapse ? '64px' : '220px'">
        <!-- 菜单折叠按钮 -->
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon :size="20">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>

        <!-- 导航菜单 -->
        <el-menu
          :default-active="activeMenu"
          class="side-menu"
          :collapse="isCollapse"
          :router="true"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <!-- 遍历菜单项 -->
          <template v-for="menu in menus" :key="menu.path">
            <!-- 有子菜单的菜单项 -->
            <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path">
              <template #title>
                <el-icon>
                  <component :is="menu.icon" />
                </el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.path"
                :index="child.path"
                v-show="!child.hidden"
              >
                <el-icon>
                  <component :is="child.icon" />
                </el-icon>
                <template #title>{{ child.name }}</template>
              </el-menu-item>
            </el-sub-menu>

            <!-- 没有子菜单的菜单项 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon>
                <component :is="menu.icon" />
              </el-icon>
              <template #title>{{ menu.name }}</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <!-- 主内容区域 -->
      <el-main class="main">
        <!-- 面包屑导航 -->
        <div class="breadcrumb" v-if="showBreadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumb" :key="item.path">
              {{ item.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <!-- 页面内容 -->
        <div class="content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { menus } from '@/config/menu'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

// 使用路由和用户Store
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 是否折叠菜单
const isCollapse = ref(false)

// 当前时间
const currentTime = ref('')

// 定时器引用
let timeInterval = null

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 是否显示面包屑
const showBreadcrumb = computed(() => {
  return route.path !== '/home' && route.meta.title
})

// 面包屑数据
const breadcrumb = computed(() => {
  // 获取嵌套的路由信息
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched
})

/**
 * 切换菜单折叠状态
 */
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

/**
 * 处理用户下拉菜单命令
 * @param {String} command - 命令标识
 */
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      // 跳转到个人中心
      ElMessage.info('个人中心功能开发中')
      break
    case 'password':
      // 修改密码
      ElMessage.info('修改密码功能开发中')
      break
    case 'logout':
      // 退出登录
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        router.push('/login')
      } catch {
        // 用户取消操作
      }
      break
  }
}

/**
 * 更新当前时间
 */
const updateTime = () => {
  currentTime.value = dayjs().format('YYYY年MM月DD日 HH:mm:ss')
}

// 组件挂载时启动时钟
onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style lang="scss" scoped>
// 主布局容器
.main-layout {
  width: 100%;
  height: 100vh;
  flex-direction: column;
}

// 顶部导航栏样式
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #001529;
  color: #fff;
  padding: 0 20px;
  height: 60px;
  line-height: 60px;

  .header-left {
    display: flex;
    align-items: center;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 10px;

    .logo-icon {
      font-size: 28px;
      color: #409EFF;
    }

    .system-name {
      font-size: 20px;
      font-weight: bold;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 30px;
  }

  .current-time {
    display: flex;
    align-items: center;
    gap: 5px;
    font-size: 14px;
    color: #ccc;
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 0 10px;
    border-radius: 4px;
    transition: background-color 0.3s;

    &:hover {
      background-color: rgba(255, 255, 255, 0.1);
    }

    .username {
      font-size: 14px;
    }

    .arrow {
      font-size: 12px;
    }
  }
}

// 主容器样式
.main-container {
  flex: 1;
  overflow: hidden;
}

// 侧边栏样式
.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;

  .collapse-btn {
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #fff;
    background-color: #263445;
    border-bottom: 1px solid #3d4a5c;

    &:hover {
      background-color: #3d4a5c;
    }
  }

  .side-menu {
    border-right: none;

    &:not(.el-menu--collapse) {
      width: 220px;
    }
  }
}

// 主内容区域样式
.main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;

  .breadcrumb {
    margin-bottom: 20px;
    padding: 15px;
    background-color: #fff;
    border-radius: 4px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  }

  .content {
    min-height: calc(100vh - 180px);
  }
}

// 路由切换动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>