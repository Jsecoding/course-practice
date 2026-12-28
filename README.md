# 企业人事管理系统

> 六人协作的 Spring Boot 课程实践项目。当前 `develop` 已合并 A/B/C/D/F 全部模块，E 负责统一前端、测试、配置、CI 与部署，并在本分支完成全模块页面联调。

## 1. 项目简介

本项目是一个基于课堂 `emp / dept` 数据模型的企业人事管理系统，最终形态为：

```text
一个 Spring Boot 后端
+ 一个 MySQL 数据库
+ 一套静态前端页面
+ 一套测试、接口文档和部署配置
```

系统包含登录认证、员工管理、部门管理、数据统计四个业务模块，已经全部接入前端页面。当前仓库结构：

```text
main          稳定版本
develop       集成分支（A/B/C/D/F 已合并）
feature/*     各成员开发分支
```

## 2. 当前进度

| 成员 | 模块 | 分支 | 当前状态 |
|---|---|---|---|
| A | 登录认证与公共基础 | `feature/auth-foundation` | 已合并到 `develop` |
| B | 员工管理 | `feature/employee` | 已合并到 `develop` |
| C | 部门管理 | `feature/department` | 已合并到 `develop` |
| D | 数据统计 | `feature/statistics` | 已合并到 `develop` |
| E | 前端、测试、配置、部署 | `feature/frontend-ops` | 本分支完成全模块页面与工程收尾 |
| F | 数据库 | `feature/database` | 已合并到 `develop`，已提供 `sql/empdb.sql` |

### 本次 E 分支完成

- 登录页：真实调用 `/api/auth/login`，错误密码显示业务提示，登录成功后保存 token 并进入后台；
- 后台主界面：当前用户、退出登录、三个导航视图；
- 员工管理页：筛选、分页、全选本页、批量删除、新增、编辑、删除；
- 部门管理页：部门卡片、人数展示、新增、编辑、删除；
- 数据统计页：人员/工资总览卡片、部门人员分布、部门薪资对比表；
- token 保存到 `localStorage`，统一注入 `Authorization`，HTTP 401 自动清理并回登录页；
- 动态文本统一经过 `escapeHtml()`，弹窗提示使用 `textContent`；
- 响应式布局，手机宽度下页面无整体横向溢出；
- Maven、`application.properties`、springdoc、Docker Compose、启停脚本、CI、PR 模板；
- 完整 OpenAPI 文档（17 个接口）和 E 模块文档；
- 保留并完善 `.gitignore`。

> 本地验证结果：`mvn -B clean test` 共 67 个测试通过；使用正式 `sql/empdb.sql` 启动 MySQL 8.4 和应用，完成 37 项接口检查、11 项 jsdom 页面冒烟、17 项 Firefox 无头浏览器端到端检查；启停脚本实际执行通过；PR #9 的 GitHub Actions `Maven 单元测试` 也已运行通过。详细记录见 [docs/测试指南.md](docs/测试指南.md)。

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
├─ sql/empdb.sql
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
│  ├─ 数据库设计.md
│  ├─ 接口说明/A-登录认证与公共基础.md
│  ├─ 接口说明/B-员工管理.md
│  ├─ 接口说明/C-部门管理.md
│  ├─ 接口说明/D-数据统计.md
│  ├─ 测试用例/A-登录认证与公共基础.md
│  ├─ 测试用例/B-员工管理.md
│  ├─ 测试用例/C-部门管理.md
│  ├─ 测试用例/D-数据统计.md
│  ├─ 测试用例/F-数据库.sql
│  └─ 个人功能文档/
│     ├─ A-登录认证与公共基础.md
│     ├─ B-员工管理.md
│     ├─ C-部门管理.md
│     ├─ D-数据统计.md
│     ├─ E-前端测试配置部署.md
│     └─ F-数据库.md
├─ scripts/
│  ├─ start.sh
│  ├─ stop.sh
│  └─ status.sh
└─ src/
   ├─ main/java/com/example/demo/
   │  ├─ common/          # Result
   │  ├─ config/          # CORS、拦截器、BCrypt、OpenAPI
   │  ├─ controller/      # Auth / Emp / Dept / Stat / Health
   │  ├─ dto/
   │  ├─ entity/
   │  ├─ exception/
   │  ├─ interceptor/     # AuthInterceptor
   │  ├─ mapper/
   │  └─ service/
   ├─ main/resources/
   │  ├─ application.properties
   │  ├─ mapper/          # Emp / Dept / Stat / User XML
   │  └─ static/
   │     ├─ index.html
   │     ├─ app.html
   │     ├─ favicon.svg
   │     ├─ css/style.css
   │     └─ js/app.js
   └─ test/java/com/example/demo/
      ├─ controller/StatControllerTest.java
      ├─ interceptor/AuthInterceptorTest.java
      └─ service/
         ├─ AuthServiceTest.java
         ├─ DeptServiceTest.java
         ├─ EmpServiceTest.java
         ├─ StatServiceTest.java
         └─ TokenServiceTest.java
```

## 5. 快速开始

### 5.1 启动 MySQL

```bash
docker compose up -d mysql
docker compose ps
```

`docker-compose.yml` 使用 MySQL 8.4，数据库 `empdb` 会在容器首次启动时执行 `sql/empdb.sql`，创建 `dept`、`emp`、`sys_user` 三张表、初始部门和 14 名员工，以及演示账号 `admin / 123456`。

如需修改端口或密码：

```bash
MYSQL_PORT=13306 MYSQL_PASSWORD=你的密码 docker compose up -d mysql
```

如果已经启动过容器又更新了 `sql/empdb.sql`，需要重建数据卷才会重新执行初始化：

```bash
docker compose down -v
docker compose up -d mysql
```

> `docker compose down -v` 会删除数据库卷，请确认没有需要保留的数据。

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
- 后台主界面：<http://localhost:8080/app.html>（未登录会自动回到登录页）
- Swagger UI：<http://localhost:8080/swagger-ui.html>
- 健康检查：<http://localhost:8080/api/health>

演示账号：`admin / 123456`。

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
| 登录页 | `src/main/resources/static/index.html` | 已完成，对接 A 的登录接口 |
| 后台主界面 | `src/main/resources/static/app.html` | 已完成 |
| 员工管理 | `app.html` 中的 `#view-emp` | 已完成，对接 B 的 7 个员工接口 |
| 部门管理 | `app.html` 中的 `#view-dept` | 已完成，对接 C 的 4 个部门接口 |
| 数据统计 | `app.html` 中的 `#view-stat` | 已完成，对接 D 的 2 个统计接口 |

### 6.2 功能

- 登录失败显示后端业务错误，成功后保存 token 并进入后台；
- 员工：按姓名、岗位、部门、最低工资、最高工资筛选，分页，全选本页，批量删除，新增/编辑/删除；
- 部门：卡片展示编号、名称、办公城市、人数，支持新增/编辑/删除；有员工部门删除会被后端拒绝并提示；
- 统计：员工总数、部门总数、平均工资、最高工资、最低工资、工资总额，部门人员分布条和部门薪资表；空部门薪资显示“—”；
- 401 自动清理 token 并跳转登录页；
- 动态文本统一转义，弹窗确认使用文本节点；
- 响应式布局，支持较窄屏幕。

### 6.3 接口清单

| 模块 | 方法 | 路径 |
|---|---|---|
| 认证 | POST | `/api/auth/login` |
| 认证 | GET | `/api/auth/me` |
| 认证 | POST | `/api/auth/logout` |
| 公共 | GET | `/api/health` |
| 员工 | POST | `/api/emp/page` |
| 员工 | GET | `/api/emp/options` |
| 员工 | GET | `/api/emp/{empno}` |
| 员工 | POST | `/api/emp/add` |
| 员工 | POST | `/api/emp/update` |
| 员工 | POST | `/api/emp/delete/{empno}` |
| 员工 | POST | `/api/emp/batchDelete` |
| 部门 | GET | `/api/dept/list` |
| 部门 | POST | `/api/dept/add` |
| 部门 | POST | `/api/dept/update` |
| 部门 | POST | `/api/dept/delete/{deptno}` |
| 统计 | GET | `/api/stat/overview` |
| 统计 | GET | `/api/stat/dept` |

除登录和健康检查外，接口都需要 `Authorization: Bearer <token>`。详细字段见 [docs/API.md](docs/API.md)。

## 7. 测试与 CI

```bash
mvn -B clean test
```

当前共 67 个单元测试：

- `AuthServiceTest` 4 个；
- `TokenServiceTest` 2 个；
- `AuthInterceptorTest` 2 个；
- `EmpServiceTest` 32 个；
- `DeptServiceTest` 19 个；
- `StatServiceTest` 6 个；
- `StatControllerTest` 2 个。

测试使用 Mockito 替代 Mapper 或 MockMvc，不依赖 MySQL。本地还使用正式 `sql/empdb.sql` 做了接口联调、jsdom 页面冒烟和 Firefox 无头浏览器 E2E，结果记录在 [docs/测试指南.md](docs/测试指南.md)。

CI 文件为 `.github/workflows/ci.yml`，在 push/PR 到 `main`、`develop` 以及手动触发时执行 `mvn -B clean test`，并上传 `target/surefire-reports/`。

PR #9 的 GitHub Actions 运行结果已通过（67 个单元测试），可在 PR 页面或 Actions Artifacts 查看 `surefire-reports`。

## 8. 文档索引

- [docs/API.md](docs/API.md)：17 个接口的统一说明与前端对接约定；
- [docs/DEPLOY.md](docs/DEPLOY.md)：MySQL、构建、Linux 部署、systemd 和故障排查；
- [docs/openapi.json](docs/openapi.json)：全部 17 个接口的 OpenAPI 描述；
- [docs/测试指南.md](docs/测试指南.md)：单元测试、接口测试、浏览器回归和实际验证记录；
- [docs/模块分工.md](docs/模块分工.md)：六人分工、代码边界和合并顺序；
- [docs/GIT协作指南.md](docs/GIT协作指南.md)、[docs/GIT零基础教程.md](docs/GIT零基础教程.md)：Git 协作说明；
- [docs/个人功能文档/E-前端测试配置部署.md](docs/个人功能文档/E-前端测试配置部署.md)：E 模块个人功能文档；
- 各成员的个人功能文档、接口说明和测试用例位于 `docs/` 下对应目录。

## 9. 协作约定

- `main`：稳定版本；`develop`：集成分支；每个成员在自己的 `feature/*` 分支开发；
- 禁止直接 push `main`、`develop`，通过 PR 合并到 `develop`；
- 评审关系：A↔F、B↔C、D↔E；
- 提交前先同步 `develop`，不提交 `target/`、日志、IDE 配置、密码和 token；
- 前端与工程文件由 E 维护；其他成员的模块代码在 E 分支不修改，只做接口对接；
- 仓库已包含 `.gitignore`，忽略构建产物、IDE、日志、环境变量和临时文件；
- 代码、题目要求和项目总文档不一致时，以实际代码为准，并在文档中标记【待补充】或冲突。

## 10. 已知限制

- token 保存在服务端内存，应用重启后所有登录态失效，需要重新登录；
- CI 当前只运行 67 个单元测试，需要 MySQL 的接口测试和浏览器 E2E 在本地或部署环境执行；
- 统计接口每次实时查询，没有缓存；空部门薪资字段为 `null`，由页面显示“—”；
- 业务失败按 A 的统一约定通常返回 HTTP 200 + `code=1`，未登录返回 HTTP 401；前端同时处理两种形式；
- 页面已通过 Firefox 无头浏览器验证，但不同浏览器和不同屏幕尺寸仍建议在验收时人工复核一次。
