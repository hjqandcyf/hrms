<template>
  <div>
    <!-- 统计卡片（可点击筛选） -->
    <div class="stat-grid">
      <div class="stat-card clickable" @click="filterByStatus('待审批')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><Clock /></el-icon></div>
        <div class="stat-info">
          <div class="label">待审批</div>
          <div class="value">{{ summary.pending || 0 }}</div>
          <div class="sub">需要您及时处理</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('已通过')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <div class="label">已通过</div>
          <div class="value">{{ summary.approved || 0 }}</div>
          <div class="sub">累计审批通过</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('已拒绝')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f43f5e,#e11d48)"><el-icon><CircleClose /></el-icon></div>
        <div class="stat-info">
          <div class="label">已拒绝</div>
          <div class="value">{{ summary.rejected || 0 }}</div>
          <div class="sub">累计拒绝</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="filterByStatus('')">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><Calendar /></el-icon></div>
        <div class="stat-info">
          <div class="label">本月请假</div>
          <div class="value">{{ summary.monthCount || 0 }}</div>
          <div class="sub">查看全部申请</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="title">请假申请记录</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增请假</el-button>
      </div>

      <div class="filter-bar">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData(1)">
          <el-option v-for="s in ['待审批', '已通过', '已拒绝', '已取消']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 120px" @change="loadData(1)">
          <el-option v-for="s in ['事假', '病假', '年假', '婚假', '产假', '调休']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="姓名 / 工号" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadData(1)" @clear="loadData(1)" />
        <el-button type="primary" plain @click="loadData(1)">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="employeeNo" label="工号" width="85" />
        <el-table-column prop="employeeName" label="姓名" width="90" />
        <el-table-column prop="departmentName" label="部门" min-width="110" show-overflow-tooltip />
        <el-table-column label="类型" width="75">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="typeTag(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="请假时间" min-width="200">
          <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="65" align="center" />
        <el-table-column prop="reason" label="请假原因" min-width="150" show-overflow-tooltip />
        <el-table-column prop="applyTime" label="申请时间" width="150" />
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === '待审批'">
              <el-button link type="success" @click="handleApprove(row, 'approve')">通过</el-button>
              <el-button link type="danger" @click="handleApprove(row, 'reject')">拒绝</el-button>
            </template>
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑请假' : '新增请假'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="员工" prop="employeeId">
          <el-select v-model="form.employeeId" placeholder="请选择员工" filterable style="width: 100%" :disabled="!!form.id">
            <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（${e.employeeNo}）`" :value="e.id" />
          </el-select>
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="请假类型" prop="type">
            <el-select v-model="form.type" style="width: 100%">
              <el-option v-for="s in ['事假', '病假', '年假', '婚假', '产假', '调休']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="请假天数">
            <el-input-number v-model="form.days" :min="0.5" :step="0.5" :precision="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="开始日期" prop="startDate">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="结束日期" prop="endDate">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="2" placeholder="请填写请假原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveVisible" :title="approveAction === 'approve' ? '审批通过' : '审批拒绝'" width="420px" destroy-on-close>
      <p class="approve-text">
        <template v-if="approveAction === 'approve'">确定通过「{{ approveRow?.employeeName }}」的{{ approveRow?.days }}天{{ approveRow?.type }}申请吗？</template>
        <template v-else>请填写拒绝原因：</template>
      </p>
      <el-input v-if="approveAction === 'reject'" v-model="rejectNote" type="textarea" :rows="3" placeholder="拒绝原因" />
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button :type="approveAction === 'approve' ? 'success' : 'danger'" :loading="saving" @click="confirmApprove">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="请假详情" width="520px">
      <el-descriptions :column="2" border v-if="detail.id">
        <el-descriptions-item label="申请人">{{ detail.employeeName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="请假类型">{{ detail.type }}</el-descriptions-item>
        <el-descriptions-item label="天数">{{ detail.days }} 天</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ detail.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ detail.endDate }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag size="small" :type="statusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">{{ detail.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="请假原因" :span="2">{{ detail.reason }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ detail.approver || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ detail.approveTime || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">{{ detail.note || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowRight } from '@element-plus/icons-vue'
import { leaveApi, employeeApi } from '../api'

const route = useRoute()

const list = ref([])
const total = ref(0)
const loading = ref(false)
const summary = reactive({})
const employees = ref([])

const query = reactive({ page: 1, size: 10, status: '', type: '', keyword: '' })

async function loadData(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const data = await leaveApi.page(query)
    list.value = data.list
    total.value = data.total
    const s = await leaveApi.summary()
    Object.assign(summary, s)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  Object.assign(query, { page: 1, status: '', type: '', keyword: '' })
  loadData()
}

// 点击统计卡片：按状态筛选
function filterByStatus(status) {
  query.status = status
  query.page = 1
  loadData()
}

function statusType(s) {
  if (s === '已通过') return 'success'
  if (s === '待审批') return 'warning'
  if (s === '已拒绝') return 'danger'
  return 'info'
}

function typeTag(t) {
  if (t === '年假') return 'primary'
  if (t === '病假') return 'danger'
  if (t === '婚假') return 'warning'
  return 'info'
}

// ---------- 新增/编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})
const rules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请填写原因', trigger: 'blur' }]
}

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { type: '事假', days: 1 })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await leaveApi.update(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await leaveApi.add(form)
      ElMessage.success('提交成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

// ---------- 审批 ----------
const approveVisible = ref(false)
const approveAction = ref('approve')
const approveRow = ref(null)
const rejectNote = ref('')

function handleApprove(row, action) {
  approveAction.value = action
  approveRow.value = row
  rejectNote.value = ''
  approveVisible.value = true
}

async function confirmApprove() {
  saving.value = true
  try {
    if (approveAction.value === 'reject' && !rejectNote.value.trim()) {
      ElMessage.warning('请填写拒绝原因')
      return
    }
    await leaveApi.approve(approveRow.value.id, approveAction.value, rejectNote.value)
    ElMessage.success(approveAction.value === 'approve' ? '已通过' : '已拒绝')
    approveVisible.value = false
    loadData()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

// ---------- 详情/删除 ----------
const detailVisible = ref(false)
const detail = ref({})
function showDetail(row) {
  detail.value = row
  detailVisible.value = true
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除「${row.employeeName}」的请假记录吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(async () => {
    await leaveApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  // 支持从工作台"待审批请假"卡片跳转过来时带初始状态筛选
  if (route.query.status) {
    query.status = route.query.status
  }
  loadData()
  employeeApi.all().then(d => { employees.value = d })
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

.approve-text {
  margin: 0 0 16px;
  color: #334155;
  line-height: 1.6;
}
</style>
