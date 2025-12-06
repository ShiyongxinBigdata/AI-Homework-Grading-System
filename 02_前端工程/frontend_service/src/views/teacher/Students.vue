<template>
  <div class="students-page">
    <div class="page-header">
      <h1>学生管理</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="showBatchDialog = true">
          <i class="fas fa-users"></i> 批量添加
        </button>
        <button class="btn btn-primary" @click="openAddDialog">
          <i class="fas fa-plus"></i> 添加学生
        </button>
      </div>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="filter-bar">
      <div class="search-box">
        <i class="fas fa-search"></i>
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索学号或姓名..."
          @keyup.enter="handleSearch"
        >
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">
          <i class="fas fa-times"></i>
        </button>
      </div>
      <select class="form-select class-filter" v-model="selectedClass" @change="handleSearch">
        <option value="">全部班级</option>
        <option v-for="cls in classList" :key="cls" :value="cls">{{ cls }}</option>
      </select>
      <button class="btn btn-outline" @click="handleSearch">
        <i class="fas fa-search"></i> 搜索
      </button>
    </div>
    
    <!-- 统计信息 -->
    <div class="stats-bar">
      <span class="stat-item">
        <i class="fas fa-users"></i>
        共 <strong>{{ totalCount }}</strong> 名学生
      </span>
      <span class="stat-item" v-if="selectedClass">
        <i class="fas fa-filter"></i>
        当前筛选：{{ selectedClass }}
      </span>
    </div>
    
    <!-- 学生列表 -->
    <div class="students-card">
      <div class="table-container" v-if="studentList.length > 0">
        <table class="data-table">
          <thead>
            <tr>
              <th>学号</th>
              <th>姓名</th>
              <th>班级</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in studentList" :key="student.id">
              <td>
                <span class="student-id">{{ student.username }}</span>
              </td>
              <td>
                <div class="student-name">
                  <div class="avatar">
                    {{ student.realName?.charAt(0) || '?' }}
                  </div>
                  <span>{{ student.realName }}</span>
                </div>
              </td>
              <td>
                <span class="class-tag" v-if="student.className">{{ student.className }}</span>
                <span class="no-class" v-else>未分配</span>
              </td>
              <td>
                <span class="date">{{ formatDate(student.createdTime) }}</span>
              </td>
              <td>
                <div class="action-btns">
                  <button class="btn-icon" title="编辑" @click="openEditDialog(student)">
                    <i class="fas fa-edit"></i>
                  </button>
                  <button class="btn-icon" title="重置密码" @click="handleResetPassword(student)">
                    <i class="fas fa-key"></i>
                  </button>
                  <button class="btn-icon danger" title="删除" @click="handleDelete(student)">
                    <i class="fas fa-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-else-if="!loading">
        <i class="fas fa-user-graduate"></i>
        <h3>暂无学生数据</h3>
        <p>点击"添加学生"开始添加</p>
      </div>
      
      <!-- 加载中 -->
      <div class="loading-state" v-if="loading">
        <van-loading type="spinner" color="#6366f1" />
        <p>加载中...</p>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="totalCount > pageSize">
        <van-pagination 
          v-model="currentPage" 
          :total-items="totalCount"
          :items-per-page="pageSize"
          :show-page-size="5"
          @change="loadStudents"
        />
      </div>
    </div>
    
    <!-- 添加/编辑学生弹窗 -->
    <van-popup 
      v-model:show="showFormDialog" 
      position="center"
      round
      :style="{ width: isMobile ? '90%' : '450px' }"
    >
      <div class="form-dialog">
        <div class="dialog-header">
          <h3>{{ isEdit ? '编辑学生' : '添加学生' }}</h3>
          <button class="close-btn" @click="showFormDialog = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>学号 <span class="required">*</span></label>
            <input 
              type="text" 
              v-model="formData.username" 
              placeholder="请输入学号"
              :disabled="isEdit"
            >
          </div>
          <div class="form-group">
            <label>姓名 <span class="required">*</span></label>
            <input 
              type="text" 
              v-model="formData.realName" 
              placeholder="请输入姓名"
            >
          </div>
          <div class="form-group">
            <label>班级</label>
            <div class="class-input">
              <input 
                type="text" 
                v-model="formData.className" 
                placeholder="请输入或选择班级"
                list="class-list"
              >
              <datalist id="class-list">
                <option v-for="cls in classList" :key="cls" :value="cls"></option>
              </datalist>
            </div>
          </div>
          <div class="form-group" v-if="!isEdit">
            <label>初始密码</label>
            <input 
              type="text" 
              v-model="formData.password" 
              placeholder="默认为 123456"
            >
            <p class="form-hint">留空则使用默认密码 123456</p>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-secondary" @click="showFormDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit" :disabled="submitting">
            {{ submitting ? '提交中...' : (isEdit ? '保存' : '添加') }}
          </button>
        </div>
      </div>
    </van-popup>
    
    <!-- 批量添加弹窗 -->
    <van-popup 
      v-model:show="showBatchDialog" 
      position="center"
      round
      :style="{ width: isMobile ? '95%' : '600px', maxHeight: '80vh' }"
    >
      <div class="form-dialog batch-dialog">
        <div class="dialog-header">
          <h3>批量添加学生</h3>
          <button class="close-btn" @click="showBatchDialog = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>默认班级</label>
            <div class="class-input">
              <input 
                type="text" 
                v-model="batchData.defaultClassName" 
                placeholder="批量添加学生的默认班级"
                list="class-list-batch"
              >
              <datalist id="class-list-batch">
                <option v-for="cls in classList" :key="cls" :value="cls"></option>
              </datalist>
            </div>
          </div>
          <div class="form-group">
            <label>学生信息 <span class="required">*</span></label>
            <p class="form-hint">每行一个学生，格式：学号,姓名[,班级]（班级可选）</p>
            <textarea 
              v-model="batchData.text" 
              placeholder="示例：
2024001,张三
2024002,李四,计算机2班
2024003,王五"
              rows="10"
            ></textarea>
          </div>
          <div class="preview-section" v-if="parsedStudents.length > 0">
            <label>预览（共 {{ parsedStudents.length }} 人）</label>
            <div class="preview-list">
              <div class="preview-item" v-for="(s, i) in parsedStudents.slice(0, 5)" :key="i">
                <span class="num">{{ i + 1 }}.</span>
                <span class="id">{{ s.username }}</span>
                <span class="name">{{ s.realName }}</span>
                <span class="class">{{ s.className || batchData.defaultClassName || '未分配' }}</span>
              </div>
              <div class="preview-more" v-if="parsedStudents.length > 5">
                ... 还有 {{ parsedStudents.length - 5 }} 人
              </div>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-secondary" @click="showBatchDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleBatchSubmit" :disabled="submitting || parsedStudents.length === 0">
            {{ submitting ? '提交中...' : `添加 ${parsedStudents.length} 人` }}
          </button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import { 
  getStudentPage, 
  getClassList as fetchClassList, 
  addStudent, 
  updateStudent, 
  deleteStudent,
  resetStudentPassword,
  batchAddStudents 
} from '@/api/student'
import { useResponsive } from '@/utils/responsive'

const { isMobile } = useResponsive()

// 列表数据
const studentList = ref([])
const classList = ref([])
const totalCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(50)
const loading = ref(false)

// 搜索筛选
const searchKeyword = ref('')
const selectedClass = ref('')

// 表单弹窗
const showFormDialog = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formData = ref({
  id: null,
  username: '',
  realName: '',
  className: '',
  password: ''
})

// 批量添加
const showBatchDialog = ref(false)
const batchData = ref({
  defaultClassName: '',
  text: ''
})

// 解析批量输入
const parsedStudents = computed(() => {
  if (!batchData.value.text.trim()) return []
  
  const lines = batchData.value.text.trim().split('\n')
  const students = []
  
  for (const line of lines) {
    const trimmed = line.trim()
    if (!trimmed) continue
    
    // 支持逗号、制表符、空格分隔
    const parts = trimmed.split(/[,\t，\s]+/)
    if (parts.length >= 2) {
      students.push({
        username: parts[0].trim(),
        realName: parts[1].trim(),
        className: parts[2]?.trim() || ''
      })
    }
  }
  
  return students
})

// 加载学生列表
const loadStudents = async () => {
  loading.value = true
  try {
    const data = await getStudentPage({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      className: selectedClass.value || undefined
    })
    
    studentList.value = data?.records || []
    totalCount.value = data?.total || 0
  } catch (error) {
    console.error('加载学生列表失败:', error)
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

// 加载班级列表
const loadClassList = async () => {
  try {
    const data = await fetchClassList()
    classList.value = data || []
  } catch (error) {
    console.error('加载班级列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadStudents()
}

// 清空搜索
const clearSearch = () => {
  searchKeyword.value = ''
  handleSearch()
}

// 打开添加弹窗
const openAddDialog = () => {
  isEdit.value = false
  formData.value = {
    id: null,
    username: '',
    realName: '',
    className: '',
    password: ''
  }
  showFormDialog.value = true
}

// 打开编辑弹窗
const openEditDialog = (student) => {
  isEdit.value = true
  formData.value = {
    id: student.id,
    username: student.username,
    realName: student.realName,
    className: student.className || '',
    password: ''
  }
  showFormDialog.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formData.value.username?.trim()) {
    showToast('请输入学号')
    return
  }
  if (!formData.value.realName?.trim()) {
    showToast('请输入姓名')
    return
  }
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateStudent(formData.value.id, {
        realName: formData.value.realName,
        className: formData.value.className
      })
      showToast('更新成功')
    } else {
      await addStudent({
        username: formData.value.username,
        realName: formData.value.realName,
        className: formData.value.className,
        password: formData.value.password || undefined
      })
      showToast('添加成功')
    }
    
    showFormDialog.value = false
    loadStudents()
    loadClassList()
  } catch (error) {
    console.error('提交失败:', error)
    showToast(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// 批量提交
const handleBatchSubmit = async () => {
  if (parsedStudents.value.length === 0) {
    showToast('请输入学生信息')
    return
  }
  
  submitting.value = true
  try {
    const result = await batchAddStudents({
      students: parsedStudents.value,
      defaultClassName: batchData.value.defaultClassName
    })
    
    showToast(result || '添加成功')
    showBatchDialog.value = false
    batchData.value = { defaultClassName: '', text: '' }
    loadStudents()
    loadClassList()
  } catch (error) {
    console.error('批量添加失败:', error)
    showToast(error.message || '添加失败')
  } finally {
    submitting.value = false
  }
}

// 重置密码
const handleResetPassword = async (student) => {
  try {
    await showConfirmDialog({
      title: '重置密码',
      message: `确定要将 ${student.realName} 的密码重置为 123456 吗？`
    })
    
    await resetStudentPassword(student.id)
    showToast('密码已重置为 123456')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
      showToast('重置失败')
    }
  }
}

// 删除学生
const handleDelete = async (student) => {
  try {
    await showConfirmDialog({
      title: '删除确认',
      message: `确定要删除学生 ${student.realName}（${student.username}）吗？此操作不可恢复。`
    })
    
    await deleteStudent(student.id)
    showToast('删除成功')
    loadStudents()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      showToast('删除失败')
    }
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  loadStudents()
  loadClassList()
})
</script>

<style scoped>
.students-page {
  max-width: 1200px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  flex: 1;
  min-width: 200px;
  max-width: 350px;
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
  padding: 10px 36px 10px 40px;
  border: 1px solid var(--gray-200);
  border-radius: var(--radius-lg);
  font-size: 14px;
  transition: all 0.2s;
}

.search-box input:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.clear-btn {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: var(--gray-400);
  cursor: pointer;
  padding: 4px;
}

.clear-btn:hover {
  color: var(--gray-600);
}

.class-filter {
  min-width: 150px;
}

/* 统计栏 */
.stats-bar {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: var(--gray-50);
  border-radius: var(--radius-lg);
}

.stat-item {
  font-size: 14px;
  color: var(--gray-600);
}

.stat-item i {
  margin-right: 6px;
  color: var(--primary);
}

.stat-item strong {
  color: var(--gray-900);
}

/* 学生卡片 */
.students-card {
  background: var(--white);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  background: var(--gray-50);
  padding: 14px 16px;
  text-align: left;
  font-weight: 600;
  font-size: 13px;
  color: var(--gray-600);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid var(--gray-200);
}

.data-table td {
  padding: 14px 16px;
  border-bottom: 1px solid var(--gray-100);
  font-size: 14px;
  color: var(--gray-700);
}

.data-table tr:hover {
  background: var(--gray-50);
}

.student-id {
  font-family: 'Consolas', 'Monaco', monospace;
  background: var(--gray-100);
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 13px;
}

.student-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), #818cf8);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
}

.class-tag {
  display: inline-block;
  padding: 4px 10px;
  background: #e0e7ff;
  color: var(--primary);
  border-radius: 12px;
  font-size: 13px;
}

.no-class {
  color: var(--gray-400);
  font-size: 13px;
}

.date {
  color: var(--gray-500);
  font-size: 13px;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.btn-icon {
  width: 32px;
  height: 32px;
  border: none;
  background: var(--gray-100);
  border-radius: var(--radius-md);
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-icon:hover {
  background: var(--primary);
  color: white;
}

.btn-icon.danger:hover {
  background: #ef4444;
  color: white;
}

/* 空状态 */
.empty-state {
  padding: 80px 20px;
  text-align: center;
}

.empty-state i {
  font-size: 64px;
  color: var(--gray-300);
  margin-bottom: 20px;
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

/* 加载状态 */
.loading-state {
  padding: 60px 20px;
  text-align: center;
}

.loading-state p {
  margin-top: 12px;
  color: var(--gray-500);
}

/* 分页 */
.pagination {
  padding: 16px;
  display: flex;
  justify-content: center;
  border-top: 1px solid var(--gray-100);
}

/* 弹窗样式 */
.form-dialog {
  padding: 0;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--gray-100);
}

.dialog-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
}

.close-btn {
  background: none;
  border: none;
  font-size: 18px;
  color: var(--gray-400);
  cursor: pointer;
  padding: 4px;
}

.close-btn:hover {
  color: var(--gray-600);
}

.dialog-body {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--gray-700);
  margin-bottom: 6px;
}

.form-group .required {
  color: #ef4444;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--gray-200);
  border-radius: var(--radius-md);
  font-size: 14px;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-group input:disabled {
  background: var(--gray-100);
  color: var(--gray-500);
  cursor: not-allowed;
}

.form-group textarea {
  resize: vertical;
  min-height: 120px;
  font-family: 'Consolas', 'Monaco', monospace;
}

.form-hint {
  font-size: 12px;
  color: var(--gray-500);
  margin-top: 4px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid var(--gray-100);
  background: var(--gray-50);
}

/* 批量添加预览 */
.preview-section {
  margin-top: 16px;
  padding: 12px;
  background: var(--gray-50);
  border-radius: var(--radius-md);
}

.preview-section label {
  font-size: 13px;
  font-weight: 600;
  color: var(--gray-600);
  margin-bottom: 8px;
  display: block;
}

.preview-list {
  font-size: 13px;
}

.preview-item {
  display: flex;
  gap: 12px;
  padding: 6px 0;
  border-bottom: 1px dashed var(--gray-200);
}

.preview-item:last-child {
  border-bottom: none;
}

.preview-item .num {
  color: var(--gray-400);
  width: 24px;
}

.preview-item .id {
  font-family: monospace;
  color: var(--primary);
  width: 100px;
}

.preview-item .name {
  color: var(--gray-700);
  flex: 1;
}

.preview-item .class {
  color: var(--gray-500);
}

.preview-more {
  text-align: center;
  padding: 8px;
  color: var(--gray-500);
  font-style: italic;
}

.batch-dialog .dialog-body {
  max-height: 50vh;
}

/* 响应式 */
@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
  }
  
  .search-box {
    max-width: none;
  }
  
  .data-table th:nth-child(4),
  .data-table td:nth-child(4) {
    display: none;
  }
  
  .header-actions {
    width: 100%;
  }
  
  .header-actions .btn {
    flex: 1;
  }
}
</style>
