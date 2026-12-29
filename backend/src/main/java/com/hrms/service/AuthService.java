package com.hrms.service;

import com.hrms.common.BusinessException;
import com.hrms.common.JwtUtil;
import com.hrms.common.PasswordUtil;
import com.hrms.entity.User;
import com.hrms.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录认证服务
 */
@Service
public class AuthService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 登录：校验账号密码，签发 JWT
     */
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getName());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getName());
        userInfo.put("role", user.getRole());
        data.put("user", userInfo);
        return data;
    }

    /**
     * 获取当前登录用户信息
     */
    public Map<String, Object> me(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("name", user.getName());
        info.put("role", user.getRole());
        return info;
    }
}
