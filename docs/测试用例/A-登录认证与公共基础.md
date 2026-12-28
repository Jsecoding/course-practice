# A 模块自测记录

> 记录时间：2026-12-28  
> 说明：本记录反映 A 模块在临时工程中的编译/单元测试结果，以及在团队 develop 分支合入后的完整 `mvn test` 结果；不代替需要 MySQL 的接口端到端测试。

## 1. 测试环境

- 运行时：Java 25.0.3（Maven 编译使用 `release 17`，与项目 Java 17 编译目标一致）
- Spring Boot：4.0.11
- MyBatis Spring Boot Starter：4.0.1
- springdoc-openapi：3.0.3
- spring-security-crypto：7.0.10
- JUnit 5 / Mockito / Spring Boot Test
- 临时代码编译工程：`work/a-compile-test`（不提交到团队仓库）

## 2. 编译

执行：

```bash
mvn -DskipTests compile
```

结果：A 模块 16 个 Java 源文件编译通过，`BUILD SUCCESS`；合入团队项目后完整工程 `mvn test` 编译通过。

## 3. 单元测试

执行：

```bash
mvn -q test
```

A 模块 Surefire 报告结果（合入团队项目后）：

```text
Test set: com.example.demo.interceptor.AuthInterceptorTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0

Test set: com.example.demo.service.AuthServiceTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0

Test set: com.example.demo.service.TokenServiceTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

覆盖内容：

| 测试类 | 用例 | 结果 |
|---|---|---|
| `TokenServiceTest` | `issue` 后 `parse` 能拿到用户 | 通过 |
| `TokenServiceTest` | `revoke` 后 `parse` 返回 null | 通过 |
| `TokenServiceTest` | null、空串、不存在 token 返回 null | 通过 |
| `AuthServiceTest` | `admin / 123456` 登录成功，返回 token 和 user | 通过 |
| `AuthServiceTest` | 密码错误提示“用户名或密码错误” | 通过 |
| `AuthServiceTest` | 账号禁用提示“账号已被禁用” | 通过 |
| `AuthServiceTest` | 用户不存在也提示“用户名或密码错误” | 通过 |
| `AuthInterceptorTest` | 缺少 Authorization 返回 401，响应体 code=401 | 通过 |
| `AuthInterceptorTest` | 有效 token 写入 currentUser 和 authToken 属性 | 通过 |

## 4. 合入团队仓库后的完整测试

合入 `develop` 基线后执行 `mvn -q test`，结果：

```text
AuthInterceptorTest: 2 passed
AuthServiceTest: 4 passed
EmpServiceTest（B 员工模块）: 32 passed
TokenServiceTest: 2 passed
合计: 40 passed, 0 failures, 0 errors
```

本次完整测试说明 A 的统一响应/异常替换没有破坏 B 的员工模块测试。

## 5. 尚未执行的测试

以下内容需要团队项目、F 的 `sql/empdb.sql`、MySQL 容器和 E 的配置文件，当前 A 模块目录无法独立完成：

- `POST /api/auth/login` 的真实数据库登录（admin 的 BCrypt 哈希需要由 F 的 SQL 提供）；
- 无 token 访问 `/api/auth/me`、`/api/emp/page` 返回 HTTP 401 的端到端测试；
- 登录后 `/api/auth/me` 返回当前用户；
- 退出后旧 token 失效；
- `/api/health` 与 CORS 的真实 HTTP 请求；
- `PasswordSeedTest`（需要 F 的 admin 哈希）。

这些用例已写入 `docs/接口说明/A-登录认证与公共基础.md` 和 `docs/个人功能文档/A-登录认证与公共基础.md` 的验收表，由 E 在集成环境执行并留存 Apifox/curl 截图。

## 6. 本次修正记录

在临时工程首次编译时发现 `AuthInterceptor` 误导入 `com.example.demo.entity.LoginUser`，已修正为 `com.example.demo.dto.LoginUser`，重新编译通过。

## 7. 结论

- A 模块源码可以基于 Spring Boot 4.0.11 + MyBatis 4.0.1 + springdoc 3.0.3 编译；
- token 签发/解析/撤销、登录成功、密码错误、禁用账号、拦截器 401 共 8 个单元测试通过；
- 合入团队项目后全量 40 个单元测试通过；
- 端到端数据库登录与真实 HTTP 鉴权待团队集成后按 A 验收用例补测。
