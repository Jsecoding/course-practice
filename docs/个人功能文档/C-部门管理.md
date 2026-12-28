# 企业人事管理系统——部门管理模块个人功能文档

| 项目 | 内容 |
|---|---|
| 姓名 | 【待补充】 |
| 学号 | 【待补充】 |
| 模块 | C 部门管理 |
| 分支 | `feature/department` |
| 评审人 | B |
| 当前状态 | 代码已实现，单元测试通过；F 的数据库脚本和 E 的数据库环境尚未合并，涉及数据库实跑的结果标为【待补充】 |

> 说明：本文档依据 `feature/department` 分支中的真实代码编写。本文只描述 C 部门管理模块，依赖其他成员的公共代码在第二节和第九节单独说明。

## 一、模块简介

企业人事管理系统是一个基于 Spring Boot 的单体应用，后端采用 Controller → Service → Mapper 三层结构，数据库为 MySQL，前端使用原生 HTML + CSS + JavaScript。系统按 A、B、C、D、E、F 六人分工，本人负责其中的 **C 部门管理模块**。

部门管理在人事系统中承担组织架构维护的职责：每个员工都属于某个部门，前端新增/修改员工时需要选择部门，数据统计需要按部门汇总人数和工资。本人负责部门列表（带每个部门的人数）、新增部门、修改部门、删除部门，以及部门编号唯一性、部门下有员工时禁止删除等业务规则。

本模块使用的主要技术点包括：

- Spring Boot 4.0.11，Java 17 编译目标；
- MyBatis 4.0.1，XML 映射文件（`DeptMapper.xml`）；
- MySQL 8.4；
- Jakarta Validation（`@Valid`、`@NotNull`、`@Positive`、`@NotBlank`、`@Size`）；
- Spring 声明式事务（`@Transactional`）；
- 统一响应 `Result` 与统一异常处理（由 A 负责）。

部门管理不实现登录、员工增删改查、数据统计、前端页面、数据库脚本和部署，这些分别属于其他成员。

## 二、本人负责的文件范围和职责

### 2.1 本人负责的代码

| 文件 | 职责 |
|---|---|
| `src/main/java/com/example/demo/controller/DeptController.java` | 接收 HTTP 请求、触发参数校验、调用 Service、包装统一响应 |
| `src/main/java/com/example/demo/service/DeptService.java` | 部门列表、编号唯一性、名称/地址校验、删除保护、事务 |
| `src/main/java/com/example/demo/mapper/DeptMapper.java` | 部门数据访问接口 |
| `src/main/resources/mapper/DeptMapper.xml` | 部门 SQL：列表人数统计、按编号查询、人数统计、新增、修改、删除 |
| `src/main/java/com/example/demo/entity/Dept.java` | 部门实体，含列表展示字段 `empCount` |
| `src/main/java/com/example/demo/dto/DeptSaveRequest.java` | 新增/修改部门请求及参数校验注解 |

本人还维护本模块的文档：

- `docs/接口说明/C-部门管理.md`
- `docs/测试用例/C-部门管理.md`
- `docs/个人功能文档/C-部门管理.md`

本人还编写了本模块的单元测试：

- `src/test/java/com/example/demo/service/DeptServiceTest.java`（19 个用例，使用 Mockito 替代 Mapper，不依赖数据库）

### 2.2 依赖其他成员、不属于本人最终职责的文件

| 文件/内容 | 原属负责人 | 说明 |
|---|---|---|
| `src/main/java/com/example/demo/common/Result.java` | A | 统一响应，C 的 Controller 只调用 `Result.success(...)` |
| `src/main/java/com/example/demo/exception/BusinessException.java` | A | 统一业务异常，C 的 Service 用它抛出业务错误 |
| `src/main/java/com/example/demo/exception/GlobalExceptionHandler.java` | A | 把 `BusinessException` 和参数校验异常转换为统一响应 |
| `src/main/java/com/example/demo/interceptor/AuthInterceptor.java`、`config/WebConfig.java` | A | 登录鉴权，自动保护 `/api/dept/**` |
| `src/main/java/com/example/demo/entity/Emp.java`、`mapper/EmpMapper.java` 等 | B | 员工实体和员工数据；C 只读取 `emp.deptno` 做人数统计和删除保护 |
| `sql/empdb.sql`、`dept`/`emp`/`sys_user` 表结构和初始数据 | F | 数据库设计、表结构审核、初始化数据、数据库账号与连接参数 |
| `pom.xml`、`application.properties`、前端页面、测试组织、CI、部署 | E | 工程配置、MyBatis 的 `mapper-locations`、数据库连接、页面和部署 |

本模块沿用 B 合并到 `develop` 后已有的 `Dept`、`DeptMapper` 占位文件，并将它们替换为 C 的正式实现；没有改动其他成员的业务代码。

### 2.3 与其他成员的职责边界

- **A**：统一响应、异常、登录认证、token、拦截器和 401 处理。C 不解析 token，不自己处理未登录状态。
- **B**：员工管理。C 保留 `DeptMapper.selectByDeptno` 供 B 校验部门是否存在；B 的员工数据是 C 删除部门时的人数来源。
- **D**：数据统计。D 只读部门与员工数据，C 不实现统计接口。
- **E**：前端页面与工程。E 的前端预留了 `/api/dept/list` 等路径；C 不修改前端页面。
- **F**：数据库。C 负责 `dept` 表的业务字段含义、部门业务逻辑和 Mapper SQL；数据库容器、表结构审核和连接配置由 F 负责。

## 三、功能清单

| 功能 | 接口 | 实现位置 |
|---|---|---|
| 部门列表（带人数） | `GET /api/dept/list` | `DeptController.list`、`DeptService.list`、`DeptMapper.selectListWithCount` |
| 部门人数统计 | 部门列表中的 `empCount` | `DeptMapper.xml` 的 `LEFT JOIN emp` + `COUNT(e.empno)` |
| 新增部门 | `POST /api/dept/add` | `DeptController.add`、`DeptService.add` |
| 修改部门 | `POST /api/dept/update` | `DeptController.update`、`DeptService.update` |
| 删除部门 | `POST /api/dept/delete/{deptno}` | `DeptController.delete`、`DeptService.delete` |
| 部门编号唯一性 | 新增时检查、主键约束兜底 | `DeptService.add`、`DeptMapper.selectByDeptno` |
| 部门编号/名称校验 | 新增、修改时 | `DeptSaveRequest` 注解 + `DeptService.toDept` |
| 部门下有员工禁止删除 | 删除时 | `DeptService.delete`、`DeptMapper.countEmpByDeptno` |
| 部门存在性校验接口 | 供员工模块调用 | `DeptMapper.selectByDeptno` |

## 四、部门列表接口详细说明

### 4.1 部门字段与返回字段

部门表 `dept` 有 3 个业务字段：

| 字段 | 类型 | 说明 |
|---|---|---|
| `deptno` | INT 主键 | 部门编号 |
| `dname` | VARCHAR(20) 非空 | 部门名称 |
| `loc` | VARCHAR(20) | 办公城市/地址，可以为空 |

部门列表接口在部门实体的基础上增加 `empCount`（部门人数），因此 `GET /api/dept/list` 的 `data` 中每条记录包含 `deptno`、`dname`、`loc`、`empCount`。

### 4.2 一条请求的调用链

```text
浏览器 / Apifox
   │ GET /api/dept/list（请求头带 Authorization）
   ▼
AuthInterceptor（A 负责）
   │ 校验 token，未登录返回 HTTP 401
   ▼
DeptController.list()
   │ 调用 DeptService.list()
   ▼
DeptService.list()
   │ 调用 DeptMapper.selectListWithCount()
   ▼
DeptMapper.xml selectListWithCount
   │ 执行 LEFT JOIN + GROUP BY + COUNT
   ▼
MySQL dept、emp 表
   │ 结果映射到 List<Dept>
   ▼
Result.success(list)
   │ JSON：{ code: 0, flag: true, message: "操作成功", data: [...], count: null }
   ▼
浏览器 / Apifox
```

### 4.3 人数统计 SQL

`src/main/resources/mapper/DeptMapper.xml` 中的核心 SQL：

```sql
SELECT d.deptno,
       d.dname,
       d.loc,
       COUNT(e.empno) AS emp_count
FROM dept d
LEFT JOIN emp e ON e.deptno = d.deptno
GROUP BY d.deptno, d.dname, d.loc
ORDER BY d.deptno
```

- **`LEFT JOIN`**：以部门表为主表，保留所有部门；即使某个部门在 `emp` 表中没有员工，该部门仍会出现在结果中。
- **`COUNT(e.empno)`**：统计每个分组中员工的实际数量。没有员工时，`e.empno` 全为 `NULL`，`COUNT(e.empno)` 返回 0。
- **`GROUP BY d.deptno, d.dname, d.loc`**：按部门分组，每个部门一行；把三个字段都写进 `GROUP BY`，兼容 MySQL 的 `ONLY_FULL_GROUP_BY` 模式。
- **`ORDER BY d.deptno`**：按部门编号升序返回。
- 结果中的 `emp_count` 通过 `DeptResultMap` 映射到 `Dept.empCount`。

### 4.4 没有员工的部门如何处理

没有员工的部门不会因为 `JOIN` 而丢失：`LEFT JOIN` 保留部门行，`COUNT(e.empno)` 对该行返回 0，因此运营部（40）在列表中可以正常返回，`empCount=0`。这与项目总文档“没有员工的部门人数显示 0”的要求一致。

如果改用 `INNER JOIN`，0 人部门会被过滤掉，部门列表就不再完整；如果改用 `COUNT(*)`，在 `LEFT JOIN` 下无员工的分组会得到 1 而不是 0。因此这里使用 `LEFT JOIN` 配合 `COUNT(e.empno)`。

### 4.5 列表接口示例

```text
GET /api/dept/list
Authorization: Bearer <token>
```

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": [
    { "deptno": 10, "dname": "财务部", "loc": "北京", "empCount": 3 },
    { "deptno": 20, "dname": "研发部", "loc": "上海", "empCount": 5 },
    { "deptno": 30, "dname": "销售部", "loc": "广州", "empCount": 6 },
    { "deptno": 40, "dname": "运营部", "loc": "深圳", "empCount": 0 }
  ],
  "count": null
}
```

> 以上数值来自项目总文档的种子数据；实际接口验收需在 F 提供数据库后进行，结果记为【待补充】。

## 五、新增、修改、删除部门详细说明

### 5.1 新增部门 `POST /api/dept/add`

流程：

1. Controller 用 `@Valid @RequestBody DeptSaveRequest` 接收请求，Jakarta Validation 检查 `deptno` 非空且为正整数、`dname` 非空且不超过 20 字符、`loc` 不超过 20 字符；
2. Service 通过 `toDept` 做同样的防御性校验，并去除 `dname`、`loc` 的首尾空格，`loc` 为空字符串时保存为 `null`；
3. 调用 `DeptMapper.selectByDeptno(deptno)` 检查编号是否已存在，存在则抛出 `BusinessException("部门编号已存在")`；
4. 调用 `DeptMapper.insert(dept)` 插入；
5. 若并发情况下两个请求同时通过检查，数据库主键约束会抛出 `DuplicateKeyException`，Service 捕获后转换为 `BusinessException("部门编号已存在，请重试")`；
6. 插入成功后再次调用 `selectByDeptno` 返回新增的部门，Controller 返回 `Result.success("新增成功", dept)`。

请求示例：

```json
{
  "deptno": 50,
  "dname": "测试部",
  "loc": "杭州"
}
```

### 5.2 修改部门 `POST /api/dept/update`

流程：

1. 请求体与新增共用 `DeptSaveRequest`，`deptno` 必填且必须已存在；
2. Service 先校验 `deptno`、`dname`、`loc`，再调用 `selectByDeptno(deptno)` 检查部门是否存在，不存在抛出 `BusinessException("部门不存在")`；
3. 调用 `DeptMapper.update(dept)`，SQL 只更新 `dname` 和 `loc`，按 `deptno` 定位记录：

```sql
UPDATE dept
SET dname = #{dname},
    loc = #{loc,jdbcType=VARCHAR}
WHERE deptno = #{deptno}
```

4. 更新影响行数为 0 时也按“部门不存在”处理；
5. 成功返回 `Result.success("修改成功", null)`。

因为 `deptno` 是主键、同时是查询条件，修改接口不允许修改部门编号本身；需要调整编号时应删除后重建，或由数据库管理员按流程处理。

### 5.3 删除部门 `POST /api/dept/delete/{deptno}`

流程：

1. Controller 通过 `@PathVariable("deptno")` 接收部门编号；
2. Service 检查编号非空且为正整数；
3. 调用 `selectByDeptno(deptno)` 检查部门是否存在，不存在抛出 `BusinessException("部门不存在")`；
4. 调用 `DeptMapper.countEmpByDeptno(deptno)` 统计该部门员工数；
5. 员工数大于 0 时抛出 `BusinessException("该部门下还有 " + empCount + " 名员工，不能删除")`；
6. 员工数为 0 时调用 `DeptMapper.deleteByDeptno(deptno)` 删除，成功返回 `Result.success("删除成功", null)`。

示例：

- 删除 50 号空部门：`POST /api/dept/delete/50`，成功；
- 删除 10 号财务部：`POST /api/dept/delete/10`，返回 `code=1`、`message="该部门下还有 3 名员工，不能删除"`，10 号部门保留。

### 5.4 Mapper 方法一览

| 方法 | SQL 说明 |
|---|---|
| `selectListWithCount()` | `LEFT JOIN emp`、`GROUP BY`、`COUNT(e.empno)`，返回带人数的部门列表 |
| `selectByDeptno(deptno)` | 按主键查询部门，供修改、删除和员工模块校验部门存在 |
| `countEmpByDeptno(deptno)` | `SELECT COUNT(*) FROM emp WHERE deptno = #{deptno}`，用于删除保护 |
| `insert(dept)` | 插入 `deptno`、`dname`、`loc` |
| `update(dept)` | 按 `deptno` 更新 `dname`、`loc` |
| `deleteByDeptno(deptno)` | 按主键删除部门 |

以上 SQL 全部使用 `#{}` 参数绑定，没有使用 `${}`，可以避免 SQL 注入。

## 六、业务规则与校验

| 规则 | 实现位置 | 说明 |
|---|---|---|
| 部门编号唯一 | `DeptService.add` + `DeptMapper.selectByDeptno` + 主键约束 | 先查重；并发时由 `DuplicateKeyException` 兜底 |
| 部门编号必须是正整数 | `DeptSaveRequest` 的 `@NotNull`、`@Positive`；`DeptService.toDept` | 0 和负数都不允许 |
| 部门名称必填、最多 20 字符 | `DeptSaveRequest` 的 `@NotBlank`、`@Size(max=20)`；`DeptService.toDept` | Service 会去掉首尾空格后再判断 |
| 部门地址最多 20 字符、可为空 | `DeptSaveRequest` 的 `@Size(max=20)`；`DeptService.toDept` | 空白地址保存为 `null` |
| 修改时不能修改部门编号 | `DeptMapper.xml` 的 `update` | SQL 只更新 `dname`、`loc` |
| 部门下有员工不能删除 | `DeptService.delete` + `DeptMapper.countEmpByDeptno` | 提示中包含实际员工人数 |
| 没有员工的部门人数为 0 | `DeptMapper.xml` 的 `selectListWithCount` | `LEFT JOIN` + `COUNT(e.empno)` |
| 部门不存在时修改/删除失败 | `DeptService.update`、`delete` | 提示“部门不存在” |

### 6.1 部门与员工的一对多关系

从业务上看，一个部门可以有多个员工，一个员工只属于一个部门，因此部门与员工是“一对多”关系；这条关系体现在 `emp.deptno` 字段上，它保存员工所属的部门编号。当前项目的表结构由 F 负责，删除保护是在业务层通过 `countEmpByDeptno` 主动检查实现的，不依赖数据库外键的级联删除。

### 6.2 为什么删除有人部门会被拒绝

如果直接删除一个还有员工的部门，这些员工的 `deptno` 就会指向一个不存在的部门：员工列表里查不到部门名称，按部门筛选和统计也会出现异常数据。因此部门管理规定：部门下只要有员工，就拒绝删除，并提示具体人数，让使用者先调整或删除员工；只有 0 人的部门才允许删除。

## 七、接口请求和返回示例

### 7.1 新增部门

```text
POST /api/dept/add
Authorization: Bearer <token>
Content-Type: application/json

{
  "deptno": 50,
  "dname": "测试部",
  "loc": "杭州"
}
```

```json
{
  "code": 0,
  "flag": true,
  "message": "新增成功",
  "data": { "deptno": 50, "dname": "测试部", "loc": "杭州", "empCount": null },
  "count": null
}
```

### 7.2 重复编号

```json
{
  "code": 1,
  "flag": false,
  "message": "部门编号已存在",
  "data": null,
  "count": null
}
```

### 7.3 修改部门

```text
POST /api/dept/update
Authorization: Bearer <token>
Content-Type: application/json

{
  "deptno": 50,
  "dname": "测试二部",
  "loc": "宁波"
}
```

```json
{
  "code": 0,
  "flag": true,
  "message": "修改成功",
  "data": null,
  "count": null
}
```

### 7.4 删除部门失败（有员工）

```text
POST /api/dept/delete/10
```

```json
{
  "code": 1,
  "flag": false,
  "message": "该部门下还有 3 名员工，不能删除",
  "data": null,
  "count": null
}
```

### 7.5 未登录

不携带 `Authorization` 请求头访问 `/api/dept/list` 时，由 A 的 `AuthInterceptor` 返回 HTTP 401。

## 八、测试与验收用例

### 8.1 单元测试（已执行）

在本地执行 `mvn -B test`，结果：

- 全部测试：59 个，失败 0，错误 0；
- 其中 `DeptServiceTest`：19 个，失败 0，错误 0；
- 本模块单元测试覆盖：列表人数、新增成功/去空格/`loc` 置空、重复编号、并发主键冲突、请求为空、编号为空/非正整数、名称为空/超长、地址超长、修改成功、修改不存在部门、修改名称为空、删除空部门、删除有员工部门、删除不存在部门、删除非法编号。

### 8.2 接口验收用例

以下用例需要 F 的数据库环境，目前标为【待联调】，执行后以真实响应回填：

| 编号 | 场景 | 操作/请求 | 预期结果 |
|---|---|---|---|
| T01 | 部门列表与人数 | `GET /api/dept/list` | `code=0`，4 个部门，人数 3、5、6、0 |
| T02 | 新增 50 号部门 | `POST /api/dept/add`，`{"deptno":50,"dname":"测试部","loc":"杭州"}` | 成功，列表中 50 号部门人数 0 |
| T03 | 重复编号 | 再次新增 `deptno=10` | 失败，提示“部门编号已存在” |
| T04 | 修改 50 号部门 | `POST /api/dept/update`，`{"deptno":50,"dname":"测试二部","loc":"宁波"}` | 成功，编号不变，名称和地址更新 |
| T05 | 删除 50 号空部门 | `POST /api/dept/delete/50` | 成功，列表中不再有 50 号 |
| T06 | 删除 10 号有人部门 | `POST /api/dept/delete/10` | 失败，提示“该部门下还有 3 名员工，不能删除” |
| T07 | 删除不存在部门 | `POST /api/dept/delete/9999` | 失败，提示“部门不存在” |
| T08 | 参数校验 | 缺 `deptno`、`deptno=0`、`dname` 为空或超 20 字符 | 返回对应参数校验提示 |
| T09 | 未登录访问 | 不带 token 调用任一部门接口 | HTTP 401 |

更完整的用例见 `docs/测试用例/C-部门管理.md`。

## 九、与其他模块的协作关系

- **依赖 A**：Controller 使用 `Result.success`；Service 抛出 `BusinessException`；全局异常处理负责把业务错误和参数校验错误转为统一响应；`AuthInterceptor` 自动保护 `/api/dept/**`。
- **依赖 B**：C 保留 `DeptMapper.selectByDeptno(deptno)`，B 在新增/修改员工时调用它校验部门是否为空；C 的删除保护读取 `emp` 表中的 `deptno` 统计人数，因此依赖 B 的员工数据和 F 的 `emp` 表。
- **供 D 使用**：数据统计模块可以读取 `dept` 与 `emp` 数据做部门统计；C 不实现统计接口。
- **依赖 E**：前端部门页和员工页的部门下拉会调用 `/api/dept/list`；工程配置中 `mybatis.mapper-locations` 会加载 `classpath*:mapper/**/*.xml`，因此 `DeptMapper.xml` 会被自动扫描。
- **依赖 F**：`dept`、`emp` 表结构、初始数据（4 个部门、14 名员工）和数据库账号。C 负责 `dept` 表业务字段含义、部门业务逻辑和 Mapper SQL；数据库容器、表结构审核和连接配置由 F 负责。

## 十、个人工作总结与学习收获

本模块实现下来，主要的收获有：

1. **理解了分层职责**：Controller 只做参数接收、校验触发和响应包装；Service 负责业务规则和事务；Mapper 只负责数据访问。这样职责清晰，也方便单元测试用 Mockito 单独测试 Service。
2. **掌握了 `LEFT JOIN` + `GROUP BY` + `COUNT` 的人数统计**：理解了为什么用 `LEFT JOIN` 保留 0 人部门、为什么用 `COUNT(e.empno)` 而不是 `COUNT(*)`，以及 `GROUP BY` 与 `ONLY_FULL_GROUP_BY` 的关系。
3. **理解了“先查再写”的并发问题**：新增部门先查编号是否存在，但并发请求可能同时通过检查，所以还要依赖数据库主键约束，并捕获 `DuplicateKeyException` 转换为业务错误。
4. **理解了业务层删除保护的意义**：数据库层面即使没有外键级联，也必须保证删除部门前检查员工数据，避免产生指向不存在部门的员工记录。
5. **理解了参数校验的分层**：DTO 上的 Jakarta Validation 注解负责接口层的格式校验，Service 中的校验负责业务层的兜底和规范化（去空格、空地址置 `null`）。
6. **学会了用单元测试验证业务规则**：通过 Mockito 模拟 Mapper，不依赖数据库即可验证新增、修改、删除和异常分支，测试运行快、结果稳定。

## 十一、3 分钟答辩提纲

1. **自我介绍与模块定位**（约 20 秒）：我是 C，负责部门管理模块，分支 `feature/department`，评审人 B。部门管理维护组织架构，为员工模块提供部门存在性校验，为统计模块提供部门数据。
2. **文件结构**（约 30 秒）：Controller、Service、Mapper、Entity、DTO、Mapper XML 六个部分，另外有 19 个单元测试用例和三份文档。
3. **部门列表与人数统计**（约 50 秒）：`GET /api/dept/list` 调用 `selectListWithCount`，SQL 用 `LEFT JOIN emp` 保留 0 人部门，用 `COUNT(e.empno)` 统计人数，`GROUP BY` 按部门分组，结果映射到 `empCount`。举例：财务部 3 人、运营部 0 人都会返回。
4. **增删改与校验**（约 60 秒）：新增时检查编号唯一、名称必填不超过 20 字符；修改时只更新名称和地址，不改主键；删除前统计员工数，有人则提示“该部门下还有 N 名员工，不能删除”。
5. **测试与状态**（约 30 秒）：`mvn -B test` 共 59 个测试通过，其中部门模块 19 个；数据库接口验收因为 F/E 的数据库环境尚未合并，标为待联调，不做虚假结论。
6. **总结**（约 20 秒）：通过本模块掌握了三层架构、MyBatis XML SQL、人数统计和删除保护等业务规则的实现。

## 十二、可能被问到的问题及答案要点

### 1. Controller、Service、Mapper、DTO 分别是什么？

- Controller 是控制层，接收 HTTP 请求和参数，调用 Service，返回统一响应；
- Service 是业务层，写业务规则、校验和事务；
- Mapper 是数据访问层，定义数据库操作方法，SQL 写在 `DeptMapper.xml`；
- DTO 是数据传输对象，例如 `DeptSaveRequest`，用来接收前端请求并携带校验注解，不直接暴露数据库实体。

### 2. 为什么部门列表要用 `LEFT JOIN`？

因为要以部门表为主表，保留没有员工的部门（例如运营部 0 人）。如果用 `INNER JOIN`，0 人部门会被丢掉；如果用 `LEFT JOIN` 加 `COUNT(*)`，无员工分组会统计成 1，所以用 `COUNT(e.empno)`。

### 3. `GROUP BY` 和 `COUNT` 在这里起什么作用？

`GROUP BY d.deptno, d.dname, d.loc` 把同一个部门的员工记录归成一行；`COUNT(e.empno)` 统计这一组里员工编号的数量，即该部门的人数。

### 4. 为什么删除部门前要检查员工人数？

员工表通过 `deptno` 关联部门。如果删除了还有员工的部门，员工就会指向不存在的部门，部门名查询和统计都会出错。所以部门下有员工时拒绝删除，并提示实际人数。

### 5. 部门编号唯一性怎么保证？

Service 先调用 `selectByDeptno` 查重，存在就抛出“部门编号已存在”；数据库主键约束是最后一道防线，如果并发导致主键冲突，捕获 `DuplicateKeyException` 并提示“部门编号已存在，请重试”。

### 6. 为什么修改部门不能改部门编号？

`deptno` 是主键，员工表的 `deptno` 也引用它。如果修改主键，就会影响已有员工的归属关系。因此修改接口只更新 `dname` 和 `loc`，按 `deptno` 定位记录。

### 7. “一对多”关系怎么理解？有没有外键？

一个部门可以有多个员工，一个员工属于一个部门，所以部门和员工是一对多；在表上体现为员工的 `deptno` 字段。删除保护是业务层主动检查实现的，不依赖数据库外键级联。

### 8. 为什么用 `#{}` 而不是 `${}`？

`#{}` 会把参数作为预编译参数绑定，能防止 SQL 注入；`${}` 是直接拼接字符串，有注入风险。本模块所有 SQL 都使用 `#{}`。

### 9. 参数校验放在哪里？两层校验重复吗？

DTO 上的注解（`@NotNull`、`@Positive`、`@NotBlank`、`@Size`）是接口层的第一道校验，Controller 通过 `@Valid` 触发；Service 的 `toDept` 再做一次业务层兜底，并负责去空格、空地址转 `null` 等规范化处理。两层职责不同，不冲突。

### 10. 现在测试做完了吗？接口验收做了吗？

单元测试已完成并通过：`mvn -B test` 共 59 个测试，其中 `DeptServiceTest` 19 个。接口级验收依赖 F 的数据库脚本和 E 的数据库环境，当前尚未合并，所以接口验收标为【待联调】，拿到真实数据库后再执行并回填结果。

### 11. 新增部门时返回的 `empCount` 为什么是 `null`？

新增成功后 Service 调用 `selectByDeptno` 返回部门详情，该查询只查部门表三个字段，不统计人数，所以 `empCount` 为 `null`；部门列表接口才会返回统计后的 `empCount`。

### 12. 部门名称为空字符串和全空格有什么区别？

`@NotBlank` 会拒绝 `null`、空字符串和全空格；Service 先 `trim()` 再判空，因此“   ”也会被拒绝。地址 `loc` 则允许为空，去空格后为空时保存为 `null`。

### 13. 你们项目的工资单位是什么？

项目总文档规定工资单位为元，不是美元；部门模块本身不涉及工资字段，工资由员工模块和统计模块处理。
