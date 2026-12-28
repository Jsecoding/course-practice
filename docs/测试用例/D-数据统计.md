# D - 数据统计自测用例

> 维护人：D　评审人：E。
>
> 当前状态（2026-12-28）：D 的 8 个单元测试全部通过，全量 67 个单元测试通过；已在本人本地临时 MySQL 8.0.46 测试库完成真实接口自测。F 的正式 `sql/empdb.sql` 尚未合并，E 的统计页面仍为占位，正式数据库种子和页面验收仍【待补充】。

## 1. 已完成的检查

| 检查项 | 命令/方式 | 实际结果 |
|---|---|---|
| 全量单元测试 | `mvn -B clean test` | `Tests run: 67, Failures: 0, Errors: 0, Skipped: 0`；`BUILD SUCCESS`。其中 D 新增 8 个：`StatControllerTest` 2 个、`StatServiceTest` 6 个；原有 59 个均通过 |
| 编译环境 | JDK 21.0.13.1、Maven 3.9.11、`java.version=17` | 编译目标 Java 17，Spring Boot 4.0.11、MyBatis 4.0.1 |
| 分层与职责 | 阅读生成后的实际代码并运行测试 | Controller 只接请求、调用 Service、包装 `Result`；Service 只调用 Mapper；Mapper/XML 只含两个 SELECT；没有修改 B/C/E/A/F 的源码 |
| SQL 静态核对 | 检查 `StatMapper.xml` | 只有 `selectOverview`、`selectDeptStats`；有 `LEFT JOIN`、`COUNT(e.empno)`、`ROUND`、`GROUP BY`、`ORDER BY`；空部门薪资未用 `IFNULL/COALESCE` 补零 |
| 本地真实接口自测 | 启动构建的 jar，通过真实 HTTP 调用 | TC-01～TC-05、TC-07～TC-09 的本地临时库通过；TC-06 无效 token 通过；页面/正式数据库见第 5 节未完成项 |
| 远程 CI | GitHub Actions，PR #6 | `Maven 单元测试` 实际运行通过（2026-12-28，约 21 秒）；[运行记录](https://github.com/Jsecoding/course-practice/actions/runs/52231053575/job/161518744280) |

### 1.1 D 的自动化测试覆盖

`StatControllerTest`（Mockito + standalone MockMvc，不启动完整容器、不连数据库）：

- `GET /api/stat/overview` 返回 HTTP 200、统一响应 `code=0/flag=true/message=操作成功`、`data` 六个总览值、`count=null`；
- `GET /api/stat/dept` 返回 4 个部门，字段含部门信息、人数、四项薪资；运营部人数 0，四项薪资为 `null`，`count=null`；
- 两个 Controller 方法正确委托给 `StatService`，没有直接依赖 Mapper。

`StatServiceTest`（Mockito 替代 Mapper，不启动 Spring 容器、不连数据库）：

- 总览六个指标正确返回，覆盖种子口径；
- 无员工时总览的 `AVG/MAX/MIN/SUM` 结果 `null` 原样保留，不转成 0；
- 总览每次重新调用 Mapper，不缓存；工资变更后第二次返回新值；
- 部门统计保留 4 个部门，核对三个非空部门合计、研发部平均值；
- 空部门 `empCount=0`、四项薪资均 `null` 原样保留；
- 无部门时返回空列表。

> 单元测试使用模拟的 Mapper 返回值，只能证明 Controller/Service 的委托、包装、边界值处理，不证明 SQL 或 MySQL 执行正确。SQL 与 HTTP 的组合由第 2、3 节真实接口自测覆盖。

## 2. 接口自测环境与临时数据

### 2.1 环境

- 时间：2026-12-28（Asia/Shanghai）。
- 应用：由本次代码 `mvn -B -DskipTests package` 构建的 `target/demo-0.0.1-SNAPSHOT.jar`，使用 JDK 21.0.13.1 运行，`SERVER_PORT=18081`。
- 数据库：本机临时 MySQL 8.0.46，端口 3307，`empdb`；连接账号通过环境变量传入，测试结束未提交到仓库。项目目标数据库是 MySQL 8.4，本机自测版本不等同正式环境。
- 测试方式：HTTP 客户端真实请求；先用 `POST /api/auth/login` 获取短期测试 token，再携带 `Authorization: Bearer <token>` 调用；不把 token 写入文档或仓库。

### 2.2 临时数据与事实边界

**以下 SQL、表和数据只用于本次本地自测，没有写入仓库，不是 F 的正式 `sql/empdb.sql`，也不是 F 的表结构审核结论。** 临时库由本人按项目总文档的字段口径建立 `dept`、`emp`、`sys_user`，并写入 4 个部门、14 名员工及演示管理员测试数据。员工工资的部门分布按 D 的种子口径配置为：

| 部门 | 临时员工数 | 部门工资合计 | 配置的月薪集合（元） |
|---|---:|---:|---|
| 财务部（10） | 3 | 60800.00 | 35000、19000、6800 |
| 研发部（20） | 5 | 61500.00 | 18000、15000、12500、10000、6000 |
| 销售部（30） | 6 | 60700.00 | 20000、10000、9000、8000、7500、6200 |
| 运营部（40） | 0 | `null` | 无员工 |

合计 14 人、183000.00 元，由这些数据算出的总览与 D 给定种子口径一致。TC-07 选择研发部非极值员工工号 1005（高强），原工资 15000.00 元；此工号和姓名仅是本地临时数据，不是 F 正式种子记录。

## 3. 接口用例与实际结果

| 编号 | 场景 | 操作/请求 | 预期结果 | 本地实际结果（2026-12-28） |
|---|---|---|---|---|
| TC-01 | 总览种子口径 | 带有效 token `GET /api/stat/overview` | `code=0, flag=true, message=操作成功, count=null`；14、4、13071.43、35000.00、6000.00、183000.00 | **通过**：HTTP 200，实际 `data` 六值完全一致：`avgSal=13071.43, maxSal=35000.00, minSal=6000.00, totalDept=4, totalEmp=14, totalSalary=183000.00` |
| TC-02 | 部门行数、顺序和部门信息 | 带有效 token `GET /api/stat/dept` | 4 行；编号 10、20、30、40；财务部/北京、研发部/上海、销售部/广州、运营部/深圳 | **通过**：HTTP 200，`data.length=4`，顺序、名称、城市逐项一致 |
| TC-03 | 各部门人数与薪资 | 同 TC-02，逐行核对 | 财务部：3、20266.67、35000.00、6800.00、60800.00；研发部：5、12300.00、18000.00、6000.00、61500.00；销售部：6、10116.67、20000.00、6200.00、60700.00（人数、平均、最高、最低、合计，元） | **通过**：三行各五个数值全部与预期一致，小数保留两位 |
| TC-04 | 空部门边界 | 查看 `deptno=40` 运营部的 JSON 原始值；E 页面接入后观察显示 | `empCount` 为数字 `0`；`avgSal/maxSal/minSal/totalSal` 均为 `null`；页面显示“—” | **后端通过**：实际 `{"avgSal":null,"deptno":40,"dname":"运营部","empCount":0,"loc":"深圳","maxSal":null,"minSal":null,"totalSal":null}`；E 页面仍是占位，页面“—”显示【待补充】 |
| TC-05 | 未携带 token | 不带 `Authorization` 分别 GET 两个接口 | 两个均 HTTP 401，不返回统计数据 | **通过**：两个接口均 HTTP 401，响应 `{"code":401,"flag":false,"message":"未登录或登录已过期","data":null,"count":null}` |
| TC-06 | token 无效或失效 | 携带 `Authorization: Bearer invalid-token-for-test` 分别 GET 两个接口；退出后旧 token 另行回归 | 两个均 HTTP 401 | **无效 token 子用例通过**：两个接口均 HTTP 401，错误体同 TC-05；退出后失效 token 子用例未单独执行【待补充】 |
| TC-07 | 修改工资后实时变化 | 记录基线；用 B 的 `POST /api/emp/update` 将工号 1005 工资 15000.00→16000.00 并保存；立即调用 D 两个 GET；再用同一接口恢复为 15000.00 并再查 | 总览 `totalSalary=184000.00, avgSal=13142.86, totalEmp=14, totalDept=4`，最高、最低不变；研发部 `empCount=5, totalSal=62500.00, avgSal=12500.00, maxSal=18000.00, minSal=6000.00`；恢复后回到基线 | **通过**：B 的更新返回 HTTP 200、`code=0`；两个统计接口更新后 HTTP 200，实际值全部符合预期；恢复后总览与部门响应分别与更新前原始响应内容完全一致 |
| TC-08 | 只读、无缓存 | 检查 XML 语句类型；重复 GET 并核对数据；结合 TC-07 的更新前后变化 | XML 无写语句；GET 不改数据；更新后下一次查询读到新值 | **通过**：`StatMapper.xml` 只有两条 SELECT，无 INSERT/UPDATE/DELETE；重复 GET 不改业务数据；TC-07 更新后同一进程下一次查询立即返回新统计值，证明没有旧缓存 |
| TC-09 | 总览与部门统计勾稽、舍入 | 汇总部门统计并与总览比较 | 人数和合计一致；`ROUND(183000.00/14,2)=13071.43`；财务、销售平均为 20266.67、10116.67 | **通过**：`3+5+6+0=14=totalEmp`，`60800+61500+60700=183000.00=totalSalary`，平均与四舍五入均一致 |

TC-07 的实际变化摘要：研发部总工资 `61500.00 + 1000.00 = 62500.00`，部门平均 `62500.00 ÷ 5 = 12500.00`；公司总工资 `183000.00 + 1000.00 = 184000.00`，总平均 `184000.00 ÷ 14 = 13142.857142… → 13142.86`；所选员工加薪后 16000.00 仍不是研发部或全局最高/最低，故四个极值不变。恢复后总览与部门接口的响应分别与各自基线逐字节一致。

## 4. 实际请求与响应留痕摘要

本轮原始响应文件、临时 MySQL 数据、构建 jar 和测试 token 仅保留在本人本地临时位置，不提交 Git；以下为足以复核的文本摘要。

### 4.1 鉴权失败（无 token 或无效 token）

HTTP 401，两个统计接口响应体均相同：

```json
{"code":401,"flag":false,"message":"未登录或登录已过期","data":null,"count":null}
```

### 4.2 总览（TC-01）

HTTP 200，实际原始响应：

```json
{"code":0,"flag":true,"message":"操作成功","data":{"avgSal":13071.43,"maxSal":35000.00,"minSal":6000.00,"totalDept":4,"totalEmp":14,"totalSalary":183000.00},"count":null}
```

### 4.3 部门统计（TC-02～TC-04、TC-09）

HTTP 200，实际 `data` 原始响应（为阅读换行，字段顺序与原响应一致）：

```json
[
  {"avgSal":20266.67,"deptno":10,"dname":"财务部","empCount":3,"loc":"北京","maxSal":35000.00,"minSal":6800.00,"totalSal":60800.00},
  {"avgSal":12300.00,"deptno":20,"dname":"研发部","empCount":5,"loc":"上海","maxSal":18000.00,"minSal":6000.00,"totalSal":61500.00},
  {"avgSal":10116.67,"deptno":30,"dname":"销售部","empCount":6,"loc":"广州","maxSal":20000.00,"minSal":6200.00,"totalSal":60700.00},
  {"avgSal":null,"deptno":40,"dname":"运营部","empCount":0,"loc":"深圳","maxSal":null,"minSal":null,"totalSal":null}
]
```

### 4.4 工资增加 1000.00 元后的统计（TC-07）

修改员工调用的是 B 的接口，不是 D 的统计接口。通过 B 更新工资后，总览实际返回：

```json
{"code":0,"flag":true,"message":"操作成功","data":{"avgSal":13142.86,"maxSal":35000.00,"minSal":6000.00,"totalDept":4,"totalEmp":14,"totalSalary":184000.00},"count":null}
```

同一时刻部门统计中研发部的实际返回对象：

```json
{"avgSal":12500.00,"deptno":20,"dname":"研发部","empCount":5,"loc":"上海","maxSal":18000.00,"minSal":6000.00,"totalSal":62500.00}
```

其他三个部门没有变化，仍与 4.3 中对应行一致。再调用 B 恢复原工资后，D 的总览恢复为 4.2 的内容，部门统计恢复为 4.3 的内容。

## 5. 尚未执行或仍需联调的事项

| 事项 | 原因/责任边界 | 后续动作 |
|---|---|---|
| 正式 `sql/empdb.sql` 和真实种子数据验收 | F 的数据库脚本尚未合并到 `develop`；本地只用了未入库的临时表和数据 | F 的脚本及数据库环境就绪后重跑 TC-01～TC-09，保留正式数据的结果 |
| 统计页面“—”显示、卡片/分布/薪资表 | E 的统计页当前仍为占位，D 不修改 E 的前端 | E 接入 `/api/stat/overview`、`/api/stat/dept` 后做页面回归，核对 `null` 显示为“—” |
| 退出登录后旧 token 失效 | 本轮仅验证无效 token 的 401；未单独走 logout 后旧 token 请求 | 联合 A 执行一次 `POST /api/auth/logout` 后用旧 token 调两个统计接口，预期 HTTP 401【待补充】 |
| 正式 MySQL 8.4 环境 | 本次本机临时实例为 8.0.46 | 正式环境就绪后复跑；SQL 未使用特定于 8.4 的新特性 |

## 6. 结论

本轮实际完成的是：D 模块 Controller/Service 的两层自动化测试（8 个）、基于自建临时 MySQL 的端到端接口自测（TC-01～TC-05、TC-07～TC-09 及 TC-06 的无效 token 子用例），以及 PR #6 的 GitHub Actions `Maven 单元测试`。结论限定在 D 的后端实现和该临时环境；没有把 F 正式脚本或 E 页面未完成的内容写成已通过。
