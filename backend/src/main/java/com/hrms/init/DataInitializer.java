package com.hrms.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hrms.common.PasswordUtil;
import com.hrms.common.SalaryCalculator;
import com.hrms.entity.*;
import com.hrms.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据初始化器
 * 首次启动时自动生成演示数据（确定性随机，保证每次初始化结果一致）。
 * 若 sys_user 表已有数据则跳过。
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Resource
    private UserMapper userMapper;
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private AttendanceMapper attendanceMapper;
    @Resource
    private SalaryMapper salaryMapper;
    @Resource
    private RecruitmentMapper recruitmentMapper;
    @Resource
    private CandidateMapper candidateMapper;
    @Resource
    private TrainingMapper trainingMapper;
    @Resource
    private TrainingRecordMapper trainingRecordMapper;
    @Resource
    private LeaveMapper leaveMapper;

    private static final Random RAND = new Random(20260916L);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] NAMES = {
            "张伟", "王芳", "李娜", "刘洋", "陈静", "杨磊", "赵敏", "黄强", "周杰", "吴婷",
            "徐明", "孙丽", "马超", "朱琳", "胡军", "郭雪", "何平", "高翔", "林倩", "罗浩",
            "郑爽", "梁晨", "谢涛", "宋佳", "唐明", "许静", "韩磊", "冯雪", "邓超", "曹阳",
            "彭雪", "曾伟", "萧静", "田甜", "董强", "袁媛", "潘磊", "蒋莉"
    };
    private static final String[] EDU = {"大专", "本科", "本科", "本科", "硕士", "硕士", "博士"};
    private static final String[] CITIES = {"长沙", "株洲", "湘潭", "衡阳", "岳阳", "常德", "益阳", "郴州", "永州", "怀化"};
    private static final String[] DISTRICTS = {"岳麓区", "芙蓉区", "天心区", "雨花区", "开福区"};
    private static final String[] ROADS = {"人民路", "解放路", "五一大道", "芙蓉路", "韶山路"};

    /** 部门树：部门名 -> 子部门（人数 + 职位） */
    private static final Map<String, List<Object[]>> DEPT_TREE = new LinkedHashMap<>();
    static {
        DEPT_TREE.put("技术中心", Arrays.asList(
                new Object[]{"前端研发组", 5, new String[]{"前端开发工程师", "前端开发工程师", "高级前端工程师", "前端开发工程师", "前端组长"}},
                new Object[]{"后端研发组", 7, new String[]{"Java开发工程师", "Java开发工程师", "高级后端工程师", "Java开发工程师", "后端架构师", "后端组长", "运维工程师"}},
                new Object[]{"测试组", 3, new String[]{"测试工程师", "测试工程师", "测试主管"}}
        ));
        DEPT_TREE.put("产品设计中心", Arrays.asList(
                new Object[]{"产品组", 4, new String[]{"产品经理", "高级产品经理", "产品经理", "产品总监"}},
                new Object[]{"设计组", 3, new String[]{"UI设计师", "UI设计师", "视觉设计师"}}
        ));
        DEPT_TREE.put("市场运营中心", Arrays.asList(
                new Object[]{"市场组", 3, new String[]{"市场专员", "市场专员", "市场主管"}},
                new Object[]{"运营组", 4, new String[]{"运营专员", "新媒体运营", "运营专员", "运营主管"}}
        ));
        DEPT_TREE.put("职能中心", Arrays.asList(
                new Object[]{"人力资源部", 3, new String[]{"HR专员", "HRBP", "人事主管"}},
                new Object[]{"财务部", 3, new String[]{"会计", "会计", "财务主管"}},
                new Object[]{"行政部", 3, new String[]{"行政专员", "行政专员", "行政主管"}}
        ));
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            log.info("检测到已有数据，跳过演示数据初始化");
            return;
        }
        seedUsers();
        seedDepartmentsAndEmployees();
        seedAttendance();
        seedSalaries();
        seedRecruitments();
        seedTrainings();
        seedLeaves();
        log.info("============================================");
        log.info("演示数据初始化完成：");
        log.info("  账号：admin / 123456（管理员）");
        log.info("  账号：hr / 123456（人事专员）");
        log.info("============================================");
    }

    // ---------- 工具 ----------
    private static String pick(String[] arr) { return arr[RAND.nextInt(arr.length)]; }
    private static int between(int min, int max) { return min + RAND.nextInt(max - min + 1); }
    private static String randPhone() {
        return "1" + pick(new String[]{"3", "5", "7", "8", "9"})
                + String.format("%08d", between(0, 99999999));
    }
    private static LocalDate date(int y, int m, int d) { return LocalDate.of(y, m, d); }
    private static String fmt(LocalDate d) { return d.format(DATE_FMT); }
    private static BigDecimal bd(double v) { return BigDecimal.valueOf(v); }

    // ---------- 系统用户 ----------
    private void seedUsers() {
        User u1 = new User();
        u1.setUsername("admin");
        u1.setPassword(PasswordUtil.hash("123456"));
        u1.setName("系统管理员");
        u1.setRole("admin");
        u1.setCreatedAt(LocalDateTime.now());
        userMapper.insert(u1);

        User u2 = new User();
        u2.setUsername("hr");
        u2.setPassword(PasswordUtil.hash("123456"));
        u2.setName("人力资源专员");
        u2.setRole("admin");
        u2.setCreatedAt(LocalDateTime.now());
        userMapper.insert(u2);
    }

    // ---------- 部门与员工 ----------
    private void seedDepartmentsAndEmployees() {
        Map<String, Long> deptIdByName = new HashMap<>();
        Map<String, Long> topIdByName = new HashMap<>();

        for (Map.Entry<String, List<Object[]>> entry : DEPT_TREE.entrySet()) {
            Department top = new Department();
            top.setName(entry.getKey());
            top.setParentId(0L);
            top.setDescription("负责公司" + entry.getKey() + "相关业务的统筹与管理。");
            top.setCreatedAt(date(2020, 3, 1));
            departmentMapper.insert(top);
            topIdByName.put(entry.getKey(), top.getId());

            for (Object[] child : entry.getValue()) {
                Department c = new Department();
                c.setName((String) child[0]);
                c.setParentId(top.getId());
                c.setDescription(entry.getKey() + "下属的" + child[0] + "，负责具体执行与日常运作。");
                c.setCreatedAt(date(2020, 3, 1));
                departmentMapper.insert(c);
                deptIdByName.put((String) child[0], c.getId());
            }
        }

        // 生成员工
        int nameIdx = 0;
        for (Map.Entry<String, List<Object[]>> entry : DEPT_TREE.entrySet()) {
            for (Object[] child : entry.getValue()) {
                int members = (Integer) child[1];
                String[] positions = (String[]) child[2];
                Long deptId = deptIdByName.get((String) child[0]);
                Long firstEmpId = null;
                for (int i = 0; i < members; i++) {
                    Employee e = new Employee();
                    e.setEmployeeNo("E" + (1001 + nameIdx));
                    e.setName(NAMES[nameIdx % NAMES.length]);
                    e.setGender(RAND.nextBoolean() ? "男" : "女");
                    e.setBirthDate(date(between(1987, 2002), between(1, 12), between(1, 28)));
                    e.setPhone(randPhone());
                    e.setEmail("hr" + (nameIdx + 1) + "@example.com");
                    e.setIdCard("430" + String.format("%012d", between(0, 999999999)));
                    e.setAddress(pick(CITIES) + "市" + pick(DISTRICTS) + pick(ROADS) + between(1, 200) + "号");
                    e.setEducation(pick(EDU));
                    e.setDepartmentId(deptId);
                    e.setPosition(positions[i % positions.length]);
                    e.setHireDate(date(between(2020, 2026), between(1, 12), between(1, 28)));
                    double r = RAND.nextDouble();
                    e.setStatus(r < 0.08 ? "试用" : (r < 0.13 ? "离职" : "在职"));
                    e.setBaseSalary(bd(between(45, 125) * 100));
                    e.setPostSalary(bd(between(20, 60) * 100));
                    e.setPerformanceBonus(bd(between(8, 40) * 100));
                    e.setAllowance(bd(between(3, 8) * 100));
                    e.setEmergencyContact(NAMES[(nameIdx + 7) % NAMES.length]);
                    e.setEmergencyPhone(randPhone());
                    e.setRemark("");
                    employeeMapper.insert(e);
                    if (firstEmpId == null) firstEmpId = e.getId();
                    nameIdx++;
                }
                // 设置部门负责人
                Department dept = departmentMapper.selectById(deptId);
                dept.setManagerId(firstEmpId);
                departmentMapper.updateById(dept);
                Department top = departmentMapper.selectById(dept.getParentId());
                if (top != null && top.getManagerId() == null) {
                    top.setManagerId(firstEmpId);
                    departmentMapper.updateById(top);
                }
            }
        }
    }

    // ---------- 考勤（近30个自然日的工作日） ----------
    private void seedAttendance() {
        List<Employee> employees = employeeMapper.selectList(null);
        LocalDate today = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int dow = d.getDayOfWeek().getValue();
            if (dow == 6 || dow == 7) continue;
            for (Employee e : employees) {
                if ("离职".equals(e.getStatus())) continue;
                double r = RAND.nextDouble();
                Attendance a = new Attendance();
                a.setEmployeeId(e.getId());
                a.setDate(d);
                String in = null, out = null;
                if (r < 0.03) {
                    a.setStatus("缺勤");
                } else if (r < 0.07) {
                    a.setStatus("请假");
                    a.setRemark("事假");
                } else if (r < 0.11) {
                    a.setStatus("迟到");
                    in = String.format("09:0%d", between(1, 9));
                    out = String.format("%02d:%02d", between(17, 19), between(0, 59));
                } else if (r < 0.15) {
                    a.setStatus("早退");
                    in = String.format("08:%02d", between(20, 55));
                    out = String.format("%02d:%02d", between(16, 17), between(0, 40));
                } else {
                    a.setStatus("正常");
                    in = String.format("08:%02d", between(20, 55));
                    out = String.format("%02d:%02d", between(17, 19), between(0, 59));
                }
                if (in != null && out != null) {
                    a.setCheckIn(in);
                    a.setCheckOut(out);
                    a.setWorkHours(calcHours(in, out));
                }
                attendanceMapper.insert(a);
            }
        }
    }

    private BigDecimal calcHours(String in, String out) {
        try {
            String[] a = in.split(":");
            String[] b = out.split(":");
            int mins = (Integer.parseInt(b[0]) * 60 + Integer.parseInt(b[1]))
                    - (Integer.parseInt(a[0]) * 60 + Integer.parseInt(a[1]));
            if (mins < 0) mins += 1440;
            return BigDecimal.valueOf(Math.round(mins / 60.0 * 10) / 10.0);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- 薪资（最近三个月） ----------
    private void seedSalaries() {
        LocalDate now = LocalDate.now();
        for (int offset = 1; offset <= 3; offset++) {
            LocalDate m = now.minusMonths(offset);
            String month = m.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            LocalDate issued = m.plusMonths(1).withDayOfMonth(15);
            for (Employee e : employeeMapper.selectList(null)) {
                if ("离职".equals(e.getStatus())) continue;
                BigDecimal perf = e.getPerformanceBonus().multiply(bd(0.9 + RAND.nextDouble() * 0.3))
                        .setScale(2, BigDecimal.ROUND_HALF_UP);
                BigDecimal overtime = RAND.nextDouble() < 0.4 ? bd(between(0, 15) * 100) : BigDecimal.ZERO;
                BigDecimal bonus = RAND.nextDouble() < 0.15 ? bd(between(2, 20) * 100) : BigDecimal.ZERO;
                BigDecimal other = RAND.nextDouble() < 0.15 ? bd(between(0, 3) * 100) : BigDecimal.ZERO;
                BigDecimal lateDed = RAND.nextDouble() < 0.12 ? bd(between(1, 5) * 50) : BigDecimal.ZERO;
                SalaryCalculator.Result r = SalaryCalculator.compute(
                        e.getBaseSalary(), e.getPostSalary(), perf, overtime, e.getAllowance(),
                        bonus, other, lateDed);
                Salary s = new Salary();
                s.setEmployeeId(e.getId());
                s.setMonth(month);
                s.setBaseSalary(e.getBaseSalary());
                s.setPostSalary(e.getPostSalary());
                s.setPerformanceBonus(perf);
                s.setOvertimePay(overtime);
                s.setAllowance(e.getAllowance());
                s.setBonus(bonus);
                s.setOtherDeduction(other);
                s.setLateDeduction(lateDed);
                s.setSocialSecurity(r.socialSecurity);
                s.setTax(r.tax);
                s.setGross(r.gross);
                s.setActual(r.actual);
                s.setStatus("已发放");
                s.setIssuedDate(issued);
                s.setRemark("");
                salaryMapper.insert(s);
            }
        }
    }

    // ---------- 招聘职位与候选人 ----------
    private void seedRecruitments() {
        Map<String, Long> deptIdByName = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getName, Department::getId));
        List<Object[]> recDefs = Arrays.asList(
                new Object[]{"Java后端开发工程师", "后端研发组", 3, 15, 25, "3年以上Java开发经验，熟悉Spring Boot、MySQL、Redis，有微服务经验者优先。", "2026-08-20", "招聘中"},
                new Object[]{"前端开发工程师", "前端研发组", 2, 12, 20, "2年以上前端开发经验，熟练掌握Vue/React，了解工程化与性能优化。", "2026-08-25", "招聘中"},
                new Object[]{"产品经理", "产品组", 1, 18, 28, "5年以上B端产品经验，具备良好的需求分析与项目管理能力。", "2026-09-01", "招聘中"},
                new Object[]{"UI设计师", "设计组", 1, 10, 16, "3年以上UI设计经验，精通Figma/Sketch，有完整设计系统落地经验。", "2026-07-10", "已结束"},
                new Object[]{"新媒体运营专员", "运营组", 2, 8, 12, "1年以上新媒体运营经验，熟悉短视频平台玩法，具备文案与数据分析能力。", "2026-09-05", "招聘中"}
        );
        String[] candNames = {"周子涵", "吴俊杰", "郑雨桐", "林思远", "陈嘉欣", "黄子轩", "刘诗涵", "杨博文",
                "王思琪", "李俊熙", "张若曦", "赵天宇", "孙婉婷", "高梓航", "徐梦洁", "何宇鹏", "谢欣然", "罗一鸣"};
        String[] candStatus = {"待筛选", "初筛通过", "面试中", "已录用", "已淘汰"};
        int idx = 0;
        for (Object[] def : recDefs) {
            Recruitment rec = new Recruitment();
            rec.setPosition((String) def[0]);
            rec.setDepartmentId(deptIdByName.get(def[1]));
            rec.setHeadcount((Integer) def[2]);
            rec.setSalaryMin((Integer) def[3]);
            rec.setSalaryMax((Integer) def[4]);
            rec.setRequirement((String) def[5]);
            rec.setPublishDate(LocalDate.parse((String) def[6]));
            rec.setStatus((String) def[7]);
            recruitmentMapper.insert(rec);

            int n = between(2, 4);
            for (int i = 0; i < n; i++) {
                Candidate c = new Candidate();
                c.setRecruitmentId(rec.getId());
                c.setName(candNames[(idx * 3 + i) % candNames.length]);
                c.setGender(RAND.nextBoolean() ? "男" : "女");
                c.setPhone(randPhone());
                c.setEmail("cand" + c.getName() + "@example.com");
                c.setEducation(pick(new String[]{"大专", "本科", "硕士"}));
                int exp = between(0, 8);
                c.setExperienceYears(exp);
                c.setResumeSummary(exp + "年相关工作经验，熟悉" + pick(new String[]{"Spring Boot", "Vue", "产品设计", "Figma", "短视频运营"}) + "等技术栈，沟通能力良好。");
                String st = "已结束".equals(rec.getStatus())
                        ? (RAND.nextBoolean() ? "已录用" : "已淘汰")
                        : pick(candStatus);
                c.setStatus(st);
                c.setApplyDate(LocalDate.now().minusDays(between(2, 16)));
                if ("面试中".equals(st) || "已录用".equals(st)) {
                    c.setInterviewDate(LocalDate.now().minusDays(between(0, 6)));
                    c.setInterviewer(pick(new String[]{"张伟", "王芳", "刘洋"}));
                    c.setEvaluation("已录用".equals(st) ? "专业能力扎实，逻辑清晰，符合岗位要求。" : "");
                }
                candidateMapper.insert(c);
            }
            idx++;
        }
    }

    // ---------- 培训与参训记录 ----------
    private void seedTrainings() {
        List<Object[]> defs = Arrays.asList(
                new Object[]{"新员工入职培训", "内训", "张雪", "2026-08-05", "2026-08-06", "公司3楼培训室", "公司文化、规章制度、办公系统使用、职业素养入门。", 0, "已完成"},
                new Object[]{"网络安全与信息安全意识", "线上", "外部专家", "2026-08-12", "2026-08-12", "线上直播", "钓鱼邮件识别、密码安全、数据泄露防范等安全意识培训。", 2000, "已完成"},
                new Object[]{"中高层管理能力提升训练营", "外训", "外部讲师团", "2026-09-01", "2026-09-20", "长沙市会议中心", "团队管理、目标管理、跨部门协作、教练式辅导。", 48000, "进行中"},
                new Object[]{"前端技术分享会", "内训", "李娜", "2026-09-22", "2026-09-22", "公司3楼培训室", "前端工程化实践、微前端架构、性能优化案例分享。", 0, "计划中"},
                new Object[]{"消防安全与应急演练", "内训", "消防支队教员", "2026-09-28", "2026-09-28", "公司园区", "消防知识讲解与灭火器使用实操演练。", 500, "计划中"},
                new Object[]{"商务礼仪与职业形象", "内训", "陈静", "2026-07-18", "2026-07-18", "公司3楼培训室", "职场着装、商务接待、会务礼仪规范。", 0, "已完成"}
        );
        String[] feedbacks = {"内容实用，收获很大", "讲师讲解清晰", "希望增加实操环节", "整体不错", "时间安排合理"};
        List<Employee> employees = employeeMapper.selectList(null);
        for (Object[] def : defs) {
            Training t = new Training();
            t.setTitle((String) def[0]);
            t.setType((String) def[1]);
            t.setLecturer((String) def[2]);
            t.setStartDate(LocalDate.parse((String) def[3]));
            t.setEndDate(LocalDate.parse((String) def[4]));
            t.setLocation((String) def[5]);
            t.setContent((String) def[6]);
            t.setCost(bd((Integer) def[7]));
            t.setStatus((String) def[8]);
            trainingMapper.insert(t);

            if ("已完成".equals(t.getStatus())) {
                List<Employee> active = employees.stream().filter(e -> !"离职".equals(e.getStatus()))
                        .collect(Collectors.toList());
                Collections.shuffle(active, RAND);
                int n = Math.min(between(6, 12), active.size());
                for (int i = 0; i < n; i++) {
                    TrainingRecord r = new TrainingRecord();
                    r.setTrainingId(t.getId());
                    r.setEmployeeId(active.get(i).getId());
                    double rr = RAND.nextDouble();
                    if (rr < 0.85) {
                        r.setAttendance("出勤");
                        r.setScore(between(70, 98));
                        r.setFeedback(pick(feedbacks));
                    } else if (rr < 0.93) {
                        r.setAttendance("请假");
                    } else {
                        r.setAttendance("缺勤");
                    }
                    trainingRecordMapper.insert(r);
                }
            }
        }
    }

    // ---------- 请假记录 ----------
    private void seedLeaves() {
        List<Employee> active = employeeMapper.selectList(null).stream()
                .filter(e -> !"离职".equals(e.getStatus()))
                .collect(Collectors.toList());
        String[] types = {"事假", "病假", "年假", "婚假", "产假", "调休"};
        String[] reasons = {"家里有事需要处理", "身体不适，需要休息", "个人年假安排", "回老家探亲", "孩子生病需要照顾", "办理个人证件"};
        String[] statuses = {"已通过", "已通过", "已通过", "待审批", "已拒绝"};
        for (int i = 0; i < 14; i++) {
            Employee e = active.get(RAND.nextInt(active.size()));
            Leave l = new Leave();
            l.setEmployeeId(e.getId());
            l.setType(types[RAND.nextInt(types.length)]);
            l.setStartDate(LocalDate.now().minusDays(between(2, 16)));
            l.setEndDate(l.getStartDate().plusDays(between(0, 2)));
            l.setDays((int) (l.getEndDate().toEpochDay() - l.getStartDate().toEpochDay()) + 1);
            l.setReason(reasons[RAND.nextInt(reasons.length)]);
            String st = statuses[i % statuses.length];
            l.setStatus(st);
            l.setApplyTime(LocalDateTime.now().minusDays(between(1, 5)));
            if (!"待审批".equals(st)) {
                l.setApprover(pick(new String[]{"张伟", "王芳", "刘洋"}));
                l.setApproveTime(l.getApplyTime().plusHours(between(1, 20)));
            }
            leaveMapper.insert(l);
        }
    }
}
