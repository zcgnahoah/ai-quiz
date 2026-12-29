<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <span class="dot"></span>
        <div>
          <div class="logo-title">AI 刷题小站</div>
          <div class="logo-sub">Java 后端面试</div>
        </div>
      </div>

      <el-menu :default-active="activePath" router class="menu">
        <el-menu-item index="/practice">
          <el-icon><EditPen /></el-icon>
          <span>刷题</span>
        </el-menu-item>
        <el-menu-item index="/ai">
          <el-icon><ChatDotRound /></el-icon>
          <span>AI 问答</span>
        </el-menu-item>
        <el-menu-item index="/wrong">
          <el-icon><Warning /></el-icon>
          <span>错题本</span>
        </el-menu-item>
        <el-menu-item index="/favorite">
          <el-icon><Star /></el-icon>
          <span>我的收藏</span>
        </el-menu-item>
        <el-menu-item index="/stats">
          <el-icon><DataAnalysis /></el-icon>
          <span>刷题统计</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ title }}</div>
        <el-dropdown @command="onCommand">
          <span class="user">
            <el-avatar :size="28" style="background: #4f6b9a">
              {{ (user.nickname || user.username || '?').slice(0, 1) }}
            </el-avatar>
            <span class="user-name">{{ user.nickname || user.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="stats">刷题统计</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const activePath = computed(() => '/' + (route.path.split('/')[1] || 'practice'))
const title = computed(() => route.meta.title || '刷题')

const onCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  } else if (command === 'stats') {
    router.push('/stats')
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #fff;
  border-right: 1px solid #ececea;
  display: flex;
  flex-direction: column;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  border-bottom: 1px solid #f0f0ee;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #4f6b9a;
}

.logo-title {
  font-size: 15px;
  font-weight: 600;
}

.logo-sub {
  font-size: 11px;
  color: #9aa0a6;
  margin-top: 2px;
}

.menu {
  border-right: none;
  flex: 1;
}

.header {
  background: #fff;
  border-bottom: 1px solid #ececea;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.user-name {
  font-size: 13px;
  color: #1a1b1c;
}

.main {
  padding: 20px;
  overflow-y: auto;
}
</style>
