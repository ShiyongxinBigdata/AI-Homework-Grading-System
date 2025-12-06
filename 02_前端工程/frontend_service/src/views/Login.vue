<template>
  <div class="login-page" :class="{ 'is-pc': isPCView }">
    <!-- 移动端登录 -->
    <template v-if="!isPCView">
      <div class="mobile-login">
        <!-- 顶部装饰 -->
        <div class="login-header">
          <div class="header-bg"></div>
          <div class="logo-area">
            <div class="logo-icon">
              <i class="fas fa-graduation-cap"></i>
            </div>
            <h1 class="app-name">智慧作业</h1>
            <p class="app-slogan">让每一次作业都有价值</p>
          </div>
        </div>
        
        <!-- 登录表单 -->
        <div class="login-form-area">
          <div class="form-card">
            <h2 class="form-title">欢迎登录</h2>
            
            <div class="form-group">
              <div class="input-icon">
                <i class="fas fa-user"></i>
                <input 
                  type="text" 
                  class="form-input" 
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                />
              </div>
            </div>
            
            <div class="form-group">
              <div class="input-icon">
                <i class="fas fa-lock"></i>
                <input 
                  :type="showPassword ? 'text' : 'password'" 
                  class="form-input" 
                  v-model="loginForm.password"
                  placeholder="请输入密码"
                />
                <i 
                  class="toggle-pwd fas" 
                  :class="showPassword ? 'fa-eye-slash' : 'fa-eye'"
                  @click="showPassword = !showPassword"
                ></i>
              </div>
            </div>
            
            <button class="btn btn-primary btn-block" @click="handleLogin" :disabled="loading">
              <i v-if="loading" class="fas fa-spinner spin"></i>
              <span v-else>登 录</span>
            </button>
            
            <div class="login-tips">
              <p><i class="fas fa-lightbulb"></i> 初始密码为学号/工号</p>
            </div>
          </div>
        </div>
      </div>
    </template>
    
    <!-- PC端登录 -->
    <template v-else>
      <div class="pc-login">
        <!-- 左侧装饰 -->
        <div class="login-left">
          <div class="left-content">
            <div class="brand">
              <i class="fas fa-graduation-cap"></i>
              <span>智慧作业</span>
            </div>
            <h1 class="welcome-title">智能批改，精准诊断</h1>
            <p class="welcome-desc">告别机械式批改，开启思维诊断新时代</p>
            <div class="features">
              <div class="feature-item">
                <i class="fas fa-robot"></i>
                <span>AI智能分析</span>
              </div>
              <div class="feature-item">
                <i class="fas fa-brain"></i>
                <span>思维过程诊断</span>
              </div>
              <div class="feature-item">
                <i class="fas fa-chart-line"></i>
                <span>个性化反馈</span>
              </div>
            </div>
          </div>
          <div class="bg-shapes">
            <div class="shape shape-1"></div>
            <div class="shape shape-2"></div>
            <div class="shape shape-3"></div>
          </div>
        </div>
        
        <!-- 右侧表单 -->
        <div class="login-right">
          <div class="form-wrapper">
            <h2 class="form-title">欢迎回来</h2>
            <p class="form-subtitle">登录您的账号以继续</p>
            
            <div class="form-group">
              <label class="form-label">用户名</label>
              <div class="input-icon">
                <i class="fas fa-user"></i>
                <input 
                  type="text" 
                  class="form-input" 
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                />
              </div>
            </div>
            
            <div class="form-group">
              <label class="form-label">密码</label>
              <div class="input-icon">
                <i class="fas fa-lock"></i>
                <input 
                  :type="showPassword ? 'text' : 'password'" 
                  class="form-input" 
                  v-model="loginForm.password"
                  placeholder="请输入密码"
                  @keyup.enter="handleLogin"
                />
                <i 
                  class="toggle-pwd fas" 
                  :class="showPassword ? 'fa-eye-slash' : 'fa-eye'"
                  @click="showPassword = !showPassword"
                ></i>
              </div>
            </div>
            
            <button class="btn btn-primary btn-block btn-lg" @click="handleLogin" :disabled="loading">
              <i v-if="loading" class="fas fa-spinner spin"></i>
              <span v-else>登 录</span>
            </button>
            
            <div class="login-footer">
              <p class="tips"><i class="fas fa-info-circle"></i> 初始密码为学号/工号，首次登录后请修改密码</p>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { showToast } from 'vant';
import { login } from '../api/auth';
import { useResponsive } from '../utils/responsive';

const router = useRouter();
const { isPCView } = useResponsive();

const loginForm = ref({
  username: '',
  password: ''
});

const showPassword = ref(false);
const loading = ref(false);

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    showToast('请输入用户名和密码');
    return;
  }
  
  loading.value = true;
  
  try {
    // request.js 响应拦截器已经返回 res.data，所以这里 data 就是 { token, userId, realName, role }
    const data = await login(loginForm.value);
    
    // 保存用户信息
    localStorage.setItem('token', data.token);
    localStorage.setItem('userId', data.userId);
    localStorage.setItem('role', data.role);
    localStorage.setItem('realName', data.realName);
    
    showToast({
      type: 'success',
      message: '登录成功'
    });
    
    // 根据角色跳转
    if (data.role === 2) {
      router.push('/teacher/dashboard');
    } else {
      router.push('/student/home');
    }
  } catch (error) {
    console.error('登录失败:', error);
    showToast('网络错误，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
}

/* ========== 移动端样式 ========== */
.mobile-login {
  min-height: 100vh;
  background: var(--gray-100);
}

.login-header {
  position: relative;
  height: 280px;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: var(--gradient-primary);
  border-radius: 0 0 50% 50% / 0 0 30% 30%;
}

.logo-area {
  position: relative;
  z-index: 1;
  text-align: center;
  padding-top: 60px;
  color: var(--white);
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  backdrop-filter: blur(10px);
}

.logo-icon i {
  font-size: 40px;
}

.app-name {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.app-slogan {
  font-size: 14px;
  opacity: 0.9;
}

.login-form-area {
  padding: 0 24px;
  margin-top: -60px;
  position: relative;
  z-index: 2;
}

.form-card {
  background: var(--white);
  border-radius: var(--radius-xl);
  padding: 32px 24px;
  box-shadow: var(--shadow-lg);
}

.form-card .form-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--gray-900);
  text-align: center;
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.input-icon {
  position: relative;
}

.input-icon > i:first-child {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--gray-400);
  font-size: 16px;
  pointer-events: none; /* 允许点击穿透到输入框 */
}

.input-icon .form-input {
  padding-left: 48px;
  padding-right: 48px;
}

.toggle-pwd {
  position: absolute;
  right: 16px;
  left: auto !important; /* 确保不受 first-child 样式影响 */
  top: 50%;
  transform: translateY(-50%);
  color: var(--gray-400);
  cursor: pointer;
  padding: 4px;
  z-index: 2;
}

.toggle-pwd:hover {
  color: var(--gray-600);
}

.login-tips {
  text-align: center;
  margin-top: 20px;
}

.login-tips p {
  color: var(--gray-500);
  font-size: 13px;
}

.login-tips i {
  color: var(--warning);
  margin-right: 6px;
}

/* ========== PC端样式 ========== */
.pc-login {
  min-height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: var(--gradient-primary);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.left-content {
  position: relative;
  z-index: 2;
  color: var(--white);
  max-width: 480px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 40px;
}

.brand i {
  font-size: 36px;
}

.brand span {
  font-size: 24px;
  font-weight: 700;
}

.welcome-title {
  font-size: 40px;
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: 16px;
}

.welcome-desc {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 48px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  background: rgba(255,255,255,0.15);
  border-radius: var(--radius);
  backdrop-filter: blur(10px);
}

.feature-item i {
  font-size: 20px;
}

.feature-item span {
  font-size: 16px;
  font-weight: 500;
}

.bg-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.1);
}

.shape-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
}

.shape-2 {
  width: 200px;
  height: 200px;
  bottom: 20%;
  left: -50px;
}

.shape-3 {
  width: 150px;
  height: 150px;
  bottom: -50px;
  right: 30%;
}

.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: var(--white);
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.form-wrapper .form-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-900);
  margin-bottom: 8px;
}

.form-subtitle {
  color: var(--gray-500);
  margin-bottom: 32px;
}

.btn-lg {
  padding: 16px 24px;
  font-size: 16px;
}

.login-footer {
  margin-top: 24px;
  text-align: center;
}

.tips {
  color: var(--gray-500);
  font-size: 13px;
}

.tips i {
  margin-right: 6px;
}
</style>
