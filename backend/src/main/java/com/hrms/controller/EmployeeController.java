package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Employee;
import com.hrms.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 员工管理接口
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Resource
    private EmployeeService employeeService;

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<Employee>> page(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long departmentId,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) String education) {
        return Result.ok(employeeService.pageList(page, size, keyword, departmentId, status, education));
    }

    /** 全部员工（下拉选择） */
    @GetMapping("/all")
    public Result<List<Employee>> all() {
        return Result.ok(employeeService.listAll());
    }

    /** 详情 */
    @GetMapping("/{id}")
    public Result<Employee> detail(@PathVariable Long id) {
        return Result.ok(employeeService.getById(id));
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Employee employee) {
        employee.setId(id);
        employeeService.updateById(employee);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.removeById(id);
        return Result.ok();
    }
}
