<template>
  <div class="page-card">
    <!-- 搜索栏 -->
    <div class="toolbar">
      <div class="left">
        <el-select v-model="query.period" placeholder="考核周期" clearable style="width: 150px" @change="loadData">
          <el-option label="2026-Q3" value="2026-Q3" />
          <el-option label="2026-Q2" value="2026-Q2" />
          <el-option label="2026-Q1" value="2026-Q1" />
        </el-select>
        <el-select v-model="query.grade" placeholder="评级" clearable style="width: 110px; margin-left: 10px" @change="loadData">
          <el-option label="S" value="S" />
          <el-option label="A" value="A" />
          <el-option label="B" value="B" />
          <el-option label="C" value="C" />
          <el-option label="D" value="D" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索员工姓名/工号" clearable style="width: 200px; margin-left: 10px" @keyup.enter="loadData" />
        <el-button type="primary" style="margin-left: 10px" @click="loadData">查询</el-button>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">+ 新增考核</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="employeeNo" label="工号" width="90" />
      <el-table-column prop="employeeName" label="姓名" width="90" />
      <el-table-column prop="departmentName" label="部门" width="130" />
      <el-table-column prop="period" label="考核周期" width="100" />
      <el-table-column prop="kpiScore" label="KPI" width="70" align="center" />
      <el-table-column prop="attitudeScore" label="态度" width="70" align="center" />
      <el-table-column prop="teamScore" label="协作" width="70" align="center" />
      <el-table-column label="总分" width="80" align="center">
        <template #default="{ row }"><b>{{ row.totalScore }}</b></template>
      </el-table-column>
      <el-table-column label="评级" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="gradeTag(row.grade)" effect="dark" size="small">{{ row.grade }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="绩效奖金" width="110" align="right">
        <template #default="{ row }">¥{{ money(row.bonus) }}</template>
      </el-table-column>
      <el-table-column prop="evaluator" label="考核人" width="90" />
      <el-table-column prop="evaluateDate" label="考核日期" width="110" />
      <el-table-column prop="comment" label="评语" show-overflow-tooltip min-width="150" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该考核记录？" @confirm="remove(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px; justify-content: flex-end; display: flex"
      background layout="total, prev, pager, next"
      :total="total" :page-size="query.size" :current-page="query.page"
      @current-change="p => { query.page = p; loadData() }" />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑考核' : '新增考核'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="员工">
          <el-select v-model="form.employeeId" filterable placeholder="选择员工" style="width: 100%">
            <el-option v-for="e in employees" :key="e.id" :value="e.id"
                       :label="e.employeeNo + ' · ' + e.name + '（' + (e.departmentName || '') + '）'" />
          </el-select>
        </el-form-item>
        <el-form-item label="考核周期">
          <el-input v-model="form.period" placeholder="如 2026-Q3" style="width: 100%" />
        </el-form-item>
        <div class="score-row">
          <el-form-item label="KPI得分">
            <el-input-number v-model="form.kpiScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="工作态度">
            <el-input-number v-model="form.attitudeScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="团队协作">
            <el-input-number v-model="form.teamScore" :min="0" :max="100" />
          </el-form-item>
        </div>
        <!-- 实时预览 -->
        <div class="preview-box">
          <span>自动计算：</span>
          <span class="pv">总分 <b>{{ previewTotal }}</b></span>
          <el-tag :type="gradeTag(previewGrade)" effect="dark" size="small">{{ previewGrade }}</el-tag>
          <span class="pv">绩效奖金 <b class="bonus">¥{{ money(previewBonus) }}</b></span>
        </div>
        <el-form-item label="考核人">
          <el-input v-model="form.evaluator" placeholder="如 张伟" />
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="form.comment" type="textarea" :rows="3" placeholder="综合评语" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { performanceApi, employeeApi } from '../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const employees = ref([])
const query = reactive({ page: 1, size: 10, period: '', grade: '', keyword: '' })

const dialog = reactive({ visible: false, id: null })
const form = reactive({
  employeeId: null, period: '', kpiScore: 80, attitudeScore: 80, teamScore: 80,
  evaluator: '', comment: ''
})

const previewTotal = computed(() => {
  const t = (form.kpiScore || 0) * 0.5 + (form.attitudeScore || 0) * 0.3 + (form.teamScore || 0) * 0.2
  return t.toFixed(1)
})
const previewGrade = computed(() => {
  const t = Number(previewTotal.value)
  if (t >= 90) return 'S'
  if (t >= 80) return 'A'
  if (t >= 70) return 'B'
  if (t >= 60) return 'C'
  return 'D'
})
const previewBonus = computed(() => {
  return { S: 5000, A: 3000, B: 1500, C: 500, D: 0 }[previewGrade.value] || 0
})

function money(v) {
  if (v == null) return '0'
  return Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}
function gradeTag(g) {
  return { S: 'warning', A: 'success', B: 'primary', C: 'info', D: 'danger' }[g] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const d = await performanceApi.page(query)
    list.value = d.list
    total.value = d.total
  } finally { loading.value = false }
}

function openDialog(row) {
  dialog.visible = true
  if (row) {
    dialog.id = row.id
    Object.assign(form, {
      employeeId: row.employeeId, period: row.period,
      kpiScore: row.kpiScore, attitudeScore: row.attitudeScore, teamScore: row.teamScore,
      evaluator: row.evaluator, comment: row.comment
    })
  } else {
    dialog.id = null
    Object.assign(form, {
      employeeId: null, period: new Date().getFullYear() + '-Q' + (Math.floor(new Date().getMonth() / 3) + 1),
      kpiScore: 80, attitudeScore: 80, teamScore: 80, evaluator: '', comment: ''
    })
  }
}

async function save() {
  if (!form.employeeId) { alert('请选择员工'); return }
  if (!form.period) { alert('请填写考核周期'); return }
  const data = { ...form }
  if (dialog.id) await performanceApi.update(dialog.id, data)
  else await performanceApi.add(data)
  dialog.visible = false
  loadData()
}

async function remove(row) {
  await performanceApi.remove(row.id)
  loadData()
}

onMounted(() => {
  loadData()
  employeeApi.all().then(d => { employees.value = d })
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.left { display: flex; align-items: center; }
.score-row { display: flex; gap: 16px; }
.score-row .el-form-item { flex: 1; }
.preview-box {
  background: #f1f5f9;
  padding: 10px 14px;
  border-radius: 8px;
  margin-bottom: 16px;
  font-size: 13px;
  color: #475569;
}
.preview-box .pv { margin: 0 10px; }
.preview-box .bonus { color: #7c3aed; }
</style>
