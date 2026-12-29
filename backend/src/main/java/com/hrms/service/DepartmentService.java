package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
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
 * 部门管理服务
 */
@Service
public class DepartmentService extends ServiceImpl<DepartmentMapper, Department> {

    @Resource
    private DataDictService dataDictService;

    @Resource
    private EmployeeMapper employeeMapper;

    /**
     * 获取部门树（含负责人、人数、子部门）；上级部门人数 = 自身直接员工 + 所有下级部门人数之和
     */
    public List<Department> tree() {
        List<Department> all = list(new LambdaQueryWrapper<Department>().orderByAsc(Department::getId));
        if (all.isEmpty()) return all;

        // 各部门直接员工数与负责人姓名
        Map<Long, Long> countMap = employeeMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(Employee::getDepartmentId, Collectors.counting()));
        Map<Long, Employee> empMap = dataDictService.employeeMap();

        all.forEach(d -> {
            d.setMemberCount(countMap.getOrDefault(d.getId(), 0L));
            if (d.getManagerId() != null) {
                Employee m = empMap.get(d.getManagerId());
                d.setManagerName(m == null ? "" : m.getName());
            }
        });

        // 组装树
        Map<Long, List<Department>> byParent = all.stream()
                .collect(Collectors.groupingBy(Department::getParentId));
        List<Department> roots = new ArrayList<>();
        for (Department d : all) {
            d.setChildren(byParent.getOrDefault(d.getId(), new ArrayList<>()));
            if (d.getParentId() == null || d.getParentId() == 0) {
                roots.add(d);
            }
        }

        // 自底向上汇总人数：上级部门人数 = 自身直接员工 + 各子部门人数之和
        for (Department root : roots) {
            accumulateMembers(root);
        }
        return roots;
    }

    /** 递归汇总部门人数，返回该部门（含下级）总人数 */
    private long accumulateMembers(Department dept) {
        long self = dept.getMemberCount() == null ? 0L : dept.getMemberCount();
        long childSum = 0L;
        if (dept.getChildren() != null) {
            for (Department child : dept.getChildren()) {
                childSum += accumulateMembers(child);
            }
        }
        dept.setMemberCount(self + childSum);
        return dept.getMemberCount();
    }

    @Override
    public boolean save(Department department) {
        validate(department);
        if (department.getParentId() == null) department.setParentId(0L);
        // 所选上级部门必须存在
        if (department.getParentId() != 0L && getById(department.getParentId()) == null) {
            throw new BusinessException("所选上级部门不存在");
        }
        return super.save(department);
    }

    @Override
    public boolean updateById(Department department) {
        validate(department);
        if (department.getParentId() != null && department.getParentId() != 0) {
            if (department.getParentId().equals(department.getId())) {
                throw new BusinessException("上级部门不能选择自身");
            }
            // 禁止选择本部门的下级部门作为上级，避免形成循环层级
            List<Long> descendantIds = collectDescendantIds(department.getId());
            if (descendantIds.contains(department.getParentId())) {
                throw new BusinessException("上级部门不能选择本部门的下级部门，避免形成循环层级");
            }
        }
        return super.updateById(department);
    }

    /** 递归收集指定部门的所有下级部门ID */
    private List<Long> collectDescendantIds(Long deptId) {
        List<Long> ids = new ArrayList<>();
        List<Department> children = lambdaQuery().eq(Department::getParentId, deptId).list();
        for (Department child : children) {
            ids.add(child.getId());
            ids.addAll(collectDescendantIds(child.getId()));
        }
        return ids;
    }

    private void validate(Department department) {
        if (!StringUtils.hasText(department.getName())) {
            throw new BusinessException("部门名称不能为空");
        }
    }

    @Override
    public boolean removeById(Serializable id) {
        Long deptId = (Long) id;
        // 业务规则：有子部门或部门内有员工时不允许删除
        Long childCount = lambdaQuery().eq(Department::getParentId, deptId).count();
        if (childCount > 0) {
            throw new BusinessException("该部门下存在子部门，无法删除");
        }
        Long empCount = employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().eq(Employee::getDepartmentId, deptId));
        if (empCount > 0) {
            throw new BusinessException("该部门下存在员工，无法删除");
        }
        return super.removeById(id);
    }
}
