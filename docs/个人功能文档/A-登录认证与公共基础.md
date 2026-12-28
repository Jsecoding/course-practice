# A - 登录认证与公共基础

| 项目 | 内容 |
|---|---|
| 姓名 | 王璨 |
| 学号 | 312420030525 |
| 模块 | A：登录认证与公共基础 |
| 分支 | `feature/auth-foundation` |
| 评审人 | F |
| 项目 | 企业人事管理系统（Employee Management System） |
| 技术路线 | Spring Boot 4.0.11 + MyBatis 4.0.1 + MySQL 8.4 + JDK 17 编译目标 + 原生 HTML/CSS/JavaScript + Apifox/OpenAPI + Linux `java -jar` |

## 一、模块简介

企业人事管理系统是一个 Spring Boot 单体应用，后端分成 Controller、Service、Mapper 三层。除了员工、部门、统计这些业务模块外，整个系统还需要一套公共基础：统一返回格式、统一异常处理、登录认证、token 校验、CORS、健康检查和接口文档。

本人负责的 A 模块就是这套公共基础。可以用一个生活类比理解：

- 统一响应 `Result` 像统一的“回复模板”，每个接口都用同一套 `code`、`flag`、`message`、`data`、`count` 返回；
- 全局异常处理像统一的“错误翻译器”，不管哪里出错，都给前端一个明确、可读的提示；
- 登录和 token 像“门禁卡”，登录成功后发一张临时卡，之后每次访问业务接口都要出示；
- 拦截器像“门卫”，在请求进入 Controller 之前检查门禁卡；没有卡或卡过期，就直接返回 401；
- CORS 和健康检查是公共配套，方便前端联调和部署后的存活检查。

没有 A，B/C/D 的接口会出现返回格式不一致、错误提示不统一、未登录也能访问业务数据等问题。所以 A 的产出虽然看起来是“基础”，但它是其他模块共同依赖的底座。

## 二、本人负责的功能与文件范围

### 2.1 本人负责的内容

- 统一响应 `Result`；
- 全局异常处理；
- BCrypt 密码校验；
- 登录、当前用户、退出接口；
- token 的签发、解析、撤销；
- 登录拦截器，未登录返回 HTTP 401；
- `/api/**` 的 CORS；
- `/api/health` 健康检查；
- `sys_user` 的实体、Mapper、登录 DTO；
- Swagger/OpenAPI 的 Bearer Token 说明。

### 2.2 主要文件

| 文件 | 作用 |
|---|---|
| `src/main/java/com/example/demo/common/Result.java` | 统一响应结构 |
| `src/main/java/com/example/demo/config/PasswordConfig.java` | 注册 `BCryptPasswordEncoder` |
| `src/main/java/com/example/demo/config/WebConfig.java` | 注册拦截器，配置 `/api/**` CORS |
| `src/main/java/com/example/demo/config/OpenApiConfig.java` | 配置 Swagger Bearer Token |
| `src/main/java/com/example/demo/interceptor/AuthInterceptor.java` | 登录拦截器 |
| `src/main/java/com/example/demo/exception/BusinessException.java` | 业务异常 |
| `src/main/java/com/example/demo/exception/GlobalExceptionHandler.java` | 全局异常处理 |
| `src/main/java/com/example/demo/controller/AuthController.java` | 登录、当前用户、退出接口 |
| `src/main/java/com/example/demo/controller/HealthController.java` | 健康检查 |
| `src/main/java/com/example/demo/service/AuthService.java` | 登录业务逻辑 |
| `src/main/java/com/example/demo/service/TokenService.java` | 内存 token 服务 |
| `src/main/java/com/example/demo/entity/SysUser.java` | `sys_user` 表实体 |
| `src/main/java/com/example/demo/mapper/UserMapper.java` | 按用户名查询用户 |
| `src/main/java/com/example/demo/dto/LoginRequest.java` | 登录请求 DTO |
| `src/main/java/com/example/demo/dto/LoginResponse.java` | 登录响应 DTO |
| `src/main/java/com/example/demo/dto/LoginUser.java` | 返回给前端的用户信息 |
| `src/main/resources/mapper/UserMapper.xml` | `UserMapper` 的 SQL 映射 |

### 2.3 依赖其他成员的内容

- **F（数据库）**：负责 `sys_user` 表结构、`sql/empdb.sql`、admin 初始数据、数据库账号和连接参数。本人负责 `sys_user` 的实体字段含义、Mapper 和登录逻辑，但不修改表结构。
- **E（工程与测试）**：负责 `pom.xml`、`application.properties`、依赖版本、测试组织、CI、部署。A 的代码需要 E 确认 `spring-boot-starter-validation`、`spring-security-crypto`、`springdoc-openapi` 等依赖。
- **B/C/D（业务）**：使用本人的 `Result`、`BusinessException` 和登录拦截器；按同一个统一响应格式返回，按同一套鉴权规则访问 `/api/**`。
- **前端 E**：登录页调用 `/api/auth/login`，把 token 存入 `localStorage`，之后在请求头带 `Authorization: Bearer <token>`；收到 HTTP 401 清除登录态并回到登录页。

## 三、功能清单

| 功能 | 实现位置 | 说明 |
|---|---|---|
| 统一响应 | `Result` | `code/flag/message/data/count` |
| 成功/失败快捷方法 | `Result.success/failure/page` | `code=0` 成功，`code=1` 业务失败 |
| 统一异常处理 | `GlobalExceptionHandler` | 参数校验、JSON、数据冲突、系统异常 |
| 业务异常 | `BusinessException` | 带业务提示 |
| 密码加密比对 | `PasswordConfig` + `AuthService` | BCrypt，不把密码返回前端 |
| 登录 | `AuthController.login` / `AuthService.login` | 校验用户、密码、状态 |
| 当前用户 | `AuthController.me` | 从请求属性取当前用户 |
| 退出 | `AuthController.logout` | 撤销当前 token |
| token 签发 | `TokenService.issue` | UUID，12 小时有效 |
| token 解析 | `TokenService.parse` | 失败或过期返回 null |
| token 撤销 | `TokenService.revoke` | 退出后删除 |
| 登录拦截 | `AuthInterceptor` | 拦截 `/api/**`，放行登录和健康检查 |
| 401 响应 | `AuthInterceptor` | HTTP 401，body 的 `code=401` |
| CORS | `WebConfig` | `/api/**` 允许跨域 |
| 健康检查 | `HealthController` | 不需要登录 |
| 用户实体 | `SysUser` | 对应 `sys_user` |
| 用户查询 | `UserMapper` | 按 username 查询 |
| 登录 DTO | `LoginRequest/Response/LoginUser` | 输入/输出对象 |
| OpenAPI | `OpenApiConfig` | Bearer Token 鉴权说明 |

## 四、关键模块详细说明

### 4.1 统一响应 Result

`Result<T>` 的五个字段：

| 字段 | 类型 | 作用 |
|---|---|---|
| `code` | Integer | 状态码：0 成功，1 业务失败，401 未登录，500 系统异常 |
| `flag` | Boolean | 快速判断成功/失败，`code=0` 时为 true |
| `message` | String | 给用户看的提示 |
| `data` | T | 业务数据，可以是对象、数组或 null |
| `count` | Long | 分页总记录数，不分页时为 null |

为什么要单独设计 `Result`？如果每个接口自己返回 `{"code":...,"msg":...,"data":...}`，前端就要为每个接口写不同的判断逻辑。统一后，前端只需要判断 `flag` 或 `code`，B/C/D 的接口也能共享同一套解析方式。

`Result` 提供 `success`、`page`、`failure`、`unauthorized`、`error` 等静态方法。比如分页查询：

```java
return Result.page(empList, total);
```

返回的 `count` 是总记录数，`data` 是当前页列表。这样前端分页组件可以直接使用。

### 4.2 全局异常处理

`GlobalExceptionHandler` 使用 `@RestControllerAdvice` 拦截 Controller 抛出的异常，并转换成 `Result`：

- `BusinessException`：业务失败，返回 `code=1`，HTTP 200；
- `MethodArgumentNotValidException` / `BindException`：`@Valid` 校验失败，取第一条字段错误提示；
- `ConstraintViolationException`：方法参数约束失败；
- `HttpMessageNotReadableException`：请求体不是合法 JSON；
- `DataIntegrityViolationException`：数据库约束冲突，返回“数据冲突”；
- `Exception`：兜底，记录错误日志，返回 HTTP 500、`code=500`，不把异常堆栈返回给用户。

为什么要有全局异常处理？如果登录密码错误时直接让异常抛到容器，前端可能收到 500 和一大段堆栈；现在统一由 Handler 转成 `{"code":1,"message":"用户名或密码错误"}`，既安全又易读。

### 4.3 sys_user 用户表与 BCrypt 密码

`sys_user` 的字段由 F 设计：

| 字段 | 含义 |
|---|---|
| `user_id` | 用户 ID，主键自增 |
| `username` | 登录名，唯一 |
| `password` | BCrypt 哈希 |
| `real_name` | 真实姓名 |
| `role` | 角色 |
| `status` | 1 启用，其他值禁用 |
| `create_time` | 创建时间 |

`SysUser` 实体对应这些字段。`UserMapper.selectByUsername` 只做按用户名查询；`UserMapper.xml` 中使用 `#{}` 绑定参数，避免 SQL 注入。

`PasswordConfig` 注册 `BCryptPasswordEncoder`。BCrypt 的特点是：同一个明文密码每次加密得到的哈希不同，但 `matches(明文, 哈希)` 可以正确判断。数据库只存哈希，不存明文；登录成功后返回的 `LoginUser` 也不包含 password。

### 4.4 登录流程

`POST /api/auth/login` 的处理链：

1. `LoginRequest` 接收用户名和密码，`@NotBlank` 校验非空；
2. `AuthController` 调用 `AuthService.login`；
3. `UserMapper.selectByUsername` 按用户名查 `sys_user`；
4. 用户不存在或 `passwordEncoder.matches` 返回 false，抛出 `BusinessException("用户名或密码错误")`；
5. 密码正确但 `status != 1`，抛出 `BusinessException("账号已被禁用")`；
6. 构造 `LoginUser`（只包含 userId、username、realName、role）；
7. `TokenService.issue` 生成 UUID token；
8. 返回 `LoginResponse(token, user)`。

为什么先判断密码再判断禁用？这样账号不存在和密码错误都统一提示“用户名或密码错误”，不会让攻击者通过“账号被禁用”探测账号是否存在。只有密码正确时才会看到“账号已被禁用”。

### 4.5 Token 与拦截器

`TokenService` 使用 `ConcurrentHashMap<String, TokenEntry>` 保存 token。每个 `TokenEntry` 包括用户对象和过期时间；有效期 `Duration.ofHours(12)`。

- `issue(LoginUser)`：生成 UUID 字符串，去掉横线，写入 map；
- `parse(String)`：查 map，查不到、过期、空字符串都返回 null；过期时顺便删除；
- `revoke(String)`：删除 token。

为什么用内存 map 而不是 JWT？这是一个课程项目，要求“token 退出后失效”，用内存 map 实现撤销最简单：退出时删除即可。缺点是服务重启后所有 token 消失；多实例部署也无法共享。当前项目是单机 `java -jar` 部署，因此可以接受。

`AuthInterceptor` 在 `/api/**` 进入 Controller 前执行：

- 放行 `OPTIONS` 预检请求；
- 读取 `Authorization`，要求以 `Bearer ` 开头；
- 取出 token 调用 `TokenService.parse`；
- 失败：HTTP 401，body 是 `code=401` 的 `Result`；
- 成功：把 `LoginUser` 和 token 放到 request 属性 `currentUser`、`authToken`，继续执行。

### 4.6 当前用户与退出

- `GET /api/auth/me`：拦截器已经把当前用户放进 request，方法直接用 `@RequestAttribute("currentUser")` 取出并返回，不需要再查数据库。
- `POST /api/auth/logout`：拦截器把当前 token 放进 request，方法调用 `AuthService.logout(token)`，再由 `TokenService.revoke` 删除。之后旧 token 再访问任何受保护接口都会 401。

### 4.7 CORS

`WebConfig.addCorsMappings` 对 `/api/**` 配置：

- `allowedOriginPatterns("*")`；
- 允许 `GET/POST/PUT/DELETE/OPTIONS`；
- 允许请求头，特别是 `Authorization` 和 `Content-Type`；
- `allowCredentials(false)`（当前前端使用 token 请求头，不依赖 Cookie）。

如果以后前端使用 Cookie，需要改成明确的 origin 并开启 credentials；现在不需要。

### 4.8 健康检查

`GET /api/health` 不需要登录，返回 `code=0`、`message="服务正常"`、`data="UP"`。部署后 E 和运维可以用它判断进程是否正常，不需要先登录。

### 4.9 OpenAPI 配置

`OpenApiConfig` 注册一个 OpenAPI Bean，增加 `bearerAuth` 安全方案：`type=HTTP`、`scheme=bearer`、`bearerFormat=UUID`。Swagger UI 里可以填写 token，方便 B/C/D 的接口调试。登录和健康检查本身不需要 token；文档里的全局安全说明只是告诉调用方业务接口需要 Bearer。

## 五、接口说明表

| 方法 | 路径 | 是否需要登录 | 请求 | 成功响应 |
|---|---|---|---|---|
| POST | `/api/auth/login` | 否 | `{"username":"admin","password":"123456"}` | `data` 包含 `token`、`user` |
| GET | `/api/auth/me` | 是 | Header `Authorization: Bearer <token>` | `data` 为当前用户 |
| POST | `/api/auth/logout` | 是 | 同上 | `message="退出成功"` |
| GET | `/api/health` | 否 | 无 | `message="服务正常"`，`data="UP"` |

登录请求和响应示例：

```json
{
  "username": "admin",
  "password": "123456"
}
```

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

## 六、登录与鉴权流程图

```mermaid
sequenceDiagram
    participant U as 浏览器/Apifox
    participant I as AuthInterceptor
    participant C as AuthController
    participant S as AuthService
    participant M as UserMapper
    participant D as MySQL
    participant T as TokenService

    U->>C: POST /api/auth/login (username,password)
    C->>S: login(LoginRequest)
    S->>M: selectByUsername
    M->>D: SELECT ... FROM sys_user
    D-->>M: 用户行（含 BCrypt 密码）
    M-->>S: SysUser
    S->>S: passwordEncoder.matches
    alt 用户不存在或密码错误
        S-->>C: BusinessException("用户名或密码错误")
        C-->>U: Result(code=1)
    else 密码正确但禁用
        S-->>C: BusinessException("账号已被禁用")
        C-->>U: Result(code=1)
    else 登录成功
        S->>T: issue(LoginUser)
        T-->>S: token
        S-->>C: LoginResponse(token,user)
        C-->>U: Result(code=0,data)
    end

    U->>I: 访问 /api/emp/page (Bearer token)
    I->>T: parse(token)
    alt token 无效/过期/已退出
        I-->>U: HTTP 401, code=401
    else token 有效
        I->>C: 放行，写入 currentUser
        C-->>U: 业务结果
    end
```

## 七、业务规则、安全考虑和已知限制

### 业务规则

- 初始账号 `admin / 123456`；
- 密码使用 BCrypt 存储和比对；
- 登录失败统一提示“用户名或密码错误”；
- 禁用账号密码正确时提示“账号已被禁用”；
- token 使用 UUID，有效期 12 小时；
- 登录、健康检查不需要 token，其余 `/api/**` 需要；
- token 无效、过期、退出后返回 HTTP 401；
- 退出后旧 token 立即失效；
- 当前没有角色权限细分，所有已登录用户都能操作员工、部门；
- 当前没有登录失败次数限制、验证码、修改密码、登录日志。

### 安全考虑

- 不向前端返回 `SysUser.password`，使用单独的 `LoginUser`；
- 数据库查询使用 `#{}`，不使用 `${}`；
- 登录失败不暴露账号是否存在；
- 全局异常不把 SQL、堆栈返回给前端，详细异常写日志；
- token 放内存，退出即删，避免 JWT 无法撤销的问题；
- 前端使用 `localStorage` 保存 token，收到 401 清理登录态；这是课程项目实现，生产环境应评估 XSS 风险，改用 HttpOnly Cookie 等方案。

### 已知限制

- token 只保存在单机内存，服务重启或切换实例需要重新登录；
- 没有角色鉴权，`role` 只是返回字段；
- 没有 token 自动续期；
- 没有密码修改、登录日志、失败次数限制、验证码；
- 没有多设备登录限制；同一用户多次登录会产生多个有效 token；
- 过期 token 只在被访问时清理，没有定时清理任务；
- CORS 使用 `allowedOriginPatterns("*")`，生产环境应配置明确域名。

## 八、测试与验收用例

> 执行情况：本人在临时 Maven 工程中完成 A 模块编译和 8 个单元测试：`TokenServiceTest` 2 个、`AuthServiceTest` 4 个、`AuthInterceptorTest` 2 个，全部通过（Spring Boot 4.0.11、MyBatis 4.0.1、springdoc 3.0.3，Java 17 编译目标）。合入团队 develop 后整个项目 `mvn test` 共 40 个测试通过（A 8 个 + B 员工模块 32 个）。由于当前目录没有 F 的 MySQL 和 admin 初始哈希，登录接口的真实数据库端到端测试、真实 HTTP 401 端到端测试、`PasswordSeedTest` 仍需在集成环境由 E/F 配合执行；下表给出验收设计，不虚构未执行的接口测试结果。

| 编号 | 场景 | 请求 | 预期 |
|---|---|---|---|
| A-01 | 健康检查无需登录 | `GET /api/health`，无 token | HTTP 200，`code=0`，`data="UP"` |
| A-02 | 管理员登录成功 | `POST /api/auth/login`，body `{"username":"admin","password":"123456"}` | HTTP 200，`code=0`，返回 token 和 user，user 中不含 password |
| A-03 | 密码错误 | 登录，password 改为 `wrong` | HTTP 200，`code=1`，`message="用户名或密码错误"` |
| A-04 | 禁用账号 | 登录一个 `status=0` 的账号，密码正确 | HTTP 200，`code=1`，`message="账号已被禁用"` |
| A-05 | 未登录访问业务接口 | `GET /api/auth/me` 或 `/api/emp/page`，不带 token | HTTP 401，`code=401`，`message="未登录或登录已过期"` |
| A-06 | 登录后访问当前用户 | 先登录拿 token，再 `GET /api/auth/me` 带 Bearer | HTTP 200，`code=0`，返回当前用户信息 |
| A-07 | 退出后旧 token 失效 | 登录 → `POST /api/auth/logout` → 再用旧 token 调 `/api/auth/me` | 退出返回 `code=0`；旧 token 返回 HTTP 401 |
| A-08 | JSON 格式错误 | `POST /api/auth/login`，body 缺引号/逗号 | HTTP 200，`code=1`，`message="请求体格式错误，请检查 JSON 格式"` |
| A-09 | 参数为空 | 登录 body `{"username":"","password":""}` | HTTP 200，`code=1`，提示“用户名不能为空”或“密码不能为空” |
| A-10 | token 过期/无效 | 使用不存在或已过期的 token 访问 `/api/auth/me` | HTTP 401，`code=401` |

测试代码组织建议（由 E 统筹）：

- `TokenServiceTest`：`issue` 后 `parse` 能拿到同一个用户；`revoke` 后 `parse` 返回 null；空 token/不存在 token 返回 null。
- `PasswordSeedTest`：读取 admin 的 BCrypt 哈希，验证 `matches("123456", hash)` 为 true（具体哈希由 F 的 `empdb.sql` 提供）。
- `AuthServiceTest`：使用 Mockito 模拟 `UserMapper`、`PasswordEncoder`、`TokenService`，覆盖登录成功、密码错误、账号禁用。
- 接口验收：A-02、A-03、A-05、A-07。

## 九、与其他模块的协作关系

- **与 F**：F 提供 `sys_user` 表、admin 初始数据和数据库连接参数；A 不修改表结构。F 的密码字段必须是 BCrypt 哈希，否则 `passwordEncoder.matches` 会失败。
- **与 B/C/D**：它们使用 `Result` 统一返回、`BusinessException` 统一业务错误、`Result.page` 分页；它们的 `/api/emp/**`、`/api/dept/**`、`/api/stat/**` 自动被 `AuthInterceptor` 保护，不需要自己解析 token。
- **与 E**：E 负责 `pom.xml`（validation、security-crypto、springdoc）、`application.properties`、测试、CI、部署；E 的前端登录页调用登录接口，token 存 `localStorage`，401 时清除并回登录页。
- **与 Swagger/OpenAPI**：`OpenApiConfig` 提供 Bearer 方案；B/C/D 的 Controller 正常写 Swagger 注解即可。

## 十、个人工作总结与学习收获

本人负责 A 模块后，最大的收获是理解了“公共基础”为什么重要。以前写接口只关注一个接口能不能返回数据；这次要先定义 `Result`，再让 B/C/D 都按这个格式返回，还要把异常、登录、拦截器、CORS 统一处理。公共接口一旦定错，后面所有模块都要返工。

第二个收获是理解了“认证”和“授权”的区别。当前只做登录认证：确认你是谁；没有做角色权限：没有限制某个人只能做什么。`role` 虽然返回了，但目前只是展示，不是权限控制。这一点在答辩时要讲清楚，不能把“登录成功”说成“所有权限都通过了”。

第三个收获是理解了 token 内存存储的取舍。JWT 可以把用户信息放在签名 token 里，服务端不用存；但退出后要做到立即失效比较麻烦。用 `ConcurrentHashMap` 实现 UUID token，退出删除很直接，代价是重启后要重新登录、不能多实例共享。课程项目选择简单、可验证的方案，这是合理的工程取舍。

第四个收获是安全习惯：密码要 BCrypt、不返回密码、SQL 用 `#{}`、登录失败不暴露账号是否存在、异常不返回堆栈、token 不写日志。这些不是“高级功能”，而是最基本的工程底线。

## 十一、3 分钟答辩提纲

1. **开场（20 秒）**：本人负责 A 模块，登录认证与公共基础；分支 `feature/auth-foundation`，评审人 F。
2. **公共基础（50 秒）**：`Result` 五个字段和 code 含义；全局异常处理覆盖业务异常、参数校验、JSON、数据冲突和兜底 500；B/C/D 都复用。
3. **登录（50 秒）**：`sys_user` → `UserMapper` 按用户名查询 → BCrypt 比对 → 检查 status → 生成 `LoginUser` → `TokenService.issue` → 返回 token + user；错误统一“用户名或密码错误”。
4. **鉴权（40 秒）**：`AuthInterceptor` 拦截 `/api/**`，放行登录和健康检查；解析 `Bearer` token；失败 HTTP 401；成功把 currentUser 放入 request；退出 `revoke` 后旧 token 失效。
5. **配置与协作（30 秒）**：WebConfig CORS、OpenApiConfig Bearer、HealthController 健康检查；依赖 F 的表、E 的依赖和测试；B/C/D 复用统一响应。
6. **收尾（10 秒）**：已知限制：token 内存、12 小时、重启失效；没有角色权限细分；后续可以换 Redis/更细权限，但当前课程范围先保证功能正确。

## 十二、可能被问到的问题及答案要点

**问 1：为什么返回 `code` 又要返回 `flag`？**
答：`code` 给程序细分状态，`flag` 给前端快速判断成功/失败。`code=0` 时 `flag=true`；业务失败 `code=1`、`flag=false`；401 和 500 也按约定返回 false。

**问 2：为什么登录失败都提示“用户名或密码错误”？**
答：避免攻击者通过不同提示判断账号是否存在。账号不存在和密码错误使用同一提示。密码正确但账号被禁用时提示“账号已被禁用”，因为这时账号存在性已经被密码验证过了。

**问 3：token 为什么用 UUID 不用 JWT？**
答：课程要求退出后旧 token 立即失效。UUID + 内存 map 在退出时直接删除，简单可靠；JWT 需要黑名单或短过期时间才能撤销。缺点是内存 token 重启失效、不能多实例共享。

**问 4：token 12 小时怎么实现？**
答：`TokenService` 保存每个 token 的 `expiresAt`，`parse` 时判断当前时间是否已经超过；过期就删除并返回 null，拦截器收到 null 返回 401。

**问 5：为什么用 `ConcurrentHashMap`？**
答：登录和请求可能并发访问 token；普通 `HashMap` 不是线程安全的。`ConcurrentHashMap` 支持并发读写，适合这个场景。

**问 6：拦截器为什么放行 `/api/auth/login` 和 `/api/health`？**
答：登录前还没有 token；健康检查用于部署后检查服务是否存活，不应要求登录。其他 `/api/**` 必须带 token。

**问 7：CORS 为什么允许 `Authorization` 头？**
答：前端用 `Authorization: Bearer` 传 token，这个头不是简单请求头，需要 CORS 允许；如果不允许，浏览器会拦截请求。

**问 8：为什么用 `@RestControllerAdvice`？**
答：它是全局异常处理，统一把异常转成 `Result`，避免每个 Controller 都写 try/catch，也避免把异常堆栈暴露给前端。

**问 9：`@Valid` 和 `@NotBlank` 的关系？**
答：`@NotBlank` 标在 DTO 字段上定义规则，`@Valid` 标在 Controller 参数上触发校验；校验失败会抛 `MethodArgumentNotValidException`，由全局异常处理返回第一条提示。

**问 10：为什么 `AuthInterceptor` 不直接查数据库？**
答：每个请求都查数据库代价高；登录时已经把用户信息放进 token 对应的内存对象，拦截器只需解析 token 取用户。token 失效/退出由 `TokenService` 维护。

**问 11：如果 token 过期了，旧 token 还能用吗？**
答：不能。`parse` 判断过期后返回 null，拦截器返回 HTTP 401；过期 key 会在访问时清理。

**问 12：为什么 `LoginUser` 不包含 password？**
答：返回对象只给前端展示需要的字段；密码是敏感信息，绝不返回。数据层 `SysUser` 含 password 用于登录比对，Controller 返回的是转换后的 `LoginUser`。

**问 13：如果数据库里 admin 密码哈希不对，会怎么样？**
答：`passwordEncoder.matches` 返回 false，登录提示“用户名或密码错误”。这时要检查 F 的 `empdb.sql` 中密码是否为 `123456` 的 BCrypt 哈希，而不是明文。

**问 14：现在有角色权限吗？**
答：没有。当前所有登录用户都能访问员工、部门、统计接口；`role` 只是返回字段。若后续要做权限，需要在拦截器或方法级权限中根据 role 判断，这超出当前 A 模块范围。



