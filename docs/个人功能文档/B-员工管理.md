# 企业人事管理系统——员工管理模块个人功能文档

| 项目 | 内容 |
|---|---|
| 姓名 | 【待补充】 |
| 学号 | 【待补充】 |
| 模块 | B 员工管理 |
| 分支 | `feature/employee` |
| 评审人 | C |
| 当前状态 | B 模块代码已随 PR #1 合并到 `develop`；2026-12-28 晚将 `origin/develop`（`0186c92`，含 F 的 `sql/empdb.sql` 与 D 的统计模块）合并回 `feature/employee`（本地合并提交 `8fe33d9`）后，全量单元测试 67 个通过（其中 `EmpServiceTest` 32 个）；已在本机 MySQL 9.6.0 上用 F 的种子数据完成数据库接口验收，T01–T29 共 29 条全部通过；目标 MySQL 8.4 容器与页面整体验收仍由 E 统筹【待补充】 |

> 说明：本文档依据 `feature/employee` 分支中的真实代码编写。B 分支早期为保证独立编译曾创建最小启动骨架及部分公共依赖的临时桩；这些临时文件现已分别由 A/C/E 的正式实现替换，不再属于本人负责内容；依赖 F 的数据库接口联调已完成（见第八节），仅剩 E 统筹的目标 MySQL 8.4 容器与浏览器整体验收。

## 一、模块简介

企业人事管理系统是一个基于 Spring Boot 的单体应用，后端采用 Controller → Service → Mapper 三层结构，数据库为 MySQL，前端使用原生 HTML + CSS + JavaScript。系统按A、B、C、D、E、F 六人分工，本人负责其中的 **B 员工管理模块**。

员工管理在整个人事系统中处于核心位置：员工是最基础的业务数据，部门管理需要知道每个部门有多少员工，数据统计需要员工人数和工资数据，前端页面需要员工列表、详情和表单。员工管理模块负责员工信息的分页查询、多条件筛选、详情、新增、修改、删除、批量删除，以及工号自动生成和关系校验。

本模块使用的主要技术点包括：

- Spring Boot 4.0.11，Java 17 编译目标；
- MyBatis 4.0.1，XML 映射文件与动态 SQL；
- MySQL 8.4；
- Jakarta Validation（`@Valid`、`@NotBlank`、`@Size`、`@NotNull`、`@Digits`、`@DecimalMin`）；
- Spring 声明式事务（`@Transactional`）；
- 统一响应 `Result` 与统一异常处理（由 A 负责，已使用 A 的正式实现）。

工资单位为元，不是美元。员工模块不实现登录、部门增删改查、统计、前端页面、测试工程和部署，这些分别属于其他成员。

## 二、本人负责的文件范围和职责

### 2.1 本人负责的代码

| 文件 | 职责 |
|---|---|
| `src/main/java/com/example/demo/controller/EmpController.java` | 接收 HTTP 请求、触发参数校验、调用 Service、包装统一响应 |
| `src/main/java/com/example/demo/service/EmpService.java` | 员工业务规则、分页、部门/上级校验、工号生成、删除保护和批量删除事务 |
| `src/main/java/com/example/demo/mapper/EmpMapper.java` | 员工数据访问接口 |
| `src/main/resources/mapper/EmpMapper.xml` | 员工 SQL、动态 SQL、联表查询、分页、批量删除 |
| `src/main/java/com/example/demo/entity/Emp.java` | 员工实体及展示字段 |
| `src/main/java/com/example/demo/dto/EmpQuery.java` | 分页查询条件 |
| `src/main/java/com/example/demo/dto/EmpSaveRequest.java` | 新增/修改请求及参数校验注解 |
| `src/main/java/com/example/demo/dto/PageResult.java` | 分页结果 |
| `src/main/java/com/example/demo/dto/BatchDeleteRequest.java` | 批量删除请求 |
| `src/main/java/com/example/demo/dto/EmpOption.java` | 员工下拉选项 |

本人还维护本模块的接口说明、自测用例和个人功能文档：

- `docs/接口说明/B-员工管理.md`
- `docs/测试用例/B-员工管理.md`
- `docs/个人功能文档/B-员工管理.md`

### 2.2 依赖其他成员、不属于本人最终职责的文件

以下文件由其他成员负责。B 分支早期为保证独立编译曾临时创建其中的最小骨架或桩文件，后来已分别由对应负责人的正式实现替换；当前仓库中保留的是正式版本，不能算作本人负责的最终公共实现。

| 文件 | 负责人 | 当前说明 |
|---|---|---|
| `src/main/java/com/example/demo/common/Result.java` | A | 正式统一响应，字段为 `code`、`flag`、`message`、`data`、`count` |
| `src/main/java/com/example/demo/exception/BusinessException.java` | A | 正式业务异常，默认业务错误码为 1 |
| `src/main/java/com/example/demo/exception/GlobalExceptionHandler.java` | A | 正式全局异常处理，负责业务异常、参数校验异常、JSON 格式错误、数据完整性异常等的统一转换 |
| `src/main/java/com/example/demo/interceptor/AuthInterceptor.java`、`config/WebConfig.java`、`service/TokenService.java` 等 | A | 登录拦截与 token 鉴权：对 `/api/**` 生效（登录、健康检查除外），未登录返回 HTTP 401 |
| `src/main/java/com/example/demo/entity/Dept.java`、`mapper/DeptMapper.java`、`resources/mapper/DeptMapper.xml` 等 | C | 正式部门实体、Mapper 与 SQL；B 通过 `DeptMapper.selectByDeptno` 校验部门是否存在 |
| `pom.xml`、`src/main/resources/application.properties`、`src/main/java/com/example/demo/DemoApplication.java` 等 | E | 构建、启动与工程配置 |

> 说明：B 分支早期的临时桩已在 A/C/E 合并后移除替换，当前 B 模块代码只调用上述正式实现，不再包含 `TODO` 标记的临时公共类。

### 2.3 与其他成员的职责边界

- **A**：负责统一响应 `Result`、全局异常、登录认证、token、拦截器和 401 处理。本模块在 Controller 中使用 `Result`，在 Service 中抛出 `BusinessException`，不自己实现登录逻辑。
- **C**：负责部门实体、部门 Mapper、部门增删改查和部门人数统计。本模块通过 `DeptMapper.selectByDeptno` 校验部门是否存在；同时 C 在删除部门时需要检查员工数据，因此 C 需要了解 `emp.deptno` 的业务含义。
- **F**：负责 `sql/empdb.sql`、`dept`/`emp`/`sys_user` 三张表结构、初始数据、数据库账号和连接参数。本人负责 `emp` 表业务字段含义、员工业务逻辑和 Mapper SQL；数据库容器、表结构审核和连接配置由 F 负责。
- **E**：负责 `pom.xml`、`application.properties`、前端页面、测试组织、CI、Docker、Linux 部署等。本模块依赖 E 配置 MyBatis 的 `mapper-locations`、数据库连接和跨域等公共配置。
- **D**：负责数据统计，只读取员工和部门数据，不修改员工数据。本模块不实现统计接口。

## 三、功能清单

| 功能 | 接口 | 实现位置 |
|---|---|---|
| 员工分页与多条件查询 | `POST /api/emp/page` | `EmpController.page`、`EmpService.page`、`EmpMapper.countPage`、`EmpMapper.selectPage` |
| 姓名、岗位模糊查询 | 分页查询条件 `ename`、`job` | `EmpMapper.xml` 的 `empQueryWhere` 片段 |
| 部门、薪资区间筛选 | 分页查询条件 `deptno`、`minSal`、`maxSal` | `EmpMapper.xml` 动态条件 |
| 员工下拉选项 | `GET /api/emp/options` | `EmpController.options`、`EmpService.options` |
| 员工详情 | `GET /api/emp/{empno}` | `EmpController.detail`、`EmpService.detail` |
| 新增员工 | `POST /api/emp/add` | `EmpController.add`、`EmpService.add` |
| 修改员工 | `POST /api/emp/update` | `EmpController.update`、`EmpService.update` |
| 删除员工 | `POST /api/emp/delete/{empno}` | `EmpController.delete`、`EmpService.delete` |
| 批量删除 | `POST /api/emp/batchDelete` | `EmpController.batchDelete`、`EmpService.batchDelete` |
| 工号自动生成 | 新增时 `empno` 为空 | `EmpService.nextEmpno`、`EmpMapper.selectMaxEmpno` |
| 部门、上级、工号校验 | 新增/修改时 | `EmpService.checkDepartment`、`checkManager`、`add` |
| 有下属员工删除保护 | 删除/批量删除 | `EmpService.delete`、`batchDelete`、`EmpMapper.countChildren` |
| 分页先 COUNT 再 LIMIT | 分页查询 | `EmpService.page` |
| 分页越界修正 | 页码超过最后一页 | `EmpService.page` |
| 动态 SQL 与联表 | 查询 | `EmpMapper.xml` |
| 批量删除原子性 | 批量删除 | `EmpService.batchDelete` 的 `@Transactional` |

## 四、员工分页查询详细说明

### 4.1 查询字段

`EmpQuery` 对应分页查询请求体：

| 字段 | 含义 | 默认/规则 |
|---|---|---|
| `pageNum` | 页码 | 默认 1；小于 1 按 1 |
| `pageSize` | 每页条数 | 默认 8；小于 1 按 8；最大 100 |
| `ename` | 姓名 | 模糊查询 |
| `job` | 岗位 | 模糊查询 |
| `deptno` | 部门编号 | 精确查询 |
| `minSal` | 最低工资 | 含边界，单位元 |
| `maxSal` | 最高工资 | 含边界，单位元 |

`minSal` 大于 `maxSal` 时，`EmpService.page` 直接抛出 `BusinessException("最低工资不能大于最高工资")`，不会继续查数据库。查询前会对 `ename`、`job` 做去除首尾空格处理，空字符串按“不传该条件”处理。

### 4.2 一条分页请求的调用链

一条 `POST /api/emp/page` 请求大致经过：

```text
浏览器 / Apifox
  │ POST /api/emp/page，JSON 请求体
  ▼
A 的登录拦截器（校验 token；未登录返回 401）
  ▼
DispatcherServlet（Spring MVC 分发请求）
  ▼
EmpController.page(@RequestBody EmpQuery query)
  │ 接收 JSON，调用 Service；不写 SQL、不写业务规则
  ▼
EmpService.page(query)
  │ 归一化分页参数、校验工资区间、先 COUNT、再计算 LIMIT、越界修正
  ▼
EmpMapper.countPage(q)  →  EmpMapper.xml 的 countPage
  │ 得到 total
  ▼
EmpMapper.selectPage(q, offset, pageSize)  →  EmpMapper.xml 的 selectPage
  │ 得到当前页的 Emp 列表；SQL 中联表带出 dname、mgrName
  ▼
PageResult<Emp>
  │ 包装成 Result，设置 count = total
  ▼
返回 JSON
```

各层的职责如下：

- **Controller**：使用 `@RequestBody(required = false)` 接收请求体，调用 `empService.page(query)`，把 `PageResult` 放入 `Result`，并把 `Result.count` 设为总条数。Controller 不写 SQL 和业务条件。
- **Service**：处理“页码默认值、页大小上限、工资区间合法性、最后一页修正、先查总数再查列表”等业务。
- **Mapper**：只负责执行 SQL。方法签名是 `countPage(@Param("q") EmpQuery query)`、`selectPage(@Param("q") EmpQuery query, @Param("offset") long offset, @Param("pageSize") int pageSize)`。
- **MyBatis XML**：把接口方法和 SQL 对应起来，通过动态 SQL 拼接查询条件，通过 `LEFT JOIN` 带出部门名和上级名。

### 4.3 动态 SQL

`EmpMapper.xml` 中把查询条件抽成了 `<sql id="empQueryWhere">` 片段，分页查询和计数查询共用：

```xml
<sql id="empQueryWhere">
    <where>
        <if test="q.ename != null and q.ename != ''">
            AND e.ename LIKE CONCAT('%', #{q.ename}, '%')
        </if>
        <if test="q.job != null and q.job != ''">
            AND e.job LIKE CONCAT('%', #{q.job}, '%')
        </if>
        <if test="q.deptno != null">
            AND e.deptno = #{q.deptno}
        </if>
        <if test="q.minSal != null">
            AND e.sal &gt;= #{q.minSal}
        </if>
        <if test="q.maxSal != null">
            AND e.sal &lt;= #{q.maxSal}
        </if>
    </where>
</sql>
```

动态 SQL 的作用是：同一个 Mapper 方法可以处理不同组合的条件。比如只传 `deptno` 时只拼接部门条件，传 `ename` 和工资区间时拼接三个条件。`<where>` 标签会自动处理开头的 `AND`，当没有任何条件时不会生成空的 `WHERE` 子句。这样不需要为每个条件组合单独写一条 SQL，减少了重复代码。

### 4.4 分页实现

分页的核心思路是“先查总数，再只取当前页”：

1. `EmpService.page` 先调用 `empMapper.countPage(q)`，得到总记录数 `total`。
2. 计算总页数：`totalPages = total == 0 ? 1 : (total + pageSize - 1) / pageSize`。
3. 如果请求的 `pageNum` 大于 `totalPages`，把它改成 `totalPages`，也就是自动回到最后一页。
4. 计算偏移量：`offset = (pageNum - 1) * pageSize`。
5. 调用 `empMapper.selectPage(q, offset, pageSize)`，XML 中使用 `LIMIT #{offset}, #{pageSize}`。
6. 把结果包装成 `PageResult`，包含 `list`、`total`、`pageNum`、`pageSize`。
7. Controller 再把总条数写入统一响应的 `count` 字段。

举例：默认每页 8 条，总数为 14 时，总页数为 2。如果请求 `pageNum=5`，Service 会把页码改为 2，再执行 `LIMIT 8, 8`，返回剩余 6 条。

之所以要单独 `COUNT`，是因为 `LIMIT` 只返回当前页的数据，前端仍需要总条数来显示总页数。先查总数再查当前页，逻辑清晰，也便于区分“查询条件没有命中”和“页码越界”。

### 4.5 部门名和上级名的联表查询

员工表 `emp` 只保存 `deptno` 和 `mgr` 的编号，不直接保存部门名和上级姓名。为了让页面直接拿到可读信息，`EmpMapper.xml` 使用：

```sql
SELECT e.empno, e.ename, e.job, e.mgr, e.hiredate, e.sal, e.comm,
       e.deptno, e.create_time, e.update_time,
       d.dname AS dname,
       m.ename AS mgr_name
FROM emp e
LEFT JOIN dept d ON d.deptno = e.deptno
LEFT JOIN emp m ON m.empno = e.mgr
```

- `LEFT JOIN dept`：用员工当前部门编号找到部门名称，放到 `Emp.dname`。
- `LEFT JOIN emp m`：把员工表当成“上级表”，用 `m.empno = e.mgr` 找到上级姓名，放到 `Emp.mgrName`。
- 使用 `LEFT JOIN` 而不是 `INNER JOIN`，是为了当没有上级（`mgr` 为空）时不把这条员工记录丢掉；即使部门数据异常，员工记录也不会因为连接不到部门而消失。
- XML 中使用 `<resultMap id="EmpResultMap">` 把 `mgr_name`、`create_time` 等列名映射到实体的 `mgrName`、`createTime`，不依赖数据库列的驼峰转换。

### 4.6 为什么使用 `#{}` 而不是 `${}`

`#{}` 会被 MyBatis 转换成 PreparedStatement 的占位符 `?`，参数值通过 JDBC 绑定传入数据库，不会被拼成 SQL 语句的一部分。这样即使用户输入 `' OR 1=1 --`，它也只是一个普通字符串值，不会改变 SQL 的结构。

`${}` 会直接把字符串拼接到 SQL 文本中，如果用户能控制内容，就可能造成 SQL 注入。本模块的查询条件、插入字段、删除参数全部使用 `#{}`，没有使用 `${}`。

## 五、新增、修改、删除、批量删除详细说明

### 5.1 新增员工 `POST /api/emp/add`

`EmpController.add` 接收 `@Valid @RequestBody EmpSaveRequest`。`@Valid` 会触发 `EmpSaveRequest` 上的校验注解，例如：

- `@NotBlank`：姓名、岗位不能为空白；
- `@Size(max = 20)`：姓名、岗位不超过 20 个字符；
- `@NotNull`：入职日期、部门不能为空；
- `@DecimalMin("0")`、`@Digits(integer = 5, fraction = 2)`：工资和奖金不能为负，最多 5 位整数、2 位小数。

如果校验失败，Spring 会抛出参数校验异常，由 A 的正式 `GlobalExceptionHandler` 转成统一响应：HTTP 200、`code=1`、`flag=false`，`message` 为第一条字段校验提示（例如“姓名不能为空”）。

进入 `EmpService.add` 后：

1. 校验部门存在：调用 `checkDepartment`，内部使用 `deptMapper.selectByDeptno(deptno)`；查不到时抛出“部门不存在”。
2. 决定工号：
   - 请求没有传 `empno`：调用 `nextEmpno`，通过 `empMapper.selectMaxEmpno()` 查询 `COALESCE(MAX(empno), 0)`，再加 1；
   - 请求传了 `empno`：先调用 `empMapper.selectById(empno)` 检查是否已存在，存在则抛出“工号已存在”。
3. 校验上级：`checkManager` 在 `mgr` 不为空时检查它是否存在、是否等于本人工号；等于本人时抛出“上级不能是本人”，不存在时抛出“上级员工不存在”。
4. 把请求字段组装成 `Emp`，调用 `empMapper.insert(emp)`。
5. 插入后调用 `detail(empno)` 重新查询并返回完整员工信息，这样响应里有联表得到的部门名、上级姓名和创建时间。

工号自动生成采用的是“当前最大工号 + 1”。主键本身有唯一约束，如果并发情况下两个人同时算出同一个工号，后插入的一方会触发主键冲突；`add` 中捕获 `DuplicateKeyException` 并转换成“工号已存在，请重试”的业务提示。当前没有做额外的并发号段方案，这一点是已知限制。

### 5.2 修改员工 `POST /api/emp/update`

修改流程与新增类似，但有以下区别：

- `empno` 必填，由 `EmpService.update` 检查；没有传时提示“工号不能为空”。
- 先用 `selectById` 确认员工存在，不存在提示“员工不存在”。
- 修改不会改变主键。SQL 的 `UPDATE emp SET ... WHERE empno = #{empno}` 中，`empno` 只作为定位条件。
- 修改同样校验部门存在、上级存在、上级不能是本人。
- `update` 会更新 `ename`、`job`、`mgr`、`hiredate`、`sal`、`comm`、`deptno`，并把 `update_time` 设置为 `NOW()`；`create_time` 不变。
- `mgr`、`sal`、`comm` 传空时，会按空值写入数据库，也就是清空上级/工资/奖金。前端表单应提交完整字段。

### 5.3 删除员工 `POST /api/emp/delete/{empno}`

`EmpService.delete` 先检查员工是否存在，然后调用 `empMapper.countChildren(empno)` 统计“以该员工为上级”的直接下属数量。SQL 是：

```sql
SELECT COUNT(*)
FROM emp
WHERE mgr = #{empno}
```

如果数量大于 0，抛出“该员工下还有 N 名下属，不能删除”，不会执行删除。只有数量为 0 时才调用 `deleteById`。

这里只检查直接下属。比如某员工有下级，下级又有下级，删除该员工时仍然会被拒绝，因为直接下级数量大于 0；如果先删除所有下级，该员工就可以被删除。本次没有实现文档未要求的“上级关系循环”检查。

### 5.4 批量删除 `POST /api/emp/batchDelete`

请求体是 `BatchDeleteRequest`，其中 `empnos` 是工号列表。`EmpService.batchDelete` 的规则：

1. 列表为空或 `null`：抛出“批量删除列表不能为空”。
2. 使用 `LinkedHashSet` 去重，去重后数量超过 100：抛出“批量删除最多 100 条”。
3. 逐个检查：
   - 工号为 `null` 或 `selectById` 查不到：抛出“批量删除数据中存在不存在的员工”；
   - 有直接下属：抛出“工号 X 下还有 N 名下属，不能删除”。
4. 所有检查都通过后，才调用 `empMapper.deleteBatch(empnos)`，XML 使用 `<foreach>` 生成 `IN (...)`。
5. 整个方法标注 `@Transactional(rollbackFor = Exception.class)`，任何一步抛出异常，本次批量删除都会回滚，不会只删掉一部分。

`@Transactional` 的作用是把一个 Service 方法中的多次数据库操作放在同一个事务里：要么全部成功，要么全部回滚。批量删除“任意一条失败，整个批次失败”的规则就是靠它保证的。`rollbackFor = Exception.class` 表示遇到异常时回滚，包括本模块抛出的 `BusinessException`。

## 六、业务规则与校验

| 规则 | 实现位置 | 说明/提示 |
|---|---|---|
| 姓名、岗位必填且最多 20 字符 | `EmpSaveRequest` 的 `@NotBlank`、`@Size` | 由 `@Valid` 触发，A 的 `GlobalExceptionHandler` 返回 HTTP 200 + `code=1` 及对应提示 |
| 入职日期、部门必填 | `EmpSaveRequest` 的 `@NotNull` | 同上 |
| 工资、奖金不能为负，最多 5 位整数 2 位小数 | `EmpSaveRequest` 的 `@DecimalMin`、`@Digits` | `sal`、`comm` 是否必填文档未明确，当前不强制必传 |
| 部门必须存在 | `EmpService.checkDepartment` | 使用 `DeptMapper.selectByDeptno`；提示“部门不存在” |
| 上级必须存在 | `EmpService.checkManager` | 使用 `EmpMapper.selectById`；提示“上级员工不存在” |
| 上级不能是本人 | `EmpService.checkManager` | 比较 `mgr` 与当前 `empno`；提示“上级不能是本人” |
| 工号不能重复 | `EmpService.add` 和主键约束 | 先查重，并发冲突时捕获 `DuplicateKeyException` |
| 新增不传工号自动生成 | `EmpService.nextEmpno` | `COALESCE(MAX(empno), 0) + 1` |
| 有下属不能删除 | `EmpService.delete`、`batchDelete` | 使用 `countChildren` 统计直接下属 |
| 批量删除原子性 | `@Transactional` | 任意失败整批回滚 |
| 批量删除最多 100 条 | `EmpService.batchDelete` | 去重后判断 |
| 分页页码越界修正 | `EmpService.page` | 调整到最后一页 |
| 工资区间倒置 | `EmpService.page` | 提示“最低工资不能大于最高工资” |
| 分页先 COUNT 再 LIMIT | `EmpService.page` | 先查总数，再查当前页 |
| SQL 注入防护 | `EmpMapper.xml` | 全部使用 `#{}`，不使用 `${}` |

需要特别说明的边界和当前约定：

- **`sal`、`comm` 的必填性**：总文档只明确“姓名、岗位、部门、入职日期必填”，没有明确工资、奖金必填，因此当前实现只校验非负和位数，不强制必传。若后续团队要求工资必填，需要和 A/E 确认后增加校验。
- **分页响应结构**：`data` 使用 `PageResult`（`list`、`total`、`pageNum`、`pageSize`），同时 `Result.count` 设置成总条数；E 的员工页面已按这些字段对接。
- **下拉选项字段**：当前返回 `empno`、`ename`、`job`、`deptno`、`dname`；E 的员工页面已按这些字段对接。
- **公共依赖已合并**：A 的正式 `Result`、异常处理、鉴权拦截器和 C 的正式 `DeptMapper` 已替换 B 早期的临时桩，B 无需再替换；依赖 F 的数据库接口联调已完成（见第八节）。
- **数据库时间字段**：F 的 `sql/empdb.sql` 中 `create_time`、`update_time` 有 `CURRENT_TIMESTAMP` 默认值；B 的 insert 显式写入 `NOW()`，update 只刷新 `update_time = NOW()`。本地联调验证插入、修改后的时间字段均能正常写入并返回。
- **工号并发生成**：`MAX + 1` 在并发下可能撞主键，当前只做冲突兜底，不保证严格连续或不冲突的并发号段。

## 七、接口请求和返回示例

> 以下示例用于说明请求和响应的结构；具体记录值以第八节的联调结果为准，示例中的姓名/工号仅作格式演示。统一响应由 A 负责，当前使用 A 的正式实现。

### 7.1 分页查询

请求：

```json
{
  "pageNum": 1,
  "pageSize": 8,
  "ename": "张"
}
```

响应结构：

```text
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {
    "list": [ /* Emp 字段见接口说明；由查询数据填充 */ ],
    "total": 总记录数,
    "pageNum": 1,
    "pageSize": 8
  },
  "count": 总记录数
}
```

按项目总文档的验收口径，默认查询的总数为 14、每页 8 条；`deptno=30` 返回 6 人；`ename="张"` 能匹配张三；`job="文"` 能匹配文员；工资 10000–16000 元返回吴磊、高强 2 人。以上已在 2026-12-28 晚的本地 MySQL 联调中逐项实测通过（见第八节及 `docs/测试用例/B-员工管理.md`）。

### 7.2 新增员工

请求（不传 `empno`）：

```json
{
  "ename": "示例员工",
  "job": "文员",
  "mgr": null,
  "hiredate": "2026-01-15",
  "sal": 8000.00,
  "comm": null,
  "deptno": 10
}
```

成功时 `data` 为新增后的员工详情，`empno` 由后台自动生成（当前最大工号 + 1），`message` 为“新增成功”。请求中的 `deptno=10` 是总文档中的财务部编号；示例姓名和工资仅用于演示格式。

### 7.3 业务错误

工资区间倒置：

```text
请求：{"minSal":16000,"maxSal":10000}

响应：
{
  "code": 1,
  "flag": false,
  "message": "最低工资不能大于最高工资",
  "data": null,
  "count": null
}
```

删除有下属的员工（以 7566 为例，种子数据中其下有 4 名下属）：

```text
请求：POST /api/emp/delete/7566

响应：
{
  "code": 1,
  "flag": false,
  "message": "该员工下还有 4 名下属，不能删除",
  "data": null,
  "count": null
}
```

其中 `N` 是 `countChildren(7566)` 的统计结果；本次种子数据实测 `N=4`，接口返回“该员工下还有 4 名下属，不能删除”。

### 7.4 员工下拉选项

请求：`GET /api/emp/options`

响应 `data` 是数组，每个元素包含 `empno`、`ename`、`job`、`deptno`、`dname`，按 `empno` 升序排列。

## 八、测试与验收用例

当前执行情况（2026-12-28 晚，`feature/employee` 合并 `origin/develop` `0186c92` 后的本地合并提交 `8fe33d9`）：

- **已完成（单元测试）**：执行 `mvn -B clean test`，全量 67 个测试通过（0 失败、0 错误、0 跳过）。本机环境为 Maven 3.9.6、JDK 27.0.1.0.3（Oracle），编译目标 Java 17。其中员工模块 `EmpServiceTest` 32 个用例，覆盖分页默认值、页码越界修正、页大小上限、薪资区间倒置、下拉与详情、自动工号、重复工号、部门/上级校验、修改、删除保护、批量删除去重与失败不删除等逻辑；`AuthInterceptorTest` 2 个用例覆盖缺少 token 返回 401 与有效 token 放行。
- **已完成（数据库接口验收）**：在本机 MySQL Server 9.6.0 上用 F 的 `sql/empdb.sql` 初始化 4 个部门、14 名员工、1 个系统用户，启动应用后用真实 HTTP 请求执行 T01–T29，共 29 条全部通过（另有登录前置检查 P00 通过）。测试后已重跑 `sql/empdb.sql` 恢复种子数据。目标版本 MySQL 8.4 的容器与浏览器整体验收仍由 E 统筹，结果【待补充】。

以下列出主要验收用例；完整 29 条用例（T01–T29）见 `docs/测试用例/B-员工管理.md`。

| 编号 | 场景 | 预期 | 实际结果 |
|---|---|---|---|
| 1 | 默认分页 `{}` | `count=14`，每页 8 条，`pageNum=1` | 通过：`count=14`，`list` 8 条 |
| 2 | `{"deptno":30}` | 返回 6 人 | 通过：`count=6` |
| 3 | `{"ename":"张"}` | 查询结果包含张三 | 通过：`count=1`，返回张三 |
| 4 | `{"job":"文"}` | 查询结果包含文员岗位 | 通过：`count=4`，均为文员 |
| 5 | `{"minSal":10000,"maxSal":16000}` | 返回吴磊、高强 2 人 | 通过：2 人（吴磊 14500、高强 15000） |
| 6 | `{"deptno":40}` | 返回 0 人，空列表 | 通过：`count=0`，`list` 为空 |
| 7 | 默认每页 8 条时请求 `{"pageNum":5}` | 自动回到第 2 页，返回 6 条 | 通过：`pageNum=2`，`list` 6 条 |
| 8 | `{"minSal":16000,"maxSal":10000}` | 提示“最低工资不能大于最高工资” | 通过：`code=1`，“最低工资不能大于最高工资” |
| 9 | 新增不传 `empno` | 自动生成当前最大工号 + 1 | 通过：生成 `empno=7935`（原最大 7934） |
| 10 | 新增重复工号、部门不存在、上级不存在、上级为本人 | 分别返回明确业务错误 | 通过：分别返回“工号已存在”“部门不存在”“上级员工不存在”“上级不能是本人” |
| 11 | 删除 7566 | 被拒绝，提示存在下属 | 通过：“该员工下还有 4 名下属，不能删除”，7566 仍存在 |
| 12 | 批量删除含不存在或有下属员工 | 整批失败，数据无变化 | 通过：整批失败，原数据保留 |
| 13 | 不带 token 访问分页接口 | 返回 HTTP 401 | 通过：HTTP 401，`code=401` |
| 14 | `GET /api/emp/options` | 返回全部员工下拉选项并按 `empno` 升序 | 通过：14 条，首条 7369、末条 7934 |

测试数据为 F 初始化后的 4 个部门、14 名员工。删除、新增、修改会改变数据，本次测试后已重跑 `sql/empdb.sql` 恢复种子数据。更完整的请求、实际结果摘要与联调环境见 `docs/测试用例/B-员工管理.md`。

## 九、与其他模块的协作关系

| 协作对象 | 依赖/提供的内容 | 对接状态与风险 |
|---|---|---|
| A | B 使用 A 的 `Result`、`BusinessException`、全局异常和登录拦截器；B 的接口都走 A 的鉴权，未登录由 A 返回 HTTP 401 | A 的正式实现已合并，B 已使用正式类并通过全量单元测试；`AuthInterceptorTest` 覆盖缺少 token 返回 401 |
| C | B 通过 `DeptMapper.selectByDeptno` 校验部门存在；C 删除部门时检查 `emp` 中是否有该部门员工 | C 的正式 `DeptMapper.selectByDeptno` 已合并，B 已调用正式方法并通过单元测试；部门种子数据由 F 初始化 |
| F | F 提供 `emp`、`dept` 表结构和初始数据；B 的 SQL 读取 `emp` 与 `dept`，写入 `emp` 的字段 | F 的 `sql/empdb.sql` 已合并（`0186c92`）；B 已用该脚本初始化并完成本地接口验收，字段可空性、外键/检查约束与种子数据均与 B 的 SQL 兼容；B 不修改 `sql/empdb.sql` |
| E | E 负责 `pom.xml`、`application.properties`、MyBatis `mapper-locations`、前端页面、测试组织、CI 和部署 | E 的正式配置、测试与前端已合并；E 已按 B 的 `PageResult`、`EmpOption` 字段和错误提示适配员工页面；工程文件归 E 维护 |
| D | D 的统计只读取员工/部门数据，不做员工写操作 | B 不实现统计接口；D 读取的字段以 F 的数据库结构为准 |

合并顺序为：F 数据库 → A 登录/公共基础 → C 部门 → B 员工 → D 统计 → E 前端、测试与部署。截至 2026-12-28 的实际情况：

1. A 的正式公共类、异常处理与鉴权拦截器已合并，B 分支的临时 `Result`/异常处理已被替换；
2. C 的正式 `DeptMapper` 已合并，B 分支的临时桩已被替换；
3. E 的正式 `pom.xml`、配置、前端与测试已合并，与 B 的接口字段已适配；
4. B 的 PR #1 已合并到 `develop`，CI 运行成功；2026-12-28 晚同步最新 `develop`（`0186c92`，含 F 数据库与 D 统计）后，本地 `mvn -B clean test` 67 个测试通过；
5. 已在本机 MySQL 9.6.0 上用 F 的 `sql/empdb.sql` 完成 T01–T29 的接口验收并回填结果；目标 MySQL 8.4 容器与整体页面验收仍待 E 统筹。

## 十、个人工作总结与学习收获

通过完成员工管理模块，我对分层开发和 MyBatis 有了更具体的理解。

第一，Controller、Service、Mapper 的职责不能混在一起。Controller 只负责接收参数和包装响应，如果直接把 SQL 写在 Controller 里，后续修改条件、加校验会变得很乱；Service 负责业务规则，比如分页越界、工号生成、删除保护；Mapper 只负责数据访问。把职责分开后，定位问题时先看是哪一层出问题，效率会更高。

第二，动态 SQL 不只是“少写几条 SQL”。使用 `<where>` 和 `<if>` 后，同一个 Mapper 方法可以处理各种条件组合，而且条件为空时不会多出 `WHERE` 或 `AND`。同时要注意：所有用户输入都必须用 `#{}` 绑定，不能为了拼接方便使用 `${}`；SQL 注入防护不是附加功能，而是写 SQL 时的基本要求。

第三，分页要先弄清楚两个动作：`COUNT` 负责总数，`LIMIT` 负责当前页。`LIMIT` 不能告诉你总数，所以需要先查总数；页码越界时如果不修正，页面会出现“已经到最后一页但列表为空”的体验问题。把 `total`、`pageNum`、`pageSize` 一起返回，前端才能正确显示分页组件。

第四，业务规则必须有明确的执行位置。比如“有下属不能删除”是业务规则，不应该只靠数据库报错，而要先在 Service 中用 `countChildren` 判断并给出清楚的中文提示；“批量删除要么全部成功要么全部失败”也是业务要求，需要用 `@Transactional` 把检查和删除放在同一个事务里。

第五，我也认识到当前实现的边界：工号自动生成采用 `MAX+1`，并发情况下可能冲突，目前只做了主键冲突兜底；`sal`、`comm` 是否必填、分页响应字段、下拉选项字段在文档中没有完全细化，需要和队友对齐；B 分支早期的临时桩已由 A/C/E 的正式实现替换。把这些不确定内容写清楚，比假装它们已经完成更重要。

数据库接口联调已于 2026-12-28 晚完成：用 F 的 `sql/empdb.sql` 在本地 MySQL 9.6.0 初始化后执行 T01–T29 全部通过，并已将真实结果回填到本文档和自测用例。目标版本 MySQL 8.4 的容器与页面整体验收仍由 E 统筹。

## 十一、3 分钟答辩提纲

1. **开场（约 20 秒）**
   - 我是 B，负责员工管理模块，分支 `feature/employee`，评审人 C。
   - 模块包含 7 个接口：分页、下拉、详情、新增、修改、删除、批量删除。
   - 后端按 Controller → Service → Mapper 三层实现，SQL 在 `EmpMapper.xml`。

2. **分页查询（约 50 秒）**
   - 讲解 `EmpQuery`：页码、页大小、姓名/岗位模糊、部门、薪资区间。
   - 讲解调用链：Controller 接收 JSON → Service 归一化参数 → Mapper 先 COUNT 再 LIMIT → XML 动态 SQL 和 LEFT JOIN → 返回 PageResult。
   - 举例：总数 14、每页 8 条，请求第 5 页时自动回到第 2 页。
   - 强调每个输入都用 `#{}`，不使用 `${}`。

3. **新增、修改、删除和批量删除（约 60 秒）**
   - 新增：`empno` 为空时取最大工号 + 1；校验部门、上级；上级不能是本人；工号不能重复。
   - 修改：`empno` 必填，不可改主键，刷新 `update_time`。
   - 删除：先用 `countChildren` 查直接下属；有下属拒绝删除，例如 7566。
   - 批量删除：去重后最多 100 条，逐条检查，`@Transactional` 保证任意失败整批回滚。
   - 参数校验使用 `@Valid` 和注解，业务规则在 Service 中。

4. **测试与协作（约 30 秒）**
   - 已执行 `mvn -B clean test`，全量 67 个单元测试通过，其中员工模块 `EmpServiceTest` 32 个；已用 F 的 `sql/empdb.sql` 在本机 MySQL 9.6.0 上完成 T01–T29 共 29 条接口验收并全部通过。
   - 依赖 A 的统一响应/鉴权、C 的部门数据、F 的数据库和 E 的配置测试；A/C/E 的正式实现已合并，早期临时桩已替换；目标 MySQL 8.4 容器与浏览器整体验收仍由 E 统筹，本文档不把本地 MySQL 9.6.0 的结果写成 8.4 已验证。
   - 完整测试用例见 `docs/测试用例/B-员工管理.md`。

5. **补充（约 20 秒）**
   - 说明当前限制：并发工号、字段必填性、接口字段约定需要和队友确认。

## 十二、可能被问到的问题及答案要点

### 1. 为什么分页要先查 COUNT 再查 LIMIT？

因为 `LIMIT` 只截取当前页的数据，拿不到总记录数；前端需要 `total` 来算总页数。先查总数，再按 `offset` 和 `pageSize` 查当前页，逻辑清晰，也便于处理页码越界。

### 2. 为什么使用 `#{}`，不用 `${}`？

`#{}` 使用 PreparedStatement 的 `?` 绑定参数，参数不会被拼进 SQL 文本，能防止 SQL 注入；`${}` 是字符串直接替换，用户输入可能改变 SQL 结构，不能用于查询值。

### 3. `LEFT JOIN` 在员工查询里有什么作用？

员工表只存部门编号和上级工号，不存部门名和上级姓名。`LEFT JOIN dept` 用来取部门名，`LEFT JOIN emp` 自连接用来取上级姓名。使用 `LEFT JOIN` 可以保留没有上级的员工记录，不会因为连接不到上级而丢失员工。

### 4. 工号自动生成是怎么实现的？有没有问题？

新增时如果不传 `empno`，就查询 `COALESCE(MAX(empno), 0)+1`。问题是并发新增时两个人可能算出同一个号；当前用数据库主键唯一约束兜底，插入冲突时捕获 `DuplicateKeyException`，返回“工号已存在，请重试”。这不是严格的并发号段方案。

### 5. 为什么有下属的员工不能删除？

员工表通过 `mgr` 字段表示上下级关系。如果删除一个被其他员工引用为上级的人，那些下级就会指向不存在的工号，数据关系不完整。所以删除前用 `countChildren` 查询 `mgr = 当前工号` 的记录数，大于 0 就拒绝删除。

### 6. 批量删除怎么保证“要么全成功，要么全失败”？

Service 方法加了 `@Transactional(rollbackFor = Exception.class)`。先逐个检查是否都存在、是否都有下属，全部通过才调用批量 `DELETE`；任何一个检查抛异常，事务回滚，前面的操作也不会生效。

### 7. `@Valid` 和 Service 的校验有什么区别？

`@Valid` 主要校验请求字段的格式和必填，例如姓名不能为空、工资不能为负、工资位数不能超限；Service 校验业务规则，例如工号是否重复、部门是否存在、上级是否存在、是否有下属。两者配合，不能只依赖前端或只依赖注解。

### 8. 为什么有临时桩？这些文件算你负责的吗？

仓库开始时只有 LICENSE，A 的公共类和 C 的部门类还没合并，B 无法独立编译和测试。为了让分支能先编译，我临时添加了 `Result`、异常处理、`DeptMapper`、最小启动骨架等，并加了 `TODO` 标记。它们分别由 A、C、E 负责，不算本人的最终交付内容；现在 A/C/E 的正式实现已合并并替换了这些临时桩，当前仓库中不再是临时版本。

### 9. 现在测试做完了吗？

已完成 `mvn -B clean test`，全量 67 个测试通过，其中员工模块 `EmpServiceTest` 32 个；并用 F 的 `sql/empdb.sql` 在本机 MySQL 9.6.0 上完成 T01–T29 共 29 条数据库接口验收，全部通过，结果已填入自测用例和个人文档第八节。单元测试使用 Mockito 模拟 Mapper，不连接数据库，二者不能互相替代。目标 MySQL 8.4 容器与浏览器整体验收仍待 E 统筹。

### 10. 员工分页的部门名和上级姓名是怎么返回的？

在 `selectPage` 和 `selectById` 的 SQL 中用 `LEFT JOIN` 连接 `dept` 和 `emp`，把 `d.dname`、`m.ename` 查出，再通过 `EmpResultMap` 映射到 `Emp` 的 `dname`、`mgrName` 字段。`dname` 和 `mgrName` 只用于查询展示，不写入 `emp` 表。

### 11. 分页参数不传或传得很大时会怎样？

`pageNum` 不传或小于 1 时按 1；`pageSize` 不传或小于 1 时按 8，最大限制为 100；页码超过最后一页时自动改为最后一页。这样既避免负数、过大参数导致 SQL 问题，也避免页面出现空页。

### 12. 为什么修改员工不允许修改 `empno`？

`empno` 是主键，其他表可能通过 `mgr` 引用它。如果允许修改主键，会破坏上下级关系和其他数据的引用。所以 `empno` 只用于定位记录，不参与 `SET` 更新。

### 13. 为什么金额不用 `double`？

`double` 在二进制下不能精确表示很多小数，金额计算可能出现精度误差。这里使用 `BigDecimal`，并在请求校验中限制小数位，配合数据库的 `DECIMAL(7,2)` 使用。

### 14. 为什么用 `PageResult` 还要用 `Result.count`？

`PageResult` 负责承载当前页列表和分页信息；统一响应里的 `count` 是项目约定的分页总数字段，所以两处都设置成总条数。当前实现与 A 的 `Result`、E 的前端已对齐，读取时以代码约定为准。

### 15. 代码里有没有没实现不了或还不确定的地方？

有：`sal`/`comm` 的必填性按“未明确要求即不强制必传”实现，仍需以最终团队约定为准；工号并发生成只做了主键冲突兜底，不保证严格连续；本次联调使用本机 MySQL 9.6.0，项目目标 MySQL 8.4 的容器与页面整体验收仍待 E 统筹。这些都在文档中写明了，后续会按实际约定调整。

### 16. 合并到 develop 之后，现在模块是什么状态？

B 的员工管理代码已随 PR #1 合并到 `develop`；2026-12-28 晚把最新 `origin/develop`（`0186c92`，含 F 的 `sql/empdb.sql`、D 的统计模块）合并回 `feature/employee`（本地合并提交 `8fe33d9`），A/C/E 的正式实现已替换 B 早期临时桩。合并后本地执行 `mvn -B clean test`，全量 67 个测试通过（`EmpServiceTest` 32 个）；并用 F 的脚本在本机 MySQL 9.6.0 上完成 T01–T29 共 29 条数据库接口验收，全部通过。目标 MySQL 8.4 容器与浏览器整体验收仍待 E 统筹。
