package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.Performance;
import com.hrms.mapper.PerformanceMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PerformanceService extends ServiceImpl<PerformanceMapper, Performance> {

    @Resource
    private DataDictService dataDictService;

    public PageResult<Performance> pageList(long page, long size, String period, String grade, String keyword) {
        List<Employee> matched = dataDictService.searchEmployees(keyword);
        List<Long> empIds = matched.stream().map(Employee::getId).collect(Collectors.toList());
        if (StringUtils.hasText(keyword) && empIds.isEmpty()) {
            return new PageResult<>(java.util.Collections.emptyList(), 0, page, size);
        }
        LambdaQueryWrapper<Performance> wrapper = new LambdaQueryWrapper<Performance>()
                .eq(StringUtils.hasText(period), Performance::getPeriod, period)
                .eq(StringUtils.hasText(grade), Performance::getGrade, grade)
                .in(!empIds.isEmpty(), Performance::getEmployeeId, empIds)
                .orderByDesc(Performance::getEvaluateDate)
                .orderByDesc(Performance::getTotalScore);
        Page<Performance> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public boolean save(Performance p) {
        recalc(p);
        return super.save(p);
    }

    @Override
    public boolean updateById(Performance p) {
        recalc(p);
        return super.updateById(p);
    }

    /** 自动计算总分、评级、奖金 */
    private void recalc(Performance p) {
        int kpi = nvl(p.getKpiScore());
        int att = nvl(p.getAttitudeScore());
        int team = nvl(p.getTeamScore());
        BigDecimal total = BigDecimal.valueOf(kpi * 0.5 + att * 0.3 + team * 0.2)
                .setScale(1, RoundingMode.HALF_UP);
        p.setTotalScore(total);
        String grade = gradeOf(total.doubleValue());
        p.setGrade(grade);
        p.setBonus(bonusOf(grade));
        if (p.getEvaluateDate() == null) p.setEvaluateDate(LocalDate.now());
    }

    private int nvl(Integer v) { return v == null ? 0 : v; }

    private String gradeOf(double score) {
        if (score >= 90) return "S";
        if (score >= 80) return "A";
        if (score >= 70) return "B";
        if (score >= 60) return "C";
        return "D";
    }

    private BigDecimal bonusOf(String grade) {
        switch (grade) {
            case "S": return new BigDecimal("5000");
            case "A": return new BigDecimal("3000");
            case "B": return new BigDecimal("1500");
            case "C": return new BigDecimal("500");
            default:  return BigDecimal.ZERO;
        }
    }

    /** 评级分布（供数据统计页图表用） */
    public List<Map<String, Object>> gradeDistribution(String period) {
        LambdaQueryWrapper<Performance> w = new LambdaQueryWrapper<Performance>()
                .select(Performance::getGrade)
                .eq(StringUtils.hasText(period), Performance::getPeriod, period);
        Map<String, Long> cnt = list(w).stream()
                .collect(Collectors.groupingBy(Performance::getGrade, Collectors.counting()));
        String[] grades = {"S", "A", "B", "C", "D"};
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (String g : grades) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", g);
            m.put("value", cnt.getOrDefault(g, 0L));
            result.add(m);
        }
        return result;
    }

    private void fillDisplay(List<Performance> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Employee> empMap = dataDictService.employeeMap();
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(p -> {
            Employee e = empMap.get(p.getEmployeeId());
            if (e != null) {
                p.setEmployeeName(e.getName());
                p.setEmployeeNo(e.getEmployeeNo());
                Department d = deptMap.get(e.getDepartmentId());
                p.setDepartmentName(d == null ? "" : d.getName());
            }
        });
    }
}
