<template>
  <div class="student-home" :class="{ 'is-pc': isPCView }">
    <!-- 移动端首页 -->
    <template v-if="!isPCView">
      <!-- 顶部区域 -->
      <div class="home-header">
        <div class="header-bg"></div>
        <div class="header-content">
          <div class="greeting">
            <span class="time-text">{{ timeGreeting }}</span>
            <h1 class="user-name">{{ userName }}</h1>
          </div>
          <div class="avatar">
            <i class="fas fa-user"></i>
          </div>
        </div>
        
        <!-- 统计卡片 -->
        <div class="stats-card">
          <div class="stat-item" @click="goToAssignment('pending')">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待完成</div>
          </div>
          <div class="divider"></div>
          <div class="stat-item" @click="goToAssignment('submitted')">
            <div class="stat-value">{{ stats.submitted }}</div>
            <div class="stat-label">已提交</div>
          </div>
          <div class="divider"></div>
          <div class="stat-item" @click="goToAssignment('graded')">
            <div class="stat-value">{{ stats.graded }}</div>
            <div class="stat-label">已批改</div>
          </div>
        </div>
      </div>
      
      <!-- 最近作业 -->
      <div class="section">
        <div class="section-header">
          <h3><i class="fas fa-clock"></i> 最近作业</h3>
          <span class="more" @click="goToAssignment()">查看全部 <i class="fas fa-angle-right"></i></span>
        </div>
        
        <div class="assignment-list" v-if="recentList.length > 0">
          <div 
            class="assignment-card" 
            v-for="item in recentList" 
            :key="item.id"
            @click="goDetail(item)"
          >
            <div class="card-left">
              <div class="card-icon" :class="getStatusClass(item)">
                <i :class="getStatusIcon(item)"></i>
              </div>
            </div>
            <div class="card-main">
              <h4 class="card-title">{{ item.title }}</h4>
              <p class="card-meta">
                <span>{{ item.subjectName }}</span>
                <span class="dot">·</span>
                <span>{{ item.remainingTime }}</span>
              </p>
            </div>
            <div class="card-right">
              <span class="status-tag" :class="getStatusClass(item)">{{ item.statusText }}</span>
            </div>
          </div>
        </div>
        
        <div class="empty-state" v-else>
          <i class="fas fa-inbox"></i>
          <p>暂无作业</p>
        </div>
      </div>
      
      <!-- 快捷入口 -->
      <div class="section">
        <div class="section-header">
          <h3><i class="fas fa-th-large"></i> 快捷入口</h3>
        </div>
        <div class="quick-actions">
          <div class="action-item" @click="goToAssignment('pending')">
            <div class="action-icon pending">
              <i class="fas fa-edit"></i>
            </div>
            <span>待完成</span>
          </div>
          <div class="action-item" @click="goToAssignment('graded')">
            <div class="action-icon graded">
              <i class="fas fa-check-circle"></i>
            </div>
            <span>查看批改</span>
          </div>
          <div class="action-item" @click="goProfile">
            <div class="action-icon profile">
              <i class="fas fa-user-cog"></i>
            </div>
            <span>个人设置</span>
          </div>
        </div>
      </div>
    </template>
    
    <!-- PC端首页 -->
    <template v-else>
      <div class="pc-home">
        <!-- 欢迎区域 -->
        <div class="welcome-banner">
          <div class="welcome-content">
            <h1>{{ timeGreeting }}，{{ userName }}</h1>
            <p>今天也要加油哦！</p>
          </div>
          <div class="welcome-stats">
            <div class="stat-box" @click="goToAssignment('pending')">
              <span class="num">{{ stats.pending }}</span>
              <span class="label">待完成</span>
            </div>
            <div class="stat-box" @click="goToAssignment('submitted')">
              <span class="num">{{ stats.submitted }}</span>
              <span class="label">已提交</span>
            </div>
            <div class="stat-box" @click="goToAssignment('graded')">
              <span class="num">{{ stats.graded }}</span>
              <span class="label">已批改</span>
            </div>
          </div>
        </div>
        
        <!-- 最近作业 -->
        <div class="recent-section">
          <div class="section-header">
            <h2><i class="fas fa-clock"></i> 最近作业</h2>
            <button class="btn btn-outline" @click="goToAssignment()">
              查看全部 <i class="fas fa-arrow-right"></i>
            </button>
          </div>
          
          <div class="assignment-grid" v-if="recentList.length > 0">
            <div 
              class="assignment-card" 
              v-for="item in recentList" 
              :key="item.id"
              @click="goDetail(item)"
            >
              <div class="card-header">
                <span class="subject-tag">{{ item.subjectName }}</span>
                <span class="status-tag" :class="getStatusClass(item)">{{ item.statusText }}</span>
              </div>
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-desc">{{ item.description || '暂无描述' }}</p>
              <div class="card-footer">
                <span class="time-info">
                  <i class="fas fa-clock"></i> {{ item.remainingTime }}
                </span>
                <span class="action-text">查看详情 <i class="fas fa-arrow-right"></i></span>
              </div>
            </div>
          </div>
          
          <div class="empty-state" v-else>
            <i class="fas fa-inbox"></i>
            <h3>暂无作业</h3>
            <p>老师还没有布置作业，休息一下吧~</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getStudentAssignmentList } from '../../api/assignment';
import { useResponsive } from '../../utils/responsive';

const router = useRouter();
const { isPCView } = useResponsive();

const userName = computed(() => localStorage.getItem('realName') || '同学');

const timeGreeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 9) return '早上好';
  if (hour < 12) return '上午好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  if (hour < 22) return '晚上好';
  return '夜深了';
});

const stats = ref({
  pending: 0,
  submitted: 0,
  graded: 0
});

const recentList = ref([]);

const loadData = async () => {
  try {
    // 学生端使用专用接口，返回带提交状态的列表
    const list = await getStudentAssignmentList() || [];
    
    // 计算统计
    stats.value.pending = list.filter(a => a.submissionStatus === 0).length;
    stats.value.submitted = list.filter(a => a.submissionStatus === 1).length;
    stats.value.graded = list.filter(a => a.submissionStatus === 2).length;
    
    // 取最近5条
    recentList.value = list.slice(0, 5);
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

const getStatusClass = (item) => {
  if (item.submissionStatus === 2) return 'graded';
  if (item.submissionStatus === 1) return 'submitted';
  if (item.status === 2) return 'expired';
  return 'pending';
};

const getStatusIcon = (item) => {
  if (item.submissionStatus === 2) return 'fas fa-check-circle';
  if (item.submissionStatus === 1) return 'fas fa-hourglass-half';
  if (item.status === 2) return 'fas fa-times-circle';
  return 'fas fa-edit';
};

const goToAssignment = (tab) => {
  if (tab) {
    router.push({ path: '/student/assignment', query: { tab } });
  } else {
    router.push('/student/assignment');
  }
};

const goDetail = (item) => {
  router.push(`/student/assignment/${item.id}`);
};

const goProfile = () => {
  router.push('/student/profile');
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.student-home {
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 移动端样式 ========== */
.home-header {
  position: relative;
  padding-bottom: 60px;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 180px;
  background: var(--gradient-primary);
  border-radius: 0 0 30px 30px;
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 24px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.greeting {
  color: var(--white);
}

.time-text {
  font-size: 14px;
  opacity: 0.9;
}

.greeting .user-name {
  font-size: 24px;
  font-weight: 700;
  margin-top: 4px;
}

.avatar {
  width: 48px;
  height: 48px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
  font-size: 20px;
}

.stats-card {
  position: relative;
  z-index: 2;
  margin: 0 20px;
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 20px;
  display: flex;
  box-shadow: var(--shadow-lg);
}

.stat-item {
  flex: 1;
  text-align: center;
  cursor: pointer;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary);
}

.stat-label {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 4px;
}

.divider {
  width: 1px;
  background: var(--gray-200);
  margin: 0 16px;
}

.section {
  padding: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h3 i {
  color: var(--primary);
}

.more {
  font-size: 13px;
  color: var(--gray-500);
  cursor: pointer;
}

.assignment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.assignment-card {
  background: var(--white);
  border-radius: var(--radius);
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.assignment-card:active {
  transform: scale(0.98);
}

.card-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.card-icon.pending {
  background: #fef3c7;
  color: #d97706;
}

.card-icon.submitted {
  background: #dbeafe;
  color: #2563eb;
}

.card-icon.graded {
  background: #d1fae5;
  color: #059669;
}

.card-icon.expired {
  background: #fee2e2;
  color: #dc2626;
}

.card-main {
  flex: 1;
  min-width: 0;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--gray-800);
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-meta {
  font-size: 12px;
  color: var(--gray-500);
}

.dot {
  margin: 0 6px;
}

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: var(--radius-full);
}

.status-tag.pending {
  background: #fef3c7;
  color: #d97706;
}

.status-tag.submitted {
  background: #dbeafe;
  color: #2563eb;
}

.status-tag.graded {
  background: #d1fae5;
  color: #059669;
}

.status-tag.expired {
  background: #fee2e2;
  color: #dc2626;
}

.quick-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.action-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.action-icon.pending {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: var(--white);
}

.action-icon.graded {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
  color: var(--white);
}

.action-icon.profile {
  background: linear-gradient(135deg, #818cf8 0%, #6366f1 100%);
  color: var(--white);
}

.action-item span {
  font-size: 12px;
  color: var(--gray-600);
}

/* ========== PC端样式 ========== */
.pc-home {
  max-width: 1000px;
  margin: 0 auto;
}

.welcome-banner {
  background: var(--gradient-primary);
  border-radius: var(--radius-xl);
  padding: 32px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.welcome-content h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--white);
  margin-bottom: 8px;
}

.welcome-content p {
  color: rgba(255,255,255,0.9);
  font-size: 16px;
}

.welcome-stats {
  display: flex;
  gap: 24px;
}

.stat-box {
  background: rgba(255,255,255,0.2);
  border-radius: var(--radius-lg);
  padding: 16px 28px;
  text-align: center;
  backdrop-filter: blur(10px);
  cursor: pointer;
  transition: transform 0.2s;
}

.stat-box:hover {
  transform: translateY(-2px);
}

.stat-box .num {
  display: block;
  font-size: 32px;
  font-weight: 700;
  color: var(--white);
}

.stat-box .label {
  font-size: 14px;
  color: rgba(255,255,255,0.9);
  margin-top: 4px;
}

.recent-section .section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.recent-section .section-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 10px;
}

.recent-section .section-header h2 i {
  color: var(--primary);
}

.assignment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.pc-home .assignment-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 24px;
  cursor: pointer;
  transition: all 0.2s;
  display: block;
}

.pc-home .assignment-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.pc-home .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.subject-tag {
  font-size: 12px;
  font-weight: 500;
  padding: 4px 10px;
  background: var(--gray-100);
  color: var(--gray-600);
  border-radius: var(--radius-full);
}

.pc-home .card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 8px;
}

.card-desc {
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--gray-100);
}

.time-info {
  font-size: 13px;
  color: var(--gray-500);
}

.time-info i {
  margin-right: 6px;
}

.action-text {
  font-size: 13px;
  font-weight: 500;
  color: var(--primary);
}

.action-text i {
  margin-left: 4px;
  transition: transform 0.2s;
}

.pc-home .assignment-card:hover .action-text i {
  transform: translateX(4px);
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-state i {
  font-size: 48px;
  color: var(--gray-300);
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 16px;
  color: var(--gray-600);
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--gray-400);
}
</style>

