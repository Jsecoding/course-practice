# E - 前端、测试、配置与部署个人功能文档

> 姓名：【姓名】
> 学号：【学号】
> 负责模块：前端页面 + 测试 + 配置 + 部署
> 开发分支：`feature/frontend-ops`
> 评审人：D
> 当前基线：`develop` 已合并 A（登录认证）、B（员工管理）、C（部门管理）、D（数据统计）、F（数据库），全部 17 个接口和四个前端页面均已对接。

## 一、模块简介

本项目是一个企业人事管理系统课程实践项目，采用 Spring Boot 单体应用架构。项目由六个人分模块完成：

- A 负责登录认证与公共基础；
- B 负责员工管理；
- C 负责部门管理；
- D 负责数据统计；
- E 负责前端页面、测试、配置和部署；
- F 负责数据库。

本人负责的是 E 模块，也就是“让系统能被看见、能被操作、能被验证、能被部署”的工程部分。前端把后端接口变成中文页面；测试证明核心逻辑不是只靠肉眼检查；配置让项目稳定构建；CI 让每次提交自动检查；部署脚本让 jar 能在 Linux 上启动和停止。

按照项目总文档，E 不写后端的 Controller → Service → Mapper 业务代码。本次在 A/B/C/D/F 全部合并后，我把登录、员工、部门、统计四个页面全部接入真实接口，移除了前一阶段的预览模式、部门兜底和占位页面。

## 二、本人负责的文件范围和职责

### 2.1 主要文件

| 文件 | 作用 |
|---|---|
| `src/main/resources/static/index.html` | 登录页 |
| `src/main/resources/static/app.html` | 后台主界面：员工管理、部门管理、数据统计 |
| `src/main/resources/static/css/style.css` | 全站样式与响应式布局 |
| `src/main/resources/static/js/app.js` | 登录、请求封装、员工、部门、统计页面交互 |
| `src/main/resources/static/favicon.svg` | 网站图标 |
| `src/test/java/com/example/demo/service/EmpServiceTest.java` | 本人维护的员工管理 Service 单元测试（32 个） |
| `pom.xml` | Maven 构建、依赖、Java 17、Spring Boot 4.0.11 |
| `src/main/resources/application.properties` | 端口、数据库、MyBatis、日志、springdoc 配置 |
| `docker-compose.yml` | MySQL 8.4 容器 |
| `scripts/start.sh` | 后台启动 jar、写 PID、日志、健康检查 |
| `scripts/stop.sh` | 停止服务、清理 PID |
| `scripts/status.sh` | 查看进程与健康检查 |
| `.github/workflows/ci.yml` | GitHub Actions 自动执行测试并上传报告 |
| `.github/PULL_REQUEST_TEMPLATE.md` | PR 检查清单 |
| `docs/API.md` | 17 个接口的统一说明与前端对接约定 |
| `docs/DEPLOY.md` | 构建、MySQL、Linux、systemd 部署说明 |
| `docs/openapi.json` | 全部 17 个接口的 OpenAPI 描述 |
| `docs/测试指南.md` | 单元测试、接口测试、浏览器回归和验证记录 |
| `README.md` | 项目总览、当前进度、快速开始 |
| `.gitignore` | 忽略构建产物、IDE、日志、环境变量等 |

### 2.2 我做了什么

- 写登录页、后台主界面、员工页、部门页、统计页；
- 写统一请求封装、token 管理、401 跳转、表单校验、弹窗和 toast；
- 对接 A 的 `/api/auth/*`、`/api/health`；
- 对接 B 的 `/api/emp/*`；
- 对接 C 的 `/api/dept/*`；
- 对接 D 的 `/api/stat/*`；
- 组织并执行单元测试、接口联调、jsdom 页面冒烟和真实 Firefox E2E；
- 配置 Maven、`application.properties`、Docker Compose、启停脚本、CI、PR 模板和文档；
- 补上并维护 `.gitignore`；
- 使用 F 的正式 `sql/empdb.sql` 完成 MySQL 8.4 全链路验证。

### 2.3 我没有做 / 没有改

- 没有修改 A 的 `AuthController`、`AuthService`、`TokenService`、`AuthInterceptor`、`Result`、`GlobalExceptionHandler`、`WebConfig`、`OpenApiConfig`；
- 没有修改 B 的 `EmpController`、`EmpService`、`EmpMapper`、`EmpMapper.xml`；
- 没有修改 C 的 `DeptController`、`DeptService`、`DeptMapper`、`DeptMapper.xml`；
- 没有修改 D 的 `StatController`、`StatService`、`StatMapper`、`StatMapper.xml`；
- 没有修改 F 的 `sql/empdb.sql` 和表结构；
- 没有把其他成员的调试代码、临时桩或未完成内容改写成自己的；
- 没有伪造接口响应、测试结果或 CI 结果。

我修改的公共文件只有 `pom.xml`、`application.properties`、`DemoApplication.java` 的 E 维护注释，以及 `.gitignore`、README 和文档。`pom.xml` 中补充了 A 所需的 `spring-security-crypto` 依赖；`application.properties` 补全数据库、MyBatis、时区和 springdoc 配置。

### 2.4 当前模块依赖

| 模块 | 本人页面对它的使用 | 当前状态 |
|---|---|---|
| A 登录认证与公共基础 | `/api/auth/login`、`/api/auth/me`、`/api/auth/logout`、`/api/health`、HTTP 401 | 已合并并完成联调 |
| B 员工管理 | `/api/emp/*` 共 7 个接口 | 已合并并完成联调 |
| C 部门管理 | `/api/dept/*` 共 4 个接口 | 已合并并完成联调 |
| D 数据统计 | `/api/stat/overview`、`/api/stat/dept` | 已合并并完成联调 |
| F 数据库 | `dept`、`emp`、`sys_user` 及 `sql/empdb.sql` | 已合并，使用正式 SQL 验证 |

## 三、页面结构、导航和页面说明

### 3.1 页面组成

前端没有使用 Vue、React 等框架，也没有 Node.js 构建步骤，全部是原生 HTML + CSS + JavaScript，直接由 Spring Boot 的 `static` 目录提供。

整体分为两个页面：

1. `index.html`：登录页；
2. `app.html`：登录后的后台主界面。

`app.html` 使用左侧导航 + 右侧内容区：

- 左侧导航：员工管理、部门管理、数据统计；
- 顶部栏：当前页面标题、副标题、当前用户、退出登录；
- 内容区：`#view-emp`、`#view-dept`、`#view-stat` 三个视图。

### 3.2 登录页结构

登录页分成左右两部分：

- 左侧是品牌介绍，包含项目名称、员工与部门管理、数据统计、安全登录的说明；
- 右侧是登录表单，包含用户名、密码、登录按钮、错误提示、演示账号和 token 说明。

### 3.3 导航和视图切换

导航按钮使用 `data-view` 标记视图名。点击导航时：

1. 判断 `VIEW_META[view]` 是否存在；
2. 用 `history.replaceState()` 把 `#emp`、`#dept` 或 `#stat` 写入地址栏；
3. 调用 `showView(view, true)`；
4. 根据视图加载对应数据：
   - 员工页调用 `loadEmployees()`；
   - 部门页调用 `loadDepartments()`；
   - 统计页调用 `loadStatistics()`。

地址栏 hash 变化时也会触发 `hashchange`，调用 `showView(getInitialView(), true)`，刷新页面后仍能停留在原来的视图。

### 3.4 登录守卫

`initAppPage()` 在页面加载时先检查 `localStorage` 中是否存在 token：

- 没有 token：直接跳转到 `index.html`；
- 有 token：继续加载当前用户、部门、员工数据；
- token 无效：`/api/auth/me` 返回 HTTP 401，`handleUnauthorized()` 清理 token 并跳转 `index.html?expired=1`。

前一阶段 A 未合并时的“预览模式”和“员工管理预览”入口已经移除，现在必须真实登录后才能进入后台。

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
4. 调用 `apiFetch('/api/auth/login', { method: 'POST', auth: false, body: ... })`；
5. 通过 `extractToken()` 从响应 `data.token` 读取 token；
6. 把 token 保存到 `localStorage` 的 `emp_token`；
7. 跳转到 `app.html`；
8. 失败时在 `loginError` 中显示后端返回的提示；
9. 无论成功失败，最后都恢复按钮状态。

错误密码、账号禁用等业务错误由 A 的 `BusinessException` 和 `GlobalExceptionHandler` 返回 `code=1`；前端直接显示 `message`，不会伪造登录成功。

#### 演示账号

页面显示项目总文档约定的演示账号 `admin / 123456`。这是课程演示用账号，不是真实生产账号。

#### 已登录用户信息

`loadCurrentUser()` 调用 `/api/auth/me`，从 `data.realName`、`data.username` 读取显示名，并把角色显示为“系统管理员（ADMIN）”这样的形式。获取失败时显示“已登录用户”并提示错误。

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

- 姓名、岗位非空时传 `ename`、`job`；
- 部门选择“全部部门”时不传，否则传 `deptno`；
- 最低工资、最高工资为空时不传，否则转成数字；
- 前端先检查最低工资是否大于最高工资，如果是则直接弹提示，不发送请求。

#### 分页

`loadEmployees(pageNum)` 调用 `POST /api/emp/page`。成功后将后端返回的：

- `data.list` 存到 `state.employees`；
- `data.total`（或响应 `count`）存到 `state.total`；
- `data.pageNum` 存到 `state.pageNum`；
- `data.pageSize` 存到 `state.pageSize`。

`renderPagination()` 根据总数计算总页数，生成“上一页/下一页”按钮和“第 x / y 页”文字。页码越界时 B 的 Service 会自动调整到最后一页，前端使用后端返回的 `pageNum` 回填，保持状态一致。`pageSizeSelect` 支持 8、16、32、64 条，切换后回到第 1 页重新查询。

#### 表格渲染

`renderEmployeeTable()` 用模板字符串生成表格行，展示：选择框、工号、姓名、岗位、部门（优先显示 `dname`）、上级（优先显示 `mgrName`）、入职日期、工资（元）、奖金（元）、操作（编辑、删除）。工资和奖金用 `formatMoney()` 保留两位小数；空值显示“—”。

空数据时显示“暂无符合条件的员工数据”，加载中显示“正在加载员工数据…”。

#### 全选与批量删除

点击 `checkAll` 时，`bindAppEvents()` 中的事件处理会把当前页每一行的工号加入或移出 `state.selectedEmpnos`。`syncCheckAll()` 根据当前页选中的数量设置全选框；`updateBatchDeleteButton()` 控制批量删除按钮是否可用，并显示“批量删除（N）”。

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

`validateEmployeeForm(employee)` 在前端先做一层校验：姓名、岗位必填且不超过 20 个字符；入职日期必填；部门必选；工号、上级如果填写必须是正整数；工号与上级不能相同；工资、奖金如果填写必须是非负数且最多 5 位整数、2 位小数。后端 `EmpSaveRequest` 也有 Bean Validation，前端校验不能替代后端校验。

#### 提交和删除

`handleEmployeeFormSubmit(event)` 根据 `state.editingEmpno` 判断调用 `/api/emp/add` 或 `/api/emp/update`。修改时即使某些字段为空，也会把 `mgr`、`sal`、`comm` 以 `null` 放入请求体，因为 B 的 Service 对空值按“清空”处理；前端提交完整表单，避免误清空。

点击行内“删除”会打开 `#confirmModal`，确认后调用 `/api/emp/delete/{empno}`。如果当前页只剩这一条且不是第 1 页，删除成功后回到上一页，避免停留在空页。

### 4.3 部门管理页

#### 页面元素

| 元素 ID | 作用 |
|---|---|
| `deptSummary` | 部门数量和说明 |
| `addDeptBtn` | 新增部门按钮 |
| `deptGrid` | 部门卡片容器 |
| `deptModal` | 新增/编辑部门弹窗 |
| `deptForm` | 部门表单 |
| `deptDeptno` | 部门编号 |
| `deptDname` | 部门名称 |
| `deptLoc` | 办公城市 |
| `deptFormError` | 表单错误提示 |

#### 部门列表

`loadDepartments()` 调用 `GET /api/dept/list`，把返回的 `deptno`、`dname`、`loc`、`empCount` 存到 `state.departments`，然后：

1. 更新员工筛选和员工弹窗的部门下拉；
2. 调用 `renderDepartmentCards()` 渲染部门卡片。

卡片显示部门编号、员工人数、部门名称、办公城市，以及编辑/删除按钮。`LEFT JOIN` 保证运营部这种 0 人部门也会显示。

#### 新增和编辑

`openDeptModal(deptno)` 判断是新增还是编辑：

- 新增：部门编号可以填写，提示“部门编号必须是正整数，且不能重复”；
- 编辑：部门编号禁填，只允许修改名称和办公城市。

`validateDeptForm(dept)` 校验部门编号为正整数、名称必填且不超过 20 个字符、地址不超过 20 个字符。

`handleDeptFormSubmit(event)` 根据 `state.editingDeptno` 调用：

- `/api/dept/add`；
- `/api/dept/update`。

请求体包含 `deptno`、`dname`、`loc`；空地址转为 `null`。成功后关闭弹窗、显示提示并重新调用 `loadDepartments()`。

#### 删除

点击卡片“删除”会打开确认弹窗，确认后调用 `POST /api/dept/delete/{deptno}`。如果部门下还有员工，C 的 Service 返回业务错误“该部门下还有 N 名员工，不能删除”，前端在 toast 中显示，部门不会被删除。

### 4.4 数据统计页

#### 页面元素

| 元素 ID | 作用 |
|---|---|
| `statCards` | 六个统计卡片 |
| `deptDistribution` | 部门人员分布条 |
| `deptDistSummary` | 部门/员工数量摘要 |
| `statDeptTableBody` | 部门薪资表 |
| `refreshStatBtn` | 刷新统计按钮 |

#### 加载流程

`loadStatistics()` 用 `Promise.all()` 同时调用：

- `GET /api/stat/overview`；
- `GET /api/stat/dept`。

成功后分别存入 `state.statOverview` 和 `state.deptStats`，再调用：

1. `renderStatOverview()`：渲染员工总数、部门总数、平均工资、最高工资、最低工资、工资总额六个卡片；
2. `renderDeptDistribution()`：根据 `empCount` 计算条形宽度，渲染部门人员分布；
3. `renderStatDeptTable()`：渲染部门、办公城市、人数、平均工资、最高、最低、工资总额表格。

`formatMoney()` 对 `null`、`undefined` 和空字符串返回“—”，所以没有员工的运营部在薪资表中显示“—”，不会错误地显示为 0。

#### 刷新

点击“刷新数据”或重新切换到统计页时，会重新调用 `loadStatistics()`，读取数据库最新数据。D 的统计接口不缓存，所以员工或部门变更后刷新即可看到结果。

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

`localStorage` 关闭页面后仍然存在；它比内存变量方便，但也会被 XSS 读取，因此页面必须对动态文本做转义。

### 5.3 401 自动回登录页

`apiFetch()` 检测到 HTTP 401 时调用 `handleUnauthorized()`：

1. `clearToken()` 清理本地 token；
2. 如果当前在后台页面，跳转到 `index.html?expired=1`；
3. 登录页读取 `expired=1` 后显示“登录已失效，请重新登录”。

实际用无效 token 访问 `app.html` 时，`/api/auth/me` 返回 HTTP 401，页面会清理 token 并回到登录页，登录页显示失效提示。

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

员工姓名、岗位、部门名、上级名、部门名称、办公城市等来自数据库的文本在拼进 HTML 前都会转义。提示框和确认弹窗用 `textContent` 赋文本，不解析 HTML。部门/上级下拉选项使用 `document.createElement` 和 `textContent` 创建，不拼 HTML。

### 5.5 事件委托

员工表格的编辑、删除和勾选没有给每一行单独绑定监听器，而是把监听器绑定在 `#empTableBody` 上，通过 `event.target.closest('button[data-action]')`、`closest('.row-check')` 找到具体元素。部门卡片使用 `#deptGrid` 事件委托，通过 `data-dept-action` 和 `data-deptno` 定位操作。这样刷新数据后不需要重新绑定事件，代码也更简洁。

## 六、测试分层、测试用例和验收

### 6.1 测试分层

我把测试分成三层：

1. **单元测试**：只测 Service 业务规则，Mock 掉 Mapper，不连数据库；
2. **接口测试**：启动应用后，用 curl/Apifox/Swagger 调 HTTP 接口，连真实 MySQL；
3. **页面回归**：用浏览器操作页面，检查登录、筛选、分页、增删改、部门、统计和退出。

此外，GitHub Actions 负责在 push 和 PR 时自动跑 `mvn -B clean test`，保证每次提交都经过单元测试。

### 6.2 单元测试

本人维护的员工管理测试文件：`src/test/java/com/example/demo/service/EmpServiceTest.java`。

使用 JUnit 6、Mockito、AssertJ。通过 `@Mock` 替代 `EmpMapper` 和 `DeptMapper`，用 `@InjectMocks` 创建 `EmpService`，不启动 Spring 容器和数据库。

覆盖的测试组：

- 分页：默认值、空数据、姓名/岗位去空格、页码越界、每页上限 100、工资区间倒置；
- 下拉选项与详情：委托 Mapper、工号为空、员工不存在；
- 新增：自动工号、显式工号重复、部门不存在、上级为本人、上级不存在、并发主键冲突；
- 修改：请求为空、工号为空、员工不存在、正常更新、更新影响 0 行；
- 删除：工号为空、员工不存在、有下属拒绝、无下属成功；
- 批量删除：空请求、空列表、超过 100 条、去重、含不存在员工、含被引用为上级的员工、正常删除。

整个仓库当前共 67 个单元测试：

| 测试类 | 数量 |
|---|---:|
| `AuthServiceTest` | 4 |
| `TokenServiceTest` | 2 |
| `AuthInterceptorTest` | 2 |
| `EmpServiceTest` | 32 |
| `DeptServiceTest` | 19 |
| `StatServiceTest` | 6 |
| `StatControllerTest` | 2 |
| 合计 | 67 |

执行命令：

```bash
mvn -B clean test
```

本地结果（2026-12-28，Maven 3.9.16，JDK 21.0.13）：

```text
Tests run: 67, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 6.3 接口联调

使用 Docker Compose 启动 MySQL 8.4，导入 F 的正式 `sql/empdb.sql`，启动应用后完成 37 项接口检查，全部通过。覆盖：

- 健康检查、无 token 401、错误密码、登录、当前用户、退出、退出后旧 token 401；
- 员工分页、筛选、页码越界、页大小上限、工资区间校验、选项、详情；
- 员工新增自动工号、修改、删除、有下属删除保护、批量删除整批失败、批量删除去重成功；
- 部门列表人数、部门新增/重复/修改/删除、有员工部门删除保护；
- 统计总览数值、部门统计 4 行、空部门薪资为 `null`、财务部统计值；
- 清理测试数据后员工恢复 14 条。

运行结果：

```text
ALL 37 API CHECKS PASSED
```

### 6.4 页面测试

使用 jsdom 和真实 Firefox 无头浏览器分别执行页面回归：

- jsdom：11 项通过，覆盖登录成败、当前用户、员工筛选分页、全选批量确认、员工增删改、部门卡片、部门增删改、统计页面、退出登录、无效 token 401；
- Firefox + Selenium：17 项通过，覆盖真实浏览器登录、错误密码、员工筛选、员工增删改、部门增删改、统计卡片/分布/薪资表、手机宽度横向溢出检查、退出、无效 token 回到登录页。

自动化测试没有覆盖所有浏览器和所有屏幕尺寸，答辩前仍建议人工按 [测试指南](../测试指南.md) 的 UI 清单再点一遍。

### 6.5 验收证据

- 单元测试：`target/surefire-reports/`，共 67 个；
- 接口联调：37 项检查记录，写入 `docs/测试指南.md`；
- 页面回归：jsdom 11 项、Firefox 17 项，写入 `docs/测试指南.md`；
- 服务脚本：start/status/stop 实际执行；
- CI：`.github/workflows/ci.yml`，运行后在 Actions 的 Artifacts 下载 `surefire-reports`。

## 七、Maven、配置文件、Docker、Linux 部署

### 7.1 Maven

`pom.xml` 由本人维护，主要配置：

- Spring Boot parent 4.0.11；
- `java.version=17`；
- `spring-boot-starter-webmvc`；
- `spring-boot-starter-validation`；
- `spring-security-crypto`（A 的 BCrypt 密码编码器使用）；
- `mybatis-spring-boot-starter` 4.0.1；
- `mysql-connector-j`；
- `springdoc-openapi-starter-webmvc-ui` 3.0.3；
- `spring-boot-starter-test`（测试作用域）。

artifactId 为 `demo`，构建产物为：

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

默认数据库账号来自项目总文档，是课堂演示账号；部署时可以通过环境变量覆盖，避免把真实密码写进代码。A 的 `AuthInterceptor` 和 WebConfig 已合并，`/api/**` 除登录和健康检查外都受保护。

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

F 的 `sql/empdb.sql` 已合并，容器首次创建数据卷时会自动执行该文件，创建三张表、4 个部门、14 名员工和 admin 账号。这一点已经用 Docker Compose 实际验证过。

### 7.4 启停脚本

`scripts/start.sh`：

1. 检查 java 和 jar 是否存在；
2. 检查 PID 文件，避免重复启动；
3. 清理失效 PID；
4. `nohup java ... -jar ... >> logs/app.log 2>&1 &`；
5. 写入 `app.pid`；
6. 检查进程是否存活，失败时输出日志末尾；
7. 如果系统有 curl，则最多等待 `HEALTH_CHECK_ATTEMPTS` 秒检查 `HEALTH_URL`；
8. 健康检查验证响应体 `code=0` 或 `status=UP`，避免把业务失败误判为成功。

`scripts/stop.sh`：读取 PID，发送 `SIGTERM`，最多等待 30 秒，成功退出后清理 PID 文件。

`scripts/status.sh`：检查 PID 文件、进程是否存在，并在有 curl 时尝试健康检查。

本地已用临时端口和临时数据库实际执行过 start → status → stop，脚本均按预期工作。

### 7.5 Linux 部署和 systemd

`docs/DEPLOY.md` 给出了：

- JDK、Maven、MySQL、Docker 的环境要求；
- Docker Compose 启动 MySQL 和初始化 `sql/empdb.sql` 的命令；
- 构建 jar 的命令；
- 前后台运行方式；
- 环境变量说明；
- Linux 目录建议；
- systemd unit 示例；
- 防火墙放行 8080；
- 健康检查、登录、员工、部门、统计接口的验证命令；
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

PR #9 的 GitHub Actions `Maven 单元测试` 已实际运行通过（67 个测试），运行记录见 <https://github.com/Jsecoding/course-practice/actions/runs/52321232639>。

### 8.2 本地测试留痕

本地 Surefire 报告位置：

```text
target/surefire-reports/
```

本地测试结果见 `docs/测试指南.md`。其中的单元测试、接口联调、jsdom 和 Firefox E2E 结果都标明了执行方式、环境和限制。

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

A 负责统一响应 `Result`、统一异常处理、登录接口、当前用户、退出、token、登录拦截器、CORS、健康检查和 `sys_user`。

前端通过以下方式配合 A：

- 登录页调用 `/api/auth/login`；
- 从 `data.token` 读取 token 并保存；
- `apiFetch()` 自动注入 `Authorization`；
- 401 自动回登录页；
- 顶部显示 `/api/auth/me` 返回的用户信息；
- 退出调用 `/api/auth/logout`；
- 部署脚本和健康检查使用 `/api/health`。

A 的接口约定与前端实现一致，已用真实数据库验证登录成功、错误密码、无 token 401、退出后旧 token 401 等场景。

### 9.2 与 B 的协作

B 负责员工管理 7 个接口。前端严格按 B 的接口说明调用：

- `POST /api/emp/page`；
- `GET /api/emp/options`；
- `GET /api/emp/{empno}`；
- `POST /api/emp/add`；
- `POST /api/emp/update`；
- `POST /api/emp/delete/{empno}`；
- `POST /api/emp/batchDelete`。

前端已经处理分页响应、业务错误、`dname`、`mgrName`、`hiredate`、`sal`、`comm`、`deptno`，以及修改时 `mgr`/`sal`/`comm` 清空为 null 的后端行为。没有改动 B 的业务代码。

### 9.3 与 C 的协作

C 负责部门管理。前端调用：

- `GET /api/dept/list`；
- `POST /api/dept/add`；
- `POST /api/dept/update`；
- `POST /api/dept/delete/{deptno}`。

部门列表现在使用真实接口返回的 `empCount`，不再使用写死的初始部门。部门卡片和新增/编辑/删除均已完成；删除有员工的部门时由 C 返回业务错误，前端显示提示。

### 9.4 与 D 的协作

D 负责数据统计。前端调用：

- `GET /api/stat/overview`；
- `GET /api/stat/dept`。

统计页显示人员/工资总览、部门人员分布和部门薪资对比。空部门薪资为 `null`，前端通过 `formatMoney()` 显示“—”。

### 9.5 与 F 的协作

F 负责数据库表结构、`sql/empdb.sql`、初始数据、数据库账号和权限。E 的 `docker-compose.yml` 挂载 `./sql`，`application.properties` 使用项目约定的数据库参数并通过环境变量覆盖。

本次使用 F 的正式 `sql/empdb.sql` 启动 MySQL 8.4，验证了 4 个部门、14 名员工、admin 账号和所有接口。部署文档中也写明了表结构重建、数据卷和迁移注意事项。

### 9.6 与 Git 协作

本人分支是 `feature/frontend-ops`，评审人是 D。分支从 `develop` 拉出，提交前先同步 `develop`，通过 PR 合并，不直接 push `develop` 或 `main`。

我还维护 `.gitignore`，忽略：

- `target/`；
- IDE 配置；
- `logs/`、`*.log`、`app.pid`；
- `.env`、密钥文件；
- 临时文件和前端构建目录。

这样其他成员提交时不容易误带构建产物和本地配置。

## 十、个人总结与学习收获

通过这次 E 模块的工作，我最大的收获是理解了“页面做出来”不等于“系统能交付”。一个功能要能被别人使用，还需要接口约定、错误处理、测试、构建、部署和文档。

第一，前端和后端的接口约定必须具体到字段和错误码。比如员工分页的 `data.list`、`data.total`，登录的 `data.token`，以及 `code=1` 表示业务失败、HTTP 401 表示未登录，这些在写页面前就要核对清楚。A 的异常处理合并后，前端同时处理了 HTTP 非 2xx 和响应体的 `code`/`flag`，这样接口实现有调整时不容易出问题。

第二，前端不能只想着“正常流程”。我补了登录失败提示、表单校验、空数据提示、加载中提示、最低工资大于最高工资的前端拦截、删除和批量删除确认、401 清理 token 回登录页、动态文本转义。这些都属于用户看不到“成功”时仍然要正确处理的路径。

第三，测试需要分层。Mockito 单元测试可以快速验证 Service 的业务规则，但不能证明 MyBatis SQL 和 MySQL 真的能执行；所以我用正式 `sql/empdb.sql` 做了 37 项接口验证，又用 jsdom 和 Firefox 无头浏览器做了页面回归。三层证据互相补充，也让我更清楚哪些结论可以写“已通过”，哪些只能写“待补充”。

第四，配置和部署也是代码的一部分。`pom.xml` 的依赖版本、`application.properties` 的环境变量、Docker Compose 的初始化脚本挂载、启停脚本的 PID 和日志、CI 的 JDK 版本，任何一处不一致都会导致别人拉下来跑不起来。我在写文档时尽量给出命令、默认值和已知限制，而不是只写“已部署”。

第五，要尊重模块边界。A/B/C/D/F 全部合并后，我没有去改他们的业务代码，而是通过真实接口完成对接，并在前端移除上一阶段的预览模式、部门兜底和占位页面。这样前端的完成状态和仓库的真实状态是一致的，也方便后续评审和答辩。

## 十一、3 分钟答辩提纲

1. **开场（20 秒）**
   我是 E，负责前端、测试、配置和部署，分支是 `feature/frontend-ops`，评审人 D。A/B/C/D/F 的模块已经全部合并，我完成了登录、员工、部门、统计四个页面和全链路验证。

2. **页面成果（50 秒）**
   登录页对接真实认证；员工页支持姓名/岗位/部门/薪资筛选、分页、全选本页、批量删除、新增/编辑弹窗和删除确认；部门页用卡片展示人数并支持增删改；统计页有六张总览卡片、部门人员分布条和部门薪资对比表，空部门显示“—”。

3. **前端工程能力（40 秒）**
   统一 `apiFetch()`：JSON、token 注入、统一错误、401 回登录页。动态文本使用 `escapeHtml()`，下拉选项用 DOM API 创建，表格和部门卡片用事件委托。没有 token 访问后台会回到登录页。

4. **测试（40 秒）**
   当前仓库 67 个单元测试全部通过；我用正式 `sql/empdb.sql` 启动 MySQL 8.4 做了 37 项接口检查，又用 jsdom 做了 11 项页面冒烟、Firefox 无头浏览器做了 17 项端到端检查，全部通过。没有运行的测试不会写成通过。

5. **配置与部署（30 秒）**
   Maven 打 `target/demo-0.0.1-SNAPSHOT.jar`；Docker Compose 启动 MySQL 8.4 并执行 `sql/empdb.sql`；start/stop/status 脚本；GitHub Actions 跑 `mvn -B clean test` 并上传 Surefire 报告；部署文档包含 systemd 示例。

6. **结尾（20 秒）**
   当前限制是 CI 只跑单元测试、token 存在服务端内存重启失效、需要 MySQL 才能运行完整业务；这些都已经写进文档。我的分支已提交 PR，等待评审。

## 十二、常见答辩问题

### 问题 1：前端和后端是怎么连起来的？

前端通过 `apiFetch()` 调用后端 JSON 接口：登录获取 token，之后每个请求带 `Authorization: Bearer <token>`。员工、部门、统计分别对应 `/api/emp/*`、`/api/dept/*`、`/api/stat/*`。响应统一是 `code`、`flag`、`message`、`data`、`count`。

### 问题 2：为什么没有 Node.js 或 npm？

前端是原生 HTML/CSS/JS，不需要打包。文件放在 `src/main/resources/static/`，Spring Boot 启动后作为静态资源提供，浏览器直接访问 `index.html` 或 `app.html` 即可。

### 问题 3：token 放在 localStorage 安全吗？

项目总文档要求 token 存 localStorage，所以按这个方案实现。它的风险是 XSS 可以读取，因此我做了动态文本转义、用 `textContent` 写提示、下拉选项用 DOM API 创建。生产环境更推荐 HttpOnly Cookie 等方案，但本课程项目按总文档约定。

### 问题 4：401 是怎么处理的？

`apiFetch()` 发现 HTTP 401 后，`handleUnauthorized()` 清掉 localStorage 的 token，并跳转到 `index.html?expired=1`。实际用无效 token 访问后台时已经验证会回到登录页并显示失效提示。

### 问题 5：前端如何防止把 HTML 当代码执行？

动态文本统一经过 `escapeHtml()`，把 `& < > " '` 转成实体；提示和确认框用 `textContent`；下拉选项用 `createElement` + `textContent`。员工、部门、统计的文本都按这个方式处理。

### 问题 6：为什么测试不直接连数据库？

单元测试的目标是快速验证 Service 的业务规则，所以用 Mockito 替代 Mapper，避免依赖 MySQL 和环境数据。数据库相关验证放在接口测试阶段，用真实 MySQL 执行。两者职责不同，不能互相替代。

### 问题 7：批量删除的原子性怎么测？

Service 的 `batchDelete` 使用 `@Transactional`，并且先检查所有工号再调用 `deleteBatch`。单元测试验证了只要任意一条不存在或有下属就不会调用 `deleteBatch`；接口测试验证了含被引用上级员工时整批失败、同批其他员工仍然存在。事务回滚本身由 Spring 和 MySQL 完成。

### 问题 8：空部门在统计页为什么显示“—”？

因为 D 的 SQL 对空部门保持 `AVG/MAX/MIN/SUM` 为 `null`，而不是补 0。前端 `formatMoney()` 对 `null` 返回“—”，所以运营部 0 人、薪资显示“—”，不会把“没有数据”误显示成 0 元。

### 问题 9：Docker Compose 启动后数据库里一定有三张表吗？

首次创建数据卷时会自动执行 `./sql/empdb.sql`，创建 `dept`、`emp`、`sys_user` 三张表和初始数据。如果数据卷已经存在，不会自动重跑 SQL，需要 `docker compose down -v` 后重新启动。这一点在部署文档中写清楚了。

### 问题 10：CI 现在通过了吗？

`mvn -B clean test` 本地 67 个测试通过，PR #9 的 GitHub Actions `Maven 单元测试` 也已实际运行通过；两边的结果一致，Artifacts 中可下载 Surefire 报告。

### 问题 11：为什么改了 pom.xml 的 artifactId？

E 的要求和部署脚本需要明确的 jar 名称，我把 artifactId 设为 `demo`，构建产物是 `target/demo-0.0.1-SNAPSHOT.jar`，脚本和文档都使用这个名称，避免不同成员猜测 jar 路径。

### 问题 12：如果某个模块接口变了怎么办？

前端对 A/B/C/D 的调用都集中在 `app.js`：认证在 `handleLoginSubmit()` 和 `loadCurrentUser()`，员工在 `loadEmployees()` / `openEmployeeModal()`，部门在 `loadDepartments()` / `handleDeptFormSubmit()`，统计在 `loadStatistics()`。接口字段变化时改对应函数并同步 `docs/API.md`、`docs/openapi.json` 和测试，不需要重写整个页面。

## 附录：当前验证与后续事项

### 已验证

- `mvn -B clean test`：67 个单元测试全部通过；
- 使用正式 `sql/empdb.sql` 启动 MySQL 8.4 和应用，37 项接口检查全部通过；
- jsdom 页面脚本冒烟：11 项通过；
- Firefox + Selenium 页面 E2E：17 项通过；
- 启停脚本：start → status → stop 实际执行通过；
- 静态资源、Swagger UI、`/v3/api-docs` 可访问；
- 手机宽度下页面无整体横向溢出。

### 后续事项

- 如有新接口或字段变更，同步更新 `docs/API.md`、`docs/openapi.json` 和 `docs/测试指南.md`；
- 在答辩环境再次执行一次登录、员工、部门、统计页面的人工回归。
