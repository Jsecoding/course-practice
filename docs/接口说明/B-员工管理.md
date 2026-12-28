# B - 员工管理接口说明

> 维护人：B　评审人：C。  
> 本文件只说明员工管理模块的接口；E 的统一接口文档 `docs/API.md` 合并时，可将本文作为 B 模块来源。  
> 当前状态（2026-12-28 晚）：B 的员工模块代码已随 PR #1 合并到 `develop`；本次把 `origin/develop`（`0186c92`，已含 F 的 `sql/empdb.sql` 与 D 的统计模块）合并回 `feature/employee`（本地合并提交 `8fe33d9`）。合并后全量单元测试 67 个通过（其中 `EmpServiceTest` 32 个）。已在本机 MySQL 9.6.0 上用 F 的 `sql/empdb.sql` 初始化 4 个部门、14 名员工的种子数据并执行 B 的数据库接口验收，T01–T29 共 29 条全部通过，详见 `docs/测试用例/B-员工管理.md`。目标环境 MySQL 8.4 的容器与浏览器整体验收仍由 E 统筹，结果【待补充】；本文件没有把本地 MySQL 9.6.0 的结果写成 8.4 已验证。

## 1. 公共约定

- 基础路径：`/api/emp`
- 鉴权：A 的 `AuthInterceptor` 对 `/api/**` 生效（`/api/auth/login`、`/api/health` 除外），请求头需要 `Authorization: Bearer <token>`；缺少 token 或 token 无效时返回 HTTP 401，响应体为 `{"code":401,"flag":false,"message":"未登录或登录已过期","data":null,"count":null}`。B 不重复实现鉴权。
- 统一响应由 A 负责：`common/Result.java`，字段为 `code`、`flag`、`message`、`data`、`count`。
  - `code=0` 成功且 `flag=true`，`code=1` 业务失败且 `flag=false`，`code=401` 未登录，`code=500` 系统异常。
  - 分页时 `count` 等于总记录数。
  - 业务失败（`BusinessException`）由 A 的 `GlobalExceptionHandler` 返回 HTTP 200 + `code=1`；`@Valid` 参数校验失败返回 HTTP 200 + `code=1`，`message` 为第一条字段校验提示（例如“姓名不能为空”）；请求体 JSON 格式错误返回 HTTP 200 + `code=1` + “请求体格式错误，请检查 JSON 格式”；数据库完整性异常返回 HTTP 200 + `code=1` + “数据冲突，请检查数据是否重复或仍被引用”；其他未处理异常返回 HTTP 500 + `code=500` + “系统内部错误”。
- 请求与响应均为 JSON；日期使用 `yyyy-MM-dd`，时间使用 `yyyy-MM-dd HH:mm:ss`，金额单位为“元”。

## 2. 员工字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `empno` | Integer | 工号，主键；新增时可为空，自动取当前最大工号 + 1；修改时必填且不允许换主键 |
| `ename` | String | 姓名，必填，最多 20 个字符 |
| `job` | String | 岗位，必填，最多 20 个字符 |
| `mgr` | Integer | 上级工号，可空；填写时必须存在，且不能是本人 |
| `hiredate` | LocalDate | 入职日期，必填 |
| `sal` | BigDecimal | 工资，单位元；不能为负，最多 5 位整数、2 位小数；文档未明确必填，当前不强制必传 |
| `comm` | BigDecimal | 奖金，单位元；规则同 `sal`；文档未明确必填，当前不强制必传 |
| `deptno` | Integer | 部门编号，必填；必须存在 |
| `dname` | String | 部门名称，查询时由 `LEFT JOIN dept` 带出，不参与写入 |
| `mgrName` | String | 上级姓名，查询时由 `emp` 自连接带出，不参与写入 |
| `createTime` | LocalDateTime | 创建时间，查询返回 |
| `updateTime` | LocalDateTime | 更新时间，查询返回 |

## 3. 分页查询

**`POST /api/emp/page`**

请求体字段：

| 字段 | 类型 | 默认 | 说明 |
|---|---|---|---|
| `pageNum` | Integer | 1 | 页码，小于 1 时按 1 处理；超过最后一页时自动调整到最后一页 |
| `pageSize` | Integer | 8 | 每页条数，小于 1 时按 8 处理，最大 100 |
| `ename` | String | — | 姓名模糊查询 |
| `job` | String | — | 岗位模糊查询 |
| `deptno` | Integer | — | 部门精确查询 |
| `minSal` | BigDecimal | — | 最低工资（含），单位元 |
| `maxSal` | BigDecimal | — | 最高工资（含），单位元 |

说明：

- 请求体可以为空或为 `{}`，此时使用默认分页查询。
- `minSal > maxSal` 时返回业务错误“最低工资不能大于最高工资”。
- 先执行 `COUNT` 统计总数，再执行 `LIMIT` 查询当前页。
- 姓名、岗位使用 `LIKE CONCAT('%', #{q.xxx}, '%')` 模糊匹配，全部使用 `#{}` 参数绑定。
- 查询结果通过 `LEFT JOIN dept` 带出部门名称，通过 `LEFT JOIN emp` 自连接带出上级姓名。

请求示例：

```json
{
  "pageNum": 1,
  "pageSize": 8,
  "deptno": 30,
  "minSal": 10000,
  "maxSal": 16000
}
```

响应结构（`data` 为 `PageResult<Emp>`，示意，具体记录值以联调数据为准）：

```text
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {
    "list": [ /* Emp 字段见第 2 节，共 pageSize 条 */ ],
    "total": 总记录数,
    "pageNum": 当前页码,
    "pageSize": 每页条数
  },
  "count": 总记录数
}
```

## 4. 员工下拉选项

**`GET /api/emp/options`**

无参数。返回 `List<EmpOption>`，按 `empno` 升序排列。

| 字段 | 类型 | 说明 |
|---|---|---|
| `empno` | Integer | 工号 |
| `ename` | String | 姓名 |
| `job` | String | 岗位 |
| `deptno` | Integer | 部门编号 |
| `dname` | String | 部门名称 |

## 5. 员工详情

**`GET /api/emp/{empno}`**

- 成功：`data` 为 `Emp`，字段同第 2 节。
- 员工不存在：返回业务错误“员工不存在”。

## 6. 新增员工

**`POST /api/emp/add`**

请求体字段见第 2 节。`empno` 不传时自动生成：

1. Service 查询当前最大工号；
2. 新工号 = 最大工号 + 1；表为空时为 1；
3. 工号已存在则返回业务错误“工号已存在”。

其他校验与行为：

- 部门必须存在，否则“部门不存在”；
- 上级工号若填写，必须存在，否则“上级员工不存在”；
- 上级不能是本人，否则“上级不能是本人”；
- 响应 `data` 为新增后的员工详情（含 `dname`、`mgrName`、创建/更新时间）。

请求示例：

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

> 上述示例值只用于说明格式，不是种子数据实测结果；`deptno=10` 是总文档中的财务部编号。

## 7. 修改员工

**`POST /api/emp/update`**

- `empno` 必填，且必须存在，否则“工号不能为空”或“员工不存在”。
- 只按 `empno` 定位记录，不修改主键。
- 同样校验部门存在、上级存在、上级不能是本人。
- 成功返回 `data=null`、`message="修改成功"`。
- `mgr`、`sal`、`comm` 传空时会按空值更新（即清空上级/工资/奖金）；页面修改时应提交完整表单。

## 8. 删除员工

**`POST /api/emp/delete/{empno}`**

- 员工不存在：“员工不存在”。
- 以该员工为上级的直接下属数量大于 0 时拒绝删除，提示“该员工下还有 N 名下属，不能删除”。
- 成功返回 `data=null`、`message="删除成功"`。

## 9. 批量删除

**`POST /api/emp/batchDelete`**

请求体：

```json
{
  "empnos": [7566, 7900]
}
```

规则：

- `empnos` 不能为空；
- 去重后最多 100 条，超过返回“批量删除最多 100 条”；
- 任意一条不存在、或存在直接下属，整个批次失败，不删除任何一条；
- 使用 `@Transactional` 保证原子性；
- 成功返回 `data=null`、`message="批量删除成功"`。

## 10. 错误提示汇总

| 场景 | 提示 |
|---|---|
| 工号为空 | 工号不能为空 |
| 工号重复 | 工号已存在 |
| 工号并发冲突 | 工号已存在，请重试 |
| 部门不存在 | 部门不存在 |
| 上级不存在 | 上级员工不存在 |
| 上级为本人 | 上级不能是本人 |
| 员工不存在 | 员工不存在 |
| 有下属的员工被删除 | 该员工下还有 N 名下属，不能删除 |
| 批量删除为空 | 批量删除列表不能为空 |
| 批量删除超过 100 条 | 批量删除最多 100 条 |
| 批量删除含不存在的员工 | 批量删除数据中存在不存在的员工 |
| 批量删除含被引用为上级的员工 | 工号 X 下还有 N 名下属，不能删除 |
| 最低工资大于最高工资 | 最低工资不能大于最高工资 |

## 11. 当前实现说明

- 接口实现文件：`src/main/java/com/example/demo/controller/EmpController.java`、`service/EmpService.java`、`mapper/EmpMapper.java`、`mapper/EmpMapper.xml`。
- 依赖 A 的 `Result`、`BusinessException`、`GlobalExceptionHandler`、`AuthInterceptor`（均已合并为正式实现）；依赖 C 的 `DeptMapper.selectByDeptno`（正式实现，签名 `Dept selectByDeptno(@Param("deptno") Integer deptno)`）；依赖 F 的 `emp`/`dept` 表及初始数据（`sql/empdb.sql` 已合并，已完成本地联调）。
- B 分支早期为保证独立编译而临时创建的 `Result`、异常处理、`Dept`/`DeptMapper`、最小启动骨架与配置，已分别由 A/C/E 的正式实现替换；当前 B 模块不再包含这些临时桩，详见个人功能文档第二节。
- 异常响应行为以 A 的 `GlobalExceptionHandler` 为准：业务失败与参数校验失败均为 HTTP 200 + `code=1`，未登录为 HTTP 401，未处理系统异常为 HTTP 500 + `code=500`（见第 1 节）。
- 分页响应结构（`PageResult` 的字段 `list`、`total`、`pageNum`、`pageSize`）、下拉选项字段（`empno`、`ename`、`job`、`deptno`、`dname`）、`sal`/`comm` 不强制必填，已按上述约定实现，并由 E 的前端适配；如后续团队约定调整，以最终代码为准并同步修改本文件和测试用例。
- 数据库联调已完成（2026-12-28 晚，本机 MySQL Server 9.6.0）：按 F 的 `sql/empdb.sql` 初始化后实测默认分页 14 条、部门 30 为 6 人、部门 40 为 0 人、薪资 10000–16000 元返回吴磊与高强等结果，T01–T29 共 29 条用例全部通过；目标版本 MySQL 8.4 容器验收仍待 E 统筹，未写成已通过。本次接口代码没有改动。
