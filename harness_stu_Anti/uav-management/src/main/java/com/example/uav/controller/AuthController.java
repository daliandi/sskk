package com.example.uav.controller;

import com.example.uav.common.R;
import com.example.uav.domain.entity.User;
import com.example.uav.exception.BusinessException;
import com.example.uav.mapper.UserMapper;
import com.example.uav.service.AuthService;
import com.example.uav.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器，提供 JWT 登录和用户信息接口。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    /**
     * 用户登录接口。
     *
     * @param params 请求体，包含 username 和 password
     * @return 包含 JWT Token 的响应
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return R.fail(400, "用户名和密码不能为空");
        }
        return authService.login(username, password);
    }

    /**
     * 获取当前登录用户信息。
     *
     * @param token Authorization 头中的 Bearer Token
     * @return 用户信息
     */
    @GetMapping("/info")
    public R<Map<String, Object>> getUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new BusinessException(401, "未提供有效的 Token");
        }
        String jwtToken = token.substring(7);
        String username = jwtUtil.getUsernameFromToken(jwtToken);
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        return R.ok(data);
    }
}
