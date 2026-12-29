<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="brand-panel">
      <!-- 背景装饰 -->
      <div class="bg-grid"></div>
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>

      <div class="brand-inner">
        <div class="brand-logo">
          <span>HR</span>
          <div class="logo-ring"></div>
        </div>
        <div class="brand-badge">
          <span class="dot"></span> 企业级人力资源管理平台
        </div>
        <h1>玉俊人力管理系统</h1>
        <p class="brand-slogan">数字化人力资源管理平台</p>

        <div class="brand-divider"></div>

        <div class="brand-points">
          <div class="point">
            <div class="point-icon"><el-icon><User /></el-icon></div>
            <div class="point-text">
              <div class="point-title">一体化管理</div>
              <div class="point-sub">员工 / 部门 / 考勤 / 薪资全模块覆盖</div>
            </div>
          </div>
          <div class="point">
            <div class="point-icon"><el-icon><Connection /></el-icon></div>
            <div class="point-text">
              <div class="point-title">全流程线上化</div>
              <div class="point-sub">招聘、培训、请假审批一站式流转</div>
            </div>
          </div>
          <div class="point">
            <div class="point-icon"><el-icon><DataAnalysis /></el-icon></div>
            <div class="point-text">
              <div class="point-title">数据可视化</div>
              <div class="point-sub">实时看板多维度掌握企业人力状况</div>
            </div>
          </div>
        </div>

        <div class="brand-stats">
          <div class="stat-item"><div class="num">8+</div><div class="label">功能模块</div></div>
          <div class="stat-divider"></div>
          <div class="stat-item"><div class="num">99%</div><div class="label">数据准确率</div></div>
          <div class="stat-divider"></div>
          <div class="stat-item"><div class="num">7×24</div><div class="label">稳定运行</div></div>
        </div>
      </div>

      <div class="brand-footer">© 2026 玉俊人力 · 毕业设计作品</div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="form-panel">
      <div class="form-deco deco-1"></div>
      <div class="form-deco deco-2"></div>

      <div class="form-box">
        <div class="form-header">
          <h2>欢迎登录</h2>
          <p class="form-tip">请使用您的账号登录系统</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <a class="forgot-link" @click="showDemoTip">忘记密码？</a>
          </div>

          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            <span v-if="!loading">登 录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form>

        <div class="demo-tip" @click="fillDemo">
          <el-icon><InfoFilled /></el-icon>
          <span>演示账号：admin / 123456（点击自动填充）</span>
        </div>

        <div class="form-footer">
          <span>玉俊人力管理系统</span>
          <span class="dot-sep">·</span>
          <span>V1.0.0</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { setToken, setUser } from '../utils/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const remember = ref(true)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fillDemo() {
  form.username = 'admin'
  form.password = '123456'
  ElMessage.success('已自动填充演示账号')
}

function showDemoTip() {
  ElMessage.info('毕业设计演示环境，请联系管理员重置密码')
}

function handleLogin() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const data = await authApi.login(form)
      setToken(data.token)
      setUser(data.user)
      ElMessage.success('登录成功，欢迎回来！')
      router.push('/dashboard')
    } catch (e) {
      // 错误信息已由拦截器提示
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  background: #f1f4f9;
  overflow: hidden;
}

/* ============ 左侧品牌区 ============ */
.brand-panel {
  flex: 1.15;
  background: linear-gradient(135deg, #0b1226 0%, #142a5e 45%, #1e40af 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
}

/* 网格纹理 */
.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.04) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: radial-gradient(ellipse at center, rgba(0,0,0,0.9) 0%, transparent 75%);
}

/* 浮动光斑 */
.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.5;
  animation: float 8s ease-in-out infinite;
}
.glow-1 {
  width: 420px; height: 420px;
  background: radial-gradient(circle, #3b82f6, transparent 70%);
  top: -100px; right: -80px;
}
.glow-2 {
  width: 320px; height: 320px;
  background: radial-gradient(circle, #8b5cf6, transparent 70%);
  bottom: 80px; left: -60px;
  animation-delay: -3s;
}
.glow-3 {
  width: 260px; height: 260px;
  background: radial-gradient(circle, #06b6d4, transparent 70%);
  bottom: -60px; right: 20%;
  animation-delay: -5s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(20px, -20px) scale(1.08); }
}

.brand-inner {
  position: relative;
  z-index: 2;
  max-width: 440px;
  padding: 40px;
  animation: fadeUp 0.7s ease both;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Logo */
.brand-logo {
  position: relative;
  width: 68px;
  height: 68px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(255,255,255,0.18), rgba(255,255,255,0.06));
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 800;
  margin-bottom: 24px;
  border: 1px solid rgba(255,255,255,0.22);
  box-shadow: 0 8px 24px rgba(37, 99, 235, 0.35);
}

.logo-ring {
  position: absolute;
  inset: -6px;
  border-radius: 22px;
  border: 1px dashed rgba(255,255,255,0.25);
  animation: spin 18s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.1);
  border: 1px solid rgba(255,255,255,0.18);
  font-size: 12px;
  color: rgba(255,255,255,0.85);
  margin-bottom: 18px;
}

.brand-badge .dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 8px #34d399;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.brand-inner h1 {
  font-size: 34px;
  font-weight: 700;
  margin: 0 0 10px;
  letter-spacing: 1px;
  background: linear-gradient(180deg, #ffffff, #c7d8ff);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.brand-slogan {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.brand-divider {
  width: 48px;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(90deg, #60a5fa, transparent);
  margin: 26px 0;
}

/* 功能点 */
.brand-points {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.point {
  display: flex;
  align-items: center;
  gap: 14px;
}

.point-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: rgba(96, 165, 250, 0.15);
  border: 1px solid rgba(96, 165, 250, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #93c5fd;
  font-size: 20px;
  flex-shrink: 0;
}

.point-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
}

.point-sub {
  font-size: 12.5px;
  color: rgba(255,255,255,0.6);
}

/* 底部数据 */
.brand-stats {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 36px;
  padding-top: 24px;
  border-top: 1px solid rgba(255,255,255,0.1);
}

.stat-item .num {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
}

.stat-item .label {
  font-size: 12px;
  color: rgba(255,255,255,0.55);
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(255,255,255,0.15);
}

.brand-footer {
  position: absolute;
  bottom: 20px;
  left: 0; right: 0;
  text-align: center;
  font-size: 12px;
  color: rgba(255,255,255,0.4);
  z-index: 2;
}

/* ============ 右侧表单区 ============ */
.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: linear-gradient(135deg, #f8fafc 0%, #eef2ff 100%);
}

.form-deco {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.35;
}
.deco-1 {
  width: 360px; height: 360px;
  background: #bfdbfe;
  top: -80px; right: -60px;
}
.deco-2 {
  width: 300px; height: 300px;
  background: #ddd6fe;
  bottom: -60px; left: -40px;
}

.form-box {
  width: 400px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255,255,255,0.8);
  border-radius: 20px;
  padding: 44px 42px 32px;
  box-shadow: 0 20px 60px rgba(30, 58, 138, 0.12);
  position: relative;
  z-index: 2;
  animation: fadeUp 0.7s ease 0.15s both;
}

.form-header h2 {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: #0f172a;
}

.form-tip {
  margin: 0 0 28px;
  color: #94a3b8;
  font-size: 14px;
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -6px 0 18px;
  font-size: 13px;
}

.forgot-link {
  color: #2563eb;
  cursor: pointer;
  text-decoration: none;
}
.forgot-link:hover { text-decoration: underline; }

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 6px;
  margin-top: 4px;
  border: none;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.35);
  transition: all 0.25s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.45);
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
}

.login-btn:active {
  transform: translateY(0);
}

.demo-tip {
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  background: #f1f5f9;
  border-radius: 10px;
  padding: 10px;
  cursor: pointer;
  transition: background 0.2s;
}

.demo-tip:hover {
  background: #e2e8f0;
}

.form-footer {
  margin-top: 22px;
  text-align: center;
  font-size: 12px;
  color: #94a3b8;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.dot-sep {
  color: #cbd5e1;
}

@media (max-width: 900px) {
  .brand-panel { display: none; }
}
</style>
