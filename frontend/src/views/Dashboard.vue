<template>
  <div>
    <!-- 欢迎横幅 + 快捷操作 -->
    <div class="welcome-banner">
      <div class="welcome-text">
        <div class="hello">{{ greetText }}，{{ userName }}！</div>
        <div class="sub">今天是 {{ todayStr }} · {{ weekDay }} · 系统已为您准备好今日工作概览</div>
        <div class="quick-actions">
          <el-button class="quick-btn" @click="go('/employees')">+ 新增员工</el-button>
          <el-button class="quick-btn" @click="go('/attendance')">补录考勤</el-button>
          <el-button class="quick-btn" @click="go('/leave?status=' + encodeURIComponent('待审批'))">审批请假</el-button>
          <el-button class="quick-btn" @click="go('/salary')">薪资核算</el-button>
        </div>
      </div>
      <div class="welcome-decoration">
        <div class="deco-circle"></div>
        <div class="deco-circle c2"></div>
        <div class="deco-circle c3"></div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card clickable" @click="go('/employees')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><User /></el-icon></div>
        <div class="stat-info">
          <div class="label">员工总数</div>
          <div class="value">{{ animated.total }}</div>
          <div class="sub">在职 <b class="blue">{{ stats.onJob }}</b> · 试用 <b class="orange">{{ stats.probation }}</b> · 离职 <b class="gray">{{ stats.resigned }}</b></div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="go('/departments')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><OfficeBuilding /></el-icon></div>
        <div class="stat-info">
          <div class="label">部门数量</div>
          <div class="value">{{ animated.dept }}</div>
          <div class="sub">覆盖四大职能中心</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="go('/attendance')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><Calendar /></el-icon></div>
        <div class="stat-info">
          <div class="label">今日出勤率</div>
          <div class="value">{{ animated.rate }}<span class="unit">%</span></div>
          <div class="sub">考勤数据实时统计</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="go('/leave?status=' + encodeURIComponent('待审批'))">
        <div class="stat-icon" style="background: linear-gradient(135deg,#8b5cf6,#6d28d9)"><el-icon><Timer /></el-icon></div>
        <div class="stat-info">
          <div class="label">待审批请假</div>
          <div class="value">{{ animated.leaves }}</div>
          <div class="sub"><b class="red">需及时处理</b></div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="go('/recruitment')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#06b6d4,#0891b2)"><el-icon><Avatar /></el-icon></div>
        <div class="stat-info">
          <div class="label">招聘中的职位</div>
          <div class="value">{{ animated.jobs }}</div>
          <div class="sub">人才引进进行时</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="go('/salary')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f43f5e,#e11d48)"><el-icon><Money /></el-icon></div>
        <div class="stat-info">
          <div class="label">{{ stats.salaryMonth }} 实发工资</div>
          <div class="value small">¥{{ formatMoney(animated.salary) }}</div>
          <div class="sub">近一月薪资总额</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 第二行：今日待办 + 最近动态 -->
    <div class="main-grid">
      <!-- 左：今日考勤异常 -->
      <div class="page-card todo-card">
        <div class="chart-title">今日考勤异常
          <el-link class="more-link" @click="go('/attendance')">去处理 →</el-link>
        </div>
        <div v-if="attendanceExceptions.length === 0" class="empty-tip">
          <el-icon><CircleCheck /></el-icon>
          <div>今日无异常考勤，一切正常</div>
        </div>
        <div v-else class="exception-list">
          <div v-for="(item, i) in attendanceExceptions" :key="i" class="exception-item" @click="go('/attendance')">
            <div class="exc-left">
              <el-tag size="small" :type="item.status === '迟到' ? 'warning' : (item.status === '早退' ? 'warning' : 'danger')">{{ item.status }}</el-tag>
              <span class="exc-name">{{ item.employeeName }}</span>
            </div>
            <span class="exc-dept">{{ item.departmentName }}</span>
          </div>
        </div>
      </div>

      <!-- 右：最近动态3列 -->
      <div class="recent-grid">
        <div class="page-card">
          <div class="chart-title">最新请假申请
            <el-link class="more-link" @click="go('/leave')">查看全部</el-link>
          </div>
          <el-table :data="recent.recentLeaves || []" size="small" style="width: 100%" @row-click="() => go('/leave')" class="clickable-table">
            <el-table-column prop="employeeName" label="申请人" width="80" />
            <el-table-column prop="type" label="类型" width="75">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="days" label="天数" width="60" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="page-card">
          <div class="chart-title">最近入职
            <el-link class="more-link" @click="go('/employees')">查看全部</el-link>
          </div>
          <el-table :data="recent.recentHires || []" size="small" style="width: 100%" @row-click="() => go('/employees')" class="clickable-table">
            <el-table-column prop="name" label="姓名" width="75" />
            <el-table-column prop="position" label="职位" show-overflow-tooltip />
            <el-table-column prop="hireDate" label="入职日期" width="100" />
          </el-table>
        </div>
        <div class="page-card">
          <div class="chart-title">近期培训
            <el-link class="more-link" @click="go('/training')">查看全部</el-link>
          </div>
          <el-table :data="recent.upcomingTrainings || []" size="small" style="width: 100%" @row-click="() => go('/training')" class="clickable-table">
            <el-table-column prop="title" label="培训主题" show-overflow-tooltip />
            <el-table-column label="状态" width="75">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === '计划中' ? 'info' : 'warning'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 底部：系统概览 -->
    <div class="footer-grid">
      <div class="page-card footer-card">
        <div class="footer-item">
          <el-icon class="fi" style="color:#3b82f6"><User /></el-icon>
          <div>
            <div class="fi-num">{{ stats.onJob || 0 }}</div>
            <div class="fi-label">在职员工</div>
          </div>
        </div>
        <div class="footer-item">
          <el-icon class="fi" style="color:#10b981"><OfficeBuilding /></el-icon>
          <div>
            <div class="fi-num">{{ stats.deptTotal || 0 }}</div>
            <div class="fi-label">部门/小组</div>
          </div>
        </div>
        <div class="footer-item">
          <el-icon class="fi" style="color:#f59e0b"><Calendar /></el-icon>
          <div>
            <div class="fi-num">{{ stats.todayRate || 0 }}%</div>
            <div class="fi-label">今日出勤率</div>
          </div>
        </div>
        <div class="footer-item">
          <el-icon class="fi" style="color:#8b5cf6"><Timer /></el-icon>
          <div>
            <div class="fi-num">{{ stats.pendingLeaves || 0 }}</div>
            <div class="fi-label">待审批</div>
          </div>
        </div>
        <div class="footer-item">
          <el-icon class="fi" style="color:#06b6d4"><Avatar /></el-icon>
          <div>
            <div class="fi-num">{{ stats.openJobs || 0 }}</div>
            <div class="fi-label">招聘中</div>
          </div>
        </div>
        <div class="footer-item">
          <el-icon class="fi" style="color:#f43f5e"><Money /></el-icon>
          <div>
            <div class="fi-num">¥{{ formatMoney(stats.monthSalary) }}</div>
            <div class="fi-label">本月实发</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, CircleCheck } from '@element-plus/icons-vue'
import { dashboardApi, attendanceApi } from '../api'
import { getUser } from '../utils/auth'

const router = useRouter()
function go(path) { router.push(path) }

const stats = reactive({})
const recent = reactive({})
const animated = reactive({ total: 0, dept: 0, rate: 0, leaves: 0, jobs: 0, salary: 0 })
const attendanceExceptions = ref([])

const user = getUser()
const userName = computed(() => user?.name || '管理员')
const hour = new Date().getHours()
const greetText = computed(() => {
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})
const todayStr = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric'
})
const weekDay = new Date().toLocaleDateString('zh-CN', { weekday: 'long' })

function animateValue(key, target, duration = 900) {
  const start = performance.now()
  function tick(now) {
    const progress = Math.min((now - start) / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    animated[key] = Math.round(target * eased * 100) / 100
    if (progress < 1) requestAnimationFrame(tick)
  }
  requestAnimationFrame(tick)
}

function formatMoney(v) {
  if (v == null) return '0'
  return Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

function statusType(s) {
  if (s === '已通过') return 'success'
  if (s === '待审批') return 'warning'
  if (s === '已拒绝') return 'danger'
  return 'info'
}

onMounted(async () => {
  try {
    const [s, r, att] = await Promise.all([
      dashboardApi.stats(),
      dashboardApi.recent(),
      attendanceApi.page({ page: 1, size: 5, date: new Date().toISOString().slice(0, 10) })
    ])
    Object.assign(stats, s)
    Object.assign(recent, r)
    // 过滤出今日异常考勤（迟到/早退/缺勤）
    attendanceExceptions.value = (att.list || []).filter(a =>
      ['迟到', '早退', '缺勤'].includes(a.status)
    ).slice(0, 6)
    // 直接赋值，不用滚动动画
    animated.total = s.employeeTotal || 0
    animated.dept = s.deptTotal || 0
    animated.rate = s.todayRate || 0
    animated.leaves = s.pendingLeaves || 0
    animated.jobs = s.openJobs || 0
    animated.salary = s.monthSalary || 0
  } catch (e) {}
})
</script>

<style scoped>
/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #1e3a8a 0%, #2563eb 60%, #3b82f6 100%);
  border-radius: 14px;
  padding: 26px 30px;
  margin-bottom: 18px;
  color: #fff;
  position: relative;
  overflow: hidden;
}
.hello { font-size: 22px; font-weight: 700; margin-bottom: 4px; }
.welcome-text .sub { font-size: 13px; color: rgba(255,255,255,0.75); margin-bottom: 16px; }
.quick-actions { display: flex; gap: 10px; flex-wrap: wrap; }
.quick-btn {
  background: rgba(255,255,255,0.15) !important;
  color: #fff !important;
  border: 1px solid rgba(255,255,255,0.25) !important;
}
.quick-btn:hover { background: rgba(255,255,255,0.25) !important; }
.deco-circle {
  position: absolute; right: -40px; top: -40px;
  width: 160px; height: 160px; border-radius: 50%;
  background: rgba(255,255,255,0.08);
}
.deco-circle.c2 { right: 60px; top: 30px; width: 80px; height: 80px; background: rgba(255,255,255,0.06); }
.deco-circle.c3 { right: 160px; bottom: -60px; width: 120px; height: 120px; background: rgba(255,255,255,0.05); }

/* 统计卡片 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
  margin-bottom: 16px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 18px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  border: 1px solid #e8edf4;
  transition: all 0.2s;
}
.stat-card:hover {
  box-shadow: 0 6px 20px rgba(37,99,235,0.1);
  transform: translateY(-2px);
}
.stat-icon {
  width: 42px; height: 42px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 20px; flex-shrink: 0;
}
.stat-info { flex: 1; min-width: 0; }
.label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.value { font-size: 24px; font-weight: 700; color: #0f172a; line-height: 1.1; }
.value.small { font-size: 18px; }
.unit { font-size: 14px; font-weight: 500; }
.sub { font-size: 11px; color: #94a3b8; margin-top: 4px; }
.sub .blue { color: #2563eb; }
.sub .orange { color: #d97706; }
.sub .gray { color: #94a3b8; }
.sub .red { color: #dc2626; }

.stat-card.clickable { cursor: pointer; position: relative; }
.card-arrow {
  margin-left: auto; color: #cbd5e1; font-size: 18px;
  opacity: 0; transform: translateX(-6px);
  transition: all 0.25s ease; flex-shrink: 0;
}
.stat-card.clickable:hover .card-arrow { opacity: 1; transform: translateX(0); color: #2563eb; }

/* 主区域 */
.main-grid {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 16px;
  margin-bottom: 16px;
}
.todo-card { padding: 18px; }
.empty-tip {
  text-align: center; padding: 30px 0; color: #94a3b8; font-size: 13px;
}
.empty-tip .el-icon { font-size: 36px; color: #10b981; margin-bottom: 8px; }
.exception-list { display: flex; flex-direction: column; gap: 8px; max-height: 280px; overflow-y: auto; }
.exception-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 10px; background: #fef2f2; border-radius: 8px; cursor: pointer;
  transition: background 0.2s;
}
.exception-item:hover { background: #fee2e2; }
.exc-left { display: flex; align-items: center; gap: 8px; }
.exc-name { font-size: 13px; color: #1e293b; font-weight: 500; }
.exc-dept { font-size: 11px; color: #94a3b8; }

.recent-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 16px;
}
.chart-title {
  font-size: 15px; font-weight: 600; color: #0f172a; margin-bottom: 12px;
}
.more-link { float: right; font-size: 12px; }
.clickable-table { cursor: pointer; }

/* 底部概览 */
.footer-grid { margin-top: 4px; }
.footer-card {
  padding: 20px 24px;
  display: flex;
  justify-content: space-around;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}
.footer-item {
  display: flex; align-items: center; gap: 10px;
}
.fi { font-size: 28px; }
.fi-num { font-size: 18px; font-weight: 700; color: #0f172a; }
.fi-label { font-size: 11px; color: #94a3b8; }

@media (max-width: 1400px) {
  .stat-grid { grid-template-columns: repeat(3, 1fr); }
  .main-grid { grid-template-columns: 1fr; }
}
@media (max-width: 768px) {
  .stat-grid, .recent-grid { grid-template-columns: 1fr; }
}
</style>
