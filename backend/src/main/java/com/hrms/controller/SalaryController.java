package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Salary;
import com.hrms.service.SalaryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 薪资管理接口
 */
@RestController
@RequestMapping("/api/salaries")
public class SalaryController {

    @Resource
    private SalaryService salaryService;

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<Salary>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String month,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String keyword) {
        return Result.ok(salaryService.pageList(page, size, month, status, keyword));
    }

    /** 汇总统计 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) String month) {
        return Result.ok(salaryService.summary(month));
    }

    /** 薪资趋势 */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend() {
        return Result.ok(salaryService.trend());
    }

    /** 一键生成本月工资 */
    @PostMapping("/generate")
    public Result<Integer> generate(@RequestParam String month) {
        return Result.ok(salaryService.generate(month));
    }

    /** 手动新增一条薪资记录 */
    @PostMapping
    public Result<Void> add(@RequestBody Salary salary) {
        salaryService.saveSalary(salary);
        return Result.ok();
    }

    /** 发放工资 */
    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        salaryService.pay(id);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Salary salary) {
        salary.setId(id);
        salaryService.updateById(salary);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        salaryService.removeById(id);
        return Result.ok();
    }
}
