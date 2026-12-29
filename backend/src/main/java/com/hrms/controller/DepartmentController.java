package com.hrms.controller;

import com.hrms.common.Result;
import com.hrms.entity.Department;
import com.hrms.service.DepartmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 部门管理接口
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Resource
    private DepartmentService departmentService;

    /** 部门树 */
    @GetMapping("/tree")
    public Result<List<Department>> tree() {
        return Result.ok(departmentService.tree());
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Department department) {
        departmentService.save(department);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Department department) {
        department.setId(id);
        departmentService.updateById(department);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.removeById(id);
        return Result.ok();
    }
}
