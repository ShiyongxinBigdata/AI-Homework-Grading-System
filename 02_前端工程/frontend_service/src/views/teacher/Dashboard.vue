<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-card">
        <div class="welcome-content">
          <h1>{{ greeting }}，{{ teacherName }}</h1>
          <p>{{ currentDate }}</p>
        </div>
        <div class="welcome-illustration">
          <i class="fas fa-chalkboard-teacher"></i>
        </div>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon blue">
          <i class="fas fa-book-open"></i>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalAssignments }}</span>
          <span class="stat-label">已发布作业</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon green">
          <i class="fas fa-paper-plane"></i>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalSubmissions }}</span>
          <span class="stat-label">收到提交</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon orange">
          <i class="fas fa-hourglass-half"></i>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingGrading }}</span>
          <span class="stat-label">待批改</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon purple">
          <i class="fas fa-check-circle"></i>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.gradedCount }}</span>
          <span class="stat-label">已批改</span>
        </div>
      </div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2 class="section-title"><i class="fas fa-bolt"></i> 快捷操作</h2>
      <div class="action-grid">
        <div class="action-card" @click="goPublish">
          <div class="action-icon">
            <i class="fas fa-plus-circle"></i>
          </div>
          <div class="action-text">
            <h3>发布作业</h3>
            <p>创建新的作业任务</p>
          </div>
          <i class="fas fa-arrow-right"></i>
        </div>
        
        <div class="action-card" @click="goAssignments">
          <div class="action-icon">
            <i class="fas fa-list-alt"></i>
          </div>
          <div class="action-text">
            <h3>作业管理</h3>
            <p>查看和管理所有作业</p>
          </div>
          <i class="fas fa-arrow-right"></i>
        </div>
        
        <div class="action-card" @click="goStudents">
          <div class="action-icon">
            <i class="fas fa-users"></i>
          </div>
          <div class="action-text">
            <h3>学生管理</h3>
            <p>管理班级学生信息</p>
          </div>
          <i class="fas fa-arrow-right"></i>
        </div>
      </div>
    </div>
    
    <!-- 最近作业 -->
    <div class="recent-section">
      <div class="section-header">
        <h2 class="section-title"><i class="fas fa-clock"></i> 最近作业</h2>
        <button class="btn btn-outline" @click="goAssignments">
          查看全部 <i class="fas fa-arrow-right"></i>
        </button>
      </div>
      
      <div class="assignment-table" v-if="recentAssignments.length > 0">
        <table>
          <thead>
            <tr>
              <th>作业标题</th>
              <th>科目</th>
              <th>状态</th>
              <th>提交数</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in recentAssignments" :key="item.id">
              <td class="title-cell">{{ item.title }}</td>
              <td>{{ item.subjectName }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(item.status)">
                  {{ getStatusText(item.status) }}
                </span>
              </td>
              <td>{{ item.submissionCount || 0 }}</td>
              <td>{{ formatDate(item.createdTime) }}</td>
              <td>
                <button class="btn-action" @click="viewSubmissions(item.id)">
                  <i class="fas fa-eye"></i> 查看
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <div class="empty-state" v-else>
        <i class="fas fa-inbox"></i>
        <h3>暂无作业</h3>
        <p>点击上方"发布作业"按钮创建您的第一个作业</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getAssignmentList } from '../../api/assignment';

const router = useRouter();

const teacherName = computed(() => localStorage.getItem('realName') || '老师');

const greeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 9) return '早上好';
  if (hour < 12) return '上午好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  return '晚上好';
});

const currentDate = computed(() => {
  const now = new Date();
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' };
  return now.toLocaleDateString('zh-CN', options);
});

const stats = ref({
  totalAssignments: 0,
  totalSubmissions: 0,
  pendingGrading: 0,
  gradedCount: 0
});

const recentAssignments = ref([]);

const loadData = async () => {
  try {
    // request.js 响应拦截器已返回 res.data
    // 后端返回分页对象，实际数据在 records 字段
    const data = await getAssignmentList();
    const list = data?.records || [];
    
    stats.value.totalAssignments = list.length;
    // 取最近5条
    recentAssignments.value = list.slice(0, 5);
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

const getStatusClass = (status) => {
  if (status === 1) return 'active';
  if (status === 2) return 'expired';
  return 'draft';
};

const getStatusText = (status) => {
  if (status === 1) return '进行中';
  if (status === 2) return '已截止';
  return '草稿';
};

const formatDate = (dateStr) => {
  if (!dateStr) return '--';
  const date = new Date(dateStr);
  return date.toLocaleDateString('zh-CN');
};

const goPublish = () => {
  router.push('/teacher/assignment/create');
};

const goAssignments = () => {
  router.push('/teacher/assignment');
};

const goStudents = () => {
  router.push('/teacher/students');
};

const viewSubmissions = (id) => {
  router.push(`/teacher/assignment/${id}/submissions`);
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
}

/* ========== 欢迎区域 ========== */
.welcome-card {
  background: var(--gradient-primary);
  border-radius: var(--radius-xl);
  padding: 32px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--white);
  margin-bottom: 32px;
}

.welcome-content h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.welcome-content p {
  font-size: 15px;
  opacity: 0.9;
}

.welcome-illustration i {
  font-size: 80px;
  opacity: 0.3;
}

/* ========== 统计卡片 ========== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: var(--shadow);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.blue { background: #dbeafe; color: #2563eb; }
.stat-icon.green { background: #d1fae5; color: #059669; }
.stat-icon.orange { background: #fef3c7; color: #d97706; }
.stat-icon.purple { background: #ede9fe; color: #7c3aed; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-900);
}

.stat-label {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 4px;
}

/* ========== 快捷操作 ========== */
.quick-actions {
  margin-bottom: 32px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.section-title i {
  color: var(--primary);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.action-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: var(--shadow);
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.action-card .action-icon {
  width: 52px;
  height: 52px;
  background: var(--gradient-primary);
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: var(--white);
}

.action-text {
  flex: 1;
}

.action-text h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-800);
  margin-bottom: 4px;
}

.action-text p {
  font-size: 13px;
  color: var(--gray-500);
}

.action-card > i {
  color: var(--gray-400);
  transition: transform 0.2s;
}

.action-card:hover > i {
  transform: translateX(4px);
  color: var(--primary);
}

/* ========== 最近作业 ========== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.assignment-table {
  background: var(--white);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow);
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 16px 20px;
  text-align: left;
}

th {
  background: var(--gray-50);
  font-size: 13px;
  font-weight: 600;
  color: var(--gray-600);
  border-bottom: 1px solid var(--gray-200);
}

td {
  font-size: 14px;
  color: var(--gray-700);
  border-bottom: 1px solid var(--gray-100);
}

tr:last-child td {
  border-bottom: none;
}

tr:hover {
  background: var(--gray-50);
}

.title-cell {
  font-weight: 500;
  color: var(--gray-900);
}

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: var(--radius-full);
}

.status-tag.active { background: #d1fae5; color: #059669; }
.status-tag.expired { background: #fee2e2; color: #dc2626; }
.status-tag.draft { background: #e2e8f0; color: #64748b; }

.btn-action {
  background: var(--gray-100);
  border: none;
  padding: 8px 14px;
  border-radius: var(--radius);
  font-size: 13px;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
}

.btn-action:hover {
  background: var(--primary);
  color: var(--white);
}

.btn-action i {
  margin-right: 4px;
}

/* ========== 空状态 ========== */
.empty-state {
  background: var(--white);
  border-radius: var(--radius-lg);
  text-align: center;
  padding: 60px 20px;
  box-shadow: var(--shadow);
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

