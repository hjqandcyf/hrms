package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Candidate;
import com.hrms.service.CandidateService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 候选人接口
 */
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Resource
    private CandidateService candidateService;

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<Candidate>> page(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) Long recruitmentId,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(candidateService.pageList(page, size, recruitmentId, status, keyword));
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Candidate candidate) {
        candidateService.save(candidate);
        return Result.ok();
    }

    /** 修改（含状态流转） */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Candidate candidate) {
        candidate.setId(id);
        candidateService.updateById(candidate);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        candidateService.removeById(id);
        return Result.ok();
    }
}
