package com.hrms.controller;

import com.hrms.common.Result;
import com.hrms.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 登录认证接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    /** 登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return Result.ok(authService.login(body.get("username"), body.get("password")));
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public Result<Map<String, Object>> me(@RequestAttribute(value = "userId", required = false) Long userId) {
        return Result.ok(authService.me(userId));
    }

    /** 退出登录（前端清除 token 即可，此处保留接口） */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
