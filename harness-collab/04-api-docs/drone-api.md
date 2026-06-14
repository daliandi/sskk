# 无人机管理 — 页面路由 API

**模块**：basePlatform  
**基础 URL**：`http://localhost:8080`（端口可配置）

## 路由一览

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/` | 重定向至 `/drones` |
| GET | `/drones` | 列表页（Vue 3 客户端筛选） |
| GET | `/drones/new` | 新增表单 |
| POST | `/drones` | 提交新增（`application/x-www-form-urlencoded`） |
| GET | `/drones/{id}/edit` | 编辑表单 |
| POST | `/drones/update` | 提交更新 |
| POST | `/drones/delete/{id}` | 删除 |

## 表单字段（Drone）

| 字段 | 必填 | 校验 |
|------|------|------|
| name | 是 | @NotBlank, max 128 |
| serialNumber | 是 | @NotBlank, max 64 |
| emptyWeightKg | 否 | 0–9999 |
| maxTakeoffWeightKg | 否 | 0–9999 |
| enduranceMinutes | 否 | 0–99999 |
| batteryCapacityMah | 否 | 0–999999 |
| maxAltitudeMeters | 否 | 0–20000 |
| maxHorizontalSpeedKmh | 否 | 0–500 |
| cameraSpec | 否 | max 256 |
| windResistanceLevel | 否 | 0–12 |
| remark | 否 | max 512 |

保存/更新成功后重定向 `/drones`，Flash 属性 `msg`；异常时 Flash 属性 `error`。

## 模型属性（Thymeleaf）

| 属性 | 来源 | 说明 |
|------|------|------|
| activeDbProfile | ViewModelAdvice | 当前 Spring Profile（sqlite/mysql） |
| drones / dronesJson | DroneController.list | 列表数据 |
| drone | 表单页 | 当前编辑实体 |
| formTitle | 表单页 | 页面标题 |
