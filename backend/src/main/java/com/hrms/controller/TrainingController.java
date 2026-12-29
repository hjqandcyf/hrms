package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Training;
import com.hrms.entity.TrainingRecord;
import com.hrms.service.TrainingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 培训管理接口
 */
@RestController
@RequestMapping("/api")
public class TrainingController {

    @Resource
    private TrainingService trainingService;

    // ---------- 培训计划 ----------

    /** 分页查询 */
    @GetMapping("/trainings")
    public Result<PageResult<Training>> page(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String status) {
        return Result.ok(trainingService.pageList(page, size, keyword, status));
    }

    /** 某次培训的参训记录 */
    @GetMapping("/trainings/{id}/records")
    public Result<List<TrainingRecord>> records(@PathVariable Long id) {
        return Result.ok(trainingService.records(id));
    }

    /** 新增 */
    @PostMapping("/trainings")
    public Result<Void> add(@RequestBody Training training) {
        trainingService.save(training);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/trainings/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Training training) {
        training.setId(id);
        trainingService.updateById(training);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/trainings/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        trainingService.removeById(id);
        return Result.ok();
    }

    // ---------- 参训记录 ----------

    /** 新增参训记录 */
    @PostMapping("/training-records")
    public Result<Void> addRecord(@RequestBody TrainingRecord record) {
        trainingService.saveRecord(record);
        return Result.ok();
    }

    /** 修改参训记录 */
    @PutMapping("/training-records/{id}")
    public Result<Void> updateRecord(@PathVariable Long id, @RequestBody TrainingRecord record) {
        record.setId(id);
        trainingService.updateRecord(record);
        return Result.ok();
    }

    /** 删除参训记录 */
    @DeleteMapping("/training-records/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        trainingService.removeRecord(id);
        return Result.ok();
    }
}
