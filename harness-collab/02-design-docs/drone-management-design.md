# 无人机信息管理 — 技术设计

**版本**：1.0  
**最后更新**：2026-06-03

## 包结构

```
com.md.basePlatform
├── controller          # DroneController, IndexController
├── service             # DroneService（接口）
│   ├── impl            # DroneServiceImpl
│   └── ai              # DroneAiAttributeService（接口）
│       └── impl        # TemplateDroneAiAttributeService
├── domain              # Drone 实体
├── repository          # DroneRepository（接口）
│   ├── impl            # DroneRepositoryImpl
│   └── mapper          # DroneMapper + XML
├── interceptor         # RequestLoggingInterceptor
├── config              # Shiro, WebMvc, ViewModelAdvice, Migration
└── exception           # GlobalExceptionHandler
```

## 数据流

```
Browser → RequestLoggingInterceptor → Controller → Service
  → DroneAiAttributeService（生成 JSON）
  → DroneRepository → DroneMapper → SQLite/MySQL
```

## 数据库

| Profile | 驱动 | 初始化脚本 |
|---------|------|-----------|
| sqlite（默认） | org.sqlite.JDBC | schema-sqlite.sql |
| mysql | com.mysql.cj.jdbc.Driver | schema-mysql.sql |

环境变量：`DRONE_SQLITE_PATH`、`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USER`、`MYSQL_PASSWORD`。

## 视图

- `drones/list.html`：Bootstrap 4 表格 + Vue 3 筛选与 AI 属性弹窗
- `drones/form.html`：Thymeleaf 表单 + Hibernate Validator 错误展示

## 扩展点

- 将 `TemplateDroneAiAttributeService` 替换为 HTTP 调用大模型 API
- Shiro 当前全匿名；可接入 Realm 登录（参考 harness_stu_Anti）
