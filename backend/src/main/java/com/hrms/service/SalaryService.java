package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.common.SalaryCalculator;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.Salary;
import com.hrms.mapper.SalaryMapper;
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
 * 薪资管理服务
 */
@Service
public class SalaryService extends ServiceImpl<SalaryMapper, Salary> {

    @Resource
    private DataDictService dataDictService;

    @Resource
    private EmployeeService employeeService;

    /**
     * 分页查询薪资记录
     */
    public PageResult<Salary> pageList(long page, long size, String month, String status, String keyword) {
        List<Employee> matched = dataDictService.searchEmployees(keyword);
        List<Long> empIds = matched.stream().map(Employee::getId).collect(Collectors.toList());
        if (StringUtils.hasText(keyword) && empIds.isEmpty()) {
            return new PageResult<>(java.util.Collections.emptyList(), 0, page, size);
        }

        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<Salary>()
                .eq(StringUtils.hasText(month), Salary::getMonth, month)
                .eq(StringUtils.hasText(status), Salary::getStatus, status)
                .in(!empIds.isEmpty(), Salary::getEmployeeId, empIds)
                .orderByDesc(Salary::getMonth)
                .orderByAsc(Salary::getEmployeeId);

        Page<Salary> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 指定月份薪资汇总
     */
    public Map<String, Object> summary(String month) {
        String m = StringUtils.hasText(month) ? month : latestMonth();
        List<Salary> list = list(new LambdaQueryWrapper<Salary>().eq(Salary::getMonth, m));
        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal actual = BigDecimal.ZERO;
        long pending = 0;
        for (Salary s : list) {
            gross = gross.add(nvl(s.getGross()));
            actual = actual.add(nvl(s.getActual()));
            if ("待发放".equals(s.getStatus())) pending++;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("month", m);
        map.put("count", list.size());
        map.put("gross", gross);
        map.put("actual", actual);
        map.put("pending", pending);
        map.put("avgActual", list.isEmpty() ? BigDecimal.ZERO
                : actual.divide(BigDecimal.valueOf(list.size()), 2, BigDecimal.ROUND_HALF_UP));
        return map;
    }

    /**
     * 一键生成本月工资：为所有在职/试用员工生成薪资记录
     */
    public int generate(String month) {
        if (!StringUtils.hasText(month)) {
            throw new BusinessException("请选择要生成的薪资月份");
        }
        Long exist = lambdaQuery().eq(Salary::getMonth, month).count();
        if (exist > 0) {
            throw new BusinessException("该月份工资已生成，请勿重复操作");
        }
        List<Employee> employees = employeeService.list(
                new LambdaQueryWrapper<Employee>()
                        .in(Employee::getStatus, "在职", "试用"));
        int count = 0;
        for (Employee e : employees) {
            Salary s = buildFromEmployee(e, month);
            save(s);
            count++;
        }
        return count;
    }

    /** 由员工工资配置生成一条薪资记录 */
    private Salary buildFromEmployee(Employee e, String month) {
        Salary s = new Salary();
        s.setEmployeeId(e.getId());
        s.setMonth(month);
        s.setBaseSalary(e.getBaseSalary());
        s.setPostSalary(e.getPostSalary());
        s.setPerformanceBonus(e.getPerformanceBonus());
        s.setOvertimePay(BigDecimal.ZERO);
        s.setAllowance(e.getAllowance());
        s.setBonus(BigDecimal.ZERO);
        s.setOtherDeduction(BigDecimal.ZERO);
        s.setLateDeduction(BigDecimal.ZERO);
        s.setStatus("待发放");
        recalc(s);
        return s;
    }

    /** 根据工资构成重算应发/实发 */
    private void recalc(Salary s) {
        SalaryCalculator.Result r = SalaryCalculator.compute(
                s.getBaseSalary(), s.getPostSalary(), s.getPerformanceBonus(),
                s.getOvertimePay(), s.getAllowance(), s.getBonus(),
                s.getOtherDeduction(), s.getLateDeduction());
        s.setGross(r.gross);
        s.setSocialSecurity(r.socialSecurity);
        s.setTax(r.tax);
        s.setOtherDeduction(r.otherDeduction);
        s.setLateDeduction(r.lateDeduction);
        s.setActual(r.actual);
    }

    @Override
    public boolean updateById(Salary salary) {
        if (salary.getEmployeeId() == null || !StringUtils.hasText(salary.getMonth())) {
            throw new BusinessException("员工和月份不能为空");
        }
        recalc(salary);
        return super.updateById(salary);
    }

    /** 手动新增一条薪资记录 */
    public void saveSalary(Salary salary) {
        if (salary.getEmployeeId() == null || !StringUtils.hasText(salary.getMonth())) {
            throw new BusinessException("请选择员工和薪资月份");
        }
        long exist = lambdaQuery()
                .eq(Salary::getEmployeeId, salary.getEmployeeId())
                .eq(Salary::getMonth, salary.getMonth())
                .count();
        if (exist > 0) {
            throw new BusinessException("该员工该月份已有薪资记录，请直接编辑");
        }
        if (salary.getStatus() == null) salary.setStatus("待发放");
        recalc(salary);
        save(salary);
    }

    /** 发放工资：状态由待发放变为已发放 */
    public void pay(Long id) {
        Salary s = getById(id);
        if (s == null) throw new BusinessException("薪资记录不存在");
        s.setStatus("已发放");
        s.setIssuedDate(LocalDate.now());
        updateById(s);
    }

    /** 获取最近一个有数据的月份 */
    public String latestMonth() {
        List<Salary> list = list(new LambdaQueryWrapper<Salary>()
                .select(Salary::getMonth)
                .groupBy(Salary::getMonth)
                .orderByDesc(Salary::getMonth)
                .last("limit 1"));
        return list.isEmpty() ? "" : list.get(0).getMonth();
    }

    /** 近6个月薪资趋势（按月份聚合） */
    public List<Map<String, Object>> trend() {
        return listMaps(new QueryWrapper<Salary>()
                .select("month", "SUM(gross) AS gross", "SUM(actual) AS actual")
                .groupBy("month")
                .orderByAsc("month"))
                .stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("month", String.valueOf(row.get("month")));
                    m.put("gross", toDecimal(row.get("gross")));
                    m.put("actual", toDecimal(row.get("actual")));
                    return m;
                })
                .collect(Collectors.toList());
    }

    private BigDecimal toDecimal(Object o) {
        return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString());
    }

    private void fillDisplay(List<Salary> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Employee> empMap = dataDictService.employeeMap();
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(s -> {
            Employee e = empMap.get(s.getEmployeeId());
            if (e != null) {
                s.setEmployeeName(e.getName());
                s.setEmployeeNo(e.getEmployeeNo());
                Department d = deptMap.get(e.getDepartmentId());
                s.setDepartmentName(d == null ? "" : d.getName());
            }
        });
    }

    private BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
