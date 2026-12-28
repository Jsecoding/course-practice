# 企业人事管理系统

> 六人协作的 Spring Boot 课程实践项目。当前仓库采用 `main → develop → feature/*` 分支模型，E 负责前端页面、测试、配置、CI 与部署。

## 1. 项目简介

本项目是一个基于课堂 `emp / dept` 数据模型的企业人事管理系统，最终形态为：

```text
一个 Spring Boot 后端
+ 一个 MySQL 数据库
+ 一套静态前端页面
+ 一套测试、接口文档和部署配置
```

系统规划包含登录认证、员工管理、部门管理、数据统计四个业务模块。当前 `develop` 分支只合并了 **B（员工管理）** 模块，因此前端先完整适配员工管理，其余页面和接口预留占位。

## 2. 当前进度

| 成员 | 模块 | 分支 | 当前状态 |
|---|---|---|---|
| A | 登录认证与公共基础 | `feature/auth-foundation` | 待合并；前端已预留登录页、token、401 处理 |
| B | 员工管理 | `feature/employee` | 已合并到 `develop` |
| C | 部门管理 | `feature/department` | 待合并；前端部门页和部门下拉待接入 |
| D | 数据统计 | `feature/statistics` | 待合并；前端统计页为占位 |
| E | 前端、测试、配置、部署 | `feature/frontend-ops` | 本分支实现 |
| F | 数据库 | `feature/database` | 待合并；`sql/empdb.sql` 尚未提供 |

### 本分支（E）已完成

- 登录页（对接 A 预留接口）；
- 员工管理页：筛选、分页、新增、编辑、删除、批量删除、全选本页；
- 部门管理页、数据统计页占位；
- 原生 HTML/CSS/JavaScript，响应式布局，中文界面；
- token 存储、`Authorization` 注入、HTTP 401 回登录页、`escapeHtml()` 防 XSS；
- Maven 配置、`application.properties`、springdoc-openapi；
- Docker Compose（MySQL 8.4）、启停与状态脚本；
- GitHub Actions CI、PR 模板；
- 员工管理 Service 单元测试（32 个）；
- README、API、部署、测试指南和 OpenAPI 文档；
- 补上仓库缺失的 `.gitignore`。

> 本地验证：`mvn -B clean test` 32 个用例通过；用临时 MySQL 容器完成员工接口联调；用 jsdom 完成 11 项页面冒烟检查；启停脚本实际执行通过。正式 `sql/empdb.sql`、A/C/D/F 相关测试和 GitHub Actions 结果待对应模块合并后补充。

> 当前分支未修改 B 的 Controller/Service/Mapper 代码；B 分支留下的 A/C 临时桩（`Result`、`GlobalExceptionHandler`、`DeptMapper`、`Dept` 等）保留原样，等待对应负责人替换。

## 3. 技术栈

| 类别 | 选型 |
|---|---|
| 语言 | Java |
| 编译目标 | Java 17 |
| Spring Boot | 4.0.11 |
| MyBatis | `mybatis-spring-boot-starter` 4.0.1 |
| 数据库 | MySQL 8.4 |
| 数据库驱动 | `com.mysql.cj.jdbc.Driver` |
| 前端 | 原生 HTML + CSS + JavaScript |
| 接口文档 | springdoc-openapi 3.0.3 / Swagger UI |
| 构建 | Maven 3.9+ |
| CI | GitHub Actions |
| 部署 | Linux + JDK + `java -jar` |

## 4. 目录结构

```text
emp-management/
├─ README.md
├─ pom.xml
├─ docker-compose.yml
├─ .gitignore
├─ .github/
│  ├─ PULL_REQUEST_TEMPLATE.md
│  └─ workflows/ci.yml
├─ docs/
│  ├─ API.md
│  ├─ DEPLOY.md
│  ├─ openapi.json
│  ├─ 测试指南.md
│  ├─ 模块分工.md
│  ├─ GIT协作指南.md
│  ├─ GIT零基础教程.md
│  ├─ 个人功能文档/
│  │  └─ E-前端测试配置部署.md
│  ├─ 接口说明/B-员工管理.md
│  ├─ 测试用例/B-员工管理.md
│  └─ 个人功能文档/B-员工管理.md
├─ scripts/
│  ├─ start.sh
│  ├─ stop.sh
│  └─ status.sh
└─ src/
   ├─ main/java/com/example/demo/
   │  ├─ common/          # 当前为 B 分支留下的 A 临时桩
   │  ├─ controller/      # EmpController（B）
   │  ├─ dto/
   │  ├─ entity/
   │  ├─ exception/
   │  ├─ mapper/
   │  └─ service/
   ├─ main/resources/
   │  ├─ application.properties
   │  ├─ mapper/EmpMapper.xml
   │  └─ static/
   │     ├─ index.html
   │     ├─ app.html
   │     ├─ favicon.svg
   │     ├─ css/style.css
   │     └─ js/app.js
   └─ test/java/com/example/demo/
      └─ service/EmpServiceTest.java
```

## 5. 快速开始

### 5.1 启动 MySQL

```bash
docker compose up -d mysql
```

F 的 `sql/empdb.sql` 合并后，MySQL 容器首次创建数据卷时会自动初始化 `empdb`。当前分支还没有该文件，因此数据库可以启动，但暂时没有业务表。

### 5.2 构建与测试

```bash
mvn -B clean test
mvn clean package
```

生成 jar：

```text
target/demo-0.0.1-SNAPSHOT.jar
```

### 5.3 运行

前台运行：

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

后台运行：

```bash
chmod +x scripts/*.sh
./scripts/start.sh
./scripts/status.sh
./scripts/stop.sh
```

浏览器访问：

- 登录页：<http://localhost:8080/index.html>
- 员工管理预览：<http://localhost:8080/app.html>
- Swagger UI：<http://localhost:8080/swagger-ui.html>

当前 A 尚未合并，登录页会提示认证接口未接入；可以点击“暂不登录，进入员工管理预览”直接验证员工页面。

### 5.4 环境变量

| 变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | 应用端口 |
| `DB_URL` | `jdbc:mysql://localhost:3306/empdb?...` | JDBC 连接串 |
| `DB_USERNAME` | `emp_user` | 数据库账号 |
| `DB_PASSWORD` | `emp123456` | 数据库密码 |
| `JAVA_OPTS` | 空 | 启动脚本传给 java 的参数 |

生产或公网环境请用环境变量覆盖数据库密码，不要把真实密码写入仓库。

## 6. 前端说明

### 6.1 页面

| 页面 | 文件 | 状态 |
|---|---|---|
| 登录页 | `src/main/resources/static/index.html` | 已实现；接口由 A 提供，当前可进入预览 |
| 后台主界面 | `src/main/resources/static/app.html` | 已实现 |
| 员工管理 | `app.html` 中的 `#view-emp` | 已适配 B 的 7 个员工接口 |
| 部门管理 | `app.html` 中的 `#view-dept` | 占位，待 C 接口 |
| 数据统计 | `app.html` 中的 `#view-stat` | 占位，待 D 接口 |

### 6.2 员工管理功能

- 按姓名、岗位、部门、最低工资、最高工资筛选；
- 列表展示工号、姓名、岗位、部门、上级、入职日期、工资、奖金；
- 分页、每页条数切换；
- 全选本页、批量删除；
- 新增和编辑员工弹窗，自动生成工号，可配上级；
- 删除确认弹窗；
- 动态文本统一使用 `escapeHtml()` 转义；
- 工资和奖金以“元”显示。

### 6.3 接口适配说明

- 员工接口：`POST /api/emp/page`、`GET /api/emp/options`、`GET /api/emp/{empno}`、`POST /api/emp/add`、`POST /api/emp/update`、`POST /api/emp/delete/{empno}`、`POST /api/emp/batchDelete`；
- 登录接口：`POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/logout`（待 A）；
- 部门接口：`GET /api/dept/list` 等（待 C）；
- 统计接口：`GET /api/stat/overview`、`GET /api/stat/dept`（待 D）；
- 健康检查：`GET /api/health`（待 A）。

详细字段和响应结构见 [docs/API.md](docs/API.md)。

## 7. 测试与 CI

```bash
mvn -B clean test
```

当前测试类：`src/test/java/com/example/demo/service/EmpServiceTest.java`，覆盖员工分页、查询条件、自动工号、部门/上级校验、删除保护、批量删除事务逻辑等 32 个用例。测试使用 Mockito 替代 Mapper，不依赖 MySQL。

CI 文件为 `.github/workflows/ci.yml`，在 push/PR 到 `main`、`develop` 以及手动触发时执行 `mvn -B clean test`，并上传 `target/surefire-reports/`。

更详细的测试范围、命令和手工回归用例见 [docs/测试指南.md](docs/测试指南.md)。

## 8. 文档索引

- [docs/API.md](docs/API.md)：当前接口说明与前端对接约定；
- [docs/DEPLOY.md](docs/DEPLOY.md)：MySQL、构建、Linux 部署、systemd 和故障排查；
- [docs/openapi.json](docs/openapi.json)：当前已实现的 7 个员工接口的 OpenAPI 描述；
- [docs/测试指南.md](docs/测试指南.md)：单元测试、接口测试和页面回归；
- [docs/模块分工.md](docs/模块分工.md)：六人分工、代码边界和合并顺序；
- [docs/GIT协作指南.md](docs/GIT协作指南.md)：分支、提交、PR 和冲突处理；
- [docs/GIT零基础教程.md](docs/GIT零基础教程.md)：面向零基础成员的 Git 入门；
- [docs/个人功能文档/E-前端测试配置部署.md](docs/个人功能文档/E-前端测试配置部署.md)：E 模块个人功能文档；
- `docs/接口说明/B-员工管理.md`、`docs/测试用例/B-员工管理.md`、`docs/个人功能文档/B-员工管理.md`：B 模块已提交的文档。

## 9. 协作约定

- `main`：稳定版本；`develop`：集成分支；每个成员在自己的 `feature/*` 分支开发；
- 禁止直接 push `main`、`develop`，通过 PR 合并到 `develop`；
- 评审关系：A↔F、B↔C、D↔E；
- 提交前先同步 `develop`，不提交 `target/`、日志、IDE 配置、密码和 token；
- 前端与工程文件由 E 维护；其他成员的模块代码不在本分支修改，除非是预留接口；
- 当前分支已补充 `.gitignore`，方便后续成员避免误提交构建产物和本地配置；
- 代码、题目要求和项目总文档不一致时，以实际代码为准，并在文档中标记【待补充】或冲突。

## 10. 已知限制

- A/C/D/F 尚未合并，登录、部门、统计、数据库初始化暂不可完整验收；
- 员工页的部门下拉在 `GET /api/dept/list` 不可用时使用项目总文档中的 4 个初始部门兜底；
- 当前后端没有鉴权拦截器，员工接口可直接访问，页面显示“预览模式”；
- 当前只验证了员工管理 Service 的单元测试，接口测试和页面回归需要在数据库接入后执行并回填结果；
- `/api/health` 尚未实现，部署脚本对此给出警告。
