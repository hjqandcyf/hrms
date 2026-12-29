package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Attendance;
import com.hrms.service.AttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Map;

/**
 * 考勤管理接口
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Resource
    private AttendanceService attendanceService;

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<Attendance>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long employeeId) {
        return Result.ok(attendanceService.pageList(page, size, date, status, keyword, employeeId));
    }

    /** 指定日期汇总统计 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(@RequestParam(required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(attendanceService.summary(date));
    }

    /** 指定月份汇总统计 */
    @GetMapping("/monthly-summary")
    public Result<Map<String, Object>> monthlySummary(@RequestParam(required = false) String month) {
        return Result.ok(attendanceService.monthlySummary(month));
    }

    /** 新增（补录） */
    @PostMapping
    public Result<Void> add(@RequestBody Attendance attendance) {
        attendanceService.save(attendance);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Attendance attendance) {
        attendance.setId(id);
        attendanceService.updateById(attendance);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attendanceService.removeById(id);
        return Result.ok();
    }
}
