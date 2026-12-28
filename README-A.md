# A 模块：登录认证与公共基础

本目录只包含 A 模块代码和文档，便于合入团队仓库。项目公共事实以 `00-项目总文档(3).md` 和 `A-登录认证与公共基础-要求(1).md` 为准。

## 1. 文件清单

```text
src/main/java/com/example/demo/
├─ common/Result.java
├─ config/PasswordConfig.java
├─ config/WebConfig.java
├─ config/OpenApiConfig.java
├─ controller/AuthController.java
├─ controller/HealthController.java
├─ dto/LoginRequest.java
├─ dto/LoginResponse.java
├─ dto/LoginUser.java
├─ entity/SysUser.java
├─ exception/BusinessException.java
├─ exception/GlobalExceptionHandler.java
├─ interceptor/AuthInterceptor.java
├─ mapper/UserMapper.java
├─ service/AuthService.java
└─ service/TokenService.java
src/main/resources/mapper/UserMapper.xml
docs/A-接口约定.md
docs/个人功能文档/A-登录认证与公共基础.md
```

## 2. 合入前需要 E 确认的依赖

这些依赖属于项目工程配置，由 E 维护；A 代码需要它们才能编译：

- `spring-boot-starter-web`
- `spring-boot-starter-validation`（`@Valid`、`@NotBlank`）
- `mybatis-spring-boot-starter:4.0.1`
- `mysql-connector-j`
- `spring-security-crypto`（只使用 `BCryptPasswordEncoder`；不要为 A 引入完整 Spring Security 的登录过滤器，除非 E 已经设计好）
- `springdoc-openapi-starter-webmvc-ui:3.0.3`（`OpenApiConfig`）

推荐由 E 在 `pom.xml` 中加入：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.3</version>
</dependency>
```

## 3. 合入步骤

1. 把 `src/main/java/com/example/demo/**` 复制到团队项目同包路径。
2. 把 `src/main/resources/mapper/UserMapper.xml` 复制到团队项目 `resources/mapper/`。
3. 确认 `application.properties` 有：

```properties
mybatis.mapper-locations=classpath*:/mapper/*.xml
```

4. 确认 F 的 `sql/empdb.sql` 已创建 `sys_user` 表，并写入 `admin` 初始账号，密码字段是 `123456` 的 BCrypt 哈希。
5. 启动项目后先测 `GET /api/health`，再测登录，再测不带 token 访问 `/api/auth/me` 返回 401。
6. 若团队已有自己的 `WebConfig`，把拦截器和 CORS 合并进去，避免重复注册。

## 4. 给 B/C/D 的公共接口约定

- 成功：`Result.success(data)` 或 `Result.success("提示", data)`。
- 业务失败：`throw new BusinessException("提示")`，HTTP 200、`code=1`。
- 分页：`Result.page(list, total)`，`count` 为总记录数。
- 未登录：由 `AuthInterceptor` 返回 HTTP 401，`code=401`，业务接口不需要自己判断。
- 参数校验：DTO 上加 `@NotBlank`、`@NotNull` 等，由 `GlobalExceptionHandler` 统一处理。
- 禁止把密码、token 写入日志或返回给前端。

## 5. 验收时的最小检查

- [ ] `GET /api/health` 不带 token 返回 200、`code=0`。
- [ ] `admin / 123456` 登录返回 token 和 user。
- [ ] 错误密码返回 `code=1`、`message="用户名或密码错误"`。
- [ ] 无 token 访问 `/api/auth/me` 返回 HTTP 401、`code=401`。
- [ ] 登录后 `/api/auth/me` 返回当前用户。
- [ ] 退出后旧 token 再访问 `/api/auth/me` 返回 401。
- [ ] 访问 B/C/D 的 `/api/**` 业务接口也受同一拦截器保护。

## 6. 说明

本目录是可合入的 A 模块源码；它依赖团队项目的 `pom.xml`、`application.properties` 和 F 的数据库脚本，不在本目录重复维护。A 模块的编译和单元测试记录见 `docs/A-自测记录.md`；登录接口的端到端测试需要 F 的 MySQL 和 admin 初始哈希，由 E 在集成环境中统一执行和留痕。


