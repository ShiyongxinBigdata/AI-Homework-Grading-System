<template>
  <div class="assignment-page" :class="{ 'is-pc': isPCView }">
    <!-- 移动端 -->
    <template v-if="!isPCView">
      <!-- 顶部 -->
      <div class="page-header">
        <h1>我的作业</h1>
      </div>
      
      <!-- Tab切换 -->
      <div class="tabs-wrapper">
        <div class="tabs">
          <div 
            class="tab-item" 
            :class="{ active: currentTab === 'pending' }"
            @click="switchTab('pending')"
          >
            待完成
            <span class="count" v-if="pendingList.length">{{ pendingList.length }}</span>
          </div>
          <div 
            class="tab-item" 
            :class="{ active: currentTab === 'submitted' }"
            @click="switchTab('submitted')"
          >
            已提交
            <span class="count" v-if="submittedList.length">{{ submittedList.length }}</span>
          </div>
          <div 
            class="tab-item" 
            :class="{ active: currentTab === 'graded' }"
            @click="switchTab('graded')"
          >
            已批改
            <span class="count" v-if="gradedList.length">{{ gradedList.length }}</span>
          </div>
        </div>
      </div>
      
      <!-- 列表内容 -->
      <div class="list-content">
        <template v-if="currentList.length > 0">
          <div 
            class="assignment-card" 
            v-for="item in currentList" 
            :key="item.id"
            @click="goDetail(item)"
          >
            <div class="card-top">
              <span class="subject">{{ item.subjectName }}</span>
              <span class="status-tag" :class="getStatusClass(item)">{{ item.statusText }}</span>
            </div>
            <h3 class="title">{{ item.title }}</h3>
            <p class="desc" v-if="item.description">{{ item.description }}</p>
            <div class="card-footer">
              <span class="time">
                <i class="fas fa-clock"></i> {{ item.remainingTime }}
              </span>
              <span class="score" v-if="item.submissionStatus === 2">
                <i class="fas fa-star"></i> {{ item.totalScore || '--' }}分
              </span>
            </div>
          </div>
        </template>
        
        <div class="empty-state" v-else>
          <i class="fas fa-inbox"></i>
          <p>{{ emptyText }}</p>
        </div>
      </div>
    </template>
    
    <!-- PC端 -->
    <template v-else>
      <div class="pc-assignment">
        <!-- 页面标题 -->
        <div class="page-title-bar">
          <h1>我的作业</h1>
        </div>
        
        <!-- Tab切换 -->
        <div class="pc-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: currentTab === 'pending' }"
            @click="switchTab('pending')"
          >
            <i class="fas fa-edit"></i>
            待完成
            <span class="badge" v-if="pendingList.length">{{ pendingList.length }}</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: currentTab === 'submitted' }"
            @click="switchTab('submitted')"
          >
            <i class="fas fa-hourglass-half"></i>
            已提交
            <span class="badge" v-if="submittedList.length">{{ submittedList.length }}</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: currentTab === 'graded' }"
            @click="switchTab('graded')"
          >
            <i class="fas fa-check-circle"></i>
            已批改
            <span class="badge" v-if="gradedList.length">{{ gradedList.length }}</span>
          </button>
        </div>
        
        <!-- 作业列表 -->
        <div class="assignment-grid" v-if="currentList.length > 0">
          <div 
            class="assignment-card" 
            v-for="item in currentList" 
            :key="item.id"
            @click="goDetail(item)"
          >
            <div class="card-header">
              <span class="subject-tag">{{ item.subjectName }}</span>
              <span class="status-tag" :class="getStatusClass(item)">{{ item.statusText }}</span>
            </div>
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.description || '暂无描述' }}</p>
            <div class="card-meta">
              <span class="time-info">
                <i class="fas fa-clock"></i> {{ item.remainingTime }}
              </span>
              <span class="score-info" v-if="item.submissionStatus === 2">
                <i class="fas fa-star"></i> 得分：{{ item.totalScore || '--' }}
              </span>
            </div>
            <div class="card-action">
              <span>查看详情</span>
              <i class="fas fa-arrow-right"></i>
            </div>
          </div>
        </div>
        
        <div class="empty-state" v-else>
          <i class="fas fa-inbox"></i>
          <h3>{{ emptyText }}</h3>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { getStudentAssignmentList } from '../../api/assignment';
import { useResponsive } from '../../utils/responsive';

const router = useRouter();
const route = useRoute();
const { isPCView } = useResponsive();

const currentTab = ref('pending');
const allList = ref([]);
const loading = ref(false);

// 根据Tab过滤列表
const pendingList = computed(() => 
  allList.value.filter(a => a.submissionStatus === 0)
);

const submittedList = computed(() => 
  allList.value.filter(a => a.submissionStatus === 1)
);

const gradedList = computed(() => 
  allList.value.filter(a => a.submissionStatus === 2)
);

const currentList = computed(() => {
  if (currentTab.value === 'pending') return pendingList.value;
  if (currentTab.value === 'submitted') return submittedList.value;
  return gradedList.value;
});

const emptyText = computed(() => {
  if (currentTab.value === 'pending') return '暂无待完成的作业';
  if (currentTab.value === 'submitted') return '暂无待批改的作业';
  return '暂无已批改的作业';
});

// 从URL获取初始Tab
watch(() => route.query.tab, (tab) => {
  if (tab && ['pending', 'submitted', 'graded'].includes(tab)) {
    currentTab.value = tab;
  }
}, { immediate: true });

const loadData = async () => {
  loading.value = true;
  try {
    // 学生端使用专用接口，返回带提交状态的列表
    const list = await getStudentAssignmentList();
    allList.value = list || [];
  } catch (error) {
    console.error('加载作业列表失败:', error);
  } finally {
    loading.value = false;
  }
};

const switchTab = (tab) => {
  currentTab.value = tab;
  router.replace({ query: { tab } });
};

const getStatusClass = (item) => {
  if (item.submissionStatus === 2) return 'graded';
  if (item.submissionStatus === 1) return 'submitted';
  if (item.status === 2) return 'expired';
  return 'pending';
};

const goDetail = (item) => {
  router.push(`/student/assignment/${item.id}`);
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.assignment-page {
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 移动端样式 ========== */
.page-header {
  background: var(--white);
  padding: 20px;
  text-align: center;
}

.page-header h1 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
}

.tabs-wrapper {
  background: var(--white);
  padding: 0 20px 16px;
}

.tabs {
  display: flex;
  background: var(--gray-100);
  border-radius: var(--radius);
  padding: 4px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--gray-600);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.tab-item.active {
  background: var(--white);
  color: var(--primary);
  box-shadow: var(--shadow-sm);
}

.tab-item .count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  background: var(--primary);
  color: var(--white);
  font-size: 11px;
  font-weight: 600;
  border-radius: 9px;
  margin-left: 6px;
  padding: 0 5px;
}

.list-content {
  padding: 16px;
}

.assignment-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s;
}

.assignment-card:active {
  transform: scale(0.98);
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.subject {
  font-size: 12px;
  color: var(--gray-500);
  background: var(--gray-100);
  padding: 4px 10px;
  border-radius: var(--radius-full);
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

.title {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 6px;
}

.desc {
  font-size: 13px;
  color: var(--gray-500);
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid var(--gray-100);
}

.time {
  font-size: 12px;
  color: var(--gray-500);
}

.time i {
  margin-right: 4px;
}

.score {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary);
}

.score i {
  margin-right: 4px;
  color: #fbbf24;
}

/* ========== PC端样式 ========== */
.pc-assignment {
  max-width: 1000px;
  margin: 0 auto;
}

.page-title-bar {
  margin-bottom: 24px;
}

.page-title-bar h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

.pc-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: var(--white);
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  font-weight: 500;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.tab-btn.active {
  background: var(--primary);
  border-color: var(--primary);
  color: var(--white);
}

.tab-btn .badge {
  min-width: 20px;
  height: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  background: rgba(255,255,255,0.2);
  border-radius: 10px;
  padding: 0 6px;
}

.tab-btn:not(.active) .badge {
  background: var(--primary);
  color: var(--white);
}

.assignment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.pc-assignment .assignment-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 24px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
}

.pc-assignment .assignment-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.pc-assignment .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.subject-tag {
  font-size: 12px;
  font-weight: 500;
  padding: 4px 12px;
  background: var(--gray-100);
  color: var(--gray-600);
  border-radius: var(--radius-full);
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 8px;
}

.card-desc {
  font-size: 14px;
  color: var(--gray-500);
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 16px;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-top: 1px solid var(--gray-100);
  border-bottom: 1px solid var(--gray-100);
  margin-bottom: 16px;
}

.time-info, .score-info {
  font-size: 13px;
  color: var(--gray-500);
}

.time-info i, .score-info i {
  margin-right: 6px;
}

.score-info {
  font-weight: 600;
  color: var(--primary);
}

.score-info i {
  color: #fbbf24;
}

.card-action {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  color: var(--primary);
}

.card-action i {
  transition: transform 0.2s;
}

.pc-assignment .assignment-card:hover .card-action i {
  transform: translateX(4px);
}

/* ========== 空状态 ========== */
.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-state i {
  font-size: 64px;
  color: var(--gray-300);
  margin-bottom: 16px;
}

.empty-state h3, .empty-state p {
  font-size: 16px;
  color: var(--gray-500);
}
</style>

