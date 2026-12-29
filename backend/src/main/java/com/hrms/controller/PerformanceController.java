package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Performance;
import com.hrms.service.PerformanceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/performances")
public class PerformanceController {

    @Resource
    private PerformanceService performanceService;

    @GetMapping
    public Result<PageResult<Performance>> page(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String period,
                                                 @RequestParam(required = false) String grade,
                                                 @RequestParam(required = false) String keyword) {
        return Result.ok(performanceService.pageList(page, size, period, grade, keyword));
    }

    /** 评级分布 */
    @GetMapping("/grade-distribution")
    public Result<List<Map<String, Object>>> gradeDistribution(@RequestParam(required = false) String period) {
        return Result.ok(performanceService.gradeDistribution(period));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Performance p) {
        performanceService.save(p);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Performance p) {
        p.setId(id);
        performanceService.updateById(p);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        performanceService.removeById(id);
        return Result.ok();
    }
}
