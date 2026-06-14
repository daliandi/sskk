package com.md.basePlatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 无人机信息管理应用入口。
 * <p>
 * 技术栈：Java EE 8 / Servlet 3.1 · Spring Boot 2.2 · Shiro 1.7 · MyBatis 3.5 ·
 * Hibernate Validator 6.0 · Druid 1.2 · Bootstrap 4 · Vue 3。
 * 默认 SQLite（{@code spring.profiles.active=sqlite}），可切换 MySQL。
 */
@SpringBootApplication
@MapperScan("com.md.basePlatform.repository.mapper")
public class BasePlatformApplication {

    /**
     * 启动 Spring Boot 应用。
     *
     * @param args 命令行参数（如 {@code --spring.profiles.active=mysql}）
     */
    public static void main(String[] args) {
        SpringApplication.run(BasePlatformApplication.class, args);
    }
}
