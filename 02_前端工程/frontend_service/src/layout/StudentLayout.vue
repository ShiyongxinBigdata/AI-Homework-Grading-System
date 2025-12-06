<template>
  <div class="student-layout" :class="{ 'is-pc': isPCView }">
    <!-- 移动端布局 -->
    <template v-if="!isPCView">
      <div class="mobile-content">
        <router-view />
      </div>
      <van-tabbar v-model="activeTab" @change="onTabChange" fixed>
        <van-tabbar-item name="home" icon="wap-home-o">首页</van-tabbar-item>
        <van-tabbar-item name="assignment" icon="todo-list-o">作业</van-tabbar-item>
        <van-tabbar-item name="profile" icon="user-o">我的</van-tabbar-item>
      </van-tabbar>
    </template>
    
    <!-- PC端布局 -->
    <template v-else>
      <header class="pc-header">
        <div class="header-left">
          <i class="fas fa-graduation-cap"></i>
          <span class="logo-text">智慧作业</span>
        </div>
        <nav class="header-nav">
          <router-link to="/student/home" class="nav-item" :class="{ active: currentRoute === 'home' }">
            <i class="fas fa-home"></i> 首页
          </router-link>
          <router-link to="/student/assignment" class="nav-item" :class="{ active: currentRoute === 'assignment' }">
            <i class="fas fa-book-open"></i> 我的作业
          </router-link>
        </nav>
        <div class="header-right">
          <span class="user-name">{{ userName }}</span>
          <div class="user-avatar" @click="goProfile">
            <i class="fas fa-user"></i>
          </div>
        </div>
      </header>
      <main class="pc-main">
        <router-view />
      </main>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useResponsive } from '../utils/responsive';

const router = useRouter();
const route = useRoute();
const { isPCView } = useResponsive();

const activeTab = ref('home');
const userName = computed(() => localStorage.getItem('realName') || '同学');

const currentRoute = computed(() => {
  const path = route.path;
  if (path.includes('/assignment')) return 'assignment';
  if (path.includes('/profile')) return 'profile';
  return 'home';
});

// 监听路由变化，同步TabBar
watch(() => route.meta.tabIndex, (index) => {
  if (index === 0) activeTab.value = 'home';
  else if (index === 1) activeTab.value = 'assignment';
  else if (index === 2) activeTab.value = 'profile';
}, { immediate: true });

const onTabChange = (name) => {
  router.push(`/student/${name}`);
};

const goProfile = () => {
  router.push('/student/profile');
};
</script>

<style scoped>
.student-layout {
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 移动端 ========== */
.mobile-content {
  padding-bottom: 50px;
  min-height: 100vh;
}

/* ========== PC端 ========== */
.student-layout.is-pc {
  display: flex;
  flex-direction: column;
}

.pc-header {
  background: var(--white);
  height: 64px;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--gray-200);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left i {
  font-size: 28px;
  color: var(--primary);
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--gray-900);
}

.header-nav {
  display: flex;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: var(--radius);
  color: var(--gray-600);
  text-decoration: none;
  font-weight: 500;
  transition: all 0.2s;
}

.nav-item:hover {
  background: var(--gray-100);
}

.nav-item.active {
  background: var(--primary);
  color: var(--white);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  color: var(--gray-600);
  font-size: 14px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
  cursor: pointer;
  transition: transform 0.2s;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.pc-main {
  flex: 1;
  padding: 24px 32px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}
</style>

