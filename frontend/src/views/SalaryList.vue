<template>
  <div>
    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><Money /></el-icon></div>
        <div class="stat-info">
          <div class="label">{{ summary.month }} 应发工资</div>
          <div class="value">¥{{ money(summary.gross) }}</div>
          <div class="sub">共 {{ summary.count }} 人</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><Wallet /></el-icon></div>
        <div class="stat-info">
          <div class="label">实发工资</div>
          <div class="value">¥{{ money(summary.actual) }}</div>
          <div class="sub">平均 ¥{{ money(summary.avgActual) }} / 人</div>
        </div>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('待发放')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><Timer /></el-icon></div>
        <div class="stat-info">
          <div class="label">待发放人数</div>
          <div class="value">{{ summary.pending || 0 }}</div>
          <div class="sub">需确认发放</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#8b5cf6,#6d28d9)"><el-icon><DataAnalysis /></el-icon></div>
        <div class="stat-info">
          <div class="label">扣款合计</div>
          <div class="value">¥{{ money((summary.gross || 0) - (summary.actual || 0)) }}</div>
          <div class="sub">社保 + 个税总额</div>
        </div>
      </div>
    </div>

    <div class="salary-layout">
      <div class="page-card salary-main">
        <div class="page-header">
          <div class="title">薪资明细</div>
          <div>
            <el-button :icon="Download" @click="exportCsv">导出 CSV</el-button>
            <el-button type="primary" :icon="Plus" @click="openAddDialog">新增薪资</el-button>
            <el-button type="success" plain :icon="MagicStick" :loading="generating" @click="handleGenerate">一键生成本月工资</el-button>
          </div>
        </div>

        <!-- 筛选栏 -->
        <div class="filter-bar">
          <el-date-picker v-model="query.month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 140px" @change="loadData(1)" />
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData(1)">
            <el-option v-for="s in ['待发放', '已发放']" :key="s" :label="s" :value="s" />
          </el-select>
          <el-input v-model="query.keyword" placeholder="姓名 / 工号" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadData(1)" @clear="loadData(1)" />
          <el-button type="primary" plain @click="loadData(1)">查询</el-button>
        </div>

        <!-- 表格 -->
        <el-table :data="list" v-loading="loading" stripe>
          <el-table-column prop="month" label="月份" width="80" />
          <el-table-column prop="employeeNo" label="工号" width="85" />
          <el-table-column prop="employeeName" label="姓名" width="85" />
          <el-table-column prop="departmentName" label="部门" min-width="100" show-overflow-tooltip />
          <el-table-column label="基本工资" width="100" align="right">
            <template #default="{ row }">¥{{ money(row.baseSalary) }}</template>
          </el-table-column>
          <el-table-column label="岗位工资" width="100" align="right">
            <template #default="{ row }">¥{{ money(row.postSalary) }}</template>
          </el-table-column>
          <el-table-column label="绩效奖金" width="100" align="right">
            <template #default="{ row }">¥{{ money(row.performanceBonus) }}</template>
          </el-table-column>
          <el-table-column label="补贴" width="90" align="right">
            <template #default="{ row }">¥{{ money(row.allowance) }}</template>
          </el-table-column>
          <el-table-column label="分红" width="90" align="right">
            <template #default="{ row }"><span class="bonus">+¥{{ money(row.bonus) }}</span></template>
          </el-table-column>
          <el-table-column label="应发合计" width="105" align="right">
            <template #default="{ row }"><b>¥{{ money(row.gross) }}</b></template>
          </el-table-column>
          <el-table-column label="社保" width="85" align="right">
            <template #default="{ row }">-¥{{ money(row.socialSecurity) }}</template>
          </el-table-column>
          <el-table-column label="个税" width="75" align="right">
            <template #default="{ row }">-¥{{ money(row.tax) }}</template>
          </el-table-column>
          <el-table-column label="其他扣款" width="90" align="right">
            <template #default="{ row }"><span class="deduct">-¥{{ money(row.otherDeduction) }}</span></template>
          </el-table-column>
          <el-table-column label="迟到扣款" width="90" align="right">
            <template #default="{ row }"><span class="deduct">-¥{{ money(row.lateDeduction) }}</span></template>
          </el-table-column>
          <el-table-column label="实发工资" width="110" align="right">
            <template #default="{ row }">
              <span class="actual">¥{{ money(row.actual) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="85">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === '已发放' ? 'success' : 'warning'">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === '待发放'" link type="success" @click="handlePay(row)">发放</el-button>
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

      <!-- 薪资趋势图 -->
      <div class="page-card salary-chart">
        <div class="chart-title">月度薪资趋势</div>
        <div ref="chartRef" class="chart"></div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" title="编辑薪资" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="员工">
          <el-input :model-value="form.employeeName" disabled />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="基本工资">
            <el-input-number v-model="form.baseSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="岗位工资">
            <el-input-number v-model="form.postSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="绩效奖金">
            <el-input-number v-model="form.performanceBonus" :min="0" :step="200" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="加班费">
            <el-input-number v-model="form.overtimePay" :min="0" :step="100" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="补贴">
            <el-input-number v-model="form.allowance" :min="0" :step="100" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="分红/奖金">
            <el-input-number v-model="form.bonus" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="其他扣款">
            <el-input-number v-model="form.otherDeduction" :min="0" :step="100" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="迟到/缺勤扣款">
            <el-input-number v-model="form.lateDeduction" :min="0" :step="50" :precision="2" style="width: 100%" />
          </el-form-item>
        </div>
        <el-alert type="info" :closable="false" show-icon
          title="保存后将按「应发=基本+岗位+绩效+加班+补贴+分红，实发=应发-社保-个税-其他扣款-迟到扣款」自动重算。" />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 新增薪资弹窗 -->
    <el-dialog v-model="addDialogVisible" title="新增薪资" width="560px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="110px">
        <el-form-item label="员工" prop="employeeId">
          <el-select v-model="addForm.employeeId" placeholder="请选择员工" filterable style="width: 100%">
            <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（${e.employeeNo}）- ${e.departmentName || ''}`" :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="薪资月份" prop="month">
          <el-date-picker v-model="addForm.month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 100%" />
        </el-form-item>
        <el-form-item label="基本工资">
          <el-input-number v-model="addForm.baseSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="岗位工资">
          <el-input-number v-model="addForm.postSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分红/奖金">
          <el-input-number v-model="addForm.bonus" :min="0" :step="500" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="迟到/缺勤扣款">
          <el-input-number v-model="addForm.lateDeduction" :min="0" :step="50" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addSaving" @click="handleAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { Plus, Search, Download, MagicStick, ArrowRight } from '@element-plus/icons-vue'
import { salaryApi, employeeApi } from '../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const summary = reactive({})
const generating = ref(false)
const chartRef = ref()
const employees = ref([])
let chart = null

const query = reactive({ page: 1, size: 10, month: null, status: '', keyword: '' })

function money(v) {
  if (v == null) return '0'
  return Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

function filterByStatus(status) {
  query.status = status
  query.page = 1
  loadData()
}

async function loadData(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const data = await salaryApi.page(query)
    list.value = data.list
    total.value = data.total
    const s = await salaryApi.summary({ month: query.month || undefined })
    Object.assign(summary, s)
    loadTrend()
  } finally {
    loading.value = false
  }
}

async function loadTrend() {
  const trend = await salaryApi.trend()
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', valueFormatter: v => '¥' + Number(v).toLocaleString() },
    legend: { top: 0, textStyle: { color: '#64748b', fontSize: 12 } },
    grid: { left: 60, right: 20, top: 32, bottom: 30 },
    xAxis: { type: 'category', data: trend.map(t => t.month), axisLabel: { color: '#94a3b8' } },
    yAxis: { type: 'value', axisLabel: { color: '#94a3b8' }, splitLine: { lineStyle: { color: '#f1f5f9' } } },
    series: [
      {
        name: '应发工资', type: 'bar', barWidth: 16, data: trend.map(t => t.gross),
        itemStyle: { color: '#93c5fd', borderRadius: [6, 6, 0, 0] }
      },
      {
        name: '实发工资', type: 'bar', barWidth: 16, data: trend.map(t => t.actual),
        itemStyle: { color: '#2563eb', borderRadius: [6, 6, 0, 0] }
      }
    ]
  })
}

// ---------- 生成工资 ----------
async function handleGenerate() {
  const month = query.month || new Date().toISOString().slice(0, 7)
  ElMessageBox.confirm(`将为所有在职/试用员工生成 ${month} 月的工资记录，是否继续？`, '生成工资', {
    type: 'info',
    confirmButtonText: '生成',
    cancelButtonText: '取消'
  }).then(async () => {
    generating.value = true
    try {
      const count = await salaryApi.generate(month)
      ElMessage.success(`已生成 ${count} 条工资记录`)
      loadData(1)
    } catch (e) {
      // 拦截器已提示
    } finally {
      generating.value = false
    }
  }).catch(() => {})
}

// ---------- 发放 ----------
function handlePay(row) {
  ElMessageBox.confirm(`确定发放「${row.employeeName}」${row.month} 月的工资 ¥${money(row.actual)} 吗？`, '发放确认', {
    type: 'success',
    confirmButtonText: '确认发放',
    cancelButtonText: '取消'
  }).then(async () => {
    await salaryApi.pay(row.id)
    ElMessage.success('发放成功')
    loadData()
  }).catch(() => {})
}

// ---------- 编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    await salaryApi.update(form.id, form)
    ElMessage.success('保存成功')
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
  ElMessageBox.confirm(`确定删除「${row.employeeName}」${row.month} 月的工资记录吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).then(async () => {
    await salaryApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ---------- 新增 ----------
const addDialogVisible = ref(false)
const addSaving = ref(false)
const addFormRef = ref()
const addForm = reactive({})
const addRules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  month: [{ required: true, message: '请选择月份', trigger: 'change' }]
}

function openAddDialog() {
  Object.keys(addForm).forEach(k => delete addForm[k])
  Object.assign(addForm, {
    month: query.month || new Date().toISOString().slice(0, 7),
    baseSalary: 5000,
    postSalary: 2000,
    bonus: 0,
    lateDeduction: 0
  })
  addDialogVisible.value = true
}

async function handleAdd() {
  await addFormRef.value.validate()
  addSaving.value = true
  try {
    await salaryApi.add(addForm)
    ElMessage.success('新增成功')
    addDialogVisible.value = false
    loadData(1)
  } catch (e) {
    // 拦截器已提示
  } finally {
    addSaving.value = false
  }
}

// ---------- 导出 ----------
function exportCsv() {
  const headers = ['月份', '工号', '姓名', '部门', '基本工资', '岗位工资', '绩效奖金', '加班费', '补贴', '分红', '应发合计', '社保', '个税', '其他扣款', '迟到扣款', '实发工资', '状态']
  const lines = [headers.join(',')]
  list.value.forEach(r => {
    lines.push([r.month, r.employeeNo, r.employeeName, r.departmentName, r.baseSalary, r.postSalary,
      r.performanceBonus, r.overtimePay, r.allowance, r.bonus, r.gross, r.socialSecurity, r.tax,
      r.otherDeduction, r.lateDeduction, r.actual, r.status]
      .map(v => `"${v ?? ''}"`).join(','))
  })
  const blob = new Blob(['\ufeff' + lines.join('\n')], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = `薪资明细_${query.month || '全部'}.csv`
  a.click()
  URL.revokeObjectURL(a.href)
}

function handleResize() { chart && chart.resize() }

onMounted(() => {
  loadData()
  employeeApi.all().then(d => { employees.value = d })
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart && chart.dispose()
})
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

.salary-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 16px;
  align-items: start;
}

.actual {
  color: #059669;
  font-weight: 700;
}

.bonus { color: #7c3aed; font-weight: 600; }
.deduct { color: #dc2626; }

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 12px;
}

.chart {
  height: 420px;
}

@media (max-width: 1200px) {
  .salary-layout { grid-template-columns: 1fr; }
}
</style>
