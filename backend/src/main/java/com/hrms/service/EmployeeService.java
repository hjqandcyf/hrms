package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.mapper.DepartmentMapper;
import com.hrms.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 员工管理服务
 */
@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    @Resource
    private DataDictService dataDictService;

    @Resource
    private DepartmentMapper departmentMapper;

    /**
     * 分页查询员工；选择一级部门时连同其所有子部门的员工一起查出
     */
    public PageResult<Employee> pageList(long page, long size, String keyword, Long departmentId,
                                         String status, String education) {
        List<Long> deptIds = null;
        if (departmentId != null) {
            deptIds = new ArrayList<>();
            collectDeptAndChildren(departmentId, deptIds);
        }
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<Employee>()
                .in(deptIds != null, Employee::getDepartmentId, deptIds)
                .eq(StringUtils.hasText(status), Employee::getStatus, status)
                .eq(StringUtils.hasText(education), Employee::getEducation, education)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Employee::getName, keyword)
                        .or().like(Employee::getEmployeeNo, keyword)
                        .or().like(Employee::getPhone, keyword))
                .orderByDesc(Employee::getId);

        Page<Employee> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /** 递归收集部门及其所有下级部门ID */
    private void collectDeptAndChildren(Long deptId, List<Long> ids) {
        ids.add(deptId);
        List<Department> children = departmentMapper.selectList(
                new LambdaQueryWrapper<Department>().eq(Department::getParentId, deptId));
        for (Department child : children) {
            collectDeptAndChildren(child.getId(), ids);
        }
    }

    /** 获取全部员工（供下拉选择等使用） */
    public List<Employee> listAll() {
        List<Employee> list = list(new LambdaQueryWrapper<Employee>().orderByDesc(Employee::getId));
        fillDisplay(list);
        return list;
    }

    /** 填充展示字段（部门名称） */
    private void fillDisplay(List<Employee> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(e -> {
            Department d = deptMap.get(e.getDepartmentId());
            e.setDepartmentName(d == null ? "" : d.getName());
        });
    }

    @Override
    public boolean save(Employee employee) {
        validate(employee);
        if (employee.getEmployeeNo() == null || employee.getEmployeeNo().trim().isEmpty()) {
            throw new BusinessException("工号不能为空");
        }
        Long exist = lambdaQuery().eq(Employee::getEmployeeNo, employee.getEmployeeNo()).count();
        if (exist > 0) {
            throw new BusinessException("工号已存在：" + employee.getEmployeeNo());
        }
        if (employee.getStatus() == null) employee.setStatus("在职");
        return super.save(employee);
    }

    @Override
    public boolean updateById(Employee employee) {
        validate(employee);
        return super.updateById(employee);
    }

    private void validate(Employee employee) {
        if (!StringUtils.hasText(employee.getName())) {
            throw new BusinessException("姓名不能为空");
        }
        if (employee.getDepartmentId() == null) {
            throw new BusinessException("请选择所属部门");
        }
        if (departmentMapper.selectById(employee.getDepartmentId()) == null) {
            throw new BusinessException("所选部门不存在");
        }
        if (employee.getHireDate() == null) {
            throw new BusinessException("入职日期不能为空");
        }
    }

    @Override
    public boolean removeById(Serializable id) {
        Employee employee = getById((Long) id);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        // 业务规则：部门负责人不允许直接删除
        Long managerCount = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>().eq(Department::getManagerId, id));
        if (managerCount > 0) {
            throw new BusinessException("该员工是部门负责人，请先调整部门负责人后再删除");
        }
        return super.removeById(id);
    }
}
