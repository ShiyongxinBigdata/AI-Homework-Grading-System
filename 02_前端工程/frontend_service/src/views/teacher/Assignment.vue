<template>
  <div class="assignment-manage">
    <!-- 页面标题和操作 -->
    <div class="page-header">
      <h1>作业管理</h1>
      <button class="btn btn-primary" @click="goCreate">
        <i class="fas fa-plus"></i> 发布作业
      </button>
    </div>
    
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <div class="filter-item">
          <select v-model="filterStatus" class="form-select">
            <option value="">全部状态</option>
            <option value="1">进行中</option>
            <option value="2">已截止</option>
            <option value="0">草稿</option>
          </select>
        </div>
        <div class="filter-item">
          <select v-model="filterSubject" class="form-select">
            <option value="">全部科目</option>
            <option v-for="s in subjects" :key="s.id" :value="s.id">{{ s.name }}</option>
          </select>
        </div>
      </div>
      <div class="filter-right">
        <div class="search-box">
          <i class="fas fa-search"></i>
          <input type="text" v-model="searchKeyword" placeholder="搜索作业标题..." />
        </div>
      </div>
    </div>
    
    <!-- 作业列表 -->
    <div class="assignment-grid" v-if="filteredList.length > 0">
      <div class="assignment-card" v-for="item in filteredList" :key="item.id">
        <div class="card-header">
          <span class="subject-tag">{{ item.subjectName }}</span>
          <span class="status-tag" :class="getStatusClass(item.status)">
            {{ getStatusText(item.status) }}
          </span>
        </div>
        
        <h3 class="card-title">{{ item.title }}</h3>
        <p class="card-desc">{{ item.description || '暂无描述' }}</p>
        
        <div class="card-meta">
          <div class="meta-item">
            <i class="fas fa-clock"></i>
            <span>截止：{{ formatDeadline(item.deadline) }}</span>
          </div>
          <div class="meta-item">
            <i class="fas fa-paper-plane"></i>
            <span>提交：{{ item.submissionCount || 0 }} 份</span>
          </div>
        </div>
        
        <div class="card-actions">
          <button class="btn-action primary" @click="viewSubmissions(item.id)">
            <i class="fas fa-eye"></i> 查看提交
          </button>
          <button class="btn-action" @click="goEdit(item.id)">
            <i class="fas fa-edit"></i> 编辑
          </button>
          <button class="btn-action danger" @click="handleDelete(item)">
            <i class="fas fa-trash"></i> 删除
          </button>
        </div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div class="empty-state" v-else>
      <i class="fas fa-inbox"></i>
      <h3>暂无作业</h3>
      <p>点击右上角"发布作业"按钮创建新作业</p>
    </div>
    
    <!-- 删除确认弹窗 -->
    <van-dialog 
      v-model:show="showDeleteDialog" 
      title="确认删除" 
      show-cancel-button
      @confirm="confirmDelete"
    >
      <div class="delete-dialog-content">
        <p>确定要删除作业 <strong>{{ deleteTarget?.title }}</strong> 吗？</p>
        <p class="warning">此操作不可恢复，相关的提交记录也将被删除。</p>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { showToast } from 'vant';
import { getAssignmentList, deleteAssignment } from '../../api/assignment';

const router = useRouter();

const assignmentList = ref([]);
const filterStatus = ref('');
const filterSubject = ref('');
const searchKeyword = ref('');

const subjects = ref([
  { id: 1, name: 'Java编程' },
  { id: 2, name: 'Python编程' },
  { id: 3, name: '数据库' },
  { id: 4, name: '前端开发' }
]);

const showDeleteDialog = ref(false);
const deleteTarget = ref(null);

const filteredList = computed(() => {
  let list = assignmentList.value;
  
  // 状态筛选
  if (filterStatus.value) {
    list = list.filter(a => String(a.status) === filterStatus.value);
  }
  
  // 科目筛选
  if (filterSubject.value) {
    list = list.filter(a => a.subjectId === Number(filterSubject.value));
  }
  
  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase();
    list = list.filter(a => 
      a.title.toLowerCase().includes(keyword) ||
      (a.description && a.description.toLowerCase().includes(keyword))
    );
  }
  
  return list;
});

const loadData = async () => {
  try {
    // request.js 响应拦截器已返回 res.data
    // 后端返回分页对象，实际数据在 records 字段
    const data = await getAssignmentList();
    assignmentList.value = data?.records || [];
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

const formatDeadline = (deadline) => {
  if (!deadline) return '--';
  const date = new Date(deadline);
  return date.toLocaleString('zh-CN', { 
    month: 'numeric', 
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const goCreate = () => {
  router.push('/teacher/assignment/create');
};

const goEdit = (id) => {
  router.push(`/teacher/assignment/edit/${id}`);
};

const viewSubmissions = (id) => {
  router.push(`/teacher/assignment/${id}/submissions`);
};

const handleDelete = (item) => {
  deleteTarget.value = item;
  showDeleteDialog.value = true;
};

const confirmDelete = async () => {
  if (!deleteTarget.value) return;
  
  try {
    await deleteAssignment(deleteTarget.value.id);
    showToast({
      type: 'success',
      message: '删除成功'
    });
    await loadData();
  } catch (error) {
    console.error('删除失败:', error);
    showToast('删除失败');
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.assignment-manage {
  max-width: 1200px;
}

/* ========== 页面标题 ========== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

/* ========== 筛选栏 ========== */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: var(--white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.filter-left {
  display: flex;
  gap: 12px;
}

.form-select {
  padding: 10px 16px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  color: var(--gray-700);
  background: var(--white);
  cursor: pointer;
  min-width: 140px;
}

.form-select:focus {
  outline: none;
  border-color: var(--primary);
}

.search-box {
  position: relative;
  width: 280px;
}

.search-box i {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--gray-400);
}

.search-box input {
  width: 100%;
  padding: 10px 16px 10px 42px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
}

.search-box input:focus {
  outline: none;
  border-color: var(--primary);
}

/* ========== 作业卡片 ========== */
.assignment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 20px;
}

.assignment-card {
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 24px;
  box-shadow: var(--shadow);
  transition: all 0.2s;
}

.assignment-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.card-header {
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

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: var(--radius-full);
}

.status-tag.active { background: #d1fae5; color: #059669; }
.status-tag.expired { background: #fee2e2; color: #dc2626; }
.status-tag.draft { background: #e2e8f0; color: #64748b; }

.card-title {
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

.card-meta {
  display: flex;
  gap: 24px;
  padding: 16px 0;
  border-top: 1px solid var(--gray-100);
  border-bottom: 1px solid var(--gray-100);
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--gray-500);
}

.meta-item i {
  color: var(--gray-400);
}

.card-actions {
  display: flex;
  gap: 10px;
}

.btn-action {
  flex: 1;
  padding: 10px 12px;
  border: none;
  border-radius: var(--radius);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: var(--gray-100);
  color: var(--gray-600);
}

.btn-action:hover {
  background: var(--gray-200);
}

.btn-action.primary {
  background: var(--primary);
  color: var(--white);
}

.btn-action.primary:hover {
  background: var(--primary-dark);
}

.btn-action.danger:hover {
  background: var(--danger);
  color: var(--white);
}

/* ========== 空状态 ========== */
.empty-state {
  background: var(--white);
  border-radius: var(--radius-lg);
  text-align: center;
  padding: 80px 20px;
  box-shadow: var(--shadow);
}

.empty-state i {
  font-size: 64px;
  color: var(--gray-300);
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 18px;
  color: var(--gray-600);
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--gray-400);
}

/* ========== 删除弹窗 ========== */
.delete-dialog-content {
  padding: 20px;
  text-align: center;
}

.delete-dialog-content p {
  margin-bottom: 8px;
  color: var(--gray-700);
}

.delete-dialog-content .warning {
  font-size: 13px;
  color: var(--danger);
}
</style>

