<template>
  <div class="report-page" :class="{ 'is-pc': isPCView }">
    <!-- 移动端 -->
    <template v-if="!isPCView">
      <!-- 顶部导航 -->
      <div class="nav-bar">
        <i class="fas fa-arrow-left" @click="goBack"></i>
        <span>批改报告</span>
        <span></span>
      </div>
      
      <!-- 分数卡片 -->
      <div class="score-card">
        <div class="score-circle">
          <span class="score-value">{{ evaluation.aiScore || '--' }}</span>
          <span class="score-label">得分</span>
        </div>
        <div class="score-info">
          <h2>{{ getScoreLevel(evaluation.aiScore) }}</h2>
          <p>{{ getScoreDesc(evaluation.aiScore) }}</p>
        </div>
      </div>
      
      <!-- 老师点评 -->
      <div class="section-card">
        <h3 class="section-title"><i class="fas fa-comment-dots"></i> 老师点评</h3>
        <div class="comment-content">
          {{ evaluation.aiComment || '暂无点评' }}
        </div>
      </div>
      
      <!-- 问题分析 -->
      <div class="section-card" v-if="evaluation.errorAnalysis">
        <h3 class="section-title"><i class="fas fa-search"></i> 问题分析</h3>
        <div class="analysis-content">
          <div class="analysis-item" v-for="(item, idx) in parseAnalysis(evaluation.errorAnalysis)" :key="idx">
            <div class="analysis-header">
              <span class="error-type" :class="item.typeClass">{{ item.type }}</span>
            </div>
            <p class="error-desc">{{ item.description }}</p>
          </div>
        </div>
      </div>
      
      <!-- 学习建议 -->
      <div class="section-card" v-if="evaluation.suggestion">
        <h3 class="section-title"><i class="fas fa-lightbulb"></i> 学习建议</h3>
        <div class="suggestion-content">
          {{ evaluation.suggestion }}
        </div>
      </div>
      
      <!-- 我的答案 -->
      <div class="section-card">
        <h3 class="section-title"><i class="fas fa-file-alt"></i> 我的答案</h3>
        <div class="my-answer">
          <div class="answer-images" v-if="submissionImages.length > 0">
            <van-image 
              v-for="(img, idx) in submissionImages" 
              :key="idx"
              :src="img"
              fit="cover"
              radius="8"
              @click="previewImage(idx)"
            />
          </div>
          <div class="answer-text" v-if="submission.content">
            <p>{{ submission.content }}</p>
          </div>
        </div>
      </div>
    </template>
    
    <!-- PC端 -->
    <template v-else>
      <div class="pc-report">
        <!-- 面包屑 -->
        <div class="breadcrumb">
          <span @click="goBack"><i class="fas fa-arrow-left"></i> 返回</span>
        </div>
        
        <div class="report-header">
          <h1>批改报告</h1>
          <p class="report-meta">{{ assignment.title }}</p>
        </div>
        
        <div class="report-grid">
          <!-- 左侧：分数和点评 -->
          <div class="report-main">
            <!-- 分数卡片 -->
            <div class="card score-overview">
              <div class="score-display">
                <div class="score-ring" :class="getScoreClass(evaluation.aiScore)">
                  <span class="value">{{ evaluation.aiScore || '--' }}</span>
                  <span class="unit">分</span>
                </div>
                <div class="score-detail">
                  <h2>{{ getScoreLevel(evaluation.aiScore) }}</h2>
                  <p>{{ getScoreDesc(evaluation.aiScore) }}</p>
                </div>
              </div>
            </div>
            
            <!-- 老师点评 -->
            <div class="card">
              <h2 class="card-title"><i class="fas fa-comment-dots"></i> 老师点评</h2>
              <div class="comment-box">
                {{ evaluation.aiComment || '暂无点评' }}
              </div>
            </div>
            
            <!-- 问题分析 -->
            <div class="card" v-if="evaluation.errorAnalysis">
              <h2 class="card-title"><i class="fas fa-search"></i> 问题分析</h2>
              <div class="analysis-list">
                <div class="analysis-card" v-for="(item, idx) in parseAnalysis(evaluation.errorAnalysis)" :key="idx">
                  <div class="analysis-icon" :class="item.typeClass">
                    <i :class="item.icon"></i>
                  </div>
                  <div class="analysis-body">
                    <span class="analysis-type">{{ item.type }}</span>
                    <p class="analysis-desc">{{ item.description }}</p>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 学习建议 -->
            <div class="card" v-if="evaluation.suggestion">
              <h2 class="card-title"><i class="fas fa-lightbulb"></i> 学习建议</h2>
              <div class="suggestion-box">
                {{ evaluation.suggestion }}
              </div>
            </div>
          </div>
          
          <!-- 右侧：我的答案 -->
          <div class="report-side">
            <div class="card sticky-card">
              <h2 class="card-title"><i class="fas fa-file-alt"></i> 我的答案</h2>
              
              <div class="answer-gallery" v-if="submissionImages.length > 0">
                <div 
                  class="gallery-item" 
                  v-for="(img, idx) in submissionImages" 
                  :key="idx"
                  @click="previewImage(idx)"
                >
                  <img :src="img" alt="提交图片" />
                </div>
              </div>
              
              <div class="answer-text-box" v-if="submission.content">
                <p>{{ submission.content }}</p>
              </div>
              
              <div class="empty-answer" v-if="!submissionImages.length && !submission.content">
                <i class="fas fa-inbox"></i>
                <p>暂无答案内容</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
    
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
import { getEvaluationResult } from '../../api/evaluation';
import { getSubmissionDetail } from '../../api/submission';
import { useResponsive } from '../../utils/responsive';

const router = useRouter();
const route = useRoute();
const { isPCView } = useResponsive();

const submissionId = route.params.submissionId;

const evaluation = ref({});
const submission = ref({});
const assignment = ref({});

const showPreview = ref(false);
const previewImages = ref([]);
const previewIndex = ref(0);

const submissionImages = computed(() => {
  if (!submission.value?.images) return [];
  try {
    return JSON.parse(submission.value.images);
  } catch {
    return [];
  }
});

const loadData = async () => {
  try {
    // 加载评测结果 - request.js 响应拦截器已返回 res.data
    const evalData = await getEvaluationResult(submissionId);
    if (evalData) {
      evaluation.value = evalData;
    }
    
    // 加载提交详情
    const subData = await getSubmissionDetail(submissionId);
    if (subData) {
      submission.value = subData;
    }
  } catch (error) {
    console.error('加载数据失败:', error);
    showToast('加载数据失败');
  }
};

const getScoreLevel = (score) => {
  if (!score && score !== 0) return '暂无评分';
  if (score >= 90) return '优秀';
  if (score >= 80) return '良好';
  if (score >= 70) return '中等';
  if (score >= 60) return '及格';
  return '需努力';
};

const getScoreDesc = (score) => {
  if (!score && score !== 0) return '等待老师评分';
  if (score >= 90) return '表现出色，继续保持！';
  if (score >= 80) return '做得很好，还可以更好！';
  if (score >= 70) return '基础扎实，仍有提升空间';
  if (score >= 60) return '加把劲，你可以的！';
  return '不要灰心，努力进步！';
};

const getScoreClass = (score) => {
  if (!score && score !== 0) return '';
  if (score >= 90) return 'excellent';
  if (score >= 80) return 'good';
  if (score >= 60) return 'pass';
  return 'fail';
};

const parseAnalysis = (analysis) => {
  if (!analysis) return [];
  
  // 尝试解析JSON格式
  try {
    const parsed = JSON.parse(analysis);
    if (Array.isArray(parsed)) {
      return parsed.map(item => ({
        type: item.type || '问题',
        description: item.description || item.content || '',
        typeClass: getTypeClass(item.type),
        icon: getTypeIcon(item.type)
      }));
    }
  } catch {
    // 如果不是JSON，作为普通文本处理
  }
  
  // 普通文本，按行分割
  return analysis.split('\n').filter(line => line.trim()).map(line => ({
    type: '问题',
    description: line.trim(),
    typeClass: 'warning',
    icon: 'fas fa-exclamation-triangle'
  }));
};

const getTypeClass = (type) => {
  if (!type) return 'warning';
  if (type.includes('概念') || type.includes('理解')) return 'danger';
  if (type.includes('计算') || type.includes('粗心')) return 'warning';
  return 'info';
};

const getTypeIcon = (type) => {
  if (!type) return 'fas fa-exclamation-triangle';
  if (type.includes('概念') || type.includes('理解')) return 'fas fa-book';
  if (type.includes('计算') || type.includes('粗心')) return 'fas fa-calculator';
  return 'fas fa-info-circle';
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
  router.back();
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.report-page {
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 移动端样式 ========== */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: var(--white);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-bar i {
  font-size: 18px;
  color: var(--gray-700);
  cursor: pointer;
  padding: 8px;
}

.nav-bar > span {
  font-size: 17px;
  font-weight: 600;
  color: var(--gray-900);
}

.score-card {
  background: var(--gradient-primary);
  margin: 0 12px 12px;
  border-radius: var(--radius-xl);
  padding: 32px 24px;
  display: flex;
  align-items: center;
  gap: 24px;
  color: var(--white);
}

.score-circle {
  width: 100px;
  height: 100px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.score-value {
  font-size: 36px;
  font-weight: 700;
}

.score-label {
  font-size: 12px;
  opacity: 0.9;
}

.score-info h2 {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 6px;
}

.score-info p {
  font-size: 13px;
  opacity: 0.9;
}

.section-card {
  background: var(--white);
  margin: 0 12px 12px;
  border-radius: var(--radius-lg);
  padding: 20px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.section-title i {
  color: var(--primary);
}

.comment-content, .suggestion-content {
  font-size: 14px;
  color: var(--gray-700);
  line-height: 1.8;
  background: var(--gray-50);
  padding: 16px;
  border-radius: var(--radius);
}

.analysis-item {
  padding: 14px;
  background: var(--gray-50);
  border-radius: var(--radius);
  margin-bottom: 10px;
}

.analysis-item:last-child {
  margin-bottom: 0;
}

.analysis-header {
  margin-bottom: 8px;
}

.error-type {
  font-size: 12px;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: var(--radius-full);
}

.error-type.danger {
  background: #fee2e2;
  color: #dc2626;
}

.error-type.warning {
  background: #fef3c7;
  color: #d97706;
}

.error-type.info {
  background: #dbeafe;
  color: #2563eb;
}

.error-desc {
  font-size: 13px;
  color: var(--gray-600);
  line-height: 1.6;
}

.answer-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.answer-images :deep(.van-image) {
  width: 100%;
  aspect-ratio: 1;
  border-radius: var(--radius);
  overflow: hidden;
}

.answer-text {
  background: var(--gray-50);
  padding: 12px;
  border-radius: var(--radius);
}

.answer-text p {
  font-size: 14px;
  color: var(--gray-700);
  white-space: pre-wrap;
}

/* ========== PC端样式 ========== */
.pc-report {
  max-width: 1100px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 24px;
}

.breadcrumb span {
  font-size: 14px;
  color: var(--gray-500);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.breadcrumb span:hover {
  color: var(--primary);
}

.report-header {
  margin-bottom: 24px;
}

.report-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-900);
  margin-bottom: 8px;
}

.report-meta {
  font-size: 14px;
  color: var(--gray-500);
}

.report-grid {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
}

.card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 28px;
  margin-bottom: 24px;
}

.report-main .card:last-child {
  margin-bottom: 0;
}

.score-overview {
  background: var(--gradient-primary);
  color: var(--white);
}

.score-display {
  display: flex;
  align-items: center;
  gap: 32px;
}

.score-ring {
  width: 120px;
  height: 120px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.score-ring .value {
  font-size: 48px;
  font-weight: 700;
}

.score-ring .unit {
  font-size: 14px;
  opacity: 0.9;
}

.score-detail h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.score-detail p {
  font-size: 15px;
  opacity: 0.9;
}

.card-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.card-title i {
  color: var(--primary);
}

.comment-box, .suggestion-box {
  font-size: 15px;
  color: var(--gray-700);
  line-height: 1.9;
  background: var(--gray-50);
  padding: 20px;
  border-radius: var(--radius);
}

.analysis-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.analysis-card {
  display: flex;
  gap: 16px;
  padding: 18px;
  background: var(--gray-50);
  border-radius: var(--radius);
}

.analysis-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.analysis-icon.danger {
  background: #fee2e2;
  color: #dc2626;
}

.analysis-icon.warning {
  background: #fef3c7;
  color: #d97706;
}

.analysis-icon.info {
  background: #dbeafe;
  color: #2563eb;
}

.analysis-body {
  flex: 1;
}

.analysis-type {
  font-size: 13px;
  font-weight: 600;
  color: var(--gray-700);
}

.analysis-desc {
  font-size: 14px;
  color: var(--gray-600);
  margin-top: 6px;
  line-height: 1.6;
}

.sticky-card {
  position: sticky;
  top: 24px;
}

.answer-gallery {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 16px;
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
  transition: transform 0.3s;
}

.gallery-item:hover img {
  transform: scale(1.05);
}

.answer-text-box {
  background: var(--gray-50);
  padding: 16px;
  border-radius: var(--radius);
}

.answer-text-box p {
  font-size: 14px;
  color: var(--gray-700);
  white-space: pre-wrap;
}

.empty-answer {
  text-align: center;
  padding: 40px 20px;
  color: var(--gray-400);
}

.empty-answer i {
  font-size: 40px;
  margin-bottom: 12px;
}

.empty-answer p {
  font-size: 14px;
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

