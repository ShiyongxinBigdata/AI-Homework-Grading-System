<template>
  <div class="assignment-edit">
    <!-- 页面标题 -->
    <div class="page-header">
      <button class="btn-back" @click="goBack">
        <i class="fas fa-arrow-left"></i>
      </button>
      <h1>{{ isEdit ? '编辑作业' : '发布作业' }}</h1>
    </div>
    
    <!-- 表单 -->
    <div class="form-container">
      <div class="form-card">
        <h2 class="card-title"><i class="fas fa-info-circle"></i> 基本信息</h2>
        
        <div class="form-group">
          <label class="form-label required">作业标题</label>
          <input 
            type="text" 
            class="form-input" 
            v-model="formData.title"
            placeholder="请输入作业标题"
          />
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <label class="form-label required">所属科目</label>
            <select class="form-select" v-model="formData.subjectId">
              <option value="">请选择科目</option>
              <option v-for="s in subjects" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
          </div>
          
          <div class="form-group">
            <label class="form-label required">截止时间</label>
            <input 
              type="datetime-local" 
              class="form-input" 
              v-model="formData.deadline"
            />
          </div>
        </div>
        
        <div class="form-group">
          <label class="form-label">作业描述</label>
          <textarea 
            class="form-textarea" 
            v-model="formData.description"
            placeholder="简要描述作业要求..."
            rows="3"
          ></textarea>
        </div>
      </div>
      
      <div class="form-card">
        <h2 class="card-title"><i class="fas fa-file-alt"></i> 题目内容</h2>
        
        <div class="form-group">
          <label class="form-label required">题目详情</label>
          <textarea 
            class="form-textarea content-textarea" 
            v-model="formData.content"
            placeholder="请输入完整的题目内容..."
            rows="8"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label class="form-label">参考答案 <span class="optional">(可选，用于AI批改参考)</span></label>
          <textarea 
            class="form-textarea" 
            v-model="formData.referenceAnswer"
            placeholder="请输入参考答案..."
            rows="5"
          ></textarea>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">满分分值</label>
            <input 
              type="number" 
              class="form-input" 
              v-model="formData.totalScore"
              placeholder="100"
              min="0"
              max="100"
            />
          </div>
          
          <div class="form-group">
            <label class="form-label">题目类型</label>
            <select class="form-select" v-model="formData.questionType">
              <option value="1">编程题</option>
              <option value="2">问答题</option>
              <option value="3">计算题</option>
              <option value="4">综合题</option>
            </select>
          </div>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="form-actions">
        <button class="btn btn-secondary" @click="goBack">
          取消
        </button>
        <button class="btn btn-primary" @click="handleSubmit" :disabled="submitting">
          <i v-if="submitting" class="fas fa-spinner spin"></i>
          <span v-else>{{ isEdit ? '保存修改' : '发布作业' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { showToast } from 'vant';
import { createAssignment, getAssignmentDetail, updateAssignment } from '../../api/assignment';

const router = useRouter();
const route = useRoute();

const assignmentId = route.params.id;
const isEdit = computed(() => !!assignmentId);

const subjects = ref([
  { id: 1, name: 'Java编程' },
  { id: 2, name: 'Python编程' },
  { id: 3, name: '数据库' },
  { id: 4, name: '前端开发' }
]);

const formData = ref({
  title: '',
  subjectId: '',
  deadline: '',
  description: '',
  content: '',
  referenceAnswer: '',
  totalScore: 100,
  questionType: '1'
});

const submitting = ref(false);

const loadAssignment = async () => {
  if (!assignmentId) return;
  
  try {
    // request.js 响应拦截器已返回 res.data
    const data = await getAssignmentDetail(assignmentId);
    if (data) {
      formData.value = {
        title: data.title || '',
        subjectId: data.subjectId || '',
        deadline: formatDatetimeLocal(data.deadline),
        description: data.description || '',
        content: data.content || '',
        referenceAnswer: data.referenceAnswer || '',
        totalScore: data.totalScore || 100,
        questionType: String(data.questionType || 1)
      };
    }
  } catch (error) {
    console.error('加载作业详情失败:', error);
    showToast('加载作业详情失败');
  }
};

const formatDatetimeLocal = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  // 转换为 datetime-local 格式
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day}T${hours}:${minutes}`;
};

const validateForm = () => {
  if (!formData.value.title.trim()) {
    showToast('请输入作业标题');
    return false;
  }
  if (!formData.value.subjectId) {
    showToast('请选择所属科目');
    return false;
  }
  if (!formData.value.deadline) {
    showToast('请选择截止时间');
    return false;
  }
  if (!formData.value.content.trim()) {
    showToast('请输入题目内容');
    return false;
  }
  return true;
};

const handleSubmit = async () => {
  if (!validateForm()) return;
  
  submitting.value = true;
  
  try {
    // 如果有题目详情(content)，合并到描述中
    let fullDescription = formData.value.description || '';
    if (formData.value.content) {
      fullDescription = formData.value.content; // 题目详情作为主要描述
    }
    
    const submitData = {
      ...formData.value,
      description: fullDescription, // 使用题目详情作为描述
      subjectId: Number(formData.value.subjectId),
      totalScore: Number(formData.value.totalScore),
      questionType: Number(formData.value.questionType),
      deadline: new Date(formData.value.deadline).toISOString(),
      status: 1 // 发布状态
    };
    
    // 编辑时需要带上 id
    if (isEdit.value) {
      submitData.id = Number(assignmentId);
      await updateAssignment(submitData);
    } else {
      await createAssignment(submitData);
    }
    
    // request.js 响应拦截器已处理错误，能执行到这里说明成功
    showToast({
      type: 'success',
      message: isEdit.value ? '保存成功' : '发布成功'
    });
    router.push('/teacher/assignment');
  } catch (error) {
    console.error('提交失败:', error);
    showToast('操作失败，请重试');
  } finally {
    submitting.value = false;
  }
};

const goBack = () => {
  router.back();
};

onMounted(() => {
  if (isEdit.value) {
    loadAssignment();
  }
});
</script>

<style scoped>
.assignment-edit {
  max-width: 900px;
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

/* ========== 表单容器 ========== */
.form-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 28px;
  box-shadow: var(--shadow);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-800);
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--gray-100);
}

.card-title i {
  color: var(--primary);
}

/* ========== 表单元素 ========== */
.form-group {
  margin-bottom: 20px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-700);
  margin-bottom: 8px;
}

.form-label.required::after {
  content: '*';
  color: var(--danger);
  margin-left: 4px;
}

.optional {
  font-size: 12px;
  font-weight: 400;
  color: var(--gray-400);
}

.form-input, .form-select, .form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  transition: all 0.2s;
  background: var(--gray-50);
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  outline: none;
  border-color: var(--primary);
  background: var(--white);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
  font-family: inherit;
  line-height: 1.6;
}

.content-textarea {
  min-height: 200px;
}

/* ========== 操作按钮 ========== */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
}

.form-actions .btn {
  min-width: 120px;
}
</style>

