<template>
  <div class="settings-page">
    <div class="page-header">
      <h1>系统设置</h1>
    </div>
    
    <div class="settings-grid">
      <div class="settings-card">
        <div class="card-header">
          <i class="fas fa-user-cog"></i>
          <h2>账号设置</h2>
        </div>
        <div class="settings-item">
          <div class="item-info">
            <h4>修改密码</h4>
            <p>更新您的登录密码</p>
          </div>
          <button class="btn btn-outline" @click="showChangePwdDialog = true">修改</button>
        </div>
      </div>
      
      <div class="settings-card">
        <div class="card-header">
          <i class="fas fa-robot"></i>
          <h2>AI批改设置</h2>
        </div>
        <div class="settings-item">
          <div class="item-info">
            <h4>自动批改</h4>
            <p>学生提交后自动触发AI批改</p>
          </div>
          <van-switch v-model="settings.autoGrading" @change="saveSettings" />
        </div>
        <div class="settings-item">
          <div class="item-info">
            <h4>评语风格</h4>
            <p>AI评语的表达风格</p>
          </div>
          <select class="form-select" v-model="settings.commentStyle" @change="saveSettings">
            <option value="encouraging">鼓励型</option>
            <option value="strict">严格型</option>
            <option value="neutral">中性型</option>
          </select>
        </div>
      </div>
      
      <div class="settings-card">
        <div class="card-header">
          <i class="fas fa-info-circle"></i>
          <h2>关于系统</h2>
        </div>
        <div class="about-info">
          <div class="info-item">
            <span class="label">系统版本</span>
            <span class="value">1.0.0</span>
          </div>
          <div class="info-item">
            <span class="label">AI模型</span>
            <span class="value">DeepSeek</span>
          </div>
          <div class="info-item">
            <span class="label">技术栈</span>
            <span class="value">Vue3 + SpringBoot</span>
          </div>
        </div>
      </div>
    </div>
    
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
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { showToast } from 'vant';
import { changePassword } from '../../api/auth';

// 从 localStorage 读取设置，没有则使用默认值
const settings = ref({
  autoGrading: localStorage.getItem('autoGrading') !== 'false',
  commentStyle: localStorage.getItem('commentStyle') || 'encouraging'
});

// 监听设置变化，保存到 localStorage
const saveSettings = () => {
  localStorage.setItem('autoGrading', settings.value.autoGrading);
  localStorage.setItem('commentStyle', settings.value.commentStyle);
};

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
</script>

<style scoped>
.settings-page {
  max-width: 900px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--gray-900);
}

.settings-grid {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.settings-card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 24px;
  box-shadow: var(--shadow);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--gray-100);
}

.card-header i {
  font-size: 20px;
  color: var(--primary);
}

.card-header h2 {
  font-size: 16px;
  font-weight: 600;
  color: var(--gray-800);
}

.settings-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--gray-100);
}

.settings-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.item-info h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-800);
  margin-bottom: 4px;
}

.item-info p {
  font-size: 13px;
  color: var(--gray-500);
}

.form-select {
  padding: 8px 16px;
  border: 2px solid var(--gray-200);
  border-radius: var(--radius);
  font-size: 14px;
  color: var(--gray-700);
  background: var(--white);
  min-width: 120px;
}

.about-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--gray-100);
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  font-size: 14px;
  color: var(--gray-500);
}

.info-item .value {
  font-size: 14px;
  font-weight: 500;
  color: var(--gray-800);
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
}
</style>

