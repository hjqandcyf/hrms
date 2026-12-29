<template>
  <div>
    <div class="page-header-bar">
      <div class="title">数据统计</div>
      <div class="sub">多维度可视化分析 · 点击异常记录可跳转对应模块修改</div>
    </div>

    <!-- 图表区 -->
    <div class="chart-grid">
      <div class="page-card chart-card">
        <div class="chart-title">部门人数分布</div>
        <div ref="deptChartRef" class="chart"></div>
      </div>
      <div class="page-card chart-card">
        <div class="chart-title">员工学历分布</div>
        <div ref="eduChartRef" class="chart"></div>
      </div>
      <div class="page-card chart-card">
        <div class="chart-title">近7个工作日考勤出勤率</div>
        <div ref="attChartRef" class="chart"></div>
      </div>
      <div class="page-card chart-card">
        <div class="chart-title">月度薪资趋势（万元）</div>
        <div ref="salChartRef" class="chart"></div>
      </div>
    </div>

    <!-- 汇总卡片 -->
    <div class="summary-grid">
      <div class="page-card summary-card">
        <div class="s-label">本月应发工资总额</div>
        <div class="s-value">¥{{ money(overview.grossTotal) }}</div>
      </div>
      <div class="page-card summary-card">
        <div class="s-label">本月实发工资总额</div>
        <div class="s-value green">¥{{ money(overview.actualTotal) }}</div>
      </div>
      <div class="page-card summary-card">
        <div class="s-label">本月迟到扣款</div>
        <div class="s-value orange">¥{{ money(overview.lateTotal) }}</div>
      </div>
      <div class="page-card summary-card">
        <div class="s-label">本月分红总额</div>
        <div class="s-value blue">¥{{ money(overview.bonusTotal) }}</div>
      </div>
    </div>

    <!-- 下钻表格：考勤异常 + 部门薪资 -->
    <div class="detail-grid">
      <!-- 考勤异常明细 -->
      <div class="page-card">
        <div class="chart-title">本月考勤异常明细
          <el-link class="more-link" @click="go('/attendance')">去修改 →</el-link>
        </div>
        <el-table :data="attExceptionList" size="small" stripe @row-click="go('/attendance')" class="clickable-table" max-height="320">
          <el-table-column prop="employeeName" label="姓名" width="90" />
          <el-table-column prop="departmentName" label="部门" min-width="110" show-overflow-tooltip />
          <el-table-column label="状态" width="85">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === '迟到' ? 'warning' : (row.status === '早退' ? 'warning' : 'danger')">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="date" label="日期" width="105" />
          <el-table-column prop="checkIn" label="上班" width="80" />
          <el-table-column prop="checkOut" label="下班" width="80" />
          <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        </el-table>
      </div>

      <!-- 部门薪资汇总 -->
      <div class="page-card">
        <div class="chart-title">各部门薪资汇总（本月）
          <el-link class="more-link" @click="go('/salary')">去修改 →</el-link>
        </div>
        <el-table :data="deptSalaryList" size="small" stripe @row-click="go('/salary')" class="clickable-table" max-height="320">
          <el-table-column prop="deptName" label="部门" min-width="120" show-overflow-tooltip />
          <el-table-column prop="count" label="人数" width="70" align="center" />
          <el-table-column label="应发合计" width="110" align="right">
            <template #default="{ row }">¥{{ money(row.gross) }}</template>
          </el-table-column>
          <el-table-column label="实发合计" width="110" align="right">
            <template #default="{ row }"><b>¥{{ money(row.actual) }}</b></template>
          </el-table-column>
          <el-table-column label="人均实发" width="100" align="right">
            <template #default="{ row }">¥{{ money(row.avgActual) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 薪资明细TOP5 -->
    <div class="page-card">
      <div class="chart-title">本月薪资明细 TOP10
        <el-link class="more-link" @click="go('/salary')">全部薪资 →</el-link>
      </div>
      <el-table :data="topSalaryList" size="small" stripe @row-click="go('/salary')" class="clickable-table">
        <el-table-column prop="employeeNo" label="工号" width="90" />
        <el-table-column prop="employeeName" label="姓名" width="90" />
        <el-table-column prop="departmentName" label="部门" min-width="110" show-overflow-tooltip />
        <el-table-column label="基本工资" width="95" align="right">
          <template #default="{ row }">¥{{ money(row.baseSalary) }}</template>
        </el-table-column>
        <el-table-column label="绩效" width="90" align="right">
          <template #default="{ row }">¥{{ money(row.performanceBonus) }}</template>
        </el-table-column>
        <el-table-column label="分红" width="85" align="right">
          <template #default="{ row }"><span class="bonus">+¥{{ money(row.bonus) }}</span></template>
        </el-table-column>
        <el-table-column label="迟到扣款" width="95" align="right">
          <template #default="{ row }"><span class="deduct">-¥{{ money(row.lateDeduction) }}</span></template>
        </el-table-column>
        <el-table-column label="实发工资" width="110" align="right">
          <template #default="{ row }"><b class="actual">¥{{ money(row.actual) }}</b></template>
        </el-table-column>
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === '已发放' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import { dashboardApi, salaryApi, attendanceApi, employeeApi, performanceApi } from '../api'

const router = useRouter()
function go(path) { router.push(path) }

const deptChartRef = ref()
const eduChartRef = ref()
const attChartRef = ref()
const salChartRef = ref()
const charts = []
const overview = reactive({ grossTotal: 0, actualTotal: 0, lateTotal: 0, bonusTotal: 0 })
const attExceptionList = ref([])
const deptSalaryList = ref([])
const topSalaryList = ref([])

function money(v) {
  if (v == null) return '0'
  return Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

function renderCharts(data) {
  const dept = echarts.init(deptChartRef.value)
  dept.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 90, right: 30, top: 20, bottom: 30 },
    xAxis: { type: 'value', axisLabel: { color: '#94a3b8' }, splitLine: { lineStyle: { color: '#f1f5f9' } } },
    yAxis: {
      type: 'category',
      data: data.deptDistribution.map(d => d.name),
      axisLabel: { color: '#475569' }, axisLine: { show: false }, axisTick: { show: false }
    },
    series: [{
      type: 'bar', data: data.deptDistribution.map(d => d.value), barWidth: 16,
      itemStyle: { borderRadius: [0, 8, 8, 0], color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: '#60a5fa' }, { offset: 1, color: '#2563eb' }
      ]) },
      label: { show: true, position: 'right', color: '#475569' }
    }]
  })
  charts.push(dept)

  const edu = echarts.init(eduChartRef.value)
  const eduColors = ['#2563eb', '#10b981', '#f59e0b', '#8b5cf6', '#06b6d4']
  edu.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 人（{d}%）' },
    legend: { bottom: 0, textStyle: { color: '#64748b' } },
    color: eduColors,
    series: [{
      type: 'pie', radius: ['42%', '68%'], center: ['50%', '45%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 人', color: '#475569' },
      data: data.educationDist
    }]
  })
  charts.push(edu)

  const att = echarts.init(attChartRef.value)
  att.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 45, right: 20, top: 30, bottom: 30 },
    legend: { top: 0, textStyle: { color: '#64748b', fontSize: 12 } },
    xAxis: { type: 'category', data: data.attendanceTrend.map(d => d.date), axisLabel: { color: '#94a3b8' } },
    yAxis: [
      { type: 'value', max: 100, axisLabel: { color: '#94a3b8', formatter: '{value}%' }, splitLine: { lineStyle: { color: '#f1f5f9' } } },
      { type: 'value', axisLabel: { color: '#94a3b8' }, splitLine: { show: false } }
    ],
    series: [
      { name: '出勤率', type: 'line', smooth: true, data: data.attendanceTrend.map(d => d.rate),
        itemStyle: { color: '#2563eb' }, areaStyle: { color: 'rgba(37,99,235,0.08)' }, yAxisIndex: 0 },
      { name: '迟到', type: 'bar', barWidth: 10, data: data.attendanceTrend.map(d => d.late),
        itemStyle: { color: '#f59e0b', borderRadius: [4, 4, 0, 0] }, yAxisIndex: 1 },
      { name: '缺勤', type: 'bar', barWidth: 10, data: data.attendanceTrend.map(d => d.absent),
        itemStyle: { color: '#f43f5e', borderRadius: [4, 4, 0, 0] }, yAxisIndex: 1 }
    ]
  })
  charts.push(att)

  const sal = echarts.init(salChartRef.value)
  sal.setOption({
    tooltip: { trigger: 'axis', valueFormatter: v => (v / 10000).toFixed(2) + ' 万' },
    legend: { top: 0, textStyle: { color: '#64748b', fontSize: 12 } },
    grid: { left: 55, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: data.salaryTrend.map(d => d.month), axisLabel: { color: '#94a3b8' } },
    yAxis: { type: 'value', axisLabel: { color: '#94a3b8', formatter: v => (v / 10000) + '万' }, splitLine: { lineStyle: { color: '#f1f5f9' } } },
    series: [
      { name: '应发工资', type: 'bar', barWidth: 18, data: data.salaryTrend.map(d => d.gross),
        itemStyle: { color: '#93c5fd', borderRadius: [6, 6, 0, 0] } },
      { name: '实发工资', type: 'bar', barWidth: 18, data: data.salaryTrend.map(d => d.actual),
        itemStyle: { color: '#2563eb', borderRadius: [6, 6, 0, 0] } }
    ]
  })
  charts.push(sal)
}

// 加载考勤异常
async function loadAttExceptions() {
  try {
    const month = new Date().toISOString().slice(0, 7)
    const d = await attendanceApi.page({ page: 1, size: 50, month, status: '迟到' })
    const e = await attendanceApi.page({ page: 1, size: 50, month, status: '缺勤' })
    attExceptionList.value = [...(d.list || []), ...(e.list || [])].slice(0, 15)
  } catch (err) {}
}

// 加载部门薪资汇总 + TOP10
async function loadSalaryDetail() {
  try {
    const s = await salaryApi.page({ page: 1, size: 200 })
    const list = s.list || []
    overview.grossTotal = list.reduce((sum, r) => sum + (Number(r.gross) || 0), 0)
    overview.actualTotal = list.reduce((sum, r) => sum + (Number(r.actual) || 0), 0)
    overview.lateTotal = list.reduce((sum, r) => sum + (Number(r.lateDeduction) || 0), 0)
    overview.bonusTotal = list.reduce((sum, r) => sum + (Number(r.bonus) || 0), 0)

    // 按部门聚合
    const map = {}
    list.forEach(r => {
      const k = r.departmentName || '未分配'
      if (!map[k]) map[k] = { deptName: k, count: 0, gross: 0, actual: 0 }
      map[k].count++
      map[k].gross += Number(r.gross) || 0
      map[k].actual += Number(r.actual) || 0
    })
    deptSalaryList.value = Object.values(map).map(d => ({
      ...d,
      avgActual: d.count ? d.actual / d.count : 0
    })).sort((a, b) => b.actual - a.actual)

    // TOP10 按实发排序
    topSalaryList.value = [...list].sort((a, b) => (b.actual || 0) - (a.actual || 0)).slice(0, 10)
  } catch (err) {}
}

function handleResize() {
  charts.forEach(c => c.resize())
}

onMounted(async () => {
  try {
    const c = await dashboardApi.charts()
    await new Promise(r => setTimeout(r, 50))
    renderCharts(c)
    loadSalaryDetail()
    loadAttExceptions()
    window.addEventListener('resize', handleResize)
  } catch (e) {}
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.page-header-bar { margin-bottom: 18px; }
.page-header-bar .title { font-size: 20px; font-weight: 700; color: #0f172a; }
.page-header-bar .sub { font-size: 13px; color: #64748b; margin-top: 4px; }

.chart-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;
}
.chart-card { min-height: 320px; }
.chart-title { font-size: 15px; font-weight: 600; color: #0f172a; margin-bottom: 12px; }
.chart { height: 260px; }

.summary-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 16px;
}
.summary-card { padding: 18px 20px; }
.s-label { font-size: 13px; color: #64748b; margin-bottom: 8px; }
.s-value { font-size: 22px; font-weight: 700; color: #0f172a; }
.s-value.green { color: #059669; }
.s-value.orange { color: #d97706; }
.s-value.blue { color: #2563eb; }

.detail-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;
}
.detail-grid .page-card { padding: 18px; }

.more-link { float: right; font-size: 12px; }
.clickable-table { cursor: pointer; }

.actual { color: #059669; font-weight: 700; }
.bonus { color: #7c3aed; font-weight: 600; }
.deduct { color: #dc2626; }

@media (max-width: 1200px) {
  .chart-grid, .detail-grid { grid-template-columns: 1fr; }
  .summary-grid { grid-template-columns: 1fr 1fr; }
}
</style>
