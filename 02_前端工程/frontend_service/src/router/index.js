import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // ========== 公共页面 ==========
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  
  // ========== 学生端路由 ==========
  {
    path: '/student',
    component: () => import('../layout/StudentLayout.vue'),
    redirect: '/student/home',
    meta: { role: 'student' },
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('../views/student/Home.vue'),
        meta: { title: '首页', tabIndex: 0 }
      },
      {
        path: 'assignment',
        name: 'StudentAssignment',
        component: () => import('../views/student/Assignment.vue'),
        meta: { title: '作业', tabIndex: 1 }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/student/Profile.vue'),
        meta: { title: '我的', tabIndex: 2 }
      }
    ]
  },
  {
    path: '/student/assignment/:id',
    name: 'StudentAssignmentDetail',
    component: () => import('../views/student/AssignmentDetail.vue'),
    meta: { title: '作业详情', role: 'student' }
  },
  {
    path: '/student/report/:submissionId',
    name: 'StudentReport',
    component: () => import('../views/student/Report.vue'),
    meta: { title: '批改报告', role: 'student' }
  },
  
  // ========== 教师端路由 ==========
  {
    path: '/teacher',
    component: () => import('../layout/TeacherLayout.vue'),
    redirect: '/teacher/dashboard',
    meta: { role: 'teacher' },
    children: [
      {
        path: 'dashboard',
        name: 'TeacherDashboard',
        component: () => import('../views/teacher/Dashboard.vue'),
        meta: { title: '仪表盘', menuKey: 'dashboard' }
      },
      {
        path: 'assignment',
        name: 'TeacherAssignment',
        component: () => import('../views/teacher/Assignment.vue'),
        meta: { title: '作业管理', menuKey: 'assignment' }
      },
      {
        path: 'assignment/create',
        name: 'TeacherAssignmentCreate',
        component: () => import('../views/teacher/AssignmentEdit.vue'),
        meta: { title: '发布作业', menuKey: 'assignment' }
      },
      {
        path: 'assignment/edit/:id',
        name: 'TeacherAssignmentEdit',
        component: () => import('../views/teacher/AssignmentEdit.vue'),
        meta: { title: '编辑作业', menuKey: 'assignment' }
      },
      {
        path: 'assignment/:id/submissions',
        name: 'TeacherSubmissions',
        component: () => import('../views/teacher/Submissions.vue'),
        meta: { title: '提交统计', menuKey: 'assignment' }
      },
      {
        path: 'submission/:id/correct',
        name: 'TeacherCorrect',
        component: () => import('../views/teacher/Correct.vue'),
        meta: { title: '批改详情', menuKey: 'assignment' }
      },
      {
        path: 'students',
        name: 'TeacherStudents',
        component: () => import('../views/teacher/Students.vue'),
        meta: { title: '学生管理', menuKey: 'students' }
      },
      {
        path: 'settings',
        name: 'TeacherSettings',
        component: () => import('../views/teacher/Settings.vue'),
        meta: { title: '系统设置', menuKey: 'settings' }
      }
    ]
  },
  
  // ========== 根路径重定向 ==========
  {
    path: '/',
    redirect: () => {
      const role = localStorage.getItem('role')
      if (role === '2') {
        return '/teacher/dashboard'
      }
      return '/student/home'
    }
  },
  
  // ========== 旧路由兼容（临时） ==========
  { path: '/home', redirect: '/student/home' },
  { path: '/assignment', redirect: '/student/assignment' },
  { path: '/profile', redirect: '/student/profile' },
  
  // ========== 404 ==========
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 公共页面直接放行
  if (to.meta.public) {
    next()
    return
  }
  
  // 检查登录状态
  const token = localStorage.getItem('token')
  if (!token) {
    next('/login')
    return
  }
  
  // 检查角色权限
  const role = localStorage.getItem('role')
  const isTeacher = role === '2'
  
  // 学生访问教师页面
  if (to.meta.role === 'teacher' && !isTeacher) {
    next('/student/home')
    return
  }
  
  // 教师访问学生页面（允许，教师可以体验学生视角）
  
  next()
})

export default router
