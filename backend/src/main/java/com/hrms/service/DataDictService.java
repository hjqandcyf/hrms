package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.mapper.DepartmentMapper;
import com.hrms.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 数据字典服务：提供员工/部门信息的批量查询与缓存，
 * 供各业务模块列表展示时填充名称字段使用。
 */
@Service
public class DataDictService {

    @Resource
    private EmployeeMapper employeeMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    /** 员工ID -> 员工 */
    public Map<Long, Employee> employeeMap() {
        return employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    /** 部门ID -> 部门 */
    public Map<Long, Department> departmentMap() {
        return departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
    }

    public String employeeName(Long id) {
        if (id == null) return "";
        Employee e = employeeMapper.selectById(id);
        return e == null ? "" : e.getName();
    }

    public String departmentName(Long id) {
        if (id == null) return "";
        Department d = departmentMapper.selectById(id);
        return d == null ? "" : d.getName();
    }

    /** 按关键词匹配员工（用于列表筛选） */
    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return employeeMapper.selectList(null);
        }
        String k = keyword.trim();
        return employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                .like(Employee::getName, k)
                .or().like(Employee::getEmployeeNo, k)
                .or().like(Employee::getPhone, k));
    }
}
