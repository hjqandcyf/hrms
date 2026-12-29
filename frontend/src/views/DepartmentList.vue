<template>
  <div>
    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card" v-for="item in statCards" :key="item.label">
        <div class="stat-icon" :style="{ background: item.color }"><el-icon><component :is="item.icon" /></el-icon></div>
        <div class="stat-info">
          <div class="label">{{ item.label }}</div>
          <div class="value">{{ item.value }}</div>
          <div class="sub">{{ item.sub }}</div>
        </div>
        <el-icon v-if="item.link" class="card-arrow" @click="go(item.link)"><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="title">部门组织结构</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增部门</el-button>
      </div>

      <el-table :data="tree" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" default-expand-all>
        <el-table-column label="部门名称" min-width="200">
          <template #default="{ row }">
            <span class="dept-name">
              <el-icon v-if="row.children && row.children.length" class="dept-icon"><OfficeBuilding /></el-icon>
              <el-icon v-else class="dept-icon leaf"><FolderOpened /></el-icon>
              {{ row.name }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="110">
          <template #default="{ row }">
            <span v-if="row.managerName">{{ row.managerName }}</span>
            <span v-else class="muted">未设置</span>
          </template>
        </el-table-column>
        <el-table-column label="员工数" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="row.memberCount ? 'primary' : 'info'">{{ row.memberCount }} 人</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成立日期" width="105">
          <template #default="{ row }">{{ row.createdAt }}</template>
        </el-table-column>
        <el-table-column label="部门描述" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.description }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑部门' : '新增部门'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="form.parentId" placeholder="无（一级部门）" clearable style="width: 100%">
            <el-option v-for="d in parentOptions" :key="d.id" :label="d.name" :value="d.id" :disabled="disabledParentIds.has(d.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="form.managerId" placeholder="请选择部门负责人" clearable filterable style="width: 100%">
            <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（${e.employeeNo}）`" :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="成立日期">
          <el-date-picker v-model="form.createdAt" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="部门描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="部门职责描述" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowRight } from '@element-plus/icons-vue'
import { departmentApi, employeeApi } from '../api'

const router = useRouter()
function go(path) { router.push(path) }

const tree = ref([])
const loading = ref(false)
const employees = ref([])
const statCards = ref([])

const parentOptions = computed(() => {
  const result = []
  const walk = (nodes, depth) => {
    nodes.forEach(d => {
      result.push({ ...d, name: '　'.repeat(depth) + d.name })
      if (d.children && d.children.length) walk(d.children, depth + 1)
    })
  }
  walk(tree.value, 0)
  return result
})

// 编辑部门时，自身及其所有下级部门都不能作为上级（避免循环层级）
const disabledParentIds = computed(() => {
  const set = new Set()
  if (!form.id) return set
  set.add(form.id)
  const gather = (list) => (list || []).forEach(c => {
    set.add(c.id)
    gather(c.children)
  })
  const collect = (nodes) => (nodes || []).forEach(d => {
    if (d.id === form.id) gather(d.children)
    else collect(d.children)
  })
  collect(tree.value)
  return set
})

async function loadData() {
  loading.value = true
  try {
    tree.value = await departmentApi.tree()
    const flat = []
    const walk = (nodes) => nodes.forEach(d => { flat.push(d); if (d.children) walk(d.children) })
    walk(tree.value)
    const all = await employeeApi.all()
    const totalMembers = all.length
    const topCount = tree.value.length
    statCards.value = [
      { label: '部门总数', value: flat.length, sub: '含子部门', icon: 'OfficeBuilding', color: 'linear-gradient(135deg,#3b82f6,#1d4ed8)' },
      { label: '一级部门', value: topCount, sub: '四大职能中心', icon: 'Menu', color: 'linear-gradient(135deg,#10b981,#059669)' },
      { label: '员工总数', value: totalMembers, sub: '覆盖全部部门', icon: 'User', color: 'linear-gradient(135deg,#8b5cf6,#6d28d9)', link: '/employees' },
      { label: '平均部门人数', value: flat.length ? Math.round(totalMembers / flat.length) : 0, sub: '人 / 部门', icon: 'DataAnalysis', color: 'linear-gradient(135deg,#f59e0b,#d97706)' }
    ]
  } finally {
    loading.value = false
  }
}

// ---------- 新增/编辑 ----------
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({})
const rules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

function openDialog(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { parentId: null, description: '' })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form, parentId: form.parentId || 0 }
    if (form.id) {
      await departmentApi.update(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await departmentApi.add(payload)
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

// ---------- 删除 ----------
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除部门「${row.name}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).then(async () => {
    await departmentApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(async () => {
  loadData()
  employees.value = await employeeApi.all()
})
</script>

<style scoped>
.stat-card {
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
  cursor: pointer;
}

.stat-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
  color: #2563eb;
}

.dept-name {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.dept-icon {
  color: #2563eb;
}

.dept-icon.leaf {
  color: #94a3b8;
}

.muted {
  color: #94a3b8;
}
</style>
