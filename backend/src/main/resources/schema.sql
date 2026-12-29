-- ============================================================
-- 玉俊人力管理系统（HRMS）数据库表结构
-- 数据库：hrms  (utf8mb4)
-- 说明：所有建表语句均使用 IF NOT EXISTS，可重复执行。
-- ============================================================

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（SHA-256）',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'admin' COMMENT '角色',
    created_at  DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) COMMENT '系统用户表';

-- 部门表
CREATE TABLE IF NOT EXISTS hr_department (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    name        VARCHAR(50)  NOT NULL COMMENT '部门名称',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '上级部门ID，0为根',
    manager_id  BIGINT       DEFAULT NULL COMMENT '负责人（员工ID）',
    description VARCHAR(255) DEFAULT NULL COMMENT '部门描述',
    created_at  DATE         DEFAULT NULL COMMENT '成立日期',
    PRIMARY KEY (id)
) COMMENT '部门表';

-- 员工表
CREATE TABLE IF NOT EXISTS hr_employee (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '员工ID',
    employee_no       VARCHAR(20)  NOT NULL COMMENT '工号',
    name              VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender            VARCHAR(4)   DEFAULT NULL COMMENT '性别',
    birth_date        DATE         DEFAULT NULL COMMENT '出生日期',
    phone             VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email             VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    id_card           VARCHAR(20)  DEFAULT NULL COMMENT '身份证号',
    address           VARCHAR(255) DEFAULT NULL COMMENT '住址',
    education         VARCHAR(20)  DEFAULT NULL COMMENT '学历',
    department_id     BIGINT       DEFAULT NULL COMMENT '所属部门ID',
    position          VARCHAR(50)  DEFAULT NULL COMMENT '职位',
    hire_date         DATE         DEFAULT NULL COMMENT '入职日期',
    status            VARCHAR(10)  DEFAULT '在职' COMMENT '状态：在职/试用/离职',
    base_salary       DECIMAL(10,2) DEFAULT NULL COMMENT '基本工资',
    post_salary       DECIMAL(10,2) DEFAULT NULL COMMENT '岗位工资',
    performance_bonus DECIMAL(10,2) DEFAULT NULL COMMENT '绩效奖金',
    allowance         DECIMAL(10,2) DEFAULT NULL COMMENT '补贴',
    emergency_contact VARCHAR(50)  DEFAULT NULL COMMENT '紧急联系人',
    emergency_phone   VARCHAR(20)  DEFAULT NULL COMMENT '紧急联系电话',
    remark            VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_no (employee_no)
) COMMENT '员工表';

-- 考勤表
CREATE TABLE IF NOT EXISTS hr_attendance (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '考勤ID',
    employee_id BIGINT      NOT NULL COMMENT '员工ID',
    date        DATE        NOT NULL COMMENT '日期',
    check_in    VARCHAR(8)  DEFAULT NULL COMMENT '上班打卡时间',
    check_out   VARCHAR(8)  DEFAULT NULL COMMENT '下班打卡时间',
    work_hours  DECIMAL(4,1) DEFAULT NULL COMMENT '工作时长（小时）',
    status      VARCHAR(10) NOT NULL DEFAULT '正常' COMMENT '状态：正常/迟到/早退/缺勤/请假',
    remark      VARCHAR(100) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_emp_date (employee_id, date)
) COMMENT '考勤表';

-- 薪资表
CREATE TABLE IF NOT EXISTS hr_salary (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '薪资ID',
    employee_id       BIGINT       NOT NULL COMMENT '员工ID',
    month             VARCHAR(7)   NOT NULL COMMENT '薪资月份 yyyy-MM',
    base_salary       DECIMAL(10,2) DEFAULT NULL COMMENT '基本工资',
    post_salary       DECIMAL(10,2) DEFAULT NULL COMMENT '岗位工资',
    performance_bonus DECIMAL(10,2) DEFAULT NULL COMMENT '绩效奖金',
    overtime_pay      DECIMAL(10,2) DEFAULT NULL COMMENT '加班费',
    allowance         DECIMAL(10,2) DEFAULT NULL COMMENT '补贴',
    social_security   DECIMAL(10,2) DEFAULT NULL COMMENT '社保扣款',
    tax               DECIMAL(10,2) DEFAULT NULL COMMENT '个人所得税',
    other_deduction   DECIMAL(10,2) DEFAULT NULL COMMENT '其他扣款',
    gross             DECIMAL(12,2) DEFAULT NULL COMMENT '应发工资',
    actual            DECIMAL(12,2) DEFAULT NULL COMMENT '实发工资',
    bonus             DECIMAL(10,2) DEFAULT 0 COMMENT '分红/奖金',
    late_deduction    DECIMAL(10,2) DEFAULT 0 COMMENT '迟到/缺勤扣款',
    status            VARCHAR(10)  NOT NULL DEFAULT '待发放' COMMENT '状态：待发放/已发放',
    issued_date       DATE         DEFAULT NULL COMMENT '发放日期',
    remark            VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_emp_month (employee_id, month)
) COMMENT '薪资表';

-- 已存在的表补充新列（重复执行会报错，continue-on-error 忽略）
ALTER TABLE hr_salary ADD COLUMN bonus DECIMAL(10,2) DEFAULT 0 COMMENT '分红/奖金';
ALTER TABLE hr_salary ADD COLUMN late_deduction DECIMAL(10,2) DEFAULT 0 COMMENT '迟到/缺勤扣款';

-- 招聘职位表
CREATE TABLE IF NOT EXISTS hr_recruitment (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '职位ID',
    position      VARCHAR(50)  NOT NULL COMMENT '招聘职位',
    department_id BIGINT       DEFAULT NULL COMMENT '所属部门ID',
    headcount     INT          NOT NULL DEFAULT 1 COMMENT '招聘人数',
    salary_min    INT          DEFAULT NULL COMMENT '薪资下限（K）',
    salary_max    INT          DEFAULT NULL COMMENT '薪资上限（K）',
    requirement   TEXT         COMMENT '任职要求',
    publish_date  DATE         DEFAULT NULL COMMENT '发布日期',
    status        VARCHAR(10)  NOT NULL DEFAULT '招聘中' COMMENT '状态：招聘中/已结束',
    PRIMARY KEY (id)
) COMMENT '招聘职位表';

-- 候选人表
CREATE TABLE IF NOT EXISTS hr_candidate (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '候选人ID',
    recruitment_id   BIGINT       NOT NULL COMMENT '应聘职位ID',
    name             VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender           VARCHAR(4)   DEFAULT NULL COMMENT '性别',
    phone            VARCHAR(20)  DEFAULT NULL COMMENT '电话',
    email            VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    education        VARCHAR(20)  DEFAULT NULL COMMENT '学历',
    experience_years INT          DEFAULT 0 COMMENT '工作经验（年）',
    resume_summary   TEXT         COMMENT '简历摘要',
    status           VARCHAR(10)  NOT NULL DEFAULT '待筛选' COMMENT '状态：待筛选/初筛通过/面试中/已录用/已淘汰',
    apply_date       DATE         DEFAULT NULL COMMENT '申请日期',
    interview_date   DATE         DEFAULT NULL COMMENT '面试日期',
    interviewer      VARCHAR(50)  DEFAULT NULL COMMENT '面试官',
    evaluation       VARCHAR(255) DEFAULT NULL COMMENT '面试评价',
    PRIMARY KEY (id),
    KEY idx_recruitment (recruitment_id)
) COMMENT '候选人表';

-- 培训计划表
CREATE TABLE IF NOT EXISTS hr_training (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '培训ID',
    title       VARCHAR(100)  NOT NULL COMMENT '培训主题',
    type        VARCHAR(10)   DEFAULT NULL COMMENT '类型：内训/外训/线上',
    lecturer    VARCHAR(50)   DEFAULT NULL COMMENT '讲师',
    start_date  DATE          DEFAULT NULL COMMENT '开始日期',
    end_date    DATE          DEFAULT NULL COMMENT '结束日期',
    location    VARCHAR(100)  DEFAULT NULL COMMENT '培训地点',
    content     TEXT          COMMENT '培训内容',
    cost        DECIMAL(10,2) DEFAULT 0 COMMENT '培训费用',
    status      VARCHAR(10)   NOT NULL DEFAULT '计划中' COMMENT '状态：计划中/进行中/已完成',
    PRIMARY KEY (id)
) COMMENT '培训计划表';

-- 培训记录表
CREATE TABLE IF NOT EXISTS hr_training_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    training_id BIGINT       NOT NULL COMMENT '培训ID',
    employee_id BIGINT       NOT NULL COMMENT '员工ID',
    attendance  VARCHAR(10)  DEFAULT '出勤' COMMENT '出勤情况：出勤/请假/缺勤',
    score       INT          DEFAULT NULL COMMENT '考核成绩',
    feedback    VARCHAR(255) DEFAULT NULL COMMENT '学员反馈',
    PRIMARY KEY (id),
    KEY idx_training (training_id)
) COMMENT '培训记录表';

-- 请假表
CREATE TABLE IF NOT EXISTS hr_leave (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '请假ID',
    employee_id  BIGINT       NOT NULL COMMENT '员工ID',
    type         VARCHAR(10)  NOT NULL COMMENT '请假类型：事假/病假/年假/婚假/产假/调休',
    start_date   DATE         NOT NULL COMMENT '开始日期',
    end_date     DATE         NOT NULL COMMENT '结束日期',
    days         INT          NOT NULL DEFAULT 1 COMMENT '请假天数',
    reason       VARCHAR(255) DEFAULT NULL COMMENT '请假原因',
    status       VARCHAR(10)  NOT NULL DEFAULT '待审批' COMMENT '状态：待审批/已通过/已拒绝/已取消',
    approver     VARCHAR(50)  DEFAULT NULL COMMENT '审批人',
    apply_time   DATETIME     DEFAULT NULL COMMENT '申请时间',
    approve_time DATETIME     DEFAULT NULL COMMENT '审批时间',
    note         VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
    PRIMARY KEY (id),
    KEY idx_emp (employee_id)
) COMMENT '请假表';

CREATE TABLE IF NOT EXISTS hr_performance (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '考核ID',
    employee_id    BIGINT       NOT NULL COMMENT '员工ID',
    period         VARCHAR(20)  NOT NULL COMMENT '考核周期',
    kpi_score      INT          DEFAULT 0 COMMENT 'KPI得分',
    attitude_score INT          DEFAULT 0 COMMENT '工作态度得分',
    team_score     INT          DEFAULT 0 COMMENT '团队协作得分',
    total_score    DECIMAL(5,1) DEFAULT 0 COMMENT '总分',
    grade          VARCHAR(5)   DEFAULT NULL COMMENT '评级S/A/B/C/D',
    bonus          DECIMAL(10,2) DEFAULT 0 COMMENT '绩效奖金',
    comment        VARCHAR(500) DEFAULT NULL COMMENT '评语',
    evaluator      VARCHAR(50)  DEFAULT NULL COMMENT '考核人',
    evaluate_date  DATE         DEFAULT NULL COMMENT '考核日期',
    PRIMARY KEY (id),
    KEY idx_perf_emp (employee_id),
    KEY idx_perf_period (period)
) COMMENT '绩效考核表';
