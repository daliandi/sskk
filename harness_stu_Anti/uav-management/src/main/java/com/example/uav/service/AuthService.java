package com.example.uav.service;

import com.example.uav.common.R;

import java.util.Map;

/**
 * 认证服务接口，提供 JWT 登录和用户信息查询。
 */
public interface AuthService {

    /**
     * 用户登录，验证用户名密码并返回 JWT Token。
     *
     * @param username 用户名
     * @param password 密码
     * @return 包含 token 和用户信息的响应
     */
    R<Map<String, Object>> login(String username, String password);
}
