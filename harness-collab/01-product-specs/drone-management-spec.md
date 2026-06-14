# 无人机信息管理 — 产品需求规格

**版本**：1.0  
**最后更新**：2026-06-03

## 背景

提供无人机基础信息的录入、查询、修改、删除能力；规格属性在保存时由 AI（当前为本地模板，可替换大模型）自动生成。

## 技术约束

| 类别 | 选型 |
|------|------|
| 运行时 | Java EE 8 / Servlet 3.1 / Maven 3 |
| 框架 | Spring Boot 2.2.x、Spring Framework 5.2.x、Apache Shiro 1.7 |
| 持久层 | MyBatis 3.5.x、Hibernate Validator 6.0.x、Druid 1.2.x |
| 视图 | Thymeleaf、Bootstrap 4、Vue 3 |
| 数据库 | SQLite（默认）、MySQL（Profile 切换） |

## 功能需求

### FR-01 列表与查询

- 展示全部无人机记录（ID、名称、序列号、备注、创建时间）
- 支持客户端关键字筛选（名称/序列号，Vue 3）

### FR-02 新增

- 必填：名称、序列号
- 选填：空机重量、最大起飞重量、续航、电池、飞行高度、水平速度、相机规格、抗风等级、备注
- 保存时自动生成 AI 规格 JSON

### FR-03 编辑

- 按 ID 加载表单，更新后刷新 AI 属性

### FR-04 删除

- 按 ID 删除，需二次确认

### FR-05 请求日志

- 独立 `interceptor` 包，打印 HTTP 方法、URI、客户端 IP 等

## 非功能需求

- 四层架构：controller → service → repository，接口与实现分包
- 构造器注入，禁止 Controller 直接访问 Repository
- 遵循 Harness Dev_Lifecycle 与 SKILL.md 交付规范
