package com.hrms.controller;

import com.hrms.common.Result;
import com.hrms.entity.Recruitment;
import com.hrms.service.RecruitmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 招聘职位接口
 */
@RestController
@RequestMapping("/api/recruitments")
public class RecruitmentController {

    @Resource
    private RecruitmentService recruitmentService;

    /** 职位列表（含候选人统计） */
    @GetMapping
    public Result<List<Recruitment>> list(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String status) {
        return Result.ok(recruitmentService.listWithCount(keyword, status));
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Recruitment recruitment) {
        recruitmentService.save(recruitment);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Recruitment recruitment) {
        recruitment.setId(id);
        recruitmentService.updateById(recruitment);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recruitmentService.removeById(id);
        return Result.ok();
    }
}
