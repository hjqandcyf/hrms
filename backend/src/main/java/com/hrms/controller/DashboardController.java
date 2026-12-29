package com.hrms.controller;

import com.hrms.common.Result;
import com.hrms.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 仪表盘接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    /** 统计卡片 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(dashboardService.stats());
    }

    /** 图表数据 */
    @GetMapping("/charts")
    public Result<Map<String, Object>> charts() {
        return Result.ok(dashboardService.charts());
    }

    /** 最近动态 */
    @GetMapping("/recent")
    public Result<Map<String, Object>> recent() {
        return Result.ok(dashboardService.recent());
    }
}
