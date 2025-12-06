<template>
  <div class="assignment-detail" :class="{ 'is-pc': isPCView }">
    <!-- 移动端 -->
    <template v-if="!isPCView">
      <!-- 顶部导航 -->
      <div class="nav-bar">
        <i class="fas fa-arrow-left" @click="goBack"></i>
        <span>作业详情</span>
        <span></span>
      </div>
      
      <!-- 作业信息 -->
      <div class="assignment-info">
        <div class="info-header">
          <span class="subject">{{ assignment.subjectName }}</span>
          <span class="status-tag" :class="statusClass">{{ assignment.statusText }}</span>
        </div>
        <h1 class="title">{{ assignment.title }}</h1>
        <div class="meta">
          <span><i class="fas fa-clock"></i> {{ assignment.remainingTime }}</span>
        </div>
      </div>
      
      <!-- 题目内容 -->
      <div class="section-card">
        <h3 class="section-title"><i class="fas fa-question-circle"></i> 题目内容</h3>
        <div class="content-text" v-html="formatContent(assignment.description)"></div>
      </div>
      
      <!-- 已提交状态 -->
      <template v-if="submission">
        <div class="section-card">
          <h3 class="section-title"><i class="fas fa-paper-plane"></i> 我的提交</h3>
          
          <!-- 提交的图片 -->
          <div class="submitted-images" v-if="submissionImages.length > 0">
            <van-image 
              v-for="(img, idx) in submissionImages" 
              :key="idx"
              :src="img"
              fit="cover"
              radius="8"
              @click="previewImage(idx)"
            />
          </div>
          
          <!-- 提交的文字 -->
          <div class="submitted-text" v-if="submission.content">
            <p>{{ submission.content }}</p>
          </div>
          
          <!-- 批改状态 (status: 0=待批改, 1=已批改) -->
          <div class="grading-status">
            <template v-if="submission.status === 1">
              <div class="status-success">
                <i class="fas fa-check-circle"></i>
                <span>批改完成</span>
              </div>
              <button class="btn btn-primary" @click="viewReport">
                <i class="fas fa-file-alt"></i> 查看批改报告
              </button>
            </template>
            <template v-else>
              <div class="status-pending">
                <i class="fas fa-hourglass-half spin"></i>
                <span>老师正在批改中...</span>
              </div>
              <p class="tips">批改完成后将第一时间通知您</p>
            </template>
          </div>
        </div>
      </template>
      
      <!-- 未提交状态 - 提交表单 -->
      <template v-else>
        <div class="section-card">
          <h3 class="section-title"><i class="fas fa-upload"></i> 提交作业</h3>
          
          <!-- 图片上传 -->
          <div class="upload-section">
            <p class="upload-label">上传作业图片 (最多10张)</p>
            <van-uploader 
              v-model="fileList" 
              :max-count="10"
              :max-size="10 * 1024 * 1024"
              multiple
              :before-read="beforeRead"
              :after-read="afterRead"
              @oversize="onOversize"
            >
              <div class="upload-trigger">
                <i class="fas fa-camera"></i>
                <span>点击上传</span>
              </div>
            </van-uploader>
          </div>
          
          <!-- 文字输入 -->
          <div class="text-section">
            <p class="text-label">或输入文字答案</p>
            <textarea 
              v-model="textContent" 
              class="form-textarea" 
              placeholder="在此输入您的答案..."
              rows="4"
            ></textarea>
          </div>
          
          <!-- 提交按钮 -->
          <button 
            class="btn btn-primary btn-block" 
            @click="handleSubmit"
            :disabled="!canSubmit || submitting"
          >
            <i v-if="submitting" class="fas fa-spinner spin"></i>
            <span v-else>提交作业</span>
          </button>
        </div>
      </template>
    </template>
    
    <!-- PC端 -->
    <template v-else>
      <div class="pc-detail">
        <!-- 面包屑 -->
        <div class="breadcrumb">
          <span @click="goBack"><i class="fas fa-arrow-left"></i> 返回作业列表</span>
        </div>
        
        <div class="detail-grid">
          <!-- 左侧：作业信息 -->
          <div class="detail-main">
            <div class="card info-card">
              <div class="card-header">
                <span class="subject-tag">{{ assignment.subjectName }}</span>
                <span class="status-tag" :class="statusClass">{{ assignment.statusText }}</span>
              </div>
              <h1 class="assignment-title">{{ assignment.title }}</h1>
              <div class="assignment-meta">
                <span class="meta-item">
                  <i class="fas fa-clock"></i> {{ assignment.remainingTime }}
                </span>
                <span class="meta-item" v-if="assignment.totalScore">
                  <i class="fas fa-star"></i> 总分：{{ assignment.totalScore }}分
                </span>
              </div>
            </div>
            
            <div class="card content-card">
              <h2 class="card-title"><i class="fas fa-question-circle"></i> 题目内容</h2>
              <div class="content-body" v-html="formatContent(assignment.description)"></div>
            </div>
          </div>
          
          <!-- 右侧：提交/状态 -->
          <div class="detail-side">
            <!-- 已提交 -->
            <div class="card" v-if="submission">
              <h2 class="card-title"><i class="fas fa-paper-plane"></i> 我的提交</h2>
              
              <div class="submitted-preview" v-if="submissionImages.length > 0">
                <div 
                  class="preview-item" 
                  v-for="(img, idx) in submissionImages" 
                  :key="idx"
                  @click="previewImage(idx)"
                >
                  <img :src="img" alt="提交图片" />
                </div>
              </div>
              
              <div class="submitted-text" v-if="submission.content">
                <p>{{ submission.content }}</p>
              </div>
              
              <div class="grading-result">
                <!-- status: 0=待批改, 1=已批改 -->
                <template v-if="submission.status === 1">
                  <div class="result-success">
                    <i class="fas fa-check-circle"></i>
                    <div class="result-text">
                      <span class="label">批改完成</span>
                      <span class="score" v-if="submission.totalScore">得分：{{ submission.totalScore }}分</span>
                    </div>
                  </div>
                  <button class="btn btn-primary btn-block" @click="viewReport">
                    <i class="fas fa-file-alt"></i> 查看批改报告
                  </button>
                </template>
                <template v-else>
                  <div class="result-pending">
                    <i class="fas fa-hourglass-half"></i>
                    <div class="result-text">
                      <span class="label">等待批改中</span>
                      <span class="desc">老师正在认真批改您的作业</span>
                    </div>
                  </div>
                </template>
              </div>
            </div>
            
            <!-- 未提交 -->
            <div class="card submit-card" v-else>
              <h2 class="card-title"><i class="fas fa-upload"></i> 提交作业</h2>
              
              <div class="upload-area">
                <p class="upload-tip">上传作业图片（最多10张）</p>
                <van-uploader 
                  v-model="fileList" 
                  :max-count="10"
                  :max-size="10 * 1024 * 1024"
                  multiple
                  :before-read="beforeRead"
                  :after-read="afterRead"
                  @oversize="onOversize"
                >
                  <div class="upload-box">
                    <i class="fas fa-cloud-upload-alt"></i>
                    <span>点击或拖拽上传</span>
                  </div>
                </van-uploader>
              </div>
              
              <div class="text-area">
                <p class="text-tip">或输入文字答案</p>
                <textarea 
                  v-model="textContent" 
                  class="form-textarea" 
                  placeholder="在此输入您的答案..."
                  rows="5"
                ></textarea>
              </div>
              
              <button 
                class="btn btn-primary btn-block" 
                @click="handleSubmit"
                :disabled="!canSubmit || submitting"
              >
                <i v-if="submitting" class="fas fa-spinner spin"></i>
                <span v-else><i class="fas fa-paper-plane"></i> 提交作业</span>
              </button>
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
import { showToast, showImagePreview } from 'vant';
import { getAssignmentDetail } from '../../api/assignment';
import { getMySubmission, submitAssignment, uploadImage } from '../../api/submission';
import { useResponsive } from '../../utils/responsive';
import { compressImage } from '../../utils/imageCompressor';

const router = useRouter();
const route = useRoute();
const { isPCView } = useResponsive();

const assignmentId = route.params.id;

const assignment = ref({});
const submission = ref(null);
const fileList = ref([]);
const textContent = ref('');
const submitting = ref(false);

const showPreview = ref(false);
const previewImages = ref([]);
const previewIndex = ref(0);

const statusClass = computed(() => {
  // submission.status: 0=待批改, 1=已批改
  if (submission.value?.status === 1) return 'graded';
  if (submission.value?.status === 0) return 'submitted';
  if (assignment.value.expired) return 'expired';
  return 'pending';
});

const submissionImages = computed(() => {
  if (!submission.value?.images) return [];
  try {
    return JSON.parse(submission.value.images);
  } catch {
    return [];
  }
});

const canSubmit = computed(() => {
  return fileList.value.length > 0 || textContent.value.trim().length > 0;
});

const loadData = async () => {
  try {
    // request.js 响应拦截器已返回 res.data
    // 加载作业详情
    const data = await getAssignmentDetail(assignmentId);
    if (data) {
      assignment.value = data;
    }
    
    // 加载我的提交
    const subData = await getMySubmission(assignmentId);
    if (subData) {
      submission.value = subData;
    }
  } catch (error) {
    console.error('加载数据失败:', error);
    showToast('加载数据失败');
  }
};

const formatContent = (content) => {
  if (!content) return '';
  return content.replace(/\n/g, '<br>');
};

const beforeRead = (file) => {
  // 处理多文件上传的情况
  const files = Array.isArray(file) ? file : [file];
  
  for (const f of files) {
    if (!f.type || !f.type.startsWith('image/')) {
      showToast('请上传图片文件');
      return false;
    }
  }
  return true;
};

// 将文件转为 base64
const fileToBase64 = (file) => {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = (e) => resolve(e.target.result);
    reader.onerror = () => resolve(null);
    reader.readAsDataURL(file);
  });
};

const afterRead = async (file) => {
  const files = Array.isArray(file) ? file : [file];
  
  for (const f of files) {
    f.status = 'uploading';
    f.message = '压缩中...';
    
    try {
      // 压缩图片
      const compressed = await compressImage(f.file, 2);
      console.log('压缩完成，大小:', compressed.size);
      
      // 如果进行了压缩（文件不同），更新预览内容
      if (compressed !== f.file) {
        const base64 = await fileToBase64(compressed);
        if (base64) {
          f.content = base64;
        }
      }
      
      f.message = '上传中...';
      
      // 上传 - request.js 响应拦截器已返回 res.data
      const url = await uploadImage(compressed);
      console.log('上传成功，返回URL:', url);
      
      if (url) {
        f.status = 'done';
        f.url = url;
        f.message = '';
      } else {
        f.status = 'failed';
        f.message = '服务器未返回URL';
      }
    } catch (error) {
      console.error('上传失败:', error);
      f.status = 'failed';
      f.message = error.message || '上传失败';
    }
  }
};

const onOversize = () => {
  showToast('图片大小不能超过10MB');
};

const handleSubmit = async () => {
  if (!canSubmit.value) {
    showToast('请上传图片或输入答案');
    return;
  }
  
  submitting.value = true;
  
  try {
    // 收集已上传成功的图片URL
    const images = fileList.value
      .filter(f => f.status === 'done' && f.url)
      .map(f => f.url);
    
    // request.js 响应拦截器已返回 res.data
    await submitAssignment({
      assignmentId: Number(assignmentId),
      images: JSON.stringify(images),
      content: textContent.value.trim()
    });
    
    showToast({
      type: 'success',
      message: '提交成功'
    });
    // 重新加载数据
    await loadData();
  } catch (error) {
    console.error('提交失败:', error);
    showToast('提交失败，请重试');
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

const viewReport = () => {
  if (submission.value?.id) {
    router.push(`/student/report/${submission.value.id}`);
  }
};

const goBack = () => {
  router.push('/student/assignment');
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.assignment-detail {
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

.nav-bar span {
  font-size: 17px;
  font-weight: 600;
  color: var(--gray-900);
}

.assignment-info {
  background: var(--white);
  padding: 20px;
  margin-bottom: 12px;
}

.info-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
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
  padding: 4px 12px;
  border-radius: var(--radius-full);
}

.status-tag.pending { background: #fef3c7; color: #d97706; }
.status-tag.submitted { background: #dbeafe; color: #2563eb; }
.status-tag.graded { background: #d1fae5; color: #059669; }
.status-tag.expired { background: #fee2e2; color: #dc2626; }

.title {
  font-size: 20px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 12px;
}

.meta {
  font-size: 13px;
  color: var(--gray-500);
}

.meta i {
  margin-right: 6px;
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

.content-text {
  font-size: 14px;
  color: var(--gray-700);
  line-height: 1.8;
}

.reference-answer {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px dashed var(--gray-200);
}

.reference-answer h4 {
  font-size: 14px;
  color: var(--warning);
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
}

.answer-text {
  font-size: 13px;
  color: var(--gray-600);
  background: #fef3c7;
  padding: 12px;
  border-radius: var(--radius);
}

.submitted-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 16px;
}

.submitted-images :deep(.van-image) {
  width: 100%;
  aspect-ratio: 1;
  border-radius: var(--radius);
  overflow: hidden;
}

.submitted-text {
  background: var(--gray-50);
  padding: 12px;
  border-radius: var(--radius);
  margin-bottom: 16px;
}

.submitted-text p {
  font-size: 14px;
  color: var(--gray-700);
  white-space: pre-wrap;
}

.grading-status {
  text-align: center;
  padding: 20px 0;
}

.status-success, .status-pending {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.status-success i {
  font-size: 48px;
  color: var(--success);
}

.status-success span {
  font-size: 16px;
  font-weight: 600;
  color: var(--success);
}

.status-pending i {
  font-size: 48px;
  color: var(--primary);
}

.status-pending span {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-700);
}

.tips {
  font-size: 13px;
  color: var(--gray-500);
}

.upload-section, .text-section {
  margin-bottom: 20px;
}

.upload-label, .text-label {
  font-size: 13px;
  color: var(--gray-600);
  margin-bottom: 10px;
}

.upload-trigger {
  width: 100px;
  height: 100px;
  background: var(--gray-50);
  border: 2px dashed var(--gray-300);
  border-radius: var(--radius);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--gray-500);
  cursor: pointer;
}

.upload-trigger i {
  font-size: 24px;
}

.upload-trigger span {
  font-size: 12px;
}

/* ========== PC端样式 ========== */
.pc-detail {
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

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
}

.card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 28px;
  margin-bottom: 24px;
}

.detail-main .card:last-child {
  margin-bottom: 0;
}

.info-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.subject-tag {
  font-size: 13px;
  padding: 6px 14px;
  background: var(--gray-100);
  color: var(--gray-600);
  border-radius: var(--radius-full);
}

.assignment-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--gray-900);
  margin-bottom: 16px;
}

.assignment-meta {
  display: flex;
  gap: 24px;
}

.meta-item {
  font-size: 14px;
  color: var(--gray-500);
}

.meta-item i {
  margin-right: 8px;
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

.content-body, .reference-body {
  font-size: 15px;
  color: var(--gray-700);
  line-height: 1.9;
}

.reference-section {
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px dashed var(--gray-200);
}

.reference-section h3 {
  font-size: 15px;
  color: var(--warning);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.reference-body {
  background: #fefce8;
  padding: 16px;
  border-radius: var(--radius);
  font-size: 14px;
}

.submitted-preview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 16px;
}

.preview-item {
  aspect-ratio: 1;
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
}

.preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.grading-result {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--gray-100);
}

.result-success, .result-pending {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border-radius: var(--radius);
  margin-bottom: 16px;
}

.result-success {
  background: #d1fae5;
}

.result-success i {
  font-size: 32px;
  color: var(--success);
}

.result-text {
  display: flex;
  flex-direction: column;
}

.result-text .label {
  font-size: 15px;
  font-weight: 600;
}

.result-success .label {
  color: var(--success);
}

.result-text .score {
  font-size: 13px;
  color: var(--gray-600);
  margin-top: 2px;
}

.result-pending {
  background: var(--gray-100);
}

.result-pending i {
  font-size: 32px;
  color: var(--primary);
}

.result-pending .label {
  color: var(--gray-700);
}

.result-text .desc {
  font-size: 13px;
  color: var(--gray-500);
  margin-top: 2px;
}

.submit-card .upload-area, .submit-card .text-area {
  margin-bottom: 24px;
}

.upload-tip, .text-tip {
  font-size: 13px;
  color: var(--gray-600);
  margin-bottom: 12px;
}

.upload-box {
  width: 100%;
  height: 120px;
  background: var(--gray-50);
  border: 2px dashed var(--gray-300);
  border-radius: var(--radius);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: var(--gray-500);
  cursor: pointer;
  transition: all 0.2s;
}

.upload-box:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.upload-box i {
  font-size: 32px;
}

.upload-box span {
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

