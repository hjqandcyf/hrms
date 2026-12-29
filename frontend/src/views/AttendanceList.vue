<template>
  <div>
    <!-- 统计卡片（可点击筛选） -->
    <div class="stat-grid">
      <div class="stat-card clickable" @click="filterByStatus('')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><UserFilled /></el-icon></div>
        <div class="stat-info">
          <div class="label">应出勤人数</div>
          <div class="value">{{ summary.total || 0 }}</div>
          <div class="sub">{{ summary.date || '未选择日期' }}</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('正常')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <div class="label">已出勤</div>
          <div class="value">{{ summary.present || 0 }}</div>
          <div class="sub">正常 {{ summary.normal }} · 迟到 {{ summary.late }} · 早退 {{ summary.early }}</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><TrendCharts /></el-icon></div>
        <div class="stat-info">
          <div class="label">出勤率</div>
          <div class="value">{{ summary.rate || 0 }}%</div>
          <div class="sub">已出勤 / 应出勤</div>
        </div>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('缺勤')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f43f5e,#e11d48)"><el-icon><Warning /></el-icon></div>
        <div class="stat-info">
          <div class="label">异常情况</div>
          <div class="value">{{ (summary.absent || 0) + (summary.leave || 0) }}</div>
          <div class="sub">缺勤 {{ summary.absent }} · 请假 {{ summary.leave }}</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 月度统计 -->
    <div class="page-card monthly-card">
      <div class="monthly-header">
        <div class="chart-title">本月考勤汇总（{{ monthly.month || '' }}）</div>
        <el-date-picker v-model="monthly.month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 140px" @change="loadMonthly" />
      </div>
      <div class="monthly-grid">
        <div class="m-item">
          <div class="m-num normal">{{ monthly.normal || 0 }}</div>
          <div class="m-label">正常出勤</div>
        </div>
        <div class="m-item">
          <div class="m-num late">{{ monthly.late || 0 }}</div>
          <div class="m-label">迟到次数</div>
        </div>
        <div class="m-item">
          <div class="m-num early">{{ monthly.early || 0 }}</div>
          <div class="m-label">早退次数</div>
        </div>
        <div class="m-item">
          <div class="m-num absent">{{ monthly.absent || 0 }}</div>
          <div class="m-label">缺勤天数</div>
        </div>
        <div class="m-item">
          <div class="m-num leave">{{ monthly.leave || 0 }}</div>
          <div class="m-label">请假次数</div>
        </div>
        <div class="m-item">
          <div class="m-num total">{{ monthly.total || 0 }}</div>
          <div class="m-label">总记录数</div>
        </div>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="title">考勤记录</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">补录考勤</el-button>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 160px" @change="loadData(1)" />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData(1)">
          <el-option v-for="s in ['正常', '迟到', '早退', '缺勤', '请假']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="姓名 / 工号" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadData(1)" @clear="loadData(1)" />
        <el-button type="primary" plain @click="loadData(1)">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="employeeNo" label="工号" width="90" />
        <el-table-column prop="employeeName" label="姓名" width="90" />
        <el-table-column prop="departmentName" label="部门" min-width="110" />
        <el-table-column label="上班打卡" width="110">
          <template #default="{ row }">
            <span :class="{ late: row.status === '迟到' }">{{ row.checkIn || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下班打卡" width="110">
          <template #default="{ row }">
            <span :class="{ early: row.status === '早退' }">{{ row.checkOut || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="时长(h)" width="90" align="center">
          <template #default="{ row }">{{ row.workHours ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadData()"
          @size-change="loadData(1)"
        />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑考勤' : '补录考勤'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="员工" prop="employeeId">
          <el-select v-model="form.employeeId" placeholder="请选择员工" filterable style="width: 100%" :disabled="!!form.id">
            <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（${e.employeeNo}）`" :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="上班打卡">
          <el-time-select v-model="form.checkIn" start="08:00" step="00:05" end="10:00" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="下班打卡">
          <el-time-select v-model="form.checkOut" start="16:00" step="00:05" end="20:00" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="s in ['正常', '迟到', '早退', '缺勤', '请假']" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="如：事假、出差等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowRight } from '@element-plus/icons-vue'
import { attendanceApi, employeeApi } from '../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const summary = reactive({})
const monthly = reactive({ month: new Date().toISOString().slice(0, 7) })
const employees = ref([])

const query = reactive({ page: 1, size: 10, date: new Date().toISOString().slice(0, 10), status: '', keyword: '' })

async function loadData(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const data = await attendanceApi.page(query)
    list.value = data.list
    total.value = data.total
    const s = await attendanceApi.summary({ date: query.date || undefined })
    Object.assign(summary, s)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  Object.assign(query, { page: 1, date: new Date().toISOString().slice(0, 10), status: '', keyword: '' })
  loadData()
}

function filterByStatus(status) {
  query.status = status
  query.page = 1
  loadData()
}

function statusType(s) {
  if (s === '正常') return 'success'
  if (s === '迟到') return 'warning'
  if (s === '早退') return 'warning'
  if (s === '缺勤') return 'danger'
  return 'info'
}

// ---------- 新增/编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})
const rules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { date: query.date, status: '正常' })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await attendanceApi.update(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await attendanceApi.add(form)
      ElMessage.success('补录成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

// ---------- 删除 ----------
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除「${row.employeeName}」${row.date} 的考勤记录吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).then(async () => {
    await attendanceApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadMonthly()
  employeeApi.all().then(d => { employees.value = d })
})

async function loadMonthly() {
  try {
    const m = await attendanceApi.monthlySummary({ month: monthly.month })
    Object.assign(monthly, m)
  } catch (e) {}
}
</script>

<style scoped>
.stat-card.clickable {
  cursor: pointer;
  position: relative;
}

.card-arrow {
  margin-left: auto;
  color: #cbd5e1;
  font-size: 18px;
  opacity: 0;
  transform: translateX(-6px);
  transition: opacity 0.25s ease, transform 0.25s ease, color 0.25s ease;
  flex-shrink: 0;
}

.stat-card.clickable:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
  color: #2563eb;
}

.late { color: #d97706; font-weight: 600; }
.early { color: #d97706; font-weight: 600; }

.monthly-card { margin-bottom: 16px; }
.monthly-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.monthly-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}
.m-item {
  text-align: center;
  padding: 16px 8px;
  background: #f8fafc;
  border-radius: 10px;
}
.m-num {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 4px;
}
.m-num.normal { color: #059669; }
.m-num.late { color: #d97706; }
.m-num.early { color: #d97706; }
.m-num.absent { color: #dc2626; }
.m-num.leave { color: #2563eb; }
.m-num.total { color: #0f172a; }
.m-label {
  font-size: 12px;
  color: #64748b;
}
@media (max-width: 1200px) {
  .monthly-grid { grid-template-columns: repeat(3, 1fr); }
}
</style>
