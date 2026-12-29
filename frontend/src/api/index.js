import request from './request'

// ==================== 认证 ====================
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  logout: () => request.post('/auth/logout')
}

// ==================== 仪表盘 ====================
export const dashboardApi = {
  stats: () => request.get('/dashboard/stats'),
  charts: () => request.get('/dashboard/charts'),
  recent: () => request.get('/dashboard/recent')
}

// ==================== 员工 ====================
export const employeeApi = {
  page: (params) => request.get('/employees', { params }),
  all: () => request.get('/employees/all'),
  detail: (id) => request.get(`/employees/${id}`),
  add: (data) => request.post('/employees', data),
  update: (id, data) => request.put(`/employees/${id}`, data),
  remove: (id) => request.delete(`/employees/${id}`)
}

// ==================== 部门 ====================
export const departmentApi = {
  tree: () => request.get('/departments/tree'),
  add: (data) => request.post('/departments', data),
  update: (id, data) => request.put(`/departments/${id}`, data),
  remove: (id) => request.delete(`/departments/${id}`)
}

// ==================== 考勤 ====================
export const attendanceApi = {
  page: (params) => request.get('/attendance', { params }),
  summary: (params) => request.get('/attendance/summary', { params }),
  monthlySummary: (params) => request.get('/attendance/monthly-summary', { params }),
  add: (data) => request.post('/attendance', data),
  update: (id, data) => request.put(`/attendance/${id}`, data),
  remove: (id) => request.delete(`/attendance/${id}`)
}

// ==================== 薪资 ====================
export const salaryApi = {
  page: (params) => request.get('/salaries', { params }),
  summary: (params) => request.get('/salaries/summary', { params }),
  trend: () => request.get('/salaries/trend'),
  generate: (month) => request.post('/salaries/generate', null, { params: { month } }),
  pay: (id) => request.post(`/salaries/${id}/pay`),
  add: (data) => request.post('/salaries', data),
  update: (id, data) => request.put(`/salaries/${id}`, data),
  remove: (id) => request.delete(`/salaries/${id}`)
}

// ==================== 绩效考核 ====================
export const performanceApi = {
  page: (params) => request.get('/performances', { params }),
  gradeDistribution: (params) => request.get('/performances/grade-distribution', { params }),
  add: (data) => request.post('/performances', data),
  update: (id, data) => request.put(`/performances/${id}`, data),
  remove: (id) => request.delete(`/performances/${id}`)
}

// ==================== 招聘 ====================
export const recruitmentApi = {
  list: (params) => request.get('/recruitments', { params }),
  add: (data) => request.post('/recruitments', data),
  update: (id, data) => request.put(`/recruitments/${id}`, data),
  remove: (id) => request.delete(`/recruitments/${id}`)
}

// ==================== 候选人 ====================
export const candidateApi = {
  page: (params) => request.get('/candidates', { params }),
  add: (data) => request.post('/candidates', data),
  update: (id, data) => request.put(`/candidates/${id}`, data),
  remove: (id) => request.delete(`/candidates/${id}`)
}

// ==================== 培训 ====================
export const trainingApi = {
  page: (params) => request.get('/trainings', { params }),
  records: (id) => request.get(`/trainings/${id}/records`),
  add: (data) => request.post('/trainings', data),
  update: (id, data) => request.put(`/trainings/${id}`, data),
  remove: (id) => request.delete(`/trainings/${id}`),
  addRecord: (data) => request.post('/training-records', data),
  updateRecord: (id, data) => request.put(`/training-records/${id}`, data),
  removeRecord: (id) => request.delete(`/training-records/${id}`)
}

// ==================== 请假 ====================
export const leaveApi = {
  page: (params) => request.get('/leaves', { params }),
  summary: () => request.get('/leaves/summary'),
  add: (data) => request.post('/leaves', data),
  update: (id, data) => request.put(`/leaves/${id}`, data),
  approve: (id, action, note) => request.post(`/leaves/${id}/approve`, { note }, { params: { action } }),
  remove: (id) => request.delete(`/leaves/${id}`)
}
