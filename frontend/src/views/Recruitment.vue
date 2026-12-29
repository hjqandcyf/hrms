<template>
  <div>
    <!-- 统计概览 -->
    <div class="stat-grid">
      <div class="stat-card clickable" @click="activeTab = 'position'; posQuery.status = '招聘中'; loadPositions()">
        <div class="stat-icon" style="background: linear-gradient(135deg,#06b6d4,#0891b2)"><el-icon><Avatar /></el-icon></div>
        <div class="stat-info">
          <div class="label">招聘中职位</div>
          <div class="value">{{ openPosCount }}</div>
          <div class="sub">在招岗位数量</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card clickable" @click="activeTab = 'candidate'">
        <div class="stat-icon" style="background: linear-gradient(135deg,#3b82f6,#1d4ed8)"><el-icon><User /></el-icon></div>
        <div class="stat-info">
          <div class="label">候选人总数</div>
          <div class="value">{{ candTotal }}</div>
          <div class="sub">全部简历</div>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#10b981,#059669)"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <div class="label">已录用人数</div>
          <div class="value">{{ totalHired }}</div>
          <div class="sub">累计成功入职</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#f59e0b,#d97706)"><el-icon><TrendCharts /></el-icon></div>
        <div class="stat-info">
          <div class="label">需求人数</div>
          <div class="value">{{ totalHeadcount }}</div>
          <div class="sub">在招岗位总需求</div>
        </div>
      </div>
    </div>

    <div class="page-card">
      <el-tabs v-model="activeTab">
        <!-- ============ 招聘职位 ============ -->
        <el-tab-pane label="招聘职位" name="position">
          <div class="page-header" style="margin-top: 4px">
            <div class="title">职位需求</div>
            <el-button type="primary" :icon="Plus" @click="openPosDialog()">发布职位</el-button>
          </div>
          <div class="filter-bar">
            <el-input v-model="posQuery.keyword" placeholder="职位名称" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadPositions" @clear="loadPositions" />
            <el-select v-model="posQuery.status" placeholder="全部状态" clearable style="width: 130px" @change="loadPositions">
              <el-option v-for="s in ['招聘中', '已结束']" :key="s" :label="s" :value="s" />
            </el-select>
            <el-button type="primary" plain @click="loadPositions">查询</el-button>
          </div>

          <el-table :data="positions" v-loading="loading">
            <el-table-column prop="position" label="招聘职位" min-width="150">
              <template #default="{ row }">
                <span class="pos-name">{{ row.position }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="departmentName" label="所属部门" width="120" />
            <el-table-column label="招聘人数" width="90" align="center">
              <template #default="{ row }">{{ row.headcount }} 人</template>
            </el-table-column>
            <el-table-column label="录用进度" width="160">
              <template #default="{ row }">
                <el-progress :percentage="Math.min(100, Math.round((row.hiredCount || 0) / row.headcount * 100))" :stroke-width="10" style="width: 130px" />
              </template>
            </el-table-column>
            <el-table-column label="已录用 / 候选人" width="120" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="success" effect="plain">{{ row.hiredCount || 0 }}</el-tag>
                <span class="muted"> / {{ row.candidateCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="薪资范围" width="110" align="center">
              <template #default="{ row }">{{ row.salaryMin }}-{{ row.salaryMax }}K</template>
            </el-table-column>
            <el-table-column prop="publishDate" label="发布日期" width="105" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === '招聘中' ? 'success' : 'info'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openPosDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeletePos(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ============ 候选人 ============ -->
        <el-tab-pane :label="`候选人（${candTotal}）`" name="candidate">
          <div class="filter-bar" style="margin-top: 16px">
            <el-select v-model="candQuery.recruitmentId" placeholder="全部职位" clearable filterable style="width: 200px" @change="loadCandidates(1)">
              <el-option v-for="p in positions" :key="p.id" :label="p.position" :value="p.id" />
            </el-select>
            <el-select v-model="candQuery.status" placeholder="全部状态" clearable style="width: 130px" @change="loadCandidates(1)">
              <el-option v-for="s in ['待筛选', '初筛通过', '面试中', '已录用', '已淘汰']" :key="s" :label="s" :value="s" />
            </el-select>
            <el-input v-model="candQuery.keyword" placeholder="姓名 / 电话" clearable style="width: 200px" :prefix-icon="Search" @keyup.enter="loadCandidates(1)" @clear="loadCandidates(1)" />
            <el-button type="primary" plain @click="loadCandidates(1)">查询</el-button>
            <el-button type="primary" :icon="Plus" @click="openCandDialog()" style="margin-left: auto">新增候选人</el-button>
          </div>

          <el-table :data="candidates" v-loading="candLoading">
            <el-table-column prop="name" label="姓名" width="90">
              <template #default="{ row }">
                <el-avatar :size="26" class="name-avatar">{{ row.name.slice(0, 1) }}</el-avatar>
                <span class="name-text">{{ row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="positionName" label="应聘职位" min-width="140" show-overflow-tooltip />
            <el-table-column prop="gender" label="性别" width="60" />
            <el-table-column prop="education" label="学历" width="70" />
            <el-table-column prop="experienceYears" label="经验" width="70" align="center">
              <template #default="{ row }">{{ row.experienceYears }} 年</template>
            </el-table-column>
            <el-table-column prop="phone" label="电话" width="120" />
            <el-table-column prop="applyDate" label="申请日期" width="105" />
            <el-table-column label="状态" width="95">
              <template #default="{ row }">
                <el-tag size="small" :type="candStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="showCandDetail(row)">详情</el-button>
                <el-button link type="primary" @click="openCandDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteCand(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="candQuery.page"
              v-model:page-size="candQuery.size"
              :total="candTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadCandidates()"
              @size-change="loadCandidates(1)"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 职位弹窗 -->
    <el-dialog v-model="posDialogVisible" :title="posForm.id ? '编辑职位' : '发布职位'" width="560px" destroy-on-close>
      <el-form ref="posFormRef" :model="posForm" :rules="posRules" label-width="90px">
        <el-form-item label="招聘职位" prop="position">
          <el-input v-model="posForm.position" placeholder="如：Java后端开发工程师" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="所属部门" prop="departmentId">
            <el-select v-model="posForm.departmentId" placeholder="请选择" style="width: 100%">
              <el-option v-for="d in flatDepartments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="招聘人数" prop="headcount">
            <el-input-number v-model="posForm.headcount" :min="1" :max="50" style="width: 100%" />
          </el-form-item>
          <el-form-item label="薪资下限(K)">
            <el-input-number v-model="posForm.salaryMin" :min="1" :max="100" style="width: 100%" />
          </el-form-item>
          <el-form-item label="薪资上限(K)">
            <el-input-number v-model="posForm.salaryMax" :min="1" :max="200" style="width: 100%" />
          </el-form-item>
          <el-form-item label="发布日期">
            <el-date-picker v-model="posForm.publishDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="posForm.status" style="width: 100%">
              <el-option v-for="s in ['招聘中', '已结束']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="任职要求">
          <el-input v-model="posForm.requirement" type="textarea" :rows="3" placeholder="岗位职责与任职要求" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="posDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSavePos">保存</el-button>
      </template>
    </el-dialog>

    <!-- 候选人弹窗 -->
    <el-dialog v-model="candDialogVisible" :title="candForm.id ? '编辑候选人' : '新增候选人'" width="620px" destroy-on-close>
      <el-form ref="candFormRef" :model="candForm" :rules="candRules" label-width="90px">
        <div class="form-grid">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="candForm.name" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="candForm.gender">
              <el-radio value="男">男</el-radio>
              <el-radio value="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="应聘职位" prop="recruitmentId">
            <el-select v-model="candForm.recruitmentId" placeholder="请选择" style="width: 100%">
              <el-option v-for="p in positions" :key="p.id" :label="p.position" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="candForm.status" style="width: 100%">
              <el-option v-for="s in ['待筛选', '初筛通过', '面试中', '已录用', '已淘汰']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="电话">
            <el-input v-model="candForm.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="candForm.email" />
          </el-form-item>
          <el-form-item label="学历">
            <el-select v-model="candForm.education" style="width: 100%">
              <el-option v-for="s in ['高中', '大专', '本科', '硕士', '博士']" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="工作经验">
            <el-input-number v-model="candForm.experienceYears" :min="0" :max="40" style="width: 100%" />
          </el-form-item>
          <el-form-item label="申请日期">
            <el-date-picker v-model="candForm.applyDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="面试日期">
            <el-date-picker v-model="candForm.interviewDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="面试官">
            <el-input v-model="candForm.interviewer" />
          </el-form-item>
          <el-form-item label="面试评价">
            <el-input v-model="candForm.evaluation" />
          </el-form-item>
        </div>
        <el-form-item label="简历摘要">
          <el-input v-model="candForm.resumeSummary" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="candDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveCand">保存</el-button>
      </template>
    </el-dialog>

    <!-- 候选人详情 -->
    <el-dialog v-model="candDetailVisible" title="候选人详情" width="560px">
      <el-descriptions :column="2" border v-if="candDetail.id">
        <el-descriptions-item label="姓名">{{ candDetail.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ candDetail.gender }}</el-descriptions-item>
        <el-descriptions-item label="应聘职位" :span="2">{{ candDetail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ candDetail.education }}</el-descriptions-item>
        <el-descriptions-item label="经验">{{ candDetail.experienceYears }} 年</el-descriptions-item>
        <el-descriptions-item label="电话">{{ candDetail.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ candDetail.email }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag size="small" :type="candStatusType(candDetail.status)">{{ candDetail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ candDetail.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="面试日期">{{ candDetail.interviewDate || '未安排' }}</el-descriptions-item>
        <el-descriptions-item label="面试官">{{ candDetail.interviewer || '—' }}</el-descriptions-item>
        <el-descriptions-item label="简历摘要" :span="2">{{ candDetail.resumeSummary }}</el-descriptions-item>
        <el-descriptions-item label="面试评价" :span="2">{{ candDetail.evaluation || '暂无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowRight } from '@element-plus/icons-vue'
import { recruitmentApi, candidateApi, departmentApi } from '../api'

const activeTab = ref('position')
const positions = ref([])
const candidates = ref([])
const candTotal = ref(0)
const loading = ref(false)
const candLoading = ref(false)
const departments = ref([])

const posQuery = reactive({ keyword: '', status: '' })
const candQuery = reactive({ page: 1, size: 10, recruitmentId: null, status: '', keyword: '' })

// 统计概览
const openPosCount = computed(() => positions.value.filter(p => p.status === '招聘中').length)
const totalHired = computed(() => positions.value.reduce((s, p) => s + (p.hiredCount || 0), 0))
const totalHeadcount = computed(() => positions.value.filter(p => p.status === '招聘中').reduce((s, p) => s + (p.headcount || 0), 0))

const flatDepartments = computed(() => {
  const result = []
  const walk = (nodes) => nodes.forEach(d => { result.push(d); if (d.children) walk(d.children) })
  walk(departments.value)
  return result
})

async function loadPositions() {
  loading.value = true
  try {
    positions.value = await recruitmentApi.list(posQuery)
  } finally {
    loading.value = false
  }
}

async function loadCandidates(page) {
  if (page) candQuery.page = page
  candLoading.value = true
  try {
    const data = await candidateApi.page(candQuery)
    candidates.value = data.list
    candTotal.value = data.total
  } finally {
    candLoading.value = false
  }
}

function candStatusType(s) {
  if (s === '已录用') return 'success'
  if (s === '面试中' || s === '初筛通过') return 'primary'
  if (s === '已淘汰') return 'danger'
  return 'info'
}

// ---------- 职位 ----------
const posDialogVisible = ref(false)
const saving = ref(false)
const posFormRef = ref()
const posForm = reactive({})
const posRules = {
  position: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  headcount: [{ required: true, message: '请输入招聘人数', trigger: 'change' }]
}

function openPosDialog(row) {
  Object.keys(posForm).forEach(k => delete posForm[k])
  if (row) {
    Object.assign(posForm, row)
  } else {
    Object.assign(posForm, { headcount: 1, status: '招聘中', publishDate: new Date().toISOString().slice(0, 10) })
  }
  posDialogVisible.value = true
}

async function handleSavePos() {
  await posFormRef.value.validate()
  saving.value = true
  try {
    if (posForm.id) {
      await recruitmentApi.update(posForm.id, posForm)
      ElMessage.success('修改成功')
    } else {
      await recruitmentApi.add(posForm)
      ElMessage.success('发布成功')
    }
    posDialogVisible.value = false
    loadPositions()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

function handleDeletePos(row) {
  ElMessageBox.confirm(`确定删除职位「${row.position}」吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(async () => {
    await recruitmentApi.remove(row.id)
    ElMessage.success('删除成功')
    loadPositions()
  }).catch(() => {})
}

// ---------- 候选人 ----------
const candDialogVisible = ref(false)
const candFormRef = ref()
const candForm = reactive({})
const candRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  recruitmentId: [{ required: true, message: '请选择应聘职位', trigger: 'change' }]
}

function openCandDialog(row) {
  Object.keys(candForm).forEach(k => delete candForm[k])
  if (row) {
    Object.assign(candForm, row)
  } else {
    Object.assign(candForm, { gender: '男', status: '待筛选', experienceYears: 0, applyDate: new Date().toISOString().slice(0, 10) })
  }
  candDialogVisible.value = true
}

async function handleSaveCand() {
  await candFormRef.value.validate()
  saving.value = true
  try {
    if (candForm.id) {
      await candidateApi.update(candForm.id, candForm)
      ElMessage.success('修改成功')
    } else {
      await candidateApi.add(candForm)
      ElMessage.success('新增成功')
    }
    candDialogVisible.value = false
    loadCandidates()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

function handleDeleteCand(row) {
  ElMessageBox.confirm(`确定删除候选人「${row.name}」吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(async () => {
    await candidateApi.remove(row.id)
    ElMessage.success('删除成功')
    loadCandidates()
  }).catch(() => {})
}

// ---------- 详情 ----------
const candDetailVisible = ref(false)
const candDetail = ref({})
function showCandDetail(row) {
  candDetail.value = row
  candDetailVisible.value = true
}

onMounted(async () => {
  loadPositions()
  loadCandidates()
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

.pos-name { font-weight: 600; }
.muted { color: #94a3b8; }
.name-avatar {
  background: linear-gradient(135deg, #10b981, #059669);
  vertical-align: middle;
  margin-right: 6px;
  font-size: 13px;
}
.name-text { font-weight: 500; }
</style>
