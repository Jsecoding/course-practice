# B - 员工管理接口说明

> 维护人：B　评审人：C。  
> 本文件只说明员工管理模块的接口；E 的统一接口文档 `docs/API.md` 合并时，可将本文作为 B 模块来源。  
> 当前状态：代码已通过编译；数据库尚未接入，实际接口验收结果需在 F/E 提供数据库后补齐，未执行的内容不写成已通过。

## 1. 公共约定

- 基础路径：`/api/emp`
- 鉴权：除登录、健康检查外，请求头需要 `Authorization: Bearer <token>`，由 A 的拦截器统一处理；B 不重复实现。
- 统一响应由 A 负责：`code`、`flag`、`message`、`data`、`count`。
  - `code=0` 成功，`code=1` 业务失败，`code=500` 系统异常。
  - 分页时 `count` 等于总记录数。
  - 当前 B 分支使用临时桩 `common/Result.java`、`exception/GlobalExceptionHandler.java`，合并前由 A 替换。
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
- 依赖 A 的 `Result`、异常处理、鉴权拦截器；依赖 C 的 `DeptMapper.selectByDeptno`；依赖 F 的 `emp`/`dept` 表及初始数据。
- 当前仓库骨架为空，B 分支临时创建了最小启动骨架和 A/C 相关桩文件（均标注 `TODO`），合并前需由对应负责人替换；详见个人功能文档第二节。
- 在临时桩下，业务失败由 `GlobalExceptionHandler` 以 HTTP 200 + `code=1` 返回；A 的正式异常处理可能采用不同的 HTTP 状态，合并后以 A 的实现为准。
- 分页响应结构（`PageResult` 的字段）、下拉选项字段、`sal`/`comm` 是否必填属于文档未完全明确的部分，已经按上述约定实现；与 A/E 的实际约定不同时，以团队最终代码为准，并同步修改本文件和测试用例。
