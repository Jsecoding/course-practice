# D - 数据统计接口说明

> 维护人：D　评审人：E。
>
> 本文件只说明 D 数据统计模块的接口；E 的统一接口文档 `docs/API.md` 合并时，可将本文作为 D 模块来源。
>
> 当前状态（2026-12-28）：D 的后端代码与单元测试已实现，全量 `mvn -B clean test` 67 个测试通过（D 新增 8 个），PR #6 的 GitHub Actions `Maven 单元测试` 已通过。本人已在本地临时 MySQL 8.0.46 测试库和真实启动的应用上完成本模块接口自测；F 的正式 `sql/empdb.sql` 尚未合并，E 的统计页面仍为占位，正式数据库和页面联调结果标为【待补充】。

## 1. 公共约定

- 基础路径：`/api/stat`；本模块只有两个只读 GET 接口，**不修改、不新增、不删除任何数据，也不使用缓存**。
- 鉴权：由 A 的 `AuthInterceptor` 统一保护 `/api/**`（仅登录、健康检查例外）。两个统计接口都必须带请求头：

  ```http
  Authorization: Bearer <token>
  ```

  未带请求头、token 无效或 token 已失效时，由 A 返回 HTTP 401，响应体为：

  ```json
  {"code":401,"flag":false,"message":"未登录或登录已过期","data":null,"count":null}
  ```

- 统一响应由 A 的 `common/Result.java` 负责，字段为 `code`、`flag`、`message`、`data`、`count`。成功时 `code=0`、`flag=true`、`message="操作成功"`。
- 两个统计接口均无请求参数、无请求体、不分页，成功时 `count=null`；统计数组直接放在 `data` 中，不另包分页对象。
- 金额字段使用 `BigDecimal`，单位均为人民币元；JSON 中如 `35000.00` 这样的数值可能被部分工具显示为 `35000`，不代表单位或数值改变。
- 当前仓库配置：`mybatis.configuration.map-underscore-to-camel-case=true`。本模块仍使用显式 `resultMap` 明确映射列别名。

## 2. 人员总览

**`GET /api/stat/overview`**

- 无参数；成功时 `data` 为一个 `StatOverview` 对象。
- 返回字段：

| 字段 | Java 类型 | 说明 |
|---|---|---|
| `totalEmp` | `Long` | 员工总数，`emp` 表的行数 |
| `totalDept` | `Long` | 部门总数，`dept` 表的行数 |
| `avgSal` | `BigDecimal` | 全部员工的平均工资（元） |
| `maxSal` | `BigDecimal` | 最高工资（元） |
| `minSal` | `BigDecimal` | 最低工资（元） |
| `totalSalary` | `BigDecimal` | 全部员工工资合计（元） |

实际 SQL（`src/main/resources/mapper/StatMapper.xml` 的 `selectOverview`）：

```sql
SELECT COUNT(*) AS total_emp,
       (SELECT COUNT(*) FROM dept) AS total_dept,
       ROUND(AVG(sal), 2) AS avg_sal,
       MAX(sal) AS max_sal,
       MIN(sal) AS min_sal,
       ROUND(SUM(sal), 2) AS total_salary
FROM emp
```

说明：

- 所有工资指标基于 `emp.sal`，不包含奖金 `comm`；平均和合计用 `ROUND(…, 2)` 保留两位小数。
- 员工数、工资来自 `emp`；部门总数由子查询单独数 `dept`，不会漏掉没有员工的部门。
- 种子口径的期望值为 `totalEmp=14`、`totalDept=4`、`avgSal=13071.43`、`maxSal=35000.00`、`minSal=6000.00`、`totalSalary=183000.00`。本地临时测试库的真实返回如下（原始响应为单行；这里为阅读缩进并调整了字段排列顺序，字段和值相同）：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {
    "totalEmp": 14,
    "totalDept": 4,
    "avgSal": 13071.43,
    "maxSal": 35000.00,
    "minSal": 6000.00,
    "totalSalary": 183000.00
  },
  "count": null
}
```

## 3. 部门统计

**`GET /api/stat/dept`**

- 无参数；成功时 `data` 为 `List<DeptStat>`，每个部门一行，按 `deptno` 升序。
- 返回字段：

| 字段 | Java 类型 | 说明 |
|---|---|---|
| `deptno` | `Integer` | 部门编号 |
| `dname` | `String` | 部门名称 |
| `loc` | `String` | 办公城市/地址 |
| `empCount` | `Long` | 该部门员工人数 |
| `avgSal` | `BigDecimal` | 该部门平均工资（元）；空部门为 `null` |
| `maxSal` | `BigDecimal` | 该部门最高工资（元）；空部门为 `null` |
| `minSal` | `BigDecimal` | 该部门最低工资（元）；空部门为 `null` |
| `totalSal` | `BigDecimal` | 该部门工资合计（元）；空部门为 `null` |

实际 SQL（`StatMapper.xml` 的 `selectDeptStats`）：

```sql
SELECT d.deptno, d.dname, d.loc,
       COUNT(e.empno) AS emp_count,
       ROUND(AVG(e.sal), 2) AS avg_sal,
       MAX(e.sal) AS max_sal,
       MIN(e.sal) AS min_sal,
       ROUND(SUM(e.sal), 2) AS total_sal
FROM dept d
LEFT JOIN emp e ON d.deptno = e.deptno
GROUP BY d.deptno, d.dname, d.loc
ORDER BY d.deptno
```

说明：

- 以 `dept` 为左表 `LEFT JOIN emp`，因此没有员工的运营部也返回一行。
- 用 `COUNT(e.empno)` 而不是 `COUNT(*)`：空部门左连接补出的行中 `e.empno` 为 `NULL`，`COUNT(e.empno)` 得到 `0`，`COUNT(*)` 会误数为 1。
- 空部门的 `AVG/MAX/MIN/SUM(e.sal)` 没有可计算的工资，结果保持 `null`；不能用 `IFNULL`、`COALESCE` 补 0。E 的页面负责把 `null` 显示为“—”。
- 种子口径的部门期望结果如下。真实本地临时库响应为紧凑 JSON，下面的 `data` 数组是同一组实际值，方便按行核对：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": [
    {
      "deptno": 10,
      "dname": "财务部",
      "loc": "北京",
      "empCount": 3,
      "avgSal": 20266.67,
      "maxSal": 35000.00,
      "minSal": 6800.00,
      "totalSal": 60800.00
    },
    {
      "deptno": 20,
      "dname": "研发部",
      "loc": "上海",
      "empCount": 5,
      "avgSal": 12300.00,
      "maxSal": 18000.00,
      "minSal": 6000.00,
      "totalSal": 61500.00
    },
    {
      "deptno": 30,
      "dname": "销售部",
      "loc": "广州",
      "empCount": 6,
      "avgSal": 10116.67,
      "maxSal": 20000.00,
      "minSal": 6200.00,
      "totalSal": 60700.00
    },
    {
      "deptno": 40,
      "dname": "运营部",
      "loc": "深圳",
      "empCount": 0,
      "avgSal": null,
      "maxSal": null,
      "minSal": null,
      "totalSal": null
    }
  ],
  "count": null
}
```

## 4. 请求与调用示例

### 4.1 获取测试 token

先调用 A 的 `POST /api/auth/login`（无鉴权）；按 A 的接口约定，成功时 token 位于 `data.token`。本地测试使用项目演示账号 `admin / 123456` 的临时数据，真实 token 不写入文档、不提交 Git。

```json
{
  "username": "admin",
  "password": "123456"
}
```

### 4.2 携带 token 查询

```http
GET /api/stat/overview
Authorization: Bearer <token>
```

```http
GET /api/stat/dept
Authorization: Bearer <token>
```

两个请求都不传查询参数、不传请求体。项目默认端口为 8080；本人本地自测通过 `SERVER_PORT=18081` 启动，故示例 URL 形式为 `http://127.0.0.1:18081/api/stat/overview`，实际端口以运行配置为准。不要把真实 token 写进示例、日志或仓库。

## 5. 实现位置与调用关系

| 对外接口 | Controller 方法 | Service 方法 | Mapper 方法 | XML 语句与结果映射 |
|---|---|---|---|---|
| `GET /api/stat/overview` | `StatController.overview()` → `Result<StatOverview>` | `StatService.getOverview()` | `StatMapper.selectOverview()` | `selectOverview` → `StatOverviewResultMap` |
| `GET /api/stat/dept` | `StatController.deptStats()` → `Result<List<DeptStat>>` | `StatService.listDeptStats()` | `StatMapper.selectDeptStats()` | `selectDeptStats` → `DeptStatResultMap` |

文件清单：

- `src/main/java/com/example/demo/controller/StatController.java`
- `src/main/java/com/example/demo/service/StatService.java`
- `src/main/java/com/example/demo/mapper/StatMapper.java`
- `src/main/java/com/example/demo/dto/StatOverview.java`
- `src/main/java/com/example/demo/dto/DeptStat.java`
- `src/main/resources/mapper/StatMapper.xml`

Controller 使用构造器注入 `StatService`，只调用 `Result.success(statService...)`；Service 使用构造器注入 `StatMapper`，不使用缓存、不写数据、不改变 `null` 薪资；Mapper 只有两个 `SELECT`，通过显式 `resultMap` 映射下划线别名。`StatOverview.totalSalary` 对应 `total_salary`，`DeptStat.totalSal` 对应 `total_sal`，没有混用。

## 6. 边界与未完成项

- **只读：** 本模块不写库；验收中的“修改员工工资后统计随之变化”是通过 B 的 `/api/emp/update` 修改测试数据再查询 D，不是 D 提供写接口。
- **无缓存：** 每次调用实时查询数据库。B 的修改成功保存后，下一次统计查询即读取新值。
- **数据完整性：** 若 `emp.deptno` 为空或指向不存在的部门，该员工会进入总览的员工数和工资聚合，但不会归属任何部门行，可能出现汇总不一致；应由 B/C/F 保证所属部门有效。
- **暂不提供：** 入职趋势、薪资区间分布、中位数、部门排名、历史快照、缓存；这些不在 D 的接口和需求中。
- **尚未完成：** F 的正式 `sql/empdb.sql` 合并后的验收、E 的统计页面联调、退出登录后 token 失效子场景【待补充】。本地临时 MySQL 8.0.46 自测结果不等同于正式 MySQL 8.4 环境验收。

## 7. 测试证据摘要

| 验证层 | 实际结果 |
|---|---|
| 单元测试 | `mvn -B clean test`：67 个测试全部通过，其中 D 的 `StatControllerTest` 2 个、`StatServiceTest` 6 个 |
| 本地真实接口自测 | 有效 token 下总览返回 14、4、13071.43、35000.00、6000.00、183000.00；部门返回 4 行，运营部 `empCount=0`、四项薪资 `null` |
| 鉴权 | 两个接口不带 token 和携带无效 token 均返回 HTTP 401 |
| 工资联动 | 将本地测试数据中一名非极值员工工资由 15000.00 改为 16000.00 后，总工资 184000.00、平均 13142.86；研发部平均 12500.00、总工资 62500.00；恢复后响应与基线一致 |
| 远程 CI | PR #6 的 GitHub Actions `Maven 单元测试` 实际运行通过（2026-12-28，耗时约 21 秒） |

详细用例、临时测试数据说明及未执行项见 `docs/测试用例/D-数据统计.md`。
