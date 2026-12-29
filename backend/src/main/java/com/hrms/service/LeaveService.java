package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.Leave;
import com.hrms.mapper.LeaveMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请假管理服务
 */
@Service
public class LeaveService extends ServiceImpl<LeaveMapper, Leave> {

    @Resource
    private DataDictService dataDictService;

    /**
     * 分页查询请假记录
     */
    public PageResult<Leave> pageList(long page, long size, String status, String type, String keyword) {
        List<Employee> matched = dataDictService.searchEmployees(keyword);
        List<Long> empIds = matched.stream().map(Employee::getId).collect(Collectors.toList());
        if (StringUtils.hasText(keyword) && empIds.isEmpty()) {
            return new PageResult<>(java.util.Collections.emptyList(), 0, page, size);
        }

        LambdaQueryWrapper<Leave> wrapper = new LambdaQueryWrapper<Leave>()
                .eq(StringUtils.hasText(status), Leave::getStatus, status)
                .eq(StringUtils.hasText(type), Leave::getType, type)
                .in(!empIds.isEmpty(), Leave::getEmployeeId, empIds)
                .orderByDesc(Leave::getApplyTime);

        Page<Leave> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 请假汇总统计
     */
    public Map<String, Object> summary() {
        List<Leave> all = list(new LambdaQueryWrapper<Leave>());
        Map<String, Object> map = new HashMap<>();
        map.put("pending", count(all, "待审批"));
        map.put("approved", count(all, "已通过"));
        map.put("rejected", count(all, "已拒绝"));
        map.put("cancelled", count(all, "已取消"));
        map.put("monthCount", all.stream()
                .filter(l -> l.getApplyTime() != null
                        && l.getApplyTime().getMonthValue() == LocalDateTime.now().getMonthValue()
                        && l.getApplyTime().getYear() == LocalDateTime.now().getYear())
                .count());
        return map;
    }

    private long count(List<Leave> list, String status) {
        return list.stream().filter(l -> status.equals(l.getStatus())).count();
    }

    @Override
    public boolean save(Leave leave) {
        validate(leave);
        if (leave.getDays() == null) {
            leave.setDays((int) (ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1));
        }
        if (leave.getApplyTime() == null) leave.setApplyTime(LocalDateTime.now());
        if (leave.getStatus() == null) leave.setStatus("待审批");
        return super.save(leave);
    }

    /**
     * 审批：通过/拒绝
     */
    public void approve(Long id, String action, String approver, String note) {
        Leave leave = getById(id);
        if (leave == null) throw new BusinessException("请假记录不存在");
        if (!"待审批".equals(leave.getStatus())) {
            throw new BusinessException("该记录已审批，不能重复操作");
        }
        if ("approve".equals(action)) {
            leave.setStatus("已通过");
        } else if ("reject".equals(action)) {
            leave.setStatus("已拒绝");
        } else {
            throw new BusinessException("非法审批操作");
        }
        leave.setApprover(approver);
        leave.setApproveTime(LocalDateTime.now());
        leave.setNote(note);
        updateById(leave);
    }

    @Override
    public boolean updateById(Leave leave) {
        validate(leave);
        return super.updateById(leave);
    }

    private void validate(Leave leave) {
        if (leave.getEmployeeId() == null) {
            throw new BusinessException("请选择请假员工");
        }
        if (!StringUtils.hasText(leave.getType())) {
            throw new BusinessException("请选择请假类型");
        }
        if (leave.getStartDate() == null || leave.getEndDate() == null) {
            throw new BusinessException("请选择请假起止日期");
        }
        if (leave.getEndDate().isBefore(leave.getStartDate())) {
            throw new BusinessException("结束日期不能早于开始日期");
        }
        if (!StringUtils.hasText(leave.getReason())) {
            throw new BusinessException("请填写请假原因");
        }
    }

    private void fillDisplay(List<Leave> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Employee> empMap = dataDictService.employeeMap();
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(l -> {
            Employee e = empMap.get(l.getEmployeeId());
            if (e != null) {
                l.setEmployeeName(e.getName());
                l.setEmployeeNo(e.getEmployeeNo());
                Department d = deptMap.get(e.getDepartmentId());
                l.setDepartmentName(d == null ? "" : d.getName());
            }
        });
    }
}
