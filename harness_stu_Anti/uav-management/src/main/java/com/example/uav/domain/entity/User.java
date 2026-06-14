package com.example.uav.domain.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库表 t_user。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /** 主键 */
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色 */
    private String role;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 逻辑删除：0-正常，1-已删除 */
    private Integer deleted;
}
