<template>
  <div class="correct-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <button class="btn-back" @click="goBack">
        <i class="fas fa-arrow-left"></i>
      </button>
      <h1>批改详情</h1>
    </div>
    
    <div class="correct-grid">
      <!-- 左侧：学生答案 -->
      <div class="answer-section">
        <div class="card">
          <div class="card-header">
            <h2><i class="fas fa-user"></i> 学生信息</h2>
          </div>
          <div class="student-info">
            <div class="student-avatar">
              <i class="fas fa-user-graduate"></i>
            </div>
            <div class="student-details">
              <h3>{{ submission.studentName }}</h3>
              <p>学号：{{ submission.studentId }}</p>
              <p>提交时间：{{ formatTime(submission.submitTime) }}</p>
            </div>
          </div>
        </div>
        
        <div class="card">
          <div class="card-header">
            <h2><i class="fas fa-file-alt"></i> 学生答案</h2>
          </div>
          
          <!-- 图片答案 -->
          <div class="answer-images" v-if="submissionImages.length > 0">
            <h4>提交的图片</h4>
            <div class="image-gallery">
              <div 
                class="gallery-item" 
                v-for="(img, idx) in submissionImages" 
                :key="idx"
                @click="previewImage(idx)"
              >
                <img :src="img" alt="提交图片" />
              </div>
            </div>
          </div>
          
          <!-- 文字答案 -->
          <div class="answer-text" v-if="submission.content">
            <h4>文字答案</h4>
            <div class="text-box">{{ submission.content }}</div>
          </div>
          
          <!-- OCR识别结果 -->
          <div class="ocr-result" v-if="evaluation.ocrText">
            <h4>图片识别结果 (OCR)</h4>
            <div class="text-box">{{ evaluation.ocrText }}</div>
          </div>
        </div>
      </div>
      
      <!-- 右侧：批改信息 -->
      <div class="grading-section">
        <div class="card">
          <div class="card-header">
            <h2><i class="fas fa-star"></i> 批改结果</h2>
          </div>
          
          <!-- 当前得分 -->
          <div class="current-score">
            <div class="score-circle">
              <span class="value">{{ evaluation.aiScore || '--' }}</span>
              <span class="label">当前得分</span>
            </div>
          </div>
          
          <!-- 修正表单 -->
          <div class="correct-form">
            <div class="form-group">
              <label class="form-label">修正分数</label>
              <input 
                type="number" 
                class="form-input" 
                v-model="correctForm.score"
                :placeholder="String(evaluation.aiScore || 0)"
                min="0"
                max="100"
              />
            </div>
            
            <div class="form-group">
              <label class="form-label">修正评语</label>
              <textarea 
                class="form-textarea" 
                v-model="correctForm.comment"
                :placeholder="evaluation.aiComment || '请输入评语...'"
                rows="4"
              ></textarea>
            </div>
            
            <button class="btn btn-primary btn-block" @click="handleCorrect" :disabled="submitting">
              <i v-if="submitting" class="fas fa-spinner spin"></i>
              <span v-else><i class="fas fa-save"></i> 保存修正</span>
            </button>
          </div>
        </div>
        
        <!-- AI诊断信息 -->
        <div class="card" v-if="parsedDiagnosis">
          <div class="card-header">
            <h2><i class="fas fa-brain"></i> AI诊断</h2>
          </div>
          
          <div class="diagnosis-section" v-if="parsedDiagnosis.comment">
            <h4>💬 AI评语</h4>
            <div class="diagnosis-content">{{ parsedDiagnosis.comment }}</div>
          </div>
          
          <div class="diagnosis-section" v-if="parsedDiagnosis.diagnosis">
            <h4>🔍 思维诊断</h4>
            <div class="diagnosis-content">{{ parsedDiagnosis.diagnosis }}</div>
          </div>
          
          <div class="diagnosis-section" v-if="parsedDiagnosis.suggestions">
            <h4>💡 改进建议</h4>
            <div class="diagnosis-content">{{ parsedDiagnosis.suggestions }}</div>
          </div>
        </div>
      </div>
    </div>
    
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
import { getSubmissionDetail } from '../../api/submission';
import { getEvaluationResult, correctEvaluation } from '../../api/evaluation';

const router = useRouter();
const route = useRoute();

const submissionId = route.params.id;

const submission = ref({});
const evaluation = ref({});

const correctForm = ref({
  score: '',
  comment: ''
});

const submitting = ref(false);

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

// 解析AI诊断报告JSON
const parsedDiagnosis = computed(() => {
  if (!evaluation.value?.diagnosisReport) return null;
  try {
    return JSON.parse(evaluation.value.diagnosisReport);
  } catch {
    return null;
  }
});

const loadData = async () => {
  try {
    // 加载提交详情 - request.js 响应拦截器已返回 res.data
    const subData = await getSubmissionDetail(submissionId);
    if (subData) {
      submission.value = subData;
    }
    
    // 加载评测结果
    const evalData = await getEvaluationResult(submissionId);
    if (evalData) {
      evaluation.value = evalData;
      // 预填充表单
      correctForm.value.score = evaluation.value.aiScore || '';
      correctForm.value.comment = evaluation.value.aiComment || '';
    }
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

const formatTime = (timeStr) => {
  if (!timeStr) return '--';
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN');
};

const handleCorrect = async () => {
  const score = correctForm.value.score;
  const comment = correctForm.value.comment;
  
  if (!score && score !== 0) {
    showToast('请输入修正分数');
    return;
  }
  
  submitting.value = true;
  
  try {
    // request.js 响应拦截器已返回 res.data
    await correctEvaluation(submissionId, {
      score: Number(score),
      comment: comment || evaluation.value.aiComment || ''
    });
    
    showToast({
      type: 'success',
      message: '保存成功'
    });
    await loadData();
  } catch (error) {
    console.error('保存失败:', error);
    showToast('保存失败');
  } finally {
    submitting.value = false;
  }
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
.correct-page {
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

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

/* ========== 布局 ========== */
.correct-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 24px;
}

.card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 24px;
  box-shadow: var(--shadow);
  margin-bottom: 24px;
}

.answer-section .card:last-child,
.grading-section .card:last-child {
  margin-bottom: 0;
}

.card-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--gray-100);
}

.card-header h2 {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-header h2 i {
  color: var(--primary);
}

/* ========== 学生信息 ========== */
.student-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.student-avatar {
  width: 64px;
  height: 64px;
  background: var(--gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--white);
  font-size: 28px;
}

.student-details h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 4px;
}

.student-details p {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 2px;
}

/* ========== 答案展示 ========== */
.answer-images h4,
.answer-text h4,
.ocr-result h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  margin-bottom: 12px;
}

.answer-images,
.answer-text,
.ocr-result {
  margin-bottom: 20px;
}

.answer-images:last-child,
.answer-text:last-child,
.ocr-result:last-child {
  margin-bottom: 0;
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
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

.text-box {
  background: var(--gray-50);
  padding: 16px;
  border-radius: var(--radius);
  font-size: 14px;
  color: var(--gray-700);
  line-height: 1.7;
  white-space: pre-wrap;
}

/* ========== 批改区域 ========== */
.current-score {
  text-align: center;
  margin-bottom: 24px;
}

.score-circle {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 120px;
  background: var(--gradient-primary);
  border-radius: 50%;
  color: var(--white);
}

.score-circle .value {
  font-size: 40px;
  font-weight: 700;
}

.score-circle .label {
  font-size: 13px;
  opacity: 0.9;
}

.correct-form {
  margin-top: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  margin-bottom: 8px;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  transition: all 0.2s;
}

.form-input:focus, .form-textarea:focus {
  outline: none;
  border-color: var(--primary);
}

.form-textarea {
  resize: vertical;
  font-family: inherit;
  line-height: 1.6;
}

/* ========== AI诊断 ========== */
.diagnosis-section {
  margin-bottom: 20px;
}

.diagnosis-section:last-child {
  margin-bottom: 0;
}

.diagnosis-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  margin-bottom: 10px;
}

.diagnosis-content {
  background: var(--gray-50);
  padding: 14px;
  border-radius: var(--radius);
  font-size: 13px;
  color: var(--gray-600);
  line-height: 1.7;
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

