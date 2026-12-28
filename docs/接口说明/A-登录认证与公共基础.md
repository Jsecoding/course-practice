# A 模块接口约定（登录认证与公共基础）

> 适用项目：企业人事管理系统（Spring Boot 4.0.11 + MyBatis 4.0.1 + MySQL 8.4）。
> 本文档是 A 模块代码的对外约定，B/C/D/E/F 合入时以本文档和实际代码为准。

## 1. 统一响应

所有 `/api/**` 接口返回下面结构：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {},
  "count": null
}
```

| 字段 | 类型 | 含义 |
|---|---|---|
| `code` | Integer | `0` 成功；`1` 业务失败；`401` 未登录/token 失效；`500` 系统异常 |
| `flag` | Boolean | `code=0` 时为 `true`，其他情况为 `false` |
| `message` | String | 给用户看的提示，不返回异常堆栈 |
| `data` | Object/Array/null | 业务数据；分页时为当前页列表 |
| `count` | Long/null | 分页总记录数；不分页时为 `null` |

`Result` 提供的常用方法：

```java
Result.success(data);                 // 成功，message="操作成功"
Result.success("提示", data);         // 成功，自定义 message
Result.page(list, total);             // 分页成功，count=total，message="查询成功"
Result.failure("提示");               // 业务失败，code=1
Result.failure(1, "提示");            // 指定业务 code
Result.unauthorized("未登录");        // code=401
Result.error("系统内部错误");          // code=500
```

别名：`ok()`、`ok(data)`、`ok(message, data)`、`fail(message)`。

## 2. 鉴权约定

除以下两个接口外，`/api/**` 请求必须带：

```http
Authorization: Bearer <token>
```

- `POST /api/auth/login`：登录，不需要 token。
- `GET /api/health`：健康检查，不需要 token。
- `GET /api/auth/me`、`POST /api/auth/logout`：需要 token。
- B/C/D 的员工、部门、统计接口：全部需要 token。

token 由登录接口返回，是 UUID 字符串；有效期 12 小时；只保存在服务端内存的 `ConcurrentHashMap` 中。退出后立即删除；服务重启后全部失效。

## 3. 接口清单

| 方法 | 路径 | 是否需要登录 | 说明 |
|---|---|---|---|
| POST | `/api/auth/login` | 否 | 用户名密码登录 |
| GET | `/api/auth/me` | 是 | 当前登录用户 |
| POST | `/api/auth/logout` | 是 | 退出并撤销当前 token |
| GET | `/api/health` | 否 | 健康检查 |

### 3.1 登录

请求：

```json
{
  "username": "admin",
  "password": "123456"
}
```

成功响应（HTTP 200）：

```json
{
  "code": 0,
  "flag": true,
  "message": "登录成功",
  "data": {
    "token": "e5d6a9c0f8a24d0e9d8f0b7f6a1c2d3e",
    "user": {
      "userId": 1,
      "username": "admin",
      "realName": "系统管理员",
      "role": "ADMIN"
    }
  },
  "count": null
}
```

失败响应（HTTP 200，`code=1`）：

```json
{
  "code": 1,
  "flag": false,
  "message": "用户名或密码错误",
  "data": null,
  "count": null
}
```

说明：

- 用户不存在或密码错误统一返回“用户名或密码错误”，不暴露账号是否存在。
- 密码正确但 `status != 1` 时返回“账号已被禁用”。
- 请求体缺少用户名/密码，参数校验返回 `code=1` 和对应提示。

### 3.2 当前用户

请求：

```http
GET /api/auth/me
Authorization: Bearer <token>
```

成功响应：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "realName": "系统管理员",
    "role": "ADMIN"
  },
  "count": null
}
```

### 3.3 退出

请求：

```http
POST /api/auth/logout
Authorization: Bearer <token>
```

成功响应：

```json
{
  "code": 0,
  "flag": true,
  "message": "退出成功",
  "data": null,
  "count": null
}
```

退出后，同一个 token 再访问任何需要登录的接口，都返回 HTTP 401。

### 3.4 健康检查

请求：

```http
GET /api/health
```

响应：

```json
{
  "code": 0,
  "flag": true,
  "message": "服务正常",
  "data": "UP",
  "count": null
}
```

## 4. 401 统一响应

缺少 token、token 格式错误、token 过期、token 已退出时，拦截器直接返回：

HTTP 状态码：`401`

```json
{
  "code": 401,
  "flag": false,
  "message": "未登录或登录已过期",
  "data": null,
  "count": null
}
```

## 5. 异常约定

| 场景 | 处理类 | HTTP | code | message |
|---|---|---|---:|---|
| 业务失败 | `BusinessException` | 200 | 1 | 业务提示 |
| 登录失败 | `BusinessException` | 200 | 1 | 用户名或密码错误 |
| 账号禁用 | `BusinessException` | 200 | 1 | 账号已被禁用 |
| `@Valid` 参数校验 | `MethodArgumentNotValidException` | 200 | 1 | 第一条字段错误提示 |
| 表单绑定校验 | `BindException` | 200 | 1 | 第一条字段错误提示 |
| 方法参数约束 | `ConstraintViolationException` | 200 | 1 | 第一条约束提示 |
| JSON 格式错误 | `HttpMessageNotReadableException` | 200 | 1 | 请求体格式错误，请检查 JSON 格式 |
| 数据完整性冲突 | `DataIntegrityViolationException` | 200 | 1 | 数据冲突，请检查数据是否重复或仍被引用 |
| 未登录 | `AuthInterceptor` | 401 | 401 | 未登录或登录已过期 |
| 其他异常 | `Exception` | 500 | 500 | 系统内部错误 |

## 6. B/C/D 的使用规范

- 成功返回：直接用 `Result.success(...)`；分页用 `Result.page(list, total)`。
- 业务校验失败：抛出 `BusinessException("具体提示")`，不要自己拼 `Result.failure` 返回（统一交给全局异常处理更一致）。
- 查询参数校验：DTO 字段加 `@NotBlank`、`@NotNull`、`@Min` 等，并在 Controller 参数上加 `@Valid`。
- 不要自己读取 `Authorization` 头解析 token；拦截器已经把当前用户放在 `request` 的 `currentUser` 属性里。
- 不要让 `/api/**` 接口绕过拦截器；如确需公开接口，联系 A 在 `WebConfig` 的 `excludePathPatterns` 中登记，不能私自去掉拦截器。
- 不要返回 `password`、token 或数据库异常堆栈。

## 7. 集成检查

- [ ] `mybatis.mapper-locations=classpath*:/mapper/*.xml`。
- [ ] `spring-security-crypto`、`spring-boot-starter-validation`、springdoc 依赖已加入。
- [ ] `sql/empdb.sql` 中 `sys_user` 的 admin 密码字段是 `123456` 的 BCrypt 哈希。
- [ ] `GET /api/health` 不需要 token。
- [ ] `POST /api/auth/login` 返回 token 和 user。
- [ ] 无 token 访问 `/api/emp/page`、`/api/dept/list`、`/api/stat/overview` 返回 401。
- [ ] 退出后旧 token 再访问 `/api/auth/me` 返回 401。

## 8. 依赖边界

- F：`sys_user` 表、admin 初始数据、数据库账号和连接参数。
- E：`pom.xml`、`application.properties`、测试组织、CI、部署。
- B/C/D：使用 A 的 `Result`、`BusinessException`、拦截器和异常处理；A 不写它们的业务代码。
