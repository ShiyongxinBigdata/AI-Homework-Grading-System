<template>
  <div class="teacher-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <i class="fas fa-graduation-cap"></i>
        <span class="logo-text" v-show="!sidebarCollapsed">智慧作业</span>
      </div>
      
      <nav class="sidebar-nav">
        <router-link 
          to="/teacher/dashboard" 
          class="nav-item" 
          :class="{ active: menuKey === 'dashboard' }"
        >
          <i class="fas fa-chart-pie"></i>
          <span v-show="!sidebarCollapsed">仪表盘</span>
        </router-link>
        
        <router-link 
          to="/teacher/assignment" 
          class="nav-item" 
          :class="{ active: menuKey === 'assignment' }"
        >
          <i class="fas fa-book-open"></i>
          <span v-show="!sidebarCollapsed">作业管理</span>
        </router-link>
        
        <router-link 
          to="/teacher/students" 
          class="nav-item" 
          :class="{ active: menuKey === 'students' }"
        >
          <i class="fas fa-users"></i>
          <span v-show="!sidebarCollapsed">学生管理</span>
        </router-link>
        
        <router-link 
          to="/teacher/settings" 
          class="nav-item" 
          :class="{ active: menuKey === 'settings' }"
        >
          <i class="fas fa-cog"></i>
          <span v-show="!sidebarCollapsed">系统设置</span>
        </router-link>
      </nav>
      
      <div class="sidebar-footer">
        <button class="collapse-btn" @click="toggleSidebar">
          <i :class="sidebarCollapsed ? 'fas fa-angle-right' : 'fas fa-angle-left'"></i>
        </button>
      </div>
    </aside>
    
    <!-- 主内容区 -->
    <div class="main-wrapper">
      <!-- 顶部栏 -->
      <header class="topbar">
        <div class="topbar-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
        </div>
        <div class="topbar-right">
          <div class="user-info" @click="showUserMenu = !showUserMenu">
            <span class="user-name">{{ userName }}</span>
            <div class="user-avatar">
              <i class="fas fa-user-tie"></i>
            </div>
            <i class="fas fa-chevron-down"></i>
          </div>
          
          <!-- 用户菜单 -->
          <div class="user-menu" v-show="showUserMenu" @mouseleave="showUserMenu = false">
            <div class="menu-item" @click="handleLogout">
              <i class="fas fa-sign-out-alt"></i> 退出登录
            </div>
          </div>
        </div>
      </header>
      
      <!-- 内容区 -->
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { showConfirmDialog } from 'vant';

const router = useRouter();
const route = useRoute();

const sidebarCollapsed = ref(false);
const showUserMenu = ref(false);

const menuKey = computed(() => route.meta.menuKey || 'dashboard');
const pageTitle = computed(() => route.meta.title || '仪表盘');
const userName = computed(() => localStorage.getItem('realName') || '老师');

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;
};

const handleLogout = async () => {
  try {
    await showConfirmDialog({
      title: '确认退出',
      message: '确定要退出登录吗？'
    });
    
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    localStorage.removeItem('realName');
    router.push('/login');
  } catch {
    // 用户取消
  }
};
</script>

<style scoped>
.teacher-layout {
  display: flex;
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 侧边栏 ========== */
.sidebar {
  width: 240px;
  background: var(--gray-900);
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar.collapsed {
  width: 72px;
}

.sidebar-header {
  height: 64px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid var(--gray-700);
}

.sidebar-header i {
  font-size: 28px;
  color: var(--primary-light);
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: var(--white);
  white-space: nowrap;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
}

.sidebar .nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: var(--radius);
  color: var(--gray-400);
  text-decoration: none;
  font-weight: 500;
  margin-bottom: 4px;
  transition: all 0.2s;
}

.sidebar .nav-item i {
  font-size: 18px;
  width: 24px;
  text-align: center;
}

.sidebar .nav-item:hover {
  background: var(--gray-800);
  color: var(--white);
}

.sidebar .nav-item.active {
  background: var(--primary);
  color: var(--white);
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--gray-700);
}

.collapse-btn {
  width: 100%;
  padding: 10px;
  background: var(--gray-800);
  border: none;
  border-radius: var(--radius-sm);
  color: var(--gray-400);
  cursor: pointer;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background: var(--gray-700);
  color: var(--white);
}

/* ========== 主内容区 ========== */
.main-wrapper {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.3s;
}

.sidebar.collapsed + .main-wrapper {
  margin-left: 72px;
}

/* ========== 顶部栏 ========== */
.topbar {
  height: 64px;
  background: var(--white);
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--gray-200);
  position: sticky;
  top: 0;
  z-index: 50;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
}

.topbar-right {
  position: relative;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: var(--radius);
  transition: background 0.2s;
}

.user-info:hover {
  background: var(--gray-100);
}

.user-name {
  color: var(--gray-700);
  font-weight: 500;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
}

.user-info > i {
  color: var(--gray-400);
  font-size: 12px;
}

.user-menu {
  position: absolute;
  right: 0;
  top: 100%;
  margin-top: 8px;
  background: var(--white);
  border-radius: var(--radius);
  box-shadow: var(--shadow-lg);
  min-width: 160px;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  color: var(--gray-700);
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:hover {
  background: var(--gray-100);
}

.menu-item i {
  color: var(--gray-500);
}

/* ========== 内容区 ========== */
.content {
  flex: 1;
  padding: 24px;
}
</style>

