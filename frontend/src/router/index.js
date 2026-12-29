import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'statistics', name: 'Statistics', component: () => import('../views/Statistics.vue'), meta: { title: '数据统计' } },
      { path: 'employees', name: 'EmployeeList', component: () => import('../views/EmployeeList.vue'), meta: { title: '员工管理' } },
      { path: 'departments', name: 'DepartmentList', component: () => import('../views/DepartmentList.vue'), meta: { title: '部门管理' } },
      { path: 'attendance', name: 'AttendanceList', component: () => import('../views/AttendanceList.vue'), meta: { title: '考勤管理' } },
      { path: 'salary', name: 'SalaryList', component: () => import('../views/SalaryList.vue'), meta: { title: '薪资管理' } },
      { path: 'performance', name: 'PerformanceList', component: () => import('../views/PerformanceList.vue'), meta: { title: '绩效考核' } },
      { path: 'recruitment', name: 'Recruitment', component: () => import('../views/Recruitment.vue'), meta: { title: '招聘管理' } },
      { path: 'training', name: 'Training', component: () => import('../views/Training.vue'), meta: { title: '培训管理' } },
      { path: 'leave', name: 'Leave', component: () => import('../views/Leave.vue'), meta: { title: '请假管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '玉俊人力管理系统'
  if (to.path !== '/login' && !getToken()) {
    next('/login')
  } else if (to.path === '/login' && getToken()) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
