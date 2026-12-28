# 企业人事管理系统 API 文档

> 维护人：E（前端、测试、配置与部署）
> 当前分支：`feature/frontend-ops`
> 事实基线：`develop` 已合并 A（登录认证与公共基础）、B（员工管理）、C（部门管理）、D（数据统计）、F（数据库），共 17 个接口。

## 1. 接口总览

| 模块 | 负责人 | 方法 | 路径 | 说明 |
|---|---|---|---|---|
| 认证 | A | POST | `/api/auth/login` | 登录 |
| 认证 | A | GET | `/api/auth/me` | 当前用户 |
| 认证 | A | POST | `/api/auth/logout` | 退出登录 |
| 公共 | A | GET | `/api/health` | 健康检查 |
| 员工 | B | POST | `/api/emp/page` | 分页和多条件查询 |
| 员工 | B | GET | `/api/emp/options` | 员工下拉选项 |
| 员工 | B | GET | `/api/emp/{empno}` | 员工详情 |
| 员工 | B | POST | `/api/emp/add` | 新增员工 |
| 员工 | B | POST | `/api/emp/update` | 修改员工 |
| 员工 | B | POST | `/api/emp/delete/{empno}` | 删除员工 |
| 员工 | B | POST | `/api/emp/batchDelete` | 批量删除 |
| 部门 | C | GET | `/api/dept/list` | 部门列表（带人数） |
| 部门 | C | POST | `/api/dept/add` | 新增部门 |
| 部门 | C | POST | `/api/dept/update` | 修改部门 |
| 部门 | C | POST | `/api/dept/delete/{deptno}` | 删除部门 |
| 统计 | D | GET | `/api/stat/overview` | 人员/工资总览 |
| 统计 | D | GET | `/api/stat/dept` | 部门统计 |

## 2. 公共约定

- 后端是 Spring Boot 单体应用，默认端口 `8080`。
- 请求与响应使用 JSON；日期使用 `yyyy-MM-dd`，时间使用 `yyyy-MM-dd HH:mm:ss`；工资和奖金单位为“元”。
- 除登录和健康检查外，请求头需要：

```text
Authorization: Bearer <token>
```

- 统一响应：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {},
  "count": null
}
```

| 字段 | 说明 |
|---|---|
| `code` | `0` 成功，`1` 业务失败，`401` 未登录，`500` 系统异常 |
| `flag` | 成功为 `true`，失败为 `false` |
| `message` | 提示信息 |
| `data` | 业务数据，可能为 `null` |
| `count` | 分页总数，非分页接口通常为 `null` |

- 未登录、token 格式错误、token 过期或已退出时，拦截器返回 HTTP 401：

```json
{"code":401,"flag":false,"message":"未登录或登录已过期","data":null,"count":null}
```

- 业务失败通常返回 HTTP 200 + `code=1`；`@Valid` 参数校验失败也是 `code=1` 和对应字段提示。
- token 是 UUID 字符串，保存在服务端内存中，有效期 12 小时；退出后立即失效，应用重启后全部失效。

## 3. 登录认证与公共接口（A）

### 3.1 登录

**`POST /api/auth/login`**

请求：

```json
{"username":"admin","password":"123456"}
```

成功响应：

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

- 用户不存在或密码错误统一返回“用户名或密码错误”，不暴露账号是否存在。
- 账号禁用返回“账号已被禁用”。
- 前端登录成功后把 `data.token` 保存到 `localStorage` 的 `emp_token` 键。

### 3.2 当前用户

**`GET /api/auth/me`**

成功返回 `data` 为当前用户：`userId`、`username`、`realName`、`role`，不返回密码。

### 3.3 退出登录

**`POST /api/auth/logout`**

撤销当前 token，成功返回 `message="退出成功"`、`data=null`。退出后旧 token 再访问需要登录的接口返回 HTTP 401。

### 3.4 健康检查

**`GET /api/health`**

不需要登录：

```json
{"code":0,"flag":true,"message":"服务正常","data":"UP","count":null}
```

## 4. 员工管理接口（B）

### 4.1 员工字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `empno` | Integer | 工号，主键；新增时可为空，自动取当前最大工号 + 1 |
| `ename` | String | 姓名，必填，最多 20 个字符 |
| `job` | String | 岗位，必填，最多 20 个字符 |
| `mgr` | Integer | 上级工号，可空；填写时必须存在且不能是本人 |
| `hiredate` | String | 入职日期，格式 `yyyy-MM-dd`，必填 |
| `sal` | BigDecimal | 工资，单位元；不能为负，最多 5 位整数、2 位小数 |
| `comm` | BigDecimal | 奖金，单位元；规则同 `sal` |
| `deptno` | Integer | 部门编号，必填且必须存在 |
| `dname` | String | 部门名称，查询时由 `LEFT JOIN dept` 带出，不参与写入 |
| `mgrName` | String | 上级姓名，查询时由 `emp` 自连接带出，不参与写入 |
| `createTime` | String | 创建时间 |
| `updateTime` | String | 更新时间 |

### 4.2 分页与多条件查询

**`POST /api/emp/page`**

请求体可以为空或 `{}`：

```json
{
  "pageNum": 1,
  "pageSize": 8,
  "ename": "张",
  "job": "文员",
  "deptno": 30,
  "minSal": 10000,
  "maxSal": 16000
}
```

| 字段 | 默认 | 说明 |
|---|---|---|
| `pageNum` | 1 | 页码；小于 1 按 1 处理，超过最后一页自动调整到最后一页 |
| `pageSize` | 8 | 每页条数；小于 1 按 8 处理，最大 100 |
| `ename` | — | 姓名模糊查询 |
| `job` | — | 岗位模糊查询 |
| `deptno` | — | 部门精确查询 |
| `minSal` | — | 最低工资（含），单位元 |
| `maxSal` | — | 最高工资（含），单位元 |

响应 `data` 为 `PageResult<Emp>`：`list`、`total`、`pageNum`、`pageSize`；顶层 `count` 为总记录数。最少工资大于最高工资时返回业务错误。

### 4.3 员工下拉选项

**`GET /api/emp/options`**

返回员工数组，字段：`empno`、`ename`、`job`、`deptno`、`dname`，按工号升序。

### 4.4 员工详情

**`GET /api/emp/{empno}`**

成功返回 `data` 为单个员工；不存在时返回“员工不存在”。

### 4.5 新增员工

**`POST /api/emp/add`**

请求体字段见 4.1。`empno` 不传或为 `null` 时自动生成；响应 `data` 为新增后的员工详情（含 `dname`、`mgrName`）。校验部门存在、上级存在且不能是本人、工号唯一。

### 4.6 修改员工

**`POST /api/emp/update`**

请求体字段同新增，但 `empno` 必填。后端按 `empno` 定位记录，不修改主键；`mgr`、`sal`、`comm` 传空时会按空值更新，因此前端提交完整表单。

### 4.7 删除员工

**`POST /api/emp/delete/{empno}`**

员工不存在或有直接下属时拒绝删除；成功返回 `data=null`。

### 4.8 批量删除

**`POST /api/emp/batchDelete`**

```json
{"empnos":[7369,7900]}
```

- `empnos` 不能为空；
- 去重后最多 100 条；
- 任意一条不存在或有直接下属时整批失败，不删除任何一条；
- Service 使用 `@Transactional` 保证原子性。

## 5. 部门管理接口（C）

### 5.1 部门字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `deptno` | Integer | 部门编号，主键，必填，正整数，不能重复 |
| `dname` | String | 部门名称，必填，最多 20 个字符 |
| `loc` | String | 办公城市/地址，最多 20 个字符，可空 |
| `empCount` | Integer | 部门人数，仅列表返回，不参与写入 |

### 5.2 部门列表

**`GET /api/dept/list`**

返回 `List<Dept>`，按 `deptno` 升序，每个部门带 `empCount`；使用 `LEFT JOIN emp`，没有员工的部门也会返回且 `empCount=0`。

### 5.3 新增部门

**`POST /api/dept/add`**

请求体：`deptno`（必填、正整数、唯一）、`dname`（必填、最多 20 字符）、`loc`（可空、最多 20 字符）。`dname`/`loc` 去首尾空格，空地址保存为 `null`。成功返回 `data` 为新增后的部门。

### 5.4 修改部门

**`POST /api/dept/update`**

请求体字段同新增，但 `deptno` 必须已存在；只修改 `dname` 和 `loc`，不修改主键。

### 5.5 删除部门

**`POST /api/dept/delete/{deptno}`**

部门不存在或部门下还有员工时拒绝删除，提示“该部门下还有 N 名员工，不能删除”。

## 6. 数据统计接口（D）

两个接口都只读、无参数、不分页、不使用缓存。

### 6.1 人员/工资总览

**`GET /api/stat/overview`**

`data` 字段：

| 字段 | 说明 |
|---|---|
| `totalEmp` | 员工总数 |
| `totalDept` | 部门总数 |
| `avgSal` | 平均工资（元） |
| `maxSal` | 最高工资（元） |
| `minSal` | 最低工资（元） |
| `totalSalary` | 工资总额（元） |

种子数据期望值：员工 14、部门 4、平均 13071.43、最高 35000.00、最低 6000.00、总额 183000.00。工资指标基于 `emp.sal`，不包含奖金。

### 6.2 部门统计

**`GET /api/stat/dept`**

`data` 为部门数组，字段：`deptno`、`dname`、`loc`、`empCount`、`avgSal`、`maxSal`、`minSal`、`totalSal`，按部门编号升序。没有员工的部门仍返回一行，`empCount=0`，薪资字段为 `null`；前端显示“—”。

## 7. 前端对接说明

- 前端为原生 HTML + CSS + JavaScript，不需要 Node.js、npm 或前端构建工具。
- 入口：`src/main/resources/static/index.html`（登录）、`src/main/resources/static/app.html`（后台主界面）。
- 统一请求封装：`src/main/resources/static/js/app.js` 中的 `apiFetch()`。
- token 保存到 `localStorage` 的 `emp_token` 键；每个请求自动带 `Authorization: Bearer <token>`。
- HTTP 401 会清理 token 并跳转 `index.html?expired=1`，登录页显示“登录已失效，请重新登录”。
- 登录后访问 `app.html`；未登录访问 `app.html` 会回到登录页。
- 动态文本统一通过 `escapeHtml()` 转义；员工/部门/统计表格使用事件委托；部门和上级下拉选项用 DOM API 创建。
- 业务错误通过页面顶部 toast 或弹窗内错误区域显示；删除、批量删除使用自定义确认弹窗。

## 8. OpenAPI 文档

`docs/openapi.json` 包含当前全部 17 个接口和 24 个模型，已按模块补充中文标签、摘要、说明和 401 响应。

启动应用后可以访问：

- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 静态文件版本：`docs/openapi.json`

更细的模块接口约定见：

- [A-登录认证与公共基础.md](接口说明/A-登录认证与公共基础.md)
- [B-员工管理.md](接口说明/B-员工管理.md)
- [C-部门管理.md](接口说明/C-部门管理.md)
- [D-数据统计.md](接口说明/D-数据统计.md)
