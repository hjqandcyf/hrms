package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hrms.entity.*;
import com.hrms.mapper.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘聚合服务：统计卡片、图表数据、最近动态
 */
@Service
public class DashboardService {

    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private AttendanceMapper attendanceMapper;
    @Resource
    private SalaryMapper salaryMapper;
    @Resource
    private RecruitmentMapper recruitmentMapper;
    @Resource
    private TrainingMapper trainingMapper;
    @Resource
    private LeaveMapper leaveMapper;

    /** 顶部统计卡片 */
    public Map<String, Object> stats() {
        Map<String, Object> map = new HashMap<>();
        List<Employee> employees = employeeMapper.selectList(null);
        long total = employees.size();
        long onJob = employees.stream().filter(e -> "在职".equals(e.getStatus())).count();
        long probation = employees.stream().filter(e -> "试用".equals(e.getStatus())).count();
        long resigned = employees.stream().filter(e -> "离职".equals(e.getStatus())).count();

        long deptTotal = departmentMapper.selectCount(null);

        // 今日出勤率
        LocalDate today = LocalDate.now();
        List<Attendance> todayList = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>().eq(Attendance::getDate, today));
        long present = todayList.stream().filter(a ->
                "正常".equals(a.getStatus()) || "迟到".equals(a.getStatus()) || "早退".equals(a.getStatus())).count();
        double todayRate = todayList.isEmpty() ? 0 : Math.round(present * 10000.0 / todayList.size()) / 100.0;

        long pendingLeaves = leaveMapper.selectCount(
                new LambdaQueryWrapper<Leave>().eq(Leave::getStatus, "待审批"));
        long openJobs = recruitmentMapper.selectCount(
                new LambdaQueryWrapper<Recruitment>().eq(Recruitment::getStatus, "招聘中"));

        // 最近月份实发工资总额
        Salary latest = salaryMapper.selectOne(new LambdaQueryWrapper<Salary>()
                .select(Salary::getMonth)
                .groupBy(Salary::getMonth)
                .orderByDesc(Salary::getMonth)
                .last("limit 1"));
        BigDecimal monthSalary = BigDecimal.ZERO;
        String salaryMonth = "";
        if (latest != null) {
            salaryMonth = latest.getMonth();
            List<Salary> list = salaryMapper.selectList(
                    new LambdaQueryWrapper<Salary>().eq(Salary::getMonth, salaryMonth));
            for (Salary s : list) {
                monthSalary = monthSalary.add(s.getActual() == null ? BigDecimal.ZERO : s.getActual());
            }
        }

        map.put("employeeTotal", total);
        map.put("onJob", onJob);
        map.put("probation", probation);
        map.put("resigned", resigned);
        map.put("deptTotal", deptTotal);
        map.put("todayRate", todayRate);
        map.put("pendingLeaves", pendingLeaves);
        map.put("openJobs", openJobs);
        map.put("salaryMonth", salaryMonth);
        map.put("monthSalary", monthSalary);
        return map;
    }

    /** 图表数据 */
    public Map<String, Object> charts() {
        Map<String, Object> map = new HashMap<>();
        map.put("deptDistribution", deptDistribution());
        map.put("educationDist", educationDist());
        map.put("attendanceTrend", attendanceTrend());
        map.put("salaryTrend", salaryTrend());
        return map;
    }

    /** 部门人数分布（叶子部门） */
    private List<Map<String, Object>> deptDistribution() {
        List<Department> depts = departmentMapper.selectList(null);
        List<Employee> emps = employeeMapper.selectList(null);
        Map<Long, Long> countMap = emps.stream()
                .filter(e -> e.getDepartmentId() != null)
                .collect(Collectors.groupingBy(Employee::getDepartmentId, Collectors.counting()));
        Set<Long> hasChildren = depts.stream().map(Department::getParentId).filter(p -> p != null && p != 0)
                .collect(Collectors.toSet());
        List<Map<String, Object>> result = new ArrayList<>();
        for (Department d : depts) {
            if (hasChildren.contains(d.getId())) continue; // 只统计叶子部门
            Map<String, Object> m = new HashMap<>();
            m.put("name", d.getName());
            m.put("value", countMap.getOrDefault(d.getId(), 0L));
            result.add(m);
        }
        result.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        return result;
    }

    /** 员工学历分布 */
    private List<Map<String, Object>> educationDist() {
        Map<String, Long> map = employeeMapper.selectList(null).stream()
                .filter(e -> e.getEducation() != null)
                .collect(Collectors.groupingBy(Employee::getEducation, Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        map.forEach((k, v) -> {
            Map<String, Object> m = new HashMap<>();
            m.put("name", k);
            m.put("value", v);
            result.add(m);
        });
        return result;
    }

    /** 近7个工作日考勤趋势 */
    private List<Map<String, Object>> attendanceTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        int added = 0;
        for (int i = 6; i >= 0 && added < 7; i--) {
            LocalDate d = today.minusDays(i);
            int dow = d.getDayOfWeek().getValue();
            if (dow == 6 || dow == 7) continue; // 跳过周末
            List<Attendance> list = attendanceMapper.selectList(
                    new LambdaQueryWrapper<Attendance>().eq(Attendance::getDate, d));
            long present = list.stream().filter(a ->
                    "正常".equals(a.getStatus()) || "迟到".equals(a.getStatus()) || "早退".equals(a.getStatus())).count();
            long late = list.stream().filter(a -> "迟到".equals(a.getStatus())).count();
            long absent = list.stream().filter(a -> "缺勤".equals(a.getStatus())).count();
            Map<String, Object> m = new HashMap<>();
            m.put("date", d.toString().substring(5));
            m.put("rate", list.isEmpty() ? 0 : Math.round(present * 10000.0 / list.size()) / 100.0);
            m.put("late", late);
            m.put("absent", absent);
            result.add(m);
            added++;
        }
        return result;
    }

    /** 薪资趋势（按月份） */
    private List<Map<String, Object>> salaryTrend() {
        List<Salary> list = salaryMapper.selectList(
                new LambdaQueryWrapper<Salary>().orderByAsc(Salary::getMonth));
        return list.stream()
                .collect(Collectors.groupingBy(Salary::getMonth, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    BigDecimal gross = BigDecimal.ZERO;
                    BigDecimal actual = BigDecimal.ZERO;
                    for (Salary s : e.getValue()) {
                        gross = gross.add(s.getGross() == null ? BigDecimal.ZERO : s.getGross());
                        actual = actual.add(s.getActual() == null ? BigDecimal.ZERO : s.getActual());
                    }
                    Map<String, Object> m = new HashMap<>();
                    m.put("month", e.getKey());
                    m.put("gross", gross);
                    m.put("actual", actual);
                    return m;
                })
                .collect(Collectors.toList());
    }

    /** 最近动态：最新请假、最近入职、近期培训 */
    public Map<String, Object> recent() {
        Map<String, Object> map = new HashMap<>();

        List<Leave> leaves = leaveMapper.selectList(
                new LambdaQueryWrapper<Leave>().orderByDesc(Leave::getApplyTime).last("limit 5"));
        Map<Long, String> empNames = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getName));
        leaves.forEach(l -> l.setEmployeeName(empNames.getOrDefault(l.getEmployeeId(), "")));

        List<Employee> hires = employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>().orderByDesc(Employee::getHireDate).last("limit 5"));

        List<Training> trainings = trainingMapper.selectList(
                new LambdaQueryWrapper<Training>()
                        .in(Training::getStatus, "计划中", "进行中")
                        .orderByAsc(Training::getStartDate)
                        .last("limit 5"));

        map.put("recentLeaves", leaves);
        map.put("recentHires", hires);
        map.put("upcomingTrainings", trainings);
        return map;
    }
}
