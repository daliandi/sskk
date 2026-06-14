# basePlatform — 无人机信息管理

Spring Boot 2.2 子项目，受上级 Harness 工作区监管。

## 技术栈

- Java 8 / Java EE 8 / Servlet 3.1 / Maven 3
- Spring Boot 2.2.x、Shiro 1.7、MyBatis 3.5、Hibernate Validator 6.0、Druid 1.2
- Thymeleaf + Bootstrap 4 + Vue 3（WebJars）

## 启动（SQLite，默认）

```powershell
cd baseplatform
.\mvnw.cmd spring-boot:run
```

浏览器访问：http://localhost:8080/drones

若 8080 被占用：

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

## 切换 MySQL

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

需配置环境变量 `MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USER`、`MYSQL_PASSWORD`（见 `application.yml`）。

## 测试

```powershell
.\mvnw.cmd test
```
