package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Attendance;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.mapper.AttendanceMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考勤管理服务
 */
@Service
public class AttendanceService extends ServiceImpl<AttendanceMapper, Attendance> {

    @Resource
    private DataDictService dataDictService;

    /**
     * 分页查询考勤记录
     */
    public PageResult<Attendance> pageList(long page, long size, LocalDate date, String status,
                                           String keyword, Long employeeId) {
        // 关键词匹配员工姓名/工号
        List<Employee> matched = dataDictService.searchEmployees(keyword);
        List<Long> empIds = matched.stream().map(Employee::getId).collect(Collectors.toList());
        if (StringUtils.hasText(keyword) && empIds.isEmpty()) {
            return new PageResult<>(java.util.Collections.emptyList(), 0, page, size);
        }

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<Attendance>()
                .eq(date != null, Attendance::getDate, date)
                .eq(StringUtils.hasText(status), Attendance::getStatus, status)
                .eq(employeeId != null, Attendance::getEmployeeId, employeeId)
                .in(!empIds.isEmpty(), Attendance::getEmployeeId, empIds)
                .orderByDesc(Attendance::getDate)
                .orderByAsc(Attendance::getEmployeeId);

        Page<Attendance> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 指定日期考勤汇总（不传日期默认今天）
     */
    public Map<String, Object> summary(LocalDate date) {
        LocalDate d = date == null ? LocalDate.now() : date;
        List<Attendance> list = list(new LambdaQueryWrapper<Attendance>().eq(Attendance::getDate, d));
        long total = list.size();
        long normal = count(list, "正常");
        long late = count(list, "迟到");
        long early = count(list, "早退");
        long absent = count(list, "缺勤");
        long leave = count(list, "请假");
        long present = normal + late + early;
        Map<String, Object> map = new HashMap<>();
        map.put("date", d.toString());
        map.put("total", total);
        map.put("present", present);
        map.put("rate", total == 0 ? 0 : Math.round(present * 10000.0 / total) / 100.0);
        map.put("normal", normal);
        map.put("late", late);
        map.put("early", early);
        map.put("absent", absent);
        map.put("leave", leave);
        return map;
    }

    /**
     * 指定月份考勤汇总（按月份 yyyy-MM 统计）
     */
    public Map<String, Object> monthlySummary(String month) {
        if (month == null || month.length() < 7) month = LocalDate.now().toString().substring(0, 7);
        List<Attendance> list = list(new LambdaQueryWrapper<Attendance>()
                .likeRight(Attendance::getDate, month + "-"));
        long total = list.size();
        long normal = count(list, "正常");
        long late = count(list, "迟到");
        long early = count(list, "早退");
        long absent = count(list, "缺勤");
        long leave = count(list, "请假");
        Map<String, Object> map = new HashMap<>();
        map.put("month", month);
        map.put("total", total);
        map.put("normal", normal);
        map.put("late", late);
        map.put("early", early);
        map.put("absent", absent);
        map.put("leave", leave);
        return map;
    }

    private long count(List<Attendance> list, String status) {
        return list.stream().filter(a -> status.equals(a.getStatus())).count();
    }

    private void fillDisplay(List<Attendance> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Employee> empMap = dataDictService.employeeMap();
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(a -> {
            Employee e = empMap.get(a.getEmployeeId());
            if (e != null) {
                a.setEmployeeName(e.getName());
                a.setEmployeeNo(e.getEmployeeNo());
                Department d = deptMap.get(e.getDepartmentId());
                a.setDepartmentName(d == null ? "" : d.getName());
            }
        });
    }

    @Override
    public boolean save(Attendance attendance) {
        validate(attendance);
        calcWorkHours(attendance);
        return super.save(attendance);
    }

    @Override
    public boolean updateById(Attendance attendance) {
        validate(attendance);
        calcWorkHours(attendance);
        return super.updateById(attendance);
    }

    private void validate(Attendance attendance) {
        if (attendance.getEmployeeId() == null || attendance.getDate() == null) {
            throw new BusinessException("员工和日期不能为空");
        }
        if (attendance.getStatus() == null) attendance.setStatus("正常");
    }

    /** 根据上下班打卡时间自动计算工作时长 */
    private void calcWorkHours(Attendance attendance) {
        String in = attendance.getCheckIn();
        String out = attendance.getCheckOut();
        if (StringUtils.hasText(in) && StringUtils.hasText(out)) {
            try {
                String[] a = in.split(":");
                String[] b = out.split(":");
                int mins = (Integer.parseInt(b[0]) * 60 + Integer.parseInt(b[1]))
                        - (Integer.parseInt(a[0]) * 60 + Integer.parseInt(a[1]));
                if (mins < 0) mins += 24 * 60;
                attendance.setWorkHours(BigDecimal.valueOf(Math.round(mins / 60.0 * 10) / 10.0));
            } catch (Exception ignored) {
                attendance.setWorkHours(null);
            }
        } else {
            attendance.setWorkHours(null);
        }
    }
}
