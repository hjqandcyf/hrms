<template>
  <div>
    <!-- 统计卡片（可点击筛选） -->
    <div class="stat-grid">
      <div class="stat-card clickable" v-for="item in statCards" :key="item.label" @click="filterByStatus(item.status)">
        <div class="stat-icon" :style="{ background: item.color }"><el-icon><component :is="item.icon" /></el-icon></div>
        <div class="stat-info">
          <div class="label">{{ item.label }}</div>
          <div class="value">{{ item.value }}</div>
          <div class="sub">{{ item.sub }}</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="title">员工信息列表</div>
        <div>
          <el-button :icon="Download" @click="exportCsv">导出 CSV</el-button>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增员工</el-button>
        </div>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="姓名 / 工号 / 手机号" clearable style="width: 220px" :prefix-icon="Search" @keyup.enter="loadData(1)" @clear="loadData(1)" />
        <el-select v-model="query.departmentId" placeholder="全部部门" clearable style="width: 180px" @change="loadData(1)">
          <el-option v-for="d in flatDepartments" :key="d.id" :label="'　'.repeat(d.depth) + d.name" :value="d.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData(1)">
          <el-option v-for="s in ['在职', '试用', '离职']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-select v-model="query.education" placeholder="全部学历" clearable style="width: 130px" @change="loadData(1)">
          <el-option v-for="s in ['大专', '本科', '硕士', '博士']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button type="primary" plain @click="loadData(1)">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="employeeNo" label="工号" width="90" />
        <el-table-column label="姓名" width="100">
          <template #default="{ row }">
            <el-avatar :size="26" class="name-avatar">{{ row.name.slice(0, 1) }}</el-avatar>
            <span class="name-text">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column prop="departmentName" label="部门" min-width="110" />
        <el-table-column prop="position" label="职位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="education" label="学历" width="70" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="hireDate" label="入职日期" width="105" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑员工' : '新增员工'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <div class="form-grid">
          <el-form-item label="工号" prop="employeeNo">
            <el-input v-model="form.employeeNo" placeholder="如 E1001" :disabled="!!form.id" />
          </el-form-item>
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio value="男">男</el-radio>
              <el-radio value="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="出生日期">
            <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="身份证号">
            <el-input v-model="form.idCard" placeholder="请输入身份证号" />
          </el-form-item>
          <el-form-item label="学历" prop="education">
            <el-select v-model="form.education" placeholder="请选择" style="width: 100%">
              <el-option v-for="s in ['高中', '大专', '本科', '硕士', '博士']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属部门" prop="departmentId">
            <el-select v-model="form.departmentId" placeholder="请选择部门" style="width: 100%">
              <el-option v-for="d in flatDepartments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="职位" prop="position">
            <el-input v-model="form.position" placeholder="请输入职位" />
          </el-form-item>
          <el-form-item label="入职日期" prop="hireDate">
            <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="s in ['在职', '试用', '离职']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="基本工资">
            <el-input-number v-model="form.baseSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="岗位工资">
            <el-input-number v-model="form.postSalary" :min="0" :step="500" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="绩效奖金">
            <el-input-number v-model="form.performanceBonus" :min="0" :step="200" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="补贴">
            <el-input-number v-model="form.allowance" :min="0" :step="100" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="紧急联系人">
            <el-input v-model="form.emergencyContact" placeholder="请输入" />
          </el-form-item>
          <el-form-item label="紧急联系电话">
            <el-input v-model="form.emergencyPhone" placeholder="请输入" />
          </el-form-item>
          <el-form-item label="住址" class="form-item-full">
            <el-input v-model="form.address" placeholder="请输入住址" />
          </el-form-item>
          <el-form-item label="备注" class="form-item-full">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="员工详情" width="640px">
      <el-descriptions :column="2" border v-if="detail.id">
        <el-descriptions-item label="工号">{{ detail.employeeNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detail.gender }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ detail.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="职位">{{ detail.position }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ detail.education }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ detail.hireDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag size="small" :type="statusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail.email }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detail.idCard }}</el-descriptions-item>
        <el-descriptions-item label="住址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="基本工资">¥{{ detail.baseSalary }}</el-descriptions-item>
        <el-descriptions-item label="岗位工资">¥{{ detail.postSalary }}</el-descriptions-item>
        <el-descriptions-item label="绩效奖金">¥{{ detail.performanceBonus }}</el-descriptions-item>
        <el-descriptions-item label="补贴">¥{{ detail.allowance }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ detail.emergencyContact }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系电话">{{ detail.emergencyPhone }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, Search, ArrowRight } from '@element-plus/icons-vue'
import { employeeApi, departmentApi } from '../api'

const route = useRoute()

const list = ref([])
const total = ref(0)
const loading = ref(false)
const departments = ref([])
const statCards = ref([])

const query = reactive({ page: 1, size: 10, keyword: '', departmentId: null, status: '', education: '' })

// 所有部门拍平（用于下拉选择，depth 表示层级用于缩进）
const flatDepartments = computed(() => {
  const result = []
  const walk = (nodes, depth) => {
    nodes.forEach(d => {
      result.push({ ...d, depth })
      if (d.children && d.children.length) walk(d.children, depth + 1)
    })
  }
  walk(departments.value, 0)
  return result
})

async function loadData(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const data = await employeeApi.page(query)
    list.value = data.list
    total.value = data.total
    // 统计卡片
    const all = await employeeApi.all()
    const onJob = all.filter(e => e.status === '在职').length
    const probation = all.filter(e => e.status === '试用').length
    const resigned = all.filter(e => e.status === '离职').length
    statCards.value = [
      { label: '在职员工', value: onJob, sub: '占 ' + Math.round(onJob / all.length * 100) + '%', icon: 'User', color: 'linear-gradient(135deg,#3b82f6,#1d4ed8)', status: '在职' },
      { label: '试用期员工', value: probation, sub: '需关注转正', icon: 'Clock', color: 'linear-gradient(135deg,#f59e0b,#d97706)', status: '试用' },
      { label: '离职员工', value: resigned, sub: '历史记录', icon: 'Remove', color: 'linear-gradient(135deg,#94a3b8,#64748b)', status: '离职' },
      { label: '员工总数', value: all.length, sub: '全公司人力规模', icon: 'UserFilled', color: 'linear-gradient(135deg,#10b981,#059669)', status: '' }
    ]
  } finally {
    loading.value = false
  }
}

// 点击统计卡片：按状态筛选
function filterByStatus(status) {
  query.status = status || ''
  query.page = 1
  loadData()
}

function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', departmentId: null, status: '', education: '' })
  loadData()
}

function statusType(s) {
  if (s === '在职') return 'success'
  if (s === '试用') return 'warning'
  return 'danger'
}

// ---------- 新增/编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})
const rules = {
  employeeNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { gender: '男', status: '在职', education: '本科', baseSalary: 6000, postSalary: 3000, performanceBonus: 2000, allowance: 500 })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await employeeApi.update(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await employeeApi.add(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

// ---------- 详情 ----------
const detailVisible = ref(false)
const detail = ref({})
function showDetail(row) {
  detail.value = row
  detailVisible.value = true
}

// ---------- 删除 ----------
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除员工「${row.name}」吗？删除后不可恢复。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).then(async () => {
    await employeeApi.remove(row.id)
    ElMessage.success('删除成功')
    if (list.value.length === 1 && query.page > 1) query.page--
    loadData()
  }).catch(() => {})
}

// ---------- 导出 CSV ----------
function exportCsv() {
  const rows = list.value
  const headers = ['工号', '姓名', '性别', '部门', '职位', '学历', '手机号', '入职日期', '状态']
  const lines = [headers.join(',')]
  rows.forEach(r => {
    lines.push([r.employeeNo, r.name, r.gender, r.departmentName, r.position, r.education, r.phone, r.hireDate, r.status]
      .map(v => `"${v ?? ''}"`).join(','))
  })
  const blob = new Blob(['\ufeff' + lines.join('\n')], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = `员工列表_${new Date().toISOString().slice(0, 10)}.csv`
  a.click()
  URL.revokeObjectURL(a.href)
}

onMounted(async () => {
  // 支持从工作台卡片跳转过来时带初始状态筛选
  if (route.query.status) {
    query.status = route.query.status
  }
  loadData()
  departments.value = await departmentApi.tree()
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

.name-avatar {
  background: linear-gradient(135deg, #3b82f6, #7c3aed);
  vertical-align: middle;
  margin-right: 6px;
  font-size: 13px;
}

.name-text {
  font-weight: 500;
}
</style>
