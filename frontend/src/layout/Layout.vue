<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <div class="logo-icon">HR</div>
        <div class="logo-text">
          <span class="logo-name">玉俊人力</span>
          <span class="logo-sub">HRMS 管理系统</span>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="side-menu"
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>

      <!-- 侧边栏底部用户信息 -->
      <div class="sidebar-footer">
        <div class="footer-avatar">{{ avatarText }}</div>
        <div class="footer-meta">
          <div class="footer-name">{{ user?.name || '管理员' }}</div>
          <div class="footer-role">系统管理员</div>
        </div>
        <el-tooltip content="退出登录" placement="top">
          <el-icon class="footer-logout" @click="handleCommand('logout')"><SwitchButton /></el-icon>
        </el-tooltip>
      </div>
    </el-aside>

    <el-container class="main-wrap">
      <!-- 顶栏 -->
      <el-header height="60px" class="header">
        <div class="header-left">
          <span class="page-title">{{ route.meta.title }}</span>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <div class="today">{{ today }}</div>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="34" class="user-avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ user?.name || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <el-icon><User /></el-icon> 账号：{{ user?.username }}
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getUser, clearAuth } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const user = getUser()

const menus = [
  { path: '/dashboard', title: '工作台', icon: 'Odometer' },
  { path: '/statistics', title: '数据统计', icon: 'DataAnalysis' },
  { path: '/employees', title: '员工管理', icon: 'User' },
  { path: '/departments', title: '部门管理', icon: 'OfficeBuilding' },
  { path: '/attendance', title: '考勤管理', icon: 'Calendar' },
  { path: '/salary', title: '薪资管理', icon: 'Money' },
  { path: '/performance', title: '绩效考核', icon: 'Trophy' },
  { path: '/recruitment', title: '招聘管理', icon: 'Avatar' },
  { path: '/training', title: '培训管理', icon: 'Reading' },
  { path: '/leave', title: '请假管理', icon: 'Timer' }
]

const activeMenu = computed(() => route.path)
const avatarText = computed(() => (user?.name || '管').slice(0, 1))
const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
})

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      clearAuth()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

/* ---------- 侧边栏 ---------- */
.sidebar {
  background: linear-gradient(180deg, #0f172a 0%, #16233f 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 9px;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: #fff;
  font-weight: 800;
  font-size: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  letter-spacing: 0.5px;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.logo-name {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.2;
}

.logo-sub {
  color: #64748b;
  font-size: 11px;
  letter-spacing: 1px;
}

.side-menu {
  flex: 1;
  border-right: none;
  padding: 10px 8px;
}

.side-menu :deep(.el-menu-item) {
  height: 46px;
  border-radius: 8px;
  margin-bottom: 4px;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08);
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #2563eb, #3b82f6);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.35);
}

.side-menu :deep(.el-menu-item .el-icon) {
  font-size: 17px;
}

.side-menu :deep(.el-menu-item.is-active)::before {
  content: "";
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  border-radius: 0 3px 3px 0;
  background: #fff;
}

/* 侧边栏底部 */
.sidebar-footer {
  padding: 12px 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  display: flex;
  align-items: center;
  gap: 10px;
}

.footer-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.footer-meta {
  flex: 1;
  min-width: 0;
}

.footer-name {
  color: #e2e8f0;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.3;
}

.footer-role {
  color: #64748b;
  font-size: 11px;
}

.footer-logout {
  color: #64748b;
  font-size: 16px;
  cursor: pointer;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
}

.footer-logout:hover {
  color: #f87171;
  background: rgba(248, 113, 113, 0.12);
}

/* 页面切换过渡 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ---------- 顶栏 ---------- */
.main-wrap {
  min-width: 0;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e8edf4;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 17px;
  font-weight: 600;
  color: #0f172a;
}

.breadcrumb :deep(.el-breadcrumb__inner) {
  color: #94a3b8;
  font-size: 13px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.today {
  font-size: 13px;
  color: #64748b;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f1f5f9;
}

.user-avatar {
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  color: #1e293b;
  font-weight: 500;
}

/* ---------- 内容区 ---------- */
.content {
  padding: 20px 24px;
  overflow-y: auto;
  background: #f1f4f9;
}
</style>
