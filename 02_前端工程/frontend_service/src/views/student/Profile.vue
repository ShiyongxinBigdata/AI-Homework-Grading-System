<template>
  <div class="profile-page" :class="{ 'is-pc': isPCView }">
    <!-- 移动端 -->
    <template v-if="!isPCView">
      <!-- 用户信息区 -->
      <div class="profile-header">
        <div class="header-bg"></div>
        <div class="user-card">
          <div class="avatar">
            <i class="fas fa-user-graduate"></i>
          </div>
          <div class="user-info">
            <h2 class="name">{{ userInfo.realName }}</h2>
            <p class="id">学号：{{ userInfo.username }}</p>
          </div>
        </div>
      </div>
      
      <!-- 统计 -->
      <div class="stats-section">
        <div class="stat-item">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">总作业</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.completed }}</div>
          <div class="stat-label">已完成</div>
        </div>
        <div class="stat-item">
          <div class="stat-value text-success">{{ stats.avgScore }}</div>
          <div class="stat-label">平均分</div>
        </div>
      </div>
      
      <!-- 菜单列表 -->
      <div class="menu-section">
        <div class="menu-item" @click="showChangePwdDialog = true">
          <div class="menu-left">
            <i class="fas fa-lock icon"></i>
            <span>修改密码</span>
          </div>
          <i class="fas fa-angle-right"></i>
        </div>
        <div class="menu-item" @click="showAbout = true">
          <div class="menu-left">
            <i class="fas fa-info-circle icon"></i>
            <span>关于系统</span>
          </div>
          <i class="fas fa-angle-right"></i>
        </div>
      </div>
      
      <!-- 退出按钮 -->
      <div class="logout-section">
        <button class="btn-logout" @click="handleLogout">
          <i class="fas fa-sign-out-alt"></i> 退出登录
        </button>
      </div>
    </template>
    
    <!-- PC端 -->
    <template v-else>
      <div class="pc-profile">
        <div class="profile-grid">
          <!-- 左侧用户信息 -->
          <div class="profile-card main-card">
            <div class="user-header">
              <div class="avatar-large">
                <i class="fas fa-user-graduate"></i>
              </div>
              <div class="user-details">
                <h1 class="name">{{ userInfo.realName }}</h1>
                <p class="id">学号：{{ userInfo.username }}</p>
                <div class="user-tags">
                  <span class="tag"><i class="fas fa-graduation-cap"></i> 学生</span>
                </div>
              </div>
            </div>
            
            <div class="user-stats">
              <div class="stat-box">
                <span class="num">{{ stats.total }}</span>
                <span class="label">总作业数</span>
              </div>
              <div class="stat-box">
                <span class="num">{{ stats.completed }}</span>
                <span class="label">已完成</span>
              </div>
              <div class="stat-box highlight">
                <span class="num">{{ stats.avgScore }}</span>
                <span class="label">平均分</span>
              </div>
            </div>
          </div>
          
          <!-- 右侧操作 -->
          <div class="profile-card">
            <h3 class="card-title"><i class="fas fa-cog"></i> 账号设置</h3>
            <div class="settings-list">
              <div class="settings-item" @click="showChangePwdDialog = true">
                <div class="item-icon">
                  <i class="fas fa-lock"></i>
                </div>
                <div class="item-content">
                  <h4>修改密码</h4>
                  <p>更新您的登录密码</p>
                </div>
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>
            
            <button class="btn btn-outline btn-block" @click="handleLogout">
              <i class="fas fa-sign-out-alt"></i> 退出登录
            </button>
          </div>
        </div>
      </div>
    </template>
    
    <!-- 修改密码弹窗 -->
    <van-popup v-model:show="showChangePwdDialog" position="center" round :style="{ width: '90%', maxWidth: '400px' }">
      <div class="pwd-dialog">
        <h3><i class="fas fa-lock"></i> 修改密码</h3>
        <div class="form-group">
          <label>原密码</label>
          <div class="input-wrapper">
            <input :type="showOldPwd ? 'text' : 'password'" v-model="pwdForm.oldPassword" placeholder="请输入原密码" class="form-input" />
            <i :class="showOldPwd ? 'fas fa-eye' : 'fas fa-eye-slash'" class="toggle-pwd" @click="showOldPwd = !showOldPwd"></i>
          </div>
        </div>
        <div class="form-group">
          <label>新密码</label>
          <div class="input-wrapper">
            <input :type="showNewPwd ? 'text' : 'password'" v-model="pwdForm.newPassword" placeholder="请输入新密码(至少6位)" class="form-input" />
            <i :class="showNewPwd ? 'fas fa-eye' : 'fas fa-eye-slash'" class="toggle-pwd" @click="showNewPwd = !showNewPwd"></i>
          </div>
        </div>
        <div class="form-group">
          <label>确认密码</label>
          <div class="input-wrapper">
            <input :type="showConfirmPwd ? 'text' : 'password'" v-model="pwdForm.confirmPassword" placeholder="请再次输入新密码" class="form-input" />
            <i :class="showConfirmPwd ? 'fas fa-eye' : 'fas fa-eye-slash'" class="toggle-pwd" @click="showConfirmPwd = !showConfirmPwd"></i>
          </div>
        </div>
        <div class="dialog-actions">
          <button class="btn btn-secondary" @click="showChangePwdDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleChangePwd" :disabled="changingPwd">
            <i v-if="changingPwd" class="fas fa-spinner spin"></i>
            <span v-else>确认修改</span>
          </button>
        </div>
      </div>
    </van-popup>
    
    <!-- 关于系统弹窗 -->
    <van-popup v-model:show="showAbout" round position="bottom" :style="{ height: '50%' }">
      <div class="about-popup">
        <h3>关于智慧作业</h3>
        <div class="about-content">
          <p><strong>版本号：</strong>1.0.0</p>
          <p><strong>系统简介：</strong></p>
          <p>智慧作业批改系统是一款专为师生打造的智能作业管理平台，通过先进的AI技术，为学生提供精准的作业反馈和思维诊断，帮助老师高效批改、精准教学。</p>
          <p class="features-title"><strong>核心功能：</strong></p>
          <ul>
            <li>智能批改：快速准确的作业评分</li>
            <li>思维诊断：深入分析学习薄弱点</li>
            <li>个性反馈：针对性的学习建议</li>
          </ul>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { showConfirmDialog, showToast } from 'vant';
import { getStudentAssignmentList } from '../../api/assignment';
import { changePassword } from '../../api/auth';
import { useResponsive } from '../../utils/responsive';

const router = useRouter();
const { isPCView } = useResponsive();

const showAbout = ref(false);
const showChangePwdDialog = ref(false);
const changingPwd = ref(false);
const showOldPwd = ref(false);
const showNewPwd = ref(false);
const showConfirmPwd = ref(false);
const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

const userInfo = computed(() => ({
  realName: localStorage.getItem('realName') || '用户',
  username: localStorage.getItem('userId') || '--'
}));

const stats = ref({
  total: 0,
  completed: 0,
  avgScore: '--'
});

const loadStats = async () => {
  try {
    // 学生端使用专用接口，返回带提交状态的列表
    const list = await getStudentAssignmentList() || [];
    stats.value.total = list.length;
    
    const gradedList = list.filter(a => a.submissionStatus === 2);
    stats.value.completed = gradedList.length;
    
    if (gradedList.length > 0) {
      const totalScore = gradedList.reduce((sum, a) => sum + (a.totalScore || 0), 0);
      stats.value.avgScore = Math.round(totalScore / gradedList.length);
    }
  } catch (error) {
    console.error('加载统计数据失败:', error);
  }
};

const handleChangePwd = async () => {
  // 表单验证
  if (!pwdForm.value.oldPassword) {
    showToast('请输入原密码');
    return;
  }
  if (!pwdForm.value.newPassword || pwdForm.value.newPassword.length < 6) {
    showToast('新密码长度不能少于6位');
    return;
  }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    showToast('两次输入的密码不一致');
    return;
  }
  
  changingPwd.value = true;
  try {
    await changePassword(pwdForm.value);
    showToast({
      type: 'success',
      message: '密码修改成功'
    });
    showChangePwdDialog.value = false;
    // 清空表单
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' };
  } catch (error) {
    console.error('修改密码失败:', error);
  } finally {
    changingPwd.value = false;
  }
};

const handleLogout = async () => {
  try {
    await showConfirmDialog({
      title: '确认退出',
      message: '确定要退出登录吗？'
    });
    
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    localStorage.removeItem('realName');
    router.push('/login');
  } catch {
    // 用户取消
  }
};

onMounted(() => {
  loadStats();
});
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: var(--gray-100);
}

/* ========== 移动端样式 ========== */
.profile-header {
  position: relative;
  padding-bottom: 30px;
}

.profile-header .header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 140px;
  background: var(--gradient-primary);
  border-radius: 0 0 30px 30px;
}

.user-card {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 30px 20px;
}

.avatar {
  width: 72px;
  height: 72px;
  background: var(--white);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: var(--primary);
  box-shadow: var(--shadow-lg);
}

.user-info .name {
  font-size: 22px;
  font-weight: 700;
  color: var(--white);
  margin-bottom: 4px;
}

.user-info .id {
  font-size: 14px;
  color: rgba(255,255,255,0.9);
}

.stats-section {
  display: flex;
  background: var(--white);
  margin: 0 16px;
  border-radius: var(--radius-lg);
  padding: 20px 0;
  box-shadow: var(--shadow);
}

.stats-section .stat-item {
  flex: 1;
  text-align: center;
  border-right: 1px solid var(--gray-100);
}

.stats-section .stat-item:last-child {
  border-right: none;
}

.stats-section .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--gray-900);
}

.stats-section .stat-value.text-success {
  color: var(--success);
}

.stats-section .stat-label {
  font-size: 12px;
  color: var(--gray-500);
  margin-top: 4px;
}

.menu-section {
  margin: 20px 16px;
  background: var(--white);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--gray-100);
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:active {
  background: var(--gray-50);
}

.menu-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.menu-left .icon {
  width: 36px;
  height: 36px;
  background: var(--gray-100);
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary);
}

.menu-left span {
  font-size: 15px;
  color: var(--gray-800);
}

.menu-item > i {
  color: var(--gray-400);
}

.logout-section {
  padding: 20px 16px;
}

.btn-logout {
  width: 100%;
  padding: 14px;
  background: var(--white);
  border: 2px solid var(--danger);
  border-radius: var(--radius);
  color: var(--danger);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-logout:active {
  background: var(--danger);
  color: var(--white);
}

/* ========== PC端样式 ========== */
.pc-profile {
  max-width: 900px;
  margin: 0 auto;
}

.profile-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 24px;
}

.profile-card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 32px;
  box-shadow: var(--shadow);
}

.main-card {
  grid-row: span 2;
}

.user-header {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid var(--gray-100);
}

.avatar-large {
  width: 100px;
  height: 100px;
  background: var(--gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  color: var(--white);
}

.user-details .name {
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-900);
  margin-bottom: 8px;
}

.user-details .id {
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 12px;
}

.user-tags {
  display: flex;
  gap: 8px;
}

.user-tags .tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: var(--gray-100);
  border-radius: var(--radius-full);
  font-size: 13px;
  color: var(--gray-600);
}

.user-stats {
  display: flex;
  gap: 20px;
}

.user-stats .stat-box {
  flex: 1;
  text-align: center;
  padding: 20px;
  background: var(--gray-50);
  border-radius: var(--radius-lg);
}

.user-stats .stat-box.highlight {
  background: var(--gradient-success);
  color: var(--white);
}

.user-stats .stat-box .num {
  display: block;
  font-size: 32px;
  font-weight: 700;
}

.user-stats .stat-box.highlight .num {
  color: var(--white);
}

.user-stats .stat-box:not(.highlight) .num {
  color: var(--gray-900);
}

.user-stats .stat-box .label {
  font-size: 13px;
  margin-top: 4px;
}

.user-stats .stat-box:not(.highlight) .label {
  color: var(--gray-500);
}

.card-title {
  font-size: 16px;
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

.settings-list {
  margin-bottom: 24px;
}

.settings-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--gray-50);
  border-radius: var(--radius);
  cursor: pointer;
  transition: background 0.2s;
}

.settings-item:hover {
  background: var(--gray-100);
}

.item-icon {
  width: 44px;
  height: 44px;
  background: var(--white);
  border-radius: var(--radius);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary);
  font-size: 18px;
}

.item-content {
  flex: 1;
}

.item-content h4 {
  font-size: 15px;
  font-weight: 600;
  color: var(--gray-800);
  margin-bottom: 2px;
}

.item-content p {
  font-size: 13px;
  color: var(--gray-500);
}

.settings-item > i {
  color: var(--gray-400);
}

/* ========== 弹窗 ========== */
.about-popup {
  padding: 24px;
}

.about-popup h3 {
  font-size: 18px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 20px;
  color: var(--gray-900);
}

.about-content {
  font-size: 14px;
  color: var(--gray-600);
  line-height: 1.8;
}

.about-content p {
  margin-bottom: 8px;
}

.about-content .features-title {
  margin-top: 16px;
}

.about-content ul {
  margin-left: 20px;
  margin-top: 8px;
}

.about-content li {
  margin-bottom: 4px;
}

/* 修改密码弹窗 */
.pwd-dialog {
  padding: 24px;
}

.pwd-dialog h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--gray-900);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.pwd-dialog h3 i {
  color: var(--primary);
}

.pwd-dialog .form-group {
  margin-bottom: 16px;
}

.pwd-dialog .form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--gray-700);
  margin-bottom: 8px;
}

.pwd-dialog .input-wrapper {
  position: relative;
}

.pwd-dialog .form-input {
  width: 100%;
  padding: 12px 40px 12px 16px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  transition: border-color 0.2s;
}

.pwd-dialog .form-input:focus {
  outline: none;
  border-color: var(--primary);
}

.pwd-dialog .toggle-pwd {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--gray-400);
  cursor: pointer;
  font-size: 16px;
  transition: color 0.2s;
}

.pwd-dialog .toggle-pwd:hover {
  color: var(--primary);
}

.dialog-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.dialog-actions .btn {
  flex: 1;
  padding: 12px;
  border-radius: var(--radius);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.dialog-actions .btn-secondary {
  background: var(--gray-100);
  border: none;
  color: var(--gray-700);
}

.dialog-actions .btn-primary {
  background: var(--primary);
  border: none;
  color: white;
}
</style>

