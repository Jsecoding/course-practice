# C - 部门管理接口说明

> 维护人：C　评审人：B。  
> 本文件只说明部门管理模块的接口；E 的统一接口文档 `docs/API.md` 合并时，可将本文作为 C 模块来源。  
> 当前状态：代码已实现，单元测试通过；F 的数据库脚本和 E 的数据库环境尚未合并，实际接口验收需在数据库接入后补齐，未执行的内容不写成已通过。

## 1. 公共约定

- 基础路径：`/api/dept`
- 鉴权：除登录、健康检查外，请求头需要 `Authorization: Bearer <token>`，由 A 的拦截器 `AuthInterceptor` 统一处理；C 不重复实现。未登录访问返回 HTTP 401。
- 统一响应由 A 负责：`code`、`flag`、`message`、`data`、`count`。
  - `code=0` 成功，`code=1` 业务失败，`code=500` 系统异常。
  - 业务失败由 A 的 `GlobalExceptionHandler` 转换为统一响应；本模块通过 `BusinessException` 抛出业务错误。
- 请求与响应均为 JSON。

## 2. 部门字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `deptno` | Integer | 部门编号，主键，必填，正整数，不能重复；修改时用于定位记录，不允许换主键 |
| `dname` | String | 部门名称，必填，最多 20 个字符 |
| `loc` | String | 部门办公城市/地址，最多 20 个字符，可以为空 |
| `empCount` | Integer | 部门人数，仅部门列表返回，不参与写入 |

字段长度和必填规则对应 `dto/DeptSaveRequest.java` 上的 Jakarta Validation 注解，Service 中也有同样的防御性校验。

## 3. 部门列表（带人数）

**`GET /api/dept/list`**

- 无请求参数。
- 返回 `List<Dept>`，按 `deptno` 升序排列；每个部门带 `empCount`。
- 使用 `LEFT JOIN emp` 和 `COUNT(e.empno)` 统计人数，没有员工的部门也会返回，`empCount=0`。

响应示例（示意，具体记录值以 F 的种子数据为准）：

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

## 4. 新增部门

**`POST /api/dept/add`**

请求体字段：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `deptno` | Integer | 是 | 部门编号，正整数，不能重复 |
| `dname` | String | 是 | 部门名称，最多 20 个字符 |
| `loc` | String | 否 | 部门地址，最多 20 个字符；为空时按 `null` 保存 |

行为：

- `dname` 和 `loc` 会去除首尾空格；`dname` 去空格后为空则失败；`loc` 去空格后为空字符串时保存为 `null`。
- 先通过 `DeptMapper.selectByDeptno` 检查编号是否已存在，存在则返回业务错误“部门编号已存在”。
- 并发新增时由主键约束兜底，`DuplicateKeyException` 转换为“部门编号已存在，请重试”。
- 成功返回 `message="新增成功"`，`data` 为新增后的部门（`deptno`、`dname`、`loc`；`empCount` 为 `null`）。

请求示例：

```json
{
  "deptno": 50,
  "dname": "测试部",
  "loc": "杭州"
}
```

成功响应示例：

```json
{
  "code": 0,
  "flag": true,
  "message": "新增成功",
  "data": { "deptno": 50, "dname": "测试部", "loc": "杭州", "empCount": null },
  "count": null
}
```

重复编号响应示例：

```json
{
  "code": 1,
  "flag": false,
  "message": "部门编号已存在",
  "data": null,
  "count": null
}
```

## 5. 修改部门

**`POST /api/dept/update`**

- 请求体字段同新增：`deptno` 必填且必须已存在；`dname` 必填；`loc` 可空。
- 按 `deptno` 定位记录，只更新 `dname` 和 `loc`，不修改主键。
- 部门不存在时返回业务错误“部门不存在”。
- 成功返回 `message="修改成功"`、`data=null`。

请求示例：

```json
{
  "deptno": 50,
  "dname": "测试二部",
  "loc": "宁波"
}
```

## 6. 删除部门

**`POST /api/dept/delete/{deptno}`**

- 路径参数 `deptno` 为部门编号。
- 部门编号为空或不是正整数：返回“部门编号不能为空”或“部门编号必须为正整数”。
- 部门不存在：返回“部门不存在”。
- 通过 `DeptMapper.countEmpByDeptno` 检查该部门下的员工数；大于 0 时拒绝删除，提示“该部门下还有 N 名员工，不能删除”。
- 删除成功返回 `message="删除成功"`、`data=null`。

请求示例：

```text
POST /api/dept/delete/50
```

有人部门删除失败示例：

```json
{
  "code": 1,
  "flag": false,
  "message": "该部门下还有 3 名员工，不能删除",
  "data": null,
  "count": null
}
```

## 7. 错误提示汇总

| 场景 | 提示 |
|---|---|
| 请求体为空 | 请求数据不能为空 |
| 部门编号为空 | 部门编号不能为空 |
| 部门编号不是正整数 | 部门编号必须为正整数 |
| 部门名称为空 | 部门名称不能为空 |
| 部门名称超过 20 个字符 | 部门名称最多 20 个字符 |
| 部门地址超过 20 个字符 | 部门地址最多 20 个字符 |
| 新增时编号重复 | 部门编号已存在 |
| 并发新增触发主键冲突 | 部门编号已存在，请重试 |
| 修改/删除的部门不存在 | 部门不存在 |
| 删除的部门下还有员工 | 该部门下还有 N 名员工，不能删除 |

## 8. 与员工模块的接口约定

- 员工模块（B）在新增/修改员工时通过 `DeptMapper.selectByDeptno(deptno)` 校验部门是否存在；本模块保留该方法，并返回 `deptno`、`dname`、`loc`。
- 本模块删除部门时通过 `emp.deptno` 统计员工人数，因此依赖 F 的 `dept`、`emp` 表结构和 B 的员工数据。

## 9. 当前实现说明

- 接口实现文件：`src/main/java/com/example/demo/controller/DeptController.java`、`service/DeptService.java`、`mapper/DeptMapper.java`、`mapper/DeptMapper.xml`、`entity/Dept.java`、`dto/DeptSaveRequest.java`。
- 单元测试：`src/test/java/com/example/demo/service/DeptServiceTest.java`，共 19 个用例，使用 Mockito 替代 Mapper，不依赖数据库。
- 依赖 F 提供 `dept`、`emp` 表和初始数据；依赖 A 提供 `Result`、`GlobalExceptionHandler`、登录鉴权；依赖 E 配置 MyBatis 的 `mapper-locations`。
- 数据库接入前，页面/接口级验收结果记为【待补充】，以联调后的真实响应为准。
