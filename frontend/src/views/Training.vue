<template>
  <div>
    <!-- 统计概览 -->
    <div class="stat-grid">
      <div class="stat-card clickable" @click="filterByStatus('')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><Reading /></el-icon></div>
        <div class="stat-info">
          <div class="label">培训项目总数</div>
          <div class="value">{{ total }}</div>
          <div class="sub">全部培训计划</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('计划中')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#8b5cf6,#6d28d9)"><el-icon><Calendar /></el-icon></div>
        <div class="stat-info">
          <div class="label">计划中</div>
          <div class="value">{{ statusCount('计划中') }}</div>
          <div class="sub">待开展培训</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('进行中')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><Loading /></el-icon></div>
        <div class="stat-info">
          <div class="label">进行中</div>
          <div class="value">{{ statusCount('进行中') }}</div>
          <div class="sub">正在开展的培训</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('已完成')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <div class="label">已完成</div>
          <div class="value">{{ statusCount('已完成') }}</div>
          <div class="sub">累计完成培训</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="title">培训计划</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增培训</el-button>
      </div>

      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="培训主题" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadData(1)" @clear="loadData(1)" />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData(1)">
          <el-option v-for="s in ['计划中', '进行中', '已完成']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button type="primary" plain @click="loadData(1)">查询</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="title" label="培训主题" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="train-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="70">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="row.type === '线上' ? 'info' : row.type === '外训' ? 'warning' : 'primary'">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lecturer" label="讲师" width="100" show-overflow-tooltip />
        <el-table-column label="培训时间" width="200">
          <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" min-width="110" show-overflow-tooltip />
        <el-table-column label="费用" width="90" align="right">
          <template #default="{ row }">¥{{ Number(row.cost || 0).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="参训人数" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.recordCount || 0 }} 人</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openRecords(row)">参训记录</el-button>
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑培训' : '新增培训'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="培训主题" prop="title">
          <el-input v-model="form.title" placeholder="请输入培训主题" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="培训类型" prop="type">
            <el-select v-model="form.type" style="width: 100%">
              <el-option v-for="s in ['内训', '外训', '线上']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="讲师">
            <el-input v-model="form.lecturer" placeholder="讲师姓名" />
          </el-form-item>
          <el-form-item label="开始日期" prop="startDate">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="结束日期" prop="endDate">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="培训地点">
            <el-input v-model="form.location" placeholder="地点" />
          </el-form-item>
          <el-form-item label="培训费用">
            <el-input-number v-model="form.cost" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="s in ['计划中', '进行中', '已完成']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="培训内容">
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="培训内容简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 参训记录弹窗 -->
    <el-dialog v-model="recordsVisible" :title="`参训记录 - ${currentTraining?.title || ''}`" width="760px" destroy-on-close>
      <div class="records-header">
        <span class="records-tip">共 {{ records.length }} 名员工参训</span>
        <el-button type="primary" size="small" :icon="Plus" @click="openRecordDialog()">添加记录</el-button>
      </div>
      <el-table :data="records" size="small" stripe max-height="420">
        <el-table-column prop="employeeNo" label="工号" width="90" />
        <el-table-column prop="employeeName" label="姓名" width="90" />
        <el-table-column prop="departmentName" label="部门" min-width="110" />
        <el-table-column label="出勤" width="85">
          <template #default="{ row }">
            <el-tag size="small" :type="row.attendance === '出勤' ? 'success' : row.attendance === '请假' ? 'warning' : 'danger'">{{ row.attendance }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="考核成绩" width="90" align="center">
          <template #default="{ row }">{{ row.score ?? '—' }}</template>
        </el-table-column>
        <el-table-column prop="feedback" label="学员反馈" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="openRecordDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDeleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 记录表单 -->
      <el-form v-if="recordFormVisible" ref="recordFormRef" :model="recordForm" :rules="recordRules" label-width="80px" class="record-form">
        <div class="form-grid">
          <el-form-item label="员工" prop="employeeId">
            <el-select v-model="recordForm.employeeId" placeholder="请选择" filterable style="width: 100%">
              <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（${e.employeeNo}）`" :value="e.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="出勤" prop="attendance">
            <el-select v-model="recordForm.attendance" style="width: 100%">
              <el-option v-for="s in ['出勤', '请假', '缺勤']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="成绩">
            <el-input-number v-model="recordForm.score" :min="0" :max="100" style="width: 100%" />
          </el-form-item>
          <el-form-item label="反馈">
            <el-input v-model="recordForm.feedback" placeholder="学员反馈" />
          </el-form-item>
        </div>
        <div style="text-align: right">
          <el-button @click="recordFormVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSaveRecord">保存记录</el-button>
        </div>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowRight } from '@element-plus/icons-vue'
import { trainingApi, employeeApi } from '../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const employees = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })

async function loadData(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const data = await trainingApi.page(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function statusType(s) {
  if (s === '已完成') return 'success'
  if (s === '进行中') return 'warning'
  return 'info'
}

function statusCount(s) {
  return list.value.filter(l => l.status === s).length
}

function filterByStatus(status) {
  query.status = status
  query.page = 1
  loadData()
}

// ---------- 新增/编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})
const rules = {
  title: [{ required: true, message: '请输入培训主题', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { type: '内训', status: '计划中', cost: 0 })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await trainingApi.update(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await trainingApi.add(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除培训「${row.title}」吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(async () => {
    await trainingApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ---------- 参训记录 ----------
const recordsVisible = ref(false)
const records = ref([])
const currentTraining = ref(null)
const recordFormVisible = ref(false)
const recordFormRef = ref()
const recordForm = reactive({})
const recordRules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }]
}

async function openRecords(row) {
  currentTraining.value = row
  records.value = await trainingApi.records(row.id)
  recordsVisible.value = true
}

function openRecordDialog(record) {
  Object.keys(recordForm).forEach(k => delete recordForm[k])
  if (record) {
    Object.assign(recordForm, record)
  } else {
    Object.assign(recordForm, { trainingId: currentTraining.value.id, attendance: '出勤' })
  }
  recordFormVisible.value = true
}

async function handleSaveRecord() {
  await recordFormRef.value.validate()
  saving.value = true
  try {
    if (recordForm.id) {
      await trainingApi.updateRecord(recordForm.id, recordForm)
      ElMessage.success('修改成功')
    } else {
      await trainingApi.addRecord(recordForm)
      ElMessage.success('添加成功')
    }
    recordFormVisible.value = false
    records.value = await trainingApi.records(currentTraining.value.id)
  } catch (e) {
  } finally {
    saving.value = false
  }
}

function handleDeleteRecord(row) {
  ElMessageBox.confirm(`确定删除「${row.employeeName}」的参训记录吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(async () => {
    await trainingApi.removeRecord(row.id)
    ElMessage.success('删除成功')
    records.value = await trainingApi.records(currentTraining.value.id)
  }).catch(() => {})
}

onMounted(async () => {
  loadData()
  employees.value = await employeeApi.all()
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

.train-title { font-weight: 600; }
.records-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.records-tip { color: #64748b; font-size: 13px; }
.record-form {
  margin-top: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 10px;
}
</style>
