# E - 前端、测试、配置与部署个人功能文档

> 姓名：【姓名】
> 学号：【学号】
> 负责模块：前端页面 + 测试 + 配置 + 部署
> 开发分支：`feature/frontend-ops`
> 评审人：D
> 当前基线：`develop` 分支已合并 B（员工管理）模块；A/C/D/F 尚未合并。

## 一、模块简介

本项目是一个企业人事管理系统课程实践项目，采用 Spring Boot 单体应用架构。项目由六个人分模块完成：

- A 负责登录认证与公共基础；
- B 负责员工管理；
- C 负责部门管理；
- D 负责数据统计；
- E 负责前端页面、测试、配置和部署；
- F 负责数据库。

本人负责的是 E 模块，也就是“让系统能被看见、能被操作、能被验证、能被部署”的工程部分。前端负责把后端接口变成中文页面；测试负责证明核心逻辑不是只靠肉眼检查；配置负责让项目能稳定构建；CI 负责让每次提交自动检查；部署脚本负责让 jar 能在 Linux 上启动和停止。

按照项目总文档，E 不写后端的 Controller → Service → Mapper 业务代码。当前 `develop` 只合并了 B 的员工管理模块，所以本人的前端先完整适配员工管理页面，登录、部门、统计等页面和接口按照项目总文档预留位置，等对应模块合并后再接入。

## 二、本人负责的文件范围和职责

### 2.1 主要文件

| 文件 | 作用 |
|---|---|
| `src/main/resources/static/index.html` | 登录页 |
| `src/main/resources/static/app.html` | 后台主界面：员工管理、部门管理、数据统计 |
| `src/main/resources/static/css/style.css` | 全站样式与响应式布局 |
| `src/main/resources/static/js/app.js` | 登录、请求封装、员工页面交互 |
| `src/main/resources/static/favicon.svg` | 网站图标 |
| `src/test/java/com/example/demo/service/EmpServiceTest.java` | 员工管理 Service 单元测试 |
| `pom.xml` | Maven 构建、依赖、Java 17、Spring Boot 4.0.11 |
| `src/main/resources/application.properties` | 端口、数据库、MyBatis、日志、springdoc 配置 |
| `docker-compose.yml` | MySQL 8.4 容器 |
| `scripts/start.sh` | 后台启动 jar、写 PID、日志、可选健康检查 |
| `scripts/stop.sh` | 停止服务、清理 PID |
| `scripts/status.sh` | 查看进程与健康检查 |
| `.github/workflows/ci.yml` | GitHub Actions 自动执行测试并上传报告 |
| `.github/PULL_REQUEST_TEMPLATE.md` | PR 检查清单 |
| `docs/API.md` | 当前接口说明与前端对接约定 |
| `docs/DEPLOY.md` | 构建、MySQL、Linux、systemd 部署说明 |
| `docs/openapi.json` | 当前员工接口的 OpenAPI 描述 |
| `docs/测试指南.md` | 单元测试、接口测试和页面回归说明 |
| `README.md` | 项目总览、当前进度、快速开始 |
| `.gitignore` | 忽略构建产物、IDE、日志、环境变量等 |

### 2.2 我做了什么，没做什么

我做了：

- 写页面、写样式、写前端交互和请求封装；
- 对接 B 的员工管理接口；
- 为 A 的登录接口预留登录页、token 和 401 逻辑；
- 为 C 的部门接口预留页面和部门下拉兜底；
- 为 D 的统计接口预留统计页占位；
- 写员工管理单元测试；
- 配置 Maven、数据库连接、Docker Compose、启停脚本、CI、PR 模板和文档；
- 补上仓库缺失的 `.gitignore`。

我没有做：

- 没有修改 B 的 `EmpController`、`EmpService`、`EmpMapper`、`EmpMapper.xml`；
- 没有修改 B 留下的 A/C 临时桩，如 `Result`、`GlobalExceptionHandler`、`DeptMapper`、`Dept`；
- 没有写 F 的数据库表结构和 `sql/empdb.sql`；
- 没有把未合并的 A/C/D 模块写成“已完成”；
- 没有把没有实际运行过的接口测试、页面测试或 CI 结果写成已通过。

### 2.3 当前已合并和未合并的依赖

| 模块 | 本人页面对它的使用 | 当前状态 |
|---|---|---|
| A 登录认证与公共基础 | 登录页、`/api/auth/login`、`/api/auth/me`、`/api/auth/logout`、`/api/health`、401 跳转 | 待合并，前端已预留 |
| B 员工管理 | `/api/emp/*` 共 7 个接口 | 已合并并完成对接 |
| C 部门管理 | `/api/dept/list` 用于部门下拉和部门页 | 待合并，前端有初始部门兜底 |
| D 数据统计 | `/api/stat/overview`、`/api/stat/dept` | 待合并，页面占位 |
| F 数据库 | `emp`、`dept`、`sys_user` 表及初始数据 | 待合并，`sql/empdb.sql` 当前不存在 |

## 三、页面结构、导航和页面说明

### 3.1 页面组成

前端没有使用 Vue、React 等框架，也没有 Node.js 构建步骤，全部是原生 HTML + CSS + JavaScript，直接由 Spring Boot 的 `static` 目录提供。

整体分为两个页面：

1. `index.html`：登录页；
2. `app.html`：登录后的后台主界面。

### 3.2 登录页结构

登录页分成左右两部分：

- 左侧是品牌介绍，包含项目名称、功能说明和当前模块接入状态；
- 右侧是登录表单，包含用户名、密码、登录按钮、错误提示、演示账号和“员工管理预览”入口。

### 3.3 后台主界面结构

`app.html` 使用左侧导航 + 右侧内容区的布局：

- 左侧导航：
  - 员工管理（已接入）；
  - 部门管理（待接入）；
  - 数据统计（待接入）。
- 顶部栏：
  - 当前页面标题与副标题；
  - 当前用户；
  - 登录/退出按钮。
- 内容区：
  - `#view-emp`：员工管理；
  - `#view-dept`：部门管理占位；
  - `#view-stat`：数据统计占位。

页面初始视图由 `getInitialView()` 读取地址栏 hash 决定，`showView(view, reloadEmployee)` 负责切换导航高亮、显示/隐藏视图、更新标题。

### 3.4 导航和视图切换

导航按钮使用 `data-view` 标记视图名。点击导航时：

1. 判断 `VIEW_META[view]` 是否存在；
2. 用 `history.replaceState()` 把 `#emp`、`#dept` 或 `#stat` 写入地址栏；
3. 调用 `showView(view, true)`；
4. 切回员工页时重新加载当前页数据。

地址栏 hash 变化时也会触发 `hashchange`，调用 `showView(getInitialView(), true)`，这样刷新页面后仍能停留在原来的视图。

### 3.5 为什么部门页和统计页先做占位

当前 `develop` 分支没有 C 的部门 Controller，也没有 D 的统计 Controller。如果我现在写部门卡片、统计图表并调用这些接口，页面打开只会报 404 或 500，还会把“未完成”误写成“已完成”。

因此这两页保留导航、标题和占位说明，写明预留接口路径，等 C、D 合并后再补充真实交互。这符合“先只适配员工管理模块，剩下的可预留空位”的要求。

## 四、登录页、员工页、部门页、统计页详细说明

### 4.1 登录页

#### 页面元素

| 元素 ID | 作用 |
|---|---|
| `loginForm` | 登录表单 |
| `username` | 用户名输入框 |
| `password` | 密码输入框 |
| `loginError` | 错误提示区域 |
| `loginSubmit` | 登录按钮 |

#### 登录流程

`initLoginPage()` 在页面加载时绑定 `submit` 事件；`handleLoginSubmit(event)` 负责：

1. 调用 `event.preventDefault()` 阻止表单默认提交；
2. 读取用户名和密码，检查是否为空；
3. 禁用登录按钮，显示“登录中…”；
4. 调用 `apiFetch('/api/auth/login', { method: 'POST', auth: false, body: true... })`；
5. 从响应中读取 token；
6. 把 token 保存到 `localStorage`；
7. 跳转到 `app.html`；
8. 失败时在 `loginError` 中显示错误；
9. 无论成功失败，最后都恢复按钮状态。

登录接口由 A 负责，当前分支没有这个接口。点击登录时，页面会显示“登录接口暂不可用（若 A 模块尚未合并，请先进入员工管理预览）”，不会伪造一个 token 或假装登录成功。

#### 演示账号

页面显示项目总文档约定的演示账号 `admin / 123456`。这是课程演示用账号，不是真实生产账号。

#### 预览入口

当前页面提供“暂不登录，进入员工管理预览”链接，直接进入 `app.html`。这是为了在 A 尚未合并时验证员工模块。A 合并后：

- 登录成功会保存 token；
- 请求会带 `Authorization`；
- 后端返回 401 时自动回登录页；
- 预览入口可以作为临时调试入口保留或按团队约定移除。

#### 已登录用户信息

`loadCurrentUser()` 在存在 token 时调用 `/api/auth/me`，从 `data.realName`、`data.real_name` 或 `data.username` 中取显示名。当前 A 未合并时，如果没有 token，会显示“未登录（预览）”，并显示预览提示条。

### 4.2 员工管理页

#### 页面元素

| 元素 ID | 作用 |
|---|---|
| `empFilterForm` | 筛选表单 |
| `filterEname` | 姓名筛选 |
| `filterJob` | 岗位筛选 |
| `filterDeptno` | 部门筛选 |
| `filterMinSal` | 最低工资 |
| `filterMaxSal` | 最高工资 |
| `resetFilterBtn` | 重置筛选 |
| `empTableBody` | 表格数据区 |
| `checkAll` | 全选本页 |
| `batchDeleteBtn` | 批量删除按钮 |
| `empTotal` | 总条数 |
| `pageSizeSelect` | 每页条数 |
| `pagination` | 分页区 |

#### 查询与筛选

`collectEmployeeQuery(pageNum)` 把筛选框的值整理成后端需要的 `EmpQuery`：

- `pageNum`、`pageSize` 一定会传；
- 姓名为空时不传，非空时传 `ename`；
- 岗位为空时不传，非空时传 `job`；
- 部门选择“全部部门”时不传，否则传 `deptno`；
- 最低工资、最高工资为空时不传，否则转成数字；
- 前端先检查最低工资是否大于最高工资，如果是则直接弹提示，不发送请求。

#### 分页

`loadEmployees(pageNum)` 调用 `POST /api/emp/page`。成功后将后端返回的：

- `data.list` 存到 `state.employees`；
- `data.total`（或响应 `count`）存到 `state.total`；
- `data.pageNum` 存到 `state.pageNum`；
- `data.pageSize` 存到 `state.pageSize`。

`renderPagination()` 根据总数计算总页数，生成“上一页/下一页”按钮和“第 x / y 页”文字。页码越界时 B 的 Service 会自动调整到最后一页，前端使用后端返回的 `pageNum` 回填，保持状态一致。

`pageSizeSelect` 支持 8、16、32、64 条，切换后回到第 1 页重新查询。

#### 表格渲染

`renderEmployeeTable()` 用模板字符串生成表格行，展示：

- 选择框；
- 工号；
- 姓名；
- 岗位；
- 部门（优先显示 `dname`，没有时显示 `#部门编号`）；
- 上级（优先显示 `mgrName`，没有时显示 `#工号`）；
- 入职日期；
- 工资（元，`formatMoney()` 保留两位小数）；
- 奖金（元）；
- 操作（编辑、删除）。

空数据时显示“暂无符合条件的员工数据”，加载中显示“正在加载员工数据…”。

#### 全选与批量删除

点击 `checkAll` 时，`bindAppEvents()` 中的事件处理会把当前页每一行的工号加入或移出 `state.selectedEmpnos`。

`syncCheckAll()` 根据当前页选中的数量设置全选框：

- 全部选中：`checked = true`；
- 部分选中：`indeterminate = true`；
- 全部未选：`checked = false`。

`updateBatchDeleteButton()` 控制批量删除按钮是否可用，并显示“批量删除（N）”。

批量删除前会打开自定义确认弹窗，提示“任意一条失败时整批不会删除”，确认后调用 `POST /api/emp/batchDelete`。

#### 新增和编辑弹窗

点击“新增员工”或表格行的“编辑”会调用 `openEmployeeModal(empno)`：

1. 记录 `state.editingEmpno`；
2. 重置表单；
3. 修改弹窗标题；
4. 调用 `/api/emp/options` 加载上级下拉；
5. 渲染部门和上级选项；
6. 编辑时调用 `GET /api/emp/{empno}` 获取详情并回填；
7. 打开弹窗并聚焦姓名输入框。

新增时工号输入框可以留空，提示“系统按当前最大工号 + 1 生成”；编辑时工号输入框禁用，避免误改主键。

#### 表单校验

`validateEmployeeForm(employee)` 在前端先做一层校验：

- 姓名、岗位必填，且不超过 20 个字符；
- 入职日期必填；
- 部门必选；
- 工号如果填写，必须是正整数；
- 上级如果填写，必须是正整数；
- 工号与上级不能相同；
- 工资、奖金如果填写，必须是非负数，且最多 5 位整数、2 位小数。

后端 B 的 `EmpSaveRequest` 也有 Bean Validation，前端校验只是提前拦截明显错误，不能替代后端校验。

#### 提交

`handleEmployeeFormSubmit(event)` 根据 `state.editingEmpno` 判断调用：

- 新增：`POST /api/emp/add`；
- 修改：`POST /api/emp/update`。

修改时即使某些字段为空，也会把 `mgr`、`sal`、`comm` 以 `null` 放入请求体，因为 B 的 Service 对空值按“清空”处理；前端提交完整表单，避免误清空。

#### 删除

点击行内“删除”会打开 `#confirmModal`，确认后调用 `POST /api/emp/delete/{empno}`。如果当前页只剩这一条且不是第 1 页，删除成功后回到上一页，避免停留在空页。

### 4.3 部门管理页

当前为占位页，`#view-dept` 中显示：

- 标题“部门管理”；
- 当前占位原因；
- 预留接口：`GET /api/dept/list`、`POST /api/dept/add`、`POST /api/dept/update`、`POST /api/dept/delete/{deptno}`。

员工页的部门下拉由 `loadDepartments()` 准备：

1. 先调用 C 预留的 `GET /api/dept/list`；
2. 如果接口可用且返回非空列表，使用真实部门；
3. 如果接口尚未合并（404、500 或空列表），使用项目总文档中的 4 个初始部门：10 财务部、20 研发部、30 销售部、40 运营部。

这个兜底只用于当前“只有 B 模块”的阶段。C 合并后，接口返回真实部门，前端会自动使用真实数据。

### 4.4 数据统计页

当前为占位页，`#view-stat` 中显示标题、占位原因和预留接口：

- `GET /api/stat/overview`；
- `GET /api/stat/dept`。

页面没有调用尚未存在的统计接口，也没有伪造统计数字。

## 五、请求封装、token、401 和 XSS 防护

### 5.1 统一请求封装

所有前端请求都通过 `apiFetch(path, options)` 发出。它做了几件事：

1. 默认使用 GET；
2. 如果传了 `body`，自动加 `Content-Type: application/json` 并 `JSON.stringify`；
3. 除 `auth: false` 的登录请求外，从 `localStorage` 读取 token，写入 `Authorization: Bearer <token>`；
4. 使用 `fetch` 发起请求；
5. 网络失败时抛出“网络异常，请检查后端服务是否已启动”；
6. HTTP 401 时清理 token 并跳回登录页；
7. 尝试解析 JSON；
8. HTTP 非 2xx 时读取响应中的 `message` 作为错误；
9. 响应体 `code != 0` 或 `flag === false` 时也抛出业务错误。

这样每个页面不用重复写 token、JSON 和错误处理。

### 5.2 token 保存位置

按照项目总文档，token 保存到 `localStorage`，键名为 `emp_token`。相关函数：

- `getToken()`：读取 token；
- `setToken(token)`：保存 token；
- `clearToken()`：清除 token。

`localStorage` 是浏览器提供的本地存储，关闭页面后仍然存在；它比内存变量方便，但也会被 XSS 读取，因此页面必须对动态文本做转义。这是按项目要求使用的方案，不是生产级安全方案的替代品。

### 5.3 401 自动回登录页

`apiFetch()` 检测到 HTTP 401 时调用 `handleUnauthorized()`：

1. `clearToken()` 清理本地 token；
2. 如果当前在后台页面，跳转到 `index.html?expired=1`；
3. 登录页读取 `expired=1` 后显示“登录已失效，请重新登录”。

B 的临时 `GlobalExceptionHandler` 当前会把“找不到接口”等异常转成 HTTP 200 + `code=500`，所以当前分支下登录接口缺失时的表现是“业务错误提示”，不是 401；A 合并后按项目约定使用真正的 HTTP 401。

### 5.4 XSS 防护

前端所有动态文本都通过 `escapeHtml(value)` 转义：

```js
function escapeHtml(value) {
    return String(value == null ? '' : value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
```

员工姓名、岗位、部门名、上级名等来自数据库的文本在拼进表格 HTML 前都会转义。提示框和确认弹窗用 `textContent` 赋文本，不解析 HTML。部门/上级下拉选项使用 `document.createElement` 和 `textContent` 创建，不拼 HTML。

本地冒烟测试中专门插入了姓名为 `<script>x</script>` 的员工，页面按普通文本显示，`#empTableBody` 中没有生成 `script` 元素。

### 5.5 事件委托

员工表格的编辑、删除和勾选没有给每一行单独绑定监听器，而是把监听器绑定在 `#empTableBody` 上，通过 `event.target.closest('button[data-action]')`、`closest('.row-check')` 找到具体元素。这样分页刷新后不需要重新绑定事件，代码也更简洁。

## 六、测试分层、测试用例和验收

### 6.1 测试分层

我把测试分成三层：

1. **单元测试**：只测 Service 业务规则，Mock 掉 Mapper，不连数据库；
2. **接口测试**：启动应用后，用 curl/Apifox/Swagger 调 HTTP 接口，连真实 MySQL；
3. **页面回归**：用浏览器操作页面，检查筛选、分页、增删改、退出等交互。

此外，GitHub Actions 负责在 push 和 PR 时自动跑 `mvn -B clean test`，保证每次提交都经过单元测试。

### 6.2 单元测试

测试文件：`src/test/java/com/example/demo/service/EmpServiceTest.java`。

使用 JUnit 6、Mockito、AssertJ。通过 `@Mock` 替代 `EmpMapper` 和 `DeptMapper`，用 `@InjectMocks` 创建 `EmpService`，不启动 Spring 容器和数据库。

覆盖的测试组：

- 分页：默认值、空数据、姓名/岗位去空格、页码越界、每页上限 100、工资区间倒置；
- 下拉选项与详情：委托 Mapper、工号为空、员工不存在；
- 新增：自动工号、显式工号重复、部门不存在、上级为本人、上级不存在、并发主键冲突；
- 修改：请求为空、工号为空、员工不存在、正常更新、更新影响 0 行；
- 删除：工号为空、员工不存在、有下属拒绝、无下属成功；
- 批量删除：空请求、空列表、超过 100 条、去重、含不存在员工、含被引用为上级的员工、正常删除。

执行命令：

```bash
mvn -B clean test
```

本地结果（2026-12-27，Maven 3.9.16，JDK 21.0.13）：

```text
Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 6.3 接口测试和页面冒烟

单元测试不能证明 SQL、数据库连接和前端请求都正确，所以我又用临时 MySQL 8.4 容器做了联调验证。临时 SQL 只用于本地验证，没有提交到仓库，也不是 F 的正式 `sql/empdb.sql`。

实际验证通过：

- 默认分页 14 条、部门 30 有 6 条、部门 40 为空、页码越界自动调整、`pageSize=200` 按 100 处理；
- 工资区间倒置返回业务错误；
- 员工选项和详情接口正常，中文显示正常；
- 新增自动生成工号、修改、删除、有下属删除保护、批量删除整批失败和成功均正常；
- 静态资源 200，`/v3/api-docs` 200，Swagger UI 可跳转；
- 使用 jsdom 跑页面脚本的 11 项冒烟检查通过：登录接口缺失提示、员工列表加载、部门/统计占位、筛选、重置、工资区间校验、分页、全选、批量确认、新增、编辑、删除、XSS 转义。

尚未验证：

- F 的正式数据库脚本和初始数据；
- A 的登录成功、当前用户、退出、健康检查、HTTP 401 拦截；
- C 的部门接口和 D 的统计接口；
- 真实浏览器下的 CSS 响应式布局。

### 6.4 页面回归用例

`docs/测试指南.md` 中列出了 UI-01 到 UI-25 的页面回归步骤，包括：

- 列表加载、筛选、分页；
- 全选本页、批量删除；
- 新增、编辑、删除；
- XSS 特殊文本；
- 手机尺寸响应式布局；
- 登录成功/失败、401 回登录页；
- 部门/统计占位页。

这些用例中依赖 A/C/D/F 的部分，等对应模块合并后再实际执行并把结果回填。

### 6.5 验收证据

- 单元测试：`target/surefire-reports/`；
- 接口验证：curl 命令和响应摘要，记录在 `docs/测试指南.md`；
- 页面冒烟：本地 11 项结果，记录在 `docs/测试指南.md`；
- CI：`.github/workflows/ci.yml`，运行后在 Actions 的 Artifacts 下载 `surefire-reports`。

## 七、Maven、配置文件、Docker、Linux 部署

### 7.1 Maven

`pom.xml` 由本人维护，主要配置：

- Spring Boot parent 4.0.11；
- `java.version=17`；
- `spring-boot-starter-webmvc`；
- `spring-boot-starter-validation`；
- `mybatis-spring-boot-starter` 4.0.1；
- `mysql-connector-j`；
- `springdoc-openapi-starter-webmvc-ui` 3.0.3；
- `spring-boot-starter-test`（测试作用域）。

artifactId 改为 `demo`，构建产物为：

```text
target/demo-0.0.1-SNAPSHOT.jar
```

构建命令：

```bash
mvn clean package
```

测试命令：

```bash
mvn -B clean test
```

### 7.2 application.properties

主要配置：

- `server.port=${SERVER_PORT:8080}`；
- `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver`；
- `spring.datasource.url=${DB_URL:...}`；
- `spring.datasource.username=${DB_USERNAME:emp_user}`；
- `spring.datasource.password=${DB_PASSWORD:emp123456}`；
- `mybatis.mapper-locations=classpath*:mapper/**/*.xml`；
- `mybatis.configuration.map-underscore-to-camel-case=true`；
- `spring.jackson.time-zone=Asia/Shanghai`；
- Springdoc 的 Swagger UI 和 API Docs 路径；
- 日志级别。

默认数据库账号来自项目总文档，是课堂演示账号；部署时可以通过环境变量覆盖，避免把真实密码写进代码。

### 7.3 Docker Compose

`docker-compose.yml` 使用 `mysql:8.4` 镜像，创建：

- 数据库 `empdb`；
- 应用账号 `emp_user`；
- 应用密码 `emp123456`；
- root 密码 `root123456`；
- 端口映射 3306；
- 数据卷 `mysql-data`；
- 初始化脚本目录 `./sql` 挂载到 `/docker-entrypoint-initdb.d`；
- healthcheck 使用 `mysqladmin ping`。

当前分支没有 F 的 `sql/empdb.sql`，所以 MySQL 容器可以启动，但业务表需要等 F 合并后再初始化。文档中明确写了这一点，避免误以为数据库已经完整。

### 7.4 启停脚本

`scripts/start.sh`：

1. 检查 java 和 jar 是否存在；
2. 检查 PID 文件，避免重复启动；
3. 清理失效 PID；
4. `nohup java ... -jar ... >> logs/app.log 2>&1 &`；
5. 写入 `app.pid`；
6. 检查进程是否存活，失败时输出日志末尾；
7. 如果系统有 curl，则最多等待 30 秒检查 `HEALTH_URL`。

`scripts/stop.sh`：

1. 读取 PID 文件；
2. 发送 `SIGTERM`；
3. 最多等待 30 秒；
4. 成功退出后清理 PID 文件。

`scripts/status.sh`：

1. 检查 PID 文件；
2. 检查进程是否存在；
3. 输出运行状态；
4. 如果有 curl，尝试健康检查。

当前 `/api/health` 由 A 负责且尚未合并，所以启动脚本会提示健康检查未通过，但不会把进程启动误判为失败；A 合并后健康检查会自动生效。

本地已用端口 18081 和临时数据库实际执行过 start → status → stop，脚本均按预期工作。

### 7.5 Linux 部署和 systemd

`docs/DEPLOY.md` 给出了：

- JDK、Maven、MySQL、Docker 的环境要求；
- 启动 MySQL 的命令；
- 构建 jar 的命令；
- 前后台运行方式；
- 环境变量说明；
- Linux 目录建议；
- systemd unit 示例；
- 防火墙放行 8080；
- `/api/health` 和员工接口的验证命令；
- 常见问题排查。

部署脚本没有写死服务器地址和真实密码；数据库密码通过环境变量传入。

## 八、GitHub Actions 和测试留痕

### 8.1 CI 配置

`.github/workflows/ci.yml` 在以下情况触发：

- push 到 `main`、`develop`；
- PR 到 `main`、`develop`；
- `workflow_dispatch` 手动触发。

步骤：

1. `actions/checkout@v4` 检出代码；
2. `actions/setup-java@v4` 安装 JDK 21，使用 Maven 缓存；
3. 执行 `mvn -B clean test`；
4. 无论成功失败，使用 `actions/upload-artifact@v4` 上传 `target/surefire-reports/`。

当前分支还没有实际触发过 GitHub Actions，因此文档不写“CI 已通过”；等 PR 提交后，以 Actions 的实际运行结果为准。

### 8.2 本地测试留痕

本地 Surefire 报告位置：

```text
target/surefire-reports/
```

本地测试结果见 `docs/测试指南.md`。其中的代码结果、临时数据库验证和 jsdom 冒烟结果都标明了执行方式和限制，没有把未运行的 A/C/D/F 测试写成已通过。

### 8.3 PR 模板

`.github/PULL_REQUEST_TEMPLATE.md` 要求填写：

- 修改说明；
- 分支、模块、评审人；
- 变更类型；
- 本地测试和页面验证记录；
- 是否修改其他成员模块或公共文件；
- 是否提交了 target、日志、IDE 配置、密码、token；
- 未验证内容是否明确标记。

## 九、与其他模块的协作关系

### 9.1 与 A 的协作

A 负责：

- 统一响应 `Result`；
- 统一异常处理；
- 登录接口、当前用户、退出；
- token 签发、解析、撤销；
- 登录拦截器；
- CORS；
- 健康检查；
- `sys_user` 实体、Mapper 和登录 DTO。

前端通过以下方式配合 A：

- 登录页调用 `/api/auth/login`；
- `apiFetch()` 自动注入 `Authorization`；
- 401 自动回登录页；
- 顶部显示 `/api/auth/me` 返回的用户信息；
- 退出调用 `/api/auth/logout`；
- 部署脚本和文档预留 `/api/health`。

当前 B 留下的临时 `Result`、`GlobalExceptionHandler` 等 A 桩文件我没有修改。A 合并后需要确认统一响应字段、登录响应 token 字段和 HTTP 状态码是否与前端一致；如果不一致，再同步调整 `extractToken()` 和 `apiFetch()`。

### 9.2 与 B 的协作

B 负责员工管理 7 个接口。前端严格按 B 的接口说明调用：

- `POST /api/emp/page`；
- `GET /api/emp/options`；
- `GET /api/emp/{empno}`；
- `POST /api/emp/add`；
- `POST /api/emp/update`；
- `POST /api/emp/delete/{empno}`；
- `POST /api/emp/batchDelete`。

前端已经处理：

- 分页响应 `data.list`、`data.total`、`data.pageNum`、`data.pageSize` 和顶层 `count`；
- 业务错误 `code=1`、`flag=false`；
- 字段 `dname`、`mgrName`、`hiredate`、`sal`、`comm`、`deptno`；
- 修改时 `mgr`/`sal`/`comm` 清空为 null 的后端行为；
- 删除保护、批量删除整批失败的提示。

我没有改动 B 的业务代码。B 的 7 个接口已在本地用临时数据库实际验证。

### 9.3 与 C 的协作

C 负责部门管理。前端预留：

- 部门管理占位页；
- 员工筛选和编辑表单中的部门下拉。

部门下拉先尝试调用 `GET /api/dept/list`，接口不可用时使用项目总文档的 4 个初始部门兜底。C 合并后，接口可用即自动切换。C 的部门删除保护、人数统计等逻辑由 C 负责，E 不重复实现。

### 9.4 与 D 的协作

D 负责数据统计。前端预留：

- 数据统计占位页；
- `/api/stat/overview`、`/api/stat/dept` 的导航位置。

当前统计页没有调用这两个接口，也不显示伪造的统计数字。D 合并后补充统计卡片、人员分布和薪资表。

### 9.5 与 F 的协作

F 负责数据库表结构、`sql/empdb.sql`、初始数据、数据库账号和权限。E 的 `docker-compose.yml` 挂载 `./sql` 目录，`application.properties` 使用项目总文档约定的数据库参数并通过环境变量覆盖。

当前分支没有 `sql/empdb.sql`，所以本地验证使用的是临时测试表，不代表 F 的正式数据库。正式联调时需要：

1. 拉取 F 的 SQL；
2. 重新初始化 MySQL；
3. 执行 `docs/测试指南.md` 中的接口测试和页面回归；
4. 把真实结果回填到测试文档和 API 文档。

### 9.6 与 Git 协作

本人分支是 `feature/frontend-ops`，评审人是 D。分支从 `develop` 拉出，提交前先同步 `develop`，通过 PR 合并，不直接 push `develop` 或 `main`。

我还补了 `.gitignore`，忽略：

- `target/`；
- IDE 配置；
- `logs/`、`*.log`、`app.pid`；
- `.env`、密钥文件；
- 临时文件和前端构建目录（为后续可能使用 Node 工具预留）。

这样其他成员提交时不容易误带构建产物和本地配置。

## 十、个人总结与学习收获

通过这次 E 模块的工作，我最大的收获是理解了“页面做出来”不等于“系统能交付”。一个功能要能被别人使用，还需要接口约定、错误处理、测试、构建、部署和文档。

第一，前端和后端的接口约定必须具体到字段和错误码。比如员工分页的 `data.list`、`data.total`，以及 `code=1` 表示业务失败，这些在写页面前就要核对清楚。项目总文档规定统一响应，B 的接口说明又补充了边界行为；我写前端时同时处理了 HTTP 非 2xx 和响应体 `code`/`flag`，这样 A 的正式异常处理合并后不容易出问题。

第二，前端不能只想着“正常流程”。我补了：

- 空数据提示；
- 加载中提示；
- 最低工资大于最高工资的前端拦截；
- 删除和批量删除确认；
- 401 清理 token 回登录页；
- 动态文本转义。

这些都属于用户看不到“成功”时仍然要正确处理的路径。

第三，测试需要分层。Mockito 单元测试可以快速验证 Service 的业务规则，但它不能证明 MyBatis SQL 和 MySQL 真的能执行；所以我用临时数据库做了接口验证，再用 jsdom 做了页面冒烟。三层证据互相补充，也让我更清楚哪些结论可以写“已通过”，哪些只能写“待联调”。

第四，配置和部署也是代码的一部分。`pom.xml` 的依赖版本、`application.properties` 的环境变量、Docker Compose 的初始化脚本挂载、启停脚本的 PID 和日志、CI 的 JDK 版本，任何一处不一致都会导致别人拉下来跑不起来。我在写文档时尽量给出命令、默认值和已知限制，而不是只写“已部署”。

第五，要尊重模块边界。当前只有 B 合并，我没有为了页面“看起来完整”去改 A/C/D 的代码，也没有伪造登录、部门、统计数据。相反，我用占位页、兜底部门、清晰的预览提示和文档说明，把当前进度如实地表达出来。后续模块合并时，按接口约定替换即可。

## 十一、3 分钟答辩提纲

1. **开场（20 秒）**
   我是 E，负责前端、测试、配置和部署，分支是 `feature/frontend-ops`，评审人 D。当前 develop 只合并了 B 的员工管理，所以本次先适配员工模块，其余模块预留占位。

2. **页面成果（50 秒）**
   登录页、员工管理页、部门/统计占位页。员工页支持姓名/岗位/部门/薪资筛选、分页、全选本页、批量删除、新增/编辑弹窗和删除确认。页面是原生 HTML/CSS/JS，没有 Node 构建。

3. **前端工程能力（40 秒）**
   统一 `apiFetch()`：JSON、token 注入、统一错误、401 回登录页。动态文本使用 `escapeHtml()`，下拉选项用 DOM API 创建，表格事件用事件委托。当前 A 未合并，页面显示预览模式。

4. **测试（40 秒）**
   `EmpServiceTest` 32 个 Mockito 单元测试，覆盖分页、自动工号、部门/上级校验、删除保护和批量删除；另外用临时 MySQL 做了接口联调，用 jsdom 做了 11 项页面冒烟。没有运行过的 A/C/D/F 测试没有写成通过。

5. **配置与部署（30 秒）**
   Maven 打 `target/demo-0.0.1-SNAPSHOT.jar`；Docker Compose 启动 MySQL 8.4；start/stop/status 脚本；GitHub Actions 跑 `mvn -B clean test` 并上传 Surefire 报告；部署文档包含 systemd 示例。

6. **结尾（20 秒）**
   当前限制是 A/C/D/F 尚未合并，正式数据库脚本缺失，登录和接口测试需要合并后重跑。我的代码已经按照接口约定预留对接点，后续合并时主要做联调和回填证据。

## 十二、常见答辩问题

### 问题 1：为什么只做了员工管理页面？

因为当前 develop 只合并了 B 的员工管理模块，A/C/D/F 都还没有合并。题目要求先适配员工管理，其余预留空位。我没有伪造登录、部门和统计数据，而是用占位页和兜底下拉保证当前页面可用，并写清楚后续接入点。

### 问题 2：没有 Node.js，前端怎么运行？

前端是原生 HTML/CSS/JS，不需要打包。文件放在 `src/main/resources/static/`，Spring Boot 启动后会作为静态资源提供，浏览器直接访问 `index.html` 或 `app.html` 即可。

### 问题 3：token 放在 localStorage 安全吗？

项目总文档要求 token 存 localStorage，所以按这个方案实现。它的风险是 XSS 可以读取，因此我做了动态文本转义、用 `textContent` 写提示、下拉选项用 DOM API 创建。生产环境更推荐 HttpOnly Cookie 等方案，但本课程项目按总文档约定。

### 问题 4：401 是怎么处理的？

`apiFetch()` 发现 HTTP 401 后，`handleUnauthorized()` 清掉 localStorage 的 token，并跳转到 `index.html?expired=1`。当前 A 的拦截器还没合并，所以这个流程需要 A 合并后用真实 401 再验证一次。

### 问题 5：前端如何防止把 HTML 当代码执行？

动态文本统一经过 `escapeHtml()`，把 `& < > " '` 转成实体；提示和确认框用 `textContent`；下拉选项用 `createElement` + `textContent`。本地测试插入了 `<script>x</script>` 作为姓名，页面按文本显示，没有生成 script 元素。

### 问题 6：为什么测试不直接连数据库？

单元测试的目标是快速验证 Service 的业务规则，所以用 Mockito 替代 Mapper，避免依赖 MySQL 和环境数据。数据库相关验证放在接口测试阶段，用真实 MySQL 执行。两者职责不同，不能互相替代。

### 问题 7：单元测试里，批量删除的“原子性”怎么测？

Service 的 `batchDelete` 使用 `@Transactional`，并且先检查所有工号再调用 `deleteBatch`。单元测试验证了：只要任意一条不存在或有下属，就不会调用 `deleteBatch`。事务回滚本身需要 Spring 容器和数据库集成测试，当前没有用 Mockito 测试代替事务测试，文档里也写的是“待数据库接入后验证”。

### 问题 8：为什么部门下拉要用 4 个初始部门兜底？

因为 C 的 `/api/dept/list` 还没合并，而员工筛选和新增必须选部门。前端先调用真实接口，接口不可用时使用项目总文档中的 4 个初始部门，保证员工页可以先验证。C 合并后会自动用真实数据。

### 问题 9：为什么 Docker Compose 现在启动 MySQL 后可能没有表？

因为 F 的 `sql/empdb.sql` 还没合并。Compose 已经把 `./sql` 挂到 MySQL 的初始化目录，但目录里没有脚本时数据库只会创建空的 `empdb`。这是当前阶段的事实，文档和部署说明里都写清楚了。

### 问题 10：CI 现在通过了吗？

我在本地执行的是 `mvn -B clean test`，32 个测试通过。CI 配置已经提交，但当前分支还没有实际在 GitHub Actions 上运行过，所以文档没有写“CI 已通过”。PR 提交后以 Actions 的真实结果为准。

### 问题 11：为什么改了 pom.xml 的 artifactId？

E 的要求和部署脚本需要明确的 jar 名称，我把 artifactId 设为 `demo`，构建产物是 `target/demo-0.0.1-SNAPSHOT.jar`，脚本和文档都使用这个名称，避免不同成员猜测 jar 路径。

### 问题 12：如果 A 合并后登录接口字段和前端不一致怎么办？

前端的登录字段集中在 `handleLoginSubmit()` 和 `extractToken()`，统一响应处理集中在 `apiFetch()`。A 合并后先核对登录请求字段、token 字段和 HTTP 状态码；如果有差异，只需要改这两个函数并在文档中同步，而不是每个页面都改。

## 附录：当前验证与待补充事项

### 已验证

- `mvn -B clean test`：32 个单元测试通过；
- 临时 MySQL 联调：员工分页、筛选、选项、详情、新增、修改、删除、删除保护、批量删除；
- jsdom 页面冒烟：11 项通过；
- 启停脚本：start → status → stop 实际执行通过；
- 静态资源、OpenAPI 文档接口可访问。

### 待补充

- F 的正式 `sql/empdb.sql` 和种子数据【待补充】；
- A 的登录成功、`/api/auth/me`、退出、401、`/api/health`【待补充】；
- C 的部门接口和部门页面【待补充】；
- D 的统计接口和统计页面【待补充】；
- 真实浏览器下的响应式布局回归【待补充】；
- GitHub Actions 实际运行结果【待补充】。
