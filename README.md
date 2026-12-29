# 玉俊人力管理系统（HRMS）

> 毕业设计项目 · 前后端分离 · Spring Boot + MyBatis-Plus + MySQL + Vue3 + Element Plus

## 一、项目简介

本系统是一个面向中小企业的**数字化人力资源管理平台**，涵盖员工、部门、考勤、薪资、招聘、培训、请假 **七大核心业务模块**，并配有一个数据可视化工作台（仪表盘），帮助企业实现人力资源管理的信息化、流程化与数据化。

系统采用**前后端分离**架构：

| 端 | 技术栈 |
|---|---|
| 后端 | Spring Boot 2.7 · MyBatis-Plus 3.5 · MySQL 8 · JWT 认证 |
| 前端 | Vue 3 · Vite 5 · Element Plus · ECharts · Axios · Vue Router |

## 二、功能模块

| 模块 | 核心功能 |
|---|---|
| 📊 工作台（仪表盘） | 员工/部门/考勤/薪资/招聘等关键指标统计卡片、部门人数分布、学历分布、近7日考勤趋势、月度薪资趋势、最近动态 |
| 👥 员工管理 | 员工信息增删改查、多条件筛选（姓名/工号/手机号/部门/状态/学历）、详情查看、CSV 导出、工资配置 |
| 🏢 部门管理 | 部门树形结构展示（两级）、负责人设置、员工人数统计、新增/编辑/删除（含业务规则校验） |
| 🕐 考勤管理 | 按日考勤记录、上班/下班打卡时间、工作时长自动计算、状态标记（正常/迟到/早退/缺勤/请假）、当日汇总统计 |
| 💰 薪资管理 | 月度薪资记录、**一键生成本月工资**（按工资配置自动计算）、个税速算扣除、社保扣款、工资发放、薪资趋势图、CSV 导出 |
| 🎯 招聘管理 | 招聘职位发布与管理、录用进度可视化、候选人全流程管理（待筛选→初筛通过→面试中→已录用/已淘汰） |
| 📚 培训管理 | 培训计划管理（内训/外训/线上）、培训进度跟踪、参训记录（出勤/成绩/反馈） |
| 📝 请假管理 | 请假申请、多类型（事假/病假/年假/婚假等）、审批流（通过/拒绝）、审批意见留痕 |

## 三、系统架构

```
┌─────────────────────────────┐
│   前端 Vue3 + Element Plus   │  (frontend/)
│   Vite 构建 · 路由守卫 · axios │
└──────────────┬──────────────┘
               │  RESTful API（JSON + JWT）
┌──────────────┴──────────────┐
│   后端 Spring Boot 2.7       │  (backend/)
│   Controller → Service → Mapper │
│   MyBatis-Plus 分页 · 全局异常 │
└──────────────┬──────────────┘
               │  JDBC
┌──────────────┴──────────────┐
│    MySQL 8（hrms 库）         │
│    10 张业务表 + 演示数据自动  │
│    初始化（DataInitializer）  │
└─────────────────────────────┘
```

**后端分层结构**（`com.hrms`）：

```
controller  → 接收请求、参数校验、返回统一 Result
service     → 业务逻辑（校验规则、数据组装、薪资计算等）
mapper      → MyBatis-Plus BaseMapper，继承通用 CRUD
entity      → 实体类（Lombok @Data）
common      → Result 统一响应 / 全局异常 / JWT 工具 / 密码工具 / 薪资计算器
config      → 登录拦截器 / 跨域 / 分页插件 / 静态资源映射
init        → DataInitializer 首次启动自动生成演示数据
```

## 四、快速启动

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0（本机 3306 端口）
- Node.js 16+

### 第 1 步：准备数据库

```sql
CREATE DATABASE IF NOT EXISTS hrms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

> 建表与演示数据无需手动执行：后端首次启动会自动执行 `schema.sql` 建表，
> 并由 `DataInitializer` 自动生成演示数据。

### 第 2 步：生成配置文件

出于安全考虑，含数据库密码与 JWT 密钥的 `application.yml` 不纳入版本管理（已在 `.gitignore` 中排除），仓库中只保留模板 `application.yml.example`。

请复制模板并填入你自己的密码：

```bash
cd backend/src/main/resources
# Windows
copy application.yml.example application.yml
# macOS / Linux
cp application.yml.example application.yml
```

然后编辑 `application.yml`，改这两项：

```yaml
spring:
  datasource:
    username: root
    password: 你的MySQL密码      # ← 改成本机 MySQL 密码

app:
  jwt:
    secret: 你自己的随机字符串    # ← 改成一个 32 位以上的随机串
```

### 第 3 步：启动后端

```bash
cd backend
mvn spring-boot:run
```

启动成功后访问：http://localhost:8080

### 第 4 步（开发模式）：启动前端

```bash
cd frontend
npm install
npm run dev
```

访问：http://localhost:5173 （开发模式，Vite 代理转发 /api 到 8080）

> **一体化部署模式**：执行 `npm run build` 后，后端会自动托管 `frontend/dist`
> 目录，此时只需启动后端，直接访问 http://localhost:8080 即可（无需再启动前端）。

### 默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员 |
| hr | 123456 | 人事专员 |

## 五、数据库设计

| 表名 | 说明 | 关键字段 |
|---|---|---|
| sys_user | 系统用户 | username, password(SHA-256), role |
| hr_department | 部门 | name, parent_id(上级), manager_id(负责人) |
| hr_employee | 员工 | employee_no(工号唯一), department_id, base_salary 等工资配置 |
| hr_attendance | 考勤 | employee_id, date, check_in/out, status |
| hr_salary | 薪资 | employee_id, month, 各工资项, gross/actual, status |
| hr_recruitment | 招聘职位 | position, department_id, headcount, salary_min/max |
| hr_candidate | 候选人 | recruitment_id, status(流程状态) |
| hr_training | 培训计划 | title, type, start/end_date, status |
| hr_training_record | 培训记录 | training_id, employee_id, attendance, score |
| hr_leave | 请假 | employee_id, type, start/end_date, status, approver |

## 六、接口约定

- 统一前缀：`/api`
- 统一响应：`{ "code": 0, "message": "ok", "data": ... }`（code 非 0 表示失败）
- 认证方式：登录返回 JWT，后续请求携带请求头 `Authorization: Bearer <token>`
- 分页参数：`page`、`size`，返回 `{ list, total, page, size }`

主要接口示例：

```
POST   /api/auth/login                登录
GET    /api/employees                 员工分页查询
POST   /api/employees                 新增员工
PUT    /api/employees/{id}            修改员工
DELETE /api/employees/{id}            删除员工
GET    /api/departments/tree          部门树
GET    /api/attendance/summary        考勤汇总
POST   /api/salaries/generate         一键生成工资
POST   /api/leaves/{id}/approve       请假审批
GET    /api/dashboard/stats           仪表盘统计
```

## 七、项目目录结构

```
hr-system/
├── backend/                      # 后端（Spring Boot）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/hrms/        # 启动类 / controller / service / mapper / entity / common / config / init
│       └── resources/
│           ├── application.yml   # 数据源 / JWT / 端口配置
│           └── schema.sql        # 建表语句（自动执行）
├── frontend/                     # 前端（Vue3 + Vite）
│   ├── package.json
│   ├── vite.config.js            # 开发代理 / 构建配置
│   └── src/
│       ├── api/                  # axios 封装 + 全部接口定义
│       ├── layout/               # 主布局（侧边栏 + 顶栏）
│       ├── router/               # 路由 + 登录守卫
│       ├── styles/               # 全局样式（Element Plus 主题定制）
│       ├── utils/                # token 管理
│       └── views/                # 登录 / 工作台 / 7 大模块页面
└── README.md
```

## 八、设计要点（答辩可讲）

1. **统一响应与全局异常**：所有接口返回统一 `Result` 结构，异常由 `GlobalExceptionHandler` 统一兜底，前端 axios 拦截器统一处理，代码整洁。
2. **JWT 无状态认证**：登录签发 JWT，`AuthInterceptor` 拦截 `/api/**` 校验令牌，无需 Session，天然支持前后端分离与横向扩展。
3. **业务规则下沉 Service 层**：如「部门下有员工不可删除」「部门负责人不可删除」「职位下有候选人不可删除」，由 Service 层统一校验，避免脏数据。
4. **薪资自动计算**：`SalaryCalculator` 按个税速算扣除法 + 简化社保计算应发/实发，支持「一键生成本月工资」批量生成，体现业务逻辑完整性。
5. **数据自动初始化**：`DataInitializer` 首次启动自动建表 + 生成全套演示数据，部署零成本，答辩演示开箱即用。
6. **前后端一体化部署**：`npm run build` 后由 Spring Boot 直接托管静态资源，单端口运行，部署简单。
7. **为什么不用 Spring Cloud**：本系统为单体业务规模，单体架构更简洁、部署成本低；若未来按部门拆分微服务（如考勤服务、薪资服务），可平滑演进（预留了模块化边界）。答辩时这样回答体现架构思维。

## 九、扩展方向（加分项）

- 增加「角色权限」：目前系统内置 admin 角色，可扩展 RBAC 权限模型，实现员工自助（仅本人请假/考勤查看）
- 薪资报表导出 Excel（POI）
- 考勤打卡对接企业微信/钉钉
- 部署到服务器（Docker + Nginx）
