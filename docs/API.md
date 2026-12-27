# 企业人事管理系统 API 文档

> 维护人：E（前端、测试、配置与部署）
> 当前分支：`feature/frontend-ops`
> 事实基线：`develop` 分支已合并 B（员工管理）模块；A（登录认证与公共基础）、C（部门管理）、D（数据统计）、F（数据库）尚未合并到当前分支。

## 1. 当前可实现范围

本文档只把 **已经存在于 develop 分支代码中的接口** 写成“已实现”。其余接口按项目总文档保留路径和用途，但明确标记为“待接入”，不作为已联调结果。

| 模块 | 负责人 | 当前状态 | 说明 |
|---|---|---|---|
| 员工管理 | B | 已实现 | `/api/emp/*`，Controller → Service → Mapper 均已存在 |
| 登录认证与公共基础 | A | 待合并 | 前端登录页、请求封装和 401 处理已预留；当前分支没有 `/api/auth/*` 与 `/api/health` |
| 部门管理 | C | 待合并 | 前端部门和统计页为占位；员工页的部门下拉先使用项目总文档中的初始部门兜底 |
| 数据统计 | D | 待合并 | 统计页为占位，未调用 `/api/stat/*` |
| 数据库 | F | 待合并 | 当前分支没有 `sql/empdb.sql`，需要 F 提供表结构和初始化数据后才能启动完整业务 |

## 2. 公共约定

- 后端是一个 Spring Boot 单体应用，默认端口 `8080`。
- 请求与响应使用 JSON；日期使用 `yyyy-MM-dd`，时间使用 `yyyy-MM-dd HH:mm:ss`；工资和奖金单位为“元”。
- 统一响应结构：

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
| `code` | `0` 成功，`1` 业务失败，`500` 系统异常 |
| `flag` | 成功为 `true`，失败为 `false` |
| `message` | 提示信息 |
| `data` | 业务数据，可能为 `null` |
| `count` | 分页总数，非分页接口通常为 `null` |

> 当前 B 分支使用临时 `Result` 和 `GlobalExceptionHandler`（文件中标注 `TODO(A)`）。A 合并后可能替换为正式实现；业务失败可能采用 HTTP 200 + `code=1`，也可能采用其他状态码。前端 `apiFetch()` 同时处理“HTTP 非 2xx”和“响应体 `code`/`flag` 表示失败”两种情况。

### 2.1 鉴权（待 A 合并）

项目总文档约定：除登录和健康检查外，请求头需要：

```text
Authorization: Bearer <token>
```

当前 develop 分支尚未合并 A 的登录拦截器，因此员工接口在本地可以直接访问。前端已经在 `apiFetch()` 中统一注入 token，并在 HTTP 401 时清理 localStorage 并返回登录页。

### 2.2 健康检查（待 A 合并）

预留接口：`GET /api/health`。当前分支没有该 Controller；由于 B 分支的临时 `GlobalExceptionHandler` 会兜底处理找不到的请求，实际可能返回 HTTP 200 + `code=500`。部署脚本会识别这种情况并给出警告。

## 3. 登录认证接口（待 A 合并）

以下路径来自项目总文档，当前分支 **没有实现**。前端登录页已经按此约定预留请求。

| 方法 | 路径 | 用途 | 当前状态 |
|---|---|---|---|
| POST | `/api/auth/login` | 登录 | 待 A 合并 |
| GET | `/api/auth/me` | 当前用户 | 待 A 合并 |
| POST | `/api/auth/logout` | 退出 | 待 A 合并 |

前端登录页当前提交：

```json
{
  "username": "admin",
  "password": "123456"
}
```

前端从响应的 `data.token` 读取 token（兼容 `data.accessToken`），保存到 `localStorage` 的 `emp_token` 键。登录接口的最终字段名以 A 合并后的代码为准；如果字段不同，需要同步修改 `src/main/resources/static/js/app.js` 中的 `extractToken()`。

当前分支下访问登录页会提示“登录接口尚未接入（A 模块未合并）”，可以点击“暂不登录，进入员工管理预览”进入员工管理页。

## 4. 员工管理接口（已实现）

来源：`src/main/java/com/example/demo/controller/EmpController.java`。
更详细的 B 模块说明见 [B-员工管理.md](接口说明/B-员工管理.md)。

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
| `createTime` | String | 创建时间，格式 `yyyy-MM-dd HH:mm:ss` |
| `updateTime` | String | 更新时间，格式 `yyyy-MM-dd HH:mm:ss` |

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
| `pageNum` | 1 | 页码；小于 1 时按 1 处理，超过最后一页时自动调整到最后一页 |
| `pageSize` | 8 | 每页条数；小于 1 时按 8 处理，最大 100 |
| `ename` | — | 姓名模糊查询 |
| `job` | — | 岗位模糊查询 |
| `deptno` | — | 部门精确查询 |
| `minSal` | — | 最低工资（含），单位元 |
| `maxSal` | — | 最高工资（含），单位元 |

响应示例（记录值仅为结构示意）：

```json
{
  "code": 0,
  "flag": true,
  "message": "操作成功",
  "data": {
    "list": [
      {
        "empno": 7369,
        "ename": "张三",
        "job": "文员",
        "mgr": 7566,
        "hiredate": "2026-01-15",
        "sal": 8000.00,
        "comm": 1000.00,
        "deptno": 10,
        "createTime": "2026-01-15 10:00:00",
        "updateTime": "2026-01-15 10:00:00",
        "dname": "财务部",
        "mgrName": "李强"
      }
    ],
    "total": 14,
    "pageNum": 1,
    "pageSize": 8
  },
  "count": 14
}
```

业务错误示例：

```json
{
  "code": 1,
  "flag": false,
  "message": "最低工资不能大于最高工资",
  "data": null,
  "count": null
}
```

### 4.3 员工下拉选项

**`GET /api/emp/options`**

返回 `data` 为员工数组，字段：`empno`、`ename`、`job`、`deptno`、`dname`，按工号升序。

### 4.4 员工详情

**`GET /api/emp/{empno}`**

成功返回 `data` 为单个员工；不存在时返回业务错误“员工不存在”。

### 4.5 新增员工

**`POST /api/emp/add`**

```json
{
  "empno": null,
  "ename": "示例员工",
  "job": "文员",
  "mgr": null,
  "hiredate": "2026-01-15",
  "sal": 8000.00,
  "comm": null,
  "deptno": 10
}
```

示例值只说明格式，不是种子数据实测结果。`empno` 不传或为 `null` 时由后端自动生成；响应 `data` 为新增后的员工详情。

### 4.6 修改员工

**`POST /api/emp/update`**

请求体字段同新增，但 `empno` 必填。后端按 `empno` 定位记录，不修改主键；`mgr`、`sal`、`comm` 传空时会按空值更新，因此前端提交完整表单。

### 4.7 删除员工

**`POST /api/emp/delete/{empno}`**

员工不存在或有直接下属时拒绝删除；成功返回 `data=null`。

### 4.8 批量删除

**`POST /api/emp/batchDelete`**

```json
{
  "empnos": [7369, 7900]
}
```

- `empnos` 不能为空；
- 去重后最多 100 条；
- 任意一条不存在或有直接下属时整批失败，不删除任何一条；
- Service 使用 `@Transactional` 保证原子性。

### 4.9 错误提示汇总

| 场景 | 提示 |
|---|---|
| 工号为空 | 工号不能为空 |
| 工号重复 | 工号已存在 / 工号已存在，请重试 |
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

## 5. 部门管理接口（待 C 合并）

以下路径来自项目总文档，当前分支 **没有实现**：

| 方法 | 路径 | 用途 | 当前状态 |
|---|---|---|---|
| GET | `/api/dept/list` | 部门列表 | 待 C 合并 |
| POST | `/api/dept/add` | 新增部门 | 待 C 合并 |
| POST | `/api/dept/update` | 修改部门 | 待 C 合并 |
| POST | `/api/dept/delete/{deptno}` | 删除部门 | 待 C 合并 |

前端 `loadDepartments()` 会先尝试调用 `GET /api/dept/list`；如果接口返回 404 或空列表，则使用项目总文档中的 4 个初始部门（10 财务部、20 研发部、30 销售部、40 运营部）作为临时下拉数据。C 合并后接口可用时会自动切换为真实数据，不再使用兜底列表。

## 6. 数据统计接口（待 D 合并）

| 方法 | 路径 | 用途 | 当前状态 |
|---|---|---|---|
| GET | `/api/stat/overview` | 人员/工资总览 | 待 D 合并 |
| GET | `/api/stat/dept` | 部门统计 | 待 D 合并 |

前端数据统计页当前为占位页面，没有调用这两个接口。

## 7. 前端对接说明

- 前端为原生 HTML + CSS + JavaScript，不需要 Node.js、npm 或前端构建工具。
- 入口：`src/main/resources/static/index.html`（登录）、`src/main/resources/static/app.html`（后台主界面）。
- 请求封装：`src/main/resources/static/js/app.js` 中的 `apiFetch()`。
- 动态文本统一通过 `escapeHtml()` 转义；员工表格使用事件委托处理编辑、删除和勾选。
- token 保存到 `localStorage`，键名为 `emp_token`；请求自动带 `Authorization: Bearer <token>`。
- HTTP 401 会清理 token 并跳回 `index.html?expired=1`。
- 当前分支无鉴权拦截器时，登录页提供“员工管理预览”入口，直接打开 `app.html`；A 合并后，后端返回 401 会自动跳回登录页。

## 8. OpenAPI 文档

`docs/openapi.json` 只包含当前已实现的 7 个员工管理接口。A/C/D 合并后再补充登录、部门、统计和健康检查路径。

启动应用后可以访问：

- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 静态文件版本：`docs/openapi.json`

> 注意：当前分支没有 F 的数据库脚本时，应用启动会因缺少 `empdb` 表而无法完成员工接口查询；Swagger 文档本身仍依赖应用成功启动。
