<template>
  <div class="submissions-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <button class="btn-back" @click="goBack">
        <i class="fas fa-arrow-left"></i>
      </button>
      <div class="header-info">
        <h1>提交统计</h1>
        <p class="assignment-name">{{ assignment.title }}</p>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-value">{{ stats.total }}</span>
        <span class="stat-label">应交人数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value text-success">{{ stats.submitted }}</span>
        <span class="stat-label">已提交</span>
      </div>
      <div class="stat-item">
        <span class="stat-value text-warning">{{ stats.pending }}</span>
        <span class="stat-label">待批改</span>
      </div>
      <div class="stat-item">
        <span class="stat-value text-primary">{{ stats.graded }}</span>
        <span class="stat-label">已批改</span>
      </div>
      <div class="stat-item">
        <span class="stat-value text-danger">{{ stats.notSubmitted }}</span>
        <span class="stat-label">未提交</span>
      </div>
    </div>
    
    <!-- Tab切换 -->
    <div class="tab-bar">
      <button 
        class="tab-btn" 
        :class="{ active: currentTab === 'submitted' }"
        @click="currentTab = 'submitted'"
      >
        已提交 ({{ submittedList.length }})
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: currentTab === 'notSubmitted' }"
        @click="currentTab = 'notSubmitted'"
      >
        未提交 ({{ notSubmittedList.length }})
      </button>
    </div>
    
    <!-- 已提交列表 -->
    <div class="submission-table" v-if="currentTab === 'submitted' && submittedList.length > 0">
      <table>
        <thead>
          <tr>
            <th>学生姓名</th>
            <th>学号</th>
            <th>提交时间</th>
            <th>批改状态</th>
            <th>得分</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in submittedList" :key="item.id">
            <td class="name-cell">
              <div class="student-avatar">
                <i class="fas fa-user"></i>
              </div>
              {{ item.studentName }}
            </td>
            <td>{{ item.studentId }}</td>
            <td>{{ formatTime(item.submitTime) }}</td>
            <td>
              <span class="status-tag" :class="getGradingStatusClass(item.status)">
                {{ getGradingStatusText(item.status) }}
              </span>
            </td>
            <td>
              <span class="score" v-if="item.status === 1">{{ item.score ?? '--' }}</span>
              <span class="score-pending" v-else>--</span>
            </td>
            <td>
              <div class="action-btns">
                <button class="btn-action" @click="viewDetail(item)">
                  <i class="fas fa-eye"></i> 查看
                </button>
                <button 
                  class="btn-action primary" 
                  @click="triggerAIGrading(item)"
                  v-if="item.status === 0"
                >
                  <i class="fas fa-magic"></i> AI批改
                </button>
                <button 
                  class="btn-action warning" 
                  @click="reGrade(item)"
                  v-if="item.status === 1"
                >
                  <i class="fas fa-redo"></i> 重批
                </button>
                <button 
                  class="btn-action" 
                  @click="goCorrect(item)"
                  v-if="item.status === 1"
                >
                  <i class="fas fa-edit"></i> 修正
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 未提交列表 -->
    <div class="submission-table" v-if="currentTab === 'notSubmitted' && notSubmittedList.length > 0">
      <table>
        <thead>
          <tr>
            <th>学生姓名</th>
            <th>学号</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in notSubmittedList" :key="item.id">
            <td class="name-cell">
              <div class="student-avatar not-submitted">
                <i class="fas fa-user"></i>
              </div>
              {{ item.realName }}
            </td>
            <td>{{ item.username }}</td>
            <td>
              <span class="status-tag not-submitted">未提交</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 空状态 -->
    <div class="empty-state" v-if="currentList.length === 0">
      <i class="fas fa-inbox"></i>
      <h3>{{ currentTab === 'submitted' ? '暂无提交记录' : '所有学生都已提交' }}</h3>
    </div>
    
    <!-- 提交详情弹窗 -->
    <van-popup v-model:show="showDetailPopup" round position="right" :style="{ width: '600px', height: '100%' }">
      <div class="detail-panel">
        <div class="panel-header">
          <h2>提交详情</h2>
          <button class="btn-close" @click="showDetailPopup = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="panel-content" v-if="currentSubmission">
          <div class="student-info-card">
            <div class="student-avatar large">
              <i class="fas fa-user"></i>
            </div>
            <div class="student-details">
              <h3>{{ currentSubmission.studentName }}</h3>
              <p>学号：{{ currentSubmission.studentId }}</p>
            </div>
          </div>
          
          <div class="submission-content">
            <h4><i class="fas fa-image"></i> 提交的图片</h4>
            <div class="image-gallery" v-if="submissionImages.length > 0">
              <div 
                class="gallery-item" 
                v-for="(img, idx) in submissionImages" 
                :key="idx"
                @click="previewImage(idx)"
              >
                <img :src="img" alt="提交图片" />
              </div>
            </div>
            <p class="no-content" v-else>无图片</p>
            
            <h4 v-if="currentSubmission.content"><i class="fas fa-align-left"></i> 文字答案</h4>
            <div class="text-content" v-if="currentSubmission.content">
              {{ currentSubmission.content }}
            </div>
          </div>
          
          <div class="grading-info" v-if="currentSubmission.status === 1">
            <h4><i class="fas fa-star"></i> AI批改结果</h4>
            <div class="score-display">
              <span class="score-value">{{ currentSubmission.score ?? '--' }}</span>
              <span class="score-label">分</span>
            </div>
            
            <!-- AI总评语 -->
            <div class="ai-comment" v-if="currentSubmission.aiComment">
              <h5><i class="fas fa-comment-dots"></i> AI评语</h5>
              <p>{{ currentSubmission.aiComment }}</p>
            </div>
            
            <!-- 详细诊断报告 -->
            <div class="diagnosis-report" v-if="parsedDiagnosis">
              <h5><i class="fas fa-clipboard-list"></i> 详细分析</h5>
              
              <!-- AI评语 (来自诊断报告) -->
              <div class="report-section" v-if="parsedDiagnosis.comment">
                <h6>💬 AI评语</h6>
                <p class="analysis-text">{{ parsedDiagnosis.comment }}</p>
              </div>
              
              <!-- 思维诊断 -->
              <div class="report-section" v-if="parsedDiagnosis.diagnosis">
                <h6>🔍 思维诊断</h6>
                <p class="analysis-text">{{ parsedDiagnosis.diagnosis }}</p>
              </div>
              
              <!-- 改进建议 -->
              <div class="report-section" v-if="parsedDiagnosis.suggestions">
                <h6>💡 改进建议</h6>
                <p class="analysis-text" v-if="typeof parsedDiagnosis.suggestions === 'string'">
                  {{ parsedDiagnosis.suggestions }}
                </p>
                <ul class="suggestions-list" v-else-if="Array.isArray(parsedDiagnosis.suggestions)">
                  <li v-for="(sug, i) in parsedDiagnosis.suggestions" :key="i">{{ sug }}</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </van-popup>
    
    <!-- 图片预览 -->
    <van-image-preview 
      v-model:show="showPreview" 
      :images="previewImages" 
      :start-position="previewIndex"
      :closeable="true"
      close-icon-position="top-right"
      :show-index="true"
      @change="onPreviewChange"
    >
      <template #index>
        <div class="preview-index">{{ previewIndex + 1 }} / {{ previewImages.length }}</div>
      </template>
      <template #cover>
        <div class="preview-nav" v-if="previewImages.length > 1">
          <button class="nav-btn prev" @click.stop="prevImage" :disabled="previewIndex === 0">
            <i class="fas fa-chevron-left"></i>
          </button>
          <button class="nav-btn next" @click.stop="nextImage" :disabled="previewIndex === previewImages.length - 1">
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </template>
    </van-image-preview>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { showToast } from 'vant';
import { getAssignmentDetail } from '../../api/assignment';
import { getSubmissionList } from '../../api/submission';
import { autoEvaluate } from '../../api/evaluation';

const router = useRouter();
const route = useRoute();

const assignmentId = route.params.id;

const assignment = ref({});
const submittedList = ref([]);
const notSubmittedList = ref([]);
const currentTab = ref('submitted');

const showDetailPopup = ref(false);
const currentSubmission = ref(null);

const showPreview = ref(false);
const previewImages = ref([]);
const previewIndex = ref(0);

const stats = computed(() => {
  const total = submittedList.value.length + notSubmittedList.value.length;
  const submitted = submittedList.value.length;
  const graded = submittedList.value.filter(s => s.status === 2).length;
  const pending = submitted - graded;
  const notSubmitted = notSubmittedList.value.length;
  
  return { total, submitted, graded, pending, notSubmitted };
});

const currentList = computed(() => {
  return currentTab.value === 'submitted' ? submittedList.value : notSubmittedList.value;
});

const submissionImages = computed(() => {
  if (!currentSubmission.value?.images) return [];
  try {
    return JSON.parse(currentSubmission.value.images);
  } catch {
    return [];
  }
});

// 解析AI诊断报告JSON
const parsedDiagnosis = computed(() => {
  if (!currentSubmission.value?.diagnosisReport) return null;
  try {
    return JSON.parse(currentSubmission.value.diagnosisReport);
  } catch {
    return null;
  }
});

const loadData = async () => {
  try {
    // 加载作业详情 - request.js 响应拦截器已返回 res.data
    const assignData = await getAssignmentDetail(assignmentId);
    if (assignData) {
      assignment.value = assignData;
    }
    
    // 加载提交列表 - 后端返回的是数组 List<SubmissionVO>
    const subList = await getSubmissionList(assignmentId);
    if (Array.isArray(subList)) {
      submittedList.value = subList;
      // 后端目前没有返回未提交列表，暂时置空
      notSubmittedList.value = [];
    }
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

const getGradingStatusClass = (status) => {
  // 后端状态：0-待批改，1-已批改
  if (status === 1) return 'graded';
  return 'pending';
};

const getGradingStatusText = (status) => {
  // 后端状态：0-待批改，1-已批改
  if (status === 1) return '已批改';
  return '待批改';
};

const formatTime = (timeStr) => {
  if (!timeStr) return '--';
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const viewDetail = (item) => {
  currentSubmission.value = item;
  showDetailPopup.value = true;
};

// 获取评语风格设置
const getCommentStyle = () => {
  return localStorage.getItem('commentStyle') || 'encouraging';
};

const triggerAIGrading = async (item) => {
  try {
    showToast({
      type: 'loading',
      message: 'AI批改中...',
      duration: 0
    });
    
    // 传递评语风格设置
    const commentStyle = getCommentStyle();
    await autoEvaluate(item.id, commentStyle);
    
    showToast({
      type: 'success',
      message: '批改完成'
    });
    await loadData();
  } catch (error) {
    console.error('AI批改失败:', error);
    showToast('批改失败，请重试');
  }
};

// 重新批改
const reGrade = async (item) => {
  try {
    showToast({
      type: 'loading',
      message: '重新批改中...',
      duration: 0
    });
    
    // 传递评语风格设置
    const commentStyle = getCommentStyle();
    await autoEvaluate(item.id, commentStyle);
    
    showToast({
      type: 'success',
      message: '重新批改完成'
    });
    await loadData();
  } catch (error) {
    console.error('重新批改失败:', error);
    showToast('重新批改失败，请重试');
  }
};

const goCorrect = (item) => {
  router.push(`/teacher/submission/${item.id}/correct`);
};

const previewImage = (index) => {
  previewImages.value = submissionImages.value;
  previewIndex.value = index;
  showPreview.value = true;
};

const onPreviewChange = (index) => {
  previewIndex.value = index;
};

const prevImage = () => {
  if (previewIndex.value > 0) {
    previewIndex.value--;
  }
};

const nextImage = () => {
  if (previewIndex.value < previewImages.value.length - 1) {
    previewIndex.value++;
  }
};

const goBack = () => {
  router.push('/teacher/assignment');
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.submissions-page {
  max-width: 1200px;
}

/* ========== 页面标题 ========== */
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.btn-back {
  width: 40px;
  height: 40px;
  background: var(--white);
  border: none;
  border-radius: var(--radius);
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-sm);
}

.btn-back:hover {
  background: var(--gray-100);
}

.header-info h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

.assignment-name {
  font-size: 14px;
  color: var(--gray-500);
  margin-top: 4px;
}

/* ========== 统计栏 ========== */
.stats-bar {
  display: flex;
  gap: 16px;
  background: var(--white);
  border-radius: var(--radius-lg);
  padding: 20px 24px;
  margin-bottom: 24px;
  box-shadow: var(--shadow);
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 0 16px;
  border-right: 1px solid var(--gray-100);
}

.stat-item:last-child {
  border-right: none;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-900);
}

.stat-value.text-success { color: var(--success); }
.stat-value.text-warning { color: var(--warning); }
.stat-value.text-primary { color: var(--primary); }
.stat-value.text-danger { color: var(--danger); }

.stat-label {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 4px;
}

/* ========== Tab切换 ========== */
.tab-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.tab-btn {
  padding: 10px 24px;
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

/* ========== 表格 ========== */
.submission-table {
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

.name-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 500;
  color: var(--gray-900);
}

.student-avatar {
  width: 36px;
  height: 36px;
  background: var(--gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
  font-size: 14px;
}

.student-avatar.not-submitted {
  background: var(--gray-300);
}

.student-avatar.large {
  width: 56px;
  height: 56px;
  font-size: 22px;
}

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: var(--radius-full);
}

.status-tag.graded { background: #d1fae5; color: #059669; }
.status-tag.grading { background: #dbeafe; color: #2563eb; }
.status-tag.pending { background: #fef3c7; color: #d97706; }
.status-tag.not-submitted { background: #fee2e2; color: #dc2626; }

.score {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary);
}

.score-pending {
  color: var(--gray-400);
}

.action-btns {
  display: flex;
  gap: 8px;
}

.btn-action {
  padding: 6px 12px;
  background: var(--gray-100);
  border: none;
  border-radius: var(--radius);
  font-size: 12px;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 4px;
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

.btn-action.warning {
  background: #f59e0b;
  color: var(--white);
}

.btn-action.warning:hover {
  background: #d97706;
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
  color: var(--gray-500);
}

/* ========== 详情面板 ========== */
.detail-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--gray-100);
}

.panel-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
}

.btn-close {
  width: 36px;
  height: 36px;
  background: var(--gray-100);
  border: none;
  border-radius: 50%;
  color: var(--gray-500);
  cursor: pointer;
}

.btn-close:hover {
  background: var(--gray-200);
}

.panel-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.student-info-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--gray-50);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
}

.student-details h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
}

.student-details p {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 4px;
}

.submission-content h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.submission-content h4 i {
  color: var(--primary);
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 24px;
}

.gallery-item {
  aspect-ratio: 1;
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
}

.gallery-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-content {
  color: var(--gray-400);
  font-size: 14px;
  margin-bottom: 24px;
}

.text-content {
  background: var(--gray-50);
  padding: 16px;
  border-radius: var(--radius);
  font-size: 14px;
  color: var(--gray-700);
  line-height: 1.6;
  white-space: pre-wrap;
  margin-bottom: 24px;
}

.grading-info h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.grading-info h4 i {
  color: #fbbf24;
}

.score-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.score-display .score-value {
  font-size: 48px;
  font-weight: 700;
  color: var(--primary);
}

.score-display .score-label {
  font-size: 18px;
  color: var(--gray-500);
}

/* AI分析结果样式 */
.ai-comment {
  margin-top: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: var(--radius-lg);
  border-left: 4px solid var(--primary);
}

.ai-comment h5,
.diagnosis-report h5 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.ai-comment p {
  font-size: 14px;
  color: var(--gray-700);
  line-height: 1.7;
}

.diagnosis-report {
  margin-top: 20px;
}

.report-section {
  background: var(--gray-50);
  padding: 14px;
  border-radius: var(--radius);
  margin-bottom: 12px;
}

.report-section h6 {
  font-size: 13px;
  font-weight: 600;
  color: var(--gray-600);
  margin-bottom: 10px;
}

.error-tags,
.knowledge-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.error-tag {
  background: #fef2f2;
  color: #dc2626;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
}

.knowledge-tag {
  background: #f0fdf4;
  color: #16a34a;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
}

.analysis-text {
  font-size: 13px;
  color: var(--gray-600);
  line-height: 1.7;
  white-space: pre-wrap;
}

.suggestions-list {
  margin: 0;
  padding-left: 20px;
}

.suggestions-list li {
  font-size: 13px;
  color: var(--gray-600);
  line-height: 1.8;
}

/* 图片预览索引 */
.preview-index {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  z-index: 9999;
}

/* 图片预览导航按钮 */
.preview-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 9998;
}

.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 50px;
  height: 50px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  pointer-events: auto;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover:not(:disabled) {
  background: rgba(0, 0, 0, 0.8);
  transform: translateY(-50%) scale(1.1);
}

.nav-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.nav-btn.prev {
  left: 20px;
}

.nav-btn.next {
  right: 20px;
}
</style>

