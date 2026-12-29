package com.hrms.controller;

import com.hrms.common.PageResult;
import com.hrms.common.Result;
import com.hrms.entity.Leave;
import com.hrms.service.LeaveService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 请假管理接口
 */
@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    @Resource
    private LeaveService leaveService;

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<Leave>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(required = false) String type,
                                          @RequestParam(required = false) String keyword) {
        return Result.ok(leaveService.pageList(page, size, status, type, keyword));
    }

    /** 汇总统计 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(leaveService.summary());
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Leave leave) {
        leaveService.save(leave);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Leave leave) {
        leave.setId(id);
        leaveService.updateById(leave);
        return Result.ok();
    }

    /** 审批：approve 通过 / reject 拒绝 */
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestParam String action,
                                @RequestAttribute(value = "username", required = false) String approver,
                                @RequestBody(required = false) Map<String, String> body) {
        String note = body == null ? null : body.get("note");
        leaveService.approve(id, action, approver == null ? "系统" : approver, note);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        leaveService.removeById(id);
        return Result.ok();
    }
}
