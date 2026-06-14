package com.example.uav.service.impl;

import com.example.uav.common.R;
import com.example.uav.domain.entity.User;
import com.example.uav.exception.BusinessException;
import com.example.uav.mapper.UserMapper;
import com.example.uav.service.AuthService;
import com.example.uav.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现，提供 JWT 登录功能。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录，验证用户名密码并返回 JWT Token。
     *
     * @param username 用户名
     * @param password 密码
     * @return 包含 token、username、nickname 的响应
     */
    @Override
    public R<Map<String, Object>> login(String username, String password) {
        // 查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 简单密码比较（后续可替换为加密验证）
        if (!password.equals(user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 生成 JWT Token
        String token = jwtUtil.generateToken(username);

        // 构造返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());

        log.info("用户登录成功，username={}", username);
        return R.ok("登录成功", data);
    }
}
