# 企业人事管理系统部署文档

> 维护人：E（前端、测试、配置与部署）
> 适用分支：`feature/frontend-ops`
> 当前状态：develop 只合并了 B（员工管理）；A/C/D/F 的代码和 `sql/empdb.sql` 尚未合并。

## 1. 环境要求

| 软件 | 版本 | 用途 |
|---|---|---|
| JDK | 17 或更高（CI 使用 JDK 21） | 编译和运行 jar |
| Maven | 3.9+ | 构建和测试 |
| MySQL | 8.4（推荐用 Docker Compose 启动） | 业务数据库 `empdb` |
| Docker / Docker Compose | 可选 | 启动 MySQL |
| curl | 可选 | 健康检查 |

## 2. 当前分支的限制

在 A/C/D/F 合并前，以下内容是预期现象，不代表部署失败：

- `sql/empdb.sql` 还不存在，员工查询会因缺少 `emp`/`dept` 表而失败；
- `/api/health` 还不存在，`scripts/start.sh` 会提示健康检查未通过；
- `/api/auth/*`、`/api/dept/*`、`/api/stat/*` 还不存在；
- 前端登录页无法完成真实登录，但可以进入员工管理预览页；
- `mvn test` 当前只覆盖员工管理 Service 的 32 个单元测试，没有数据库集成测试。

## 3. 启动 MySQL

### 3.1 Docker Compose

在项目根目录执行：

```bash
docker compose up -d mysql
docker compose ps
docker compose logs -f mysql
```

`docker-compose.yml` 中的关键配置：

| 配置 | 默认值 | 说明 |
|---|---|---|
| 镜像 | `mysql:8.4` | 项目总文档指定的 MySQL 版本 |
| 数据库 | `empdb` | 由 `MYSQL_DATABASE` 创建 |
| 应用账号 | `emp_user` | 由 `MYSQL_USER` 创建 |
| 应用密码 | `emp123456` | 可用环境变量 `MYSQL_PASSWORD` 覆盖 |
| root 密码 | `root123456` | 可用环境变量 `MYSQL_ROOT_PASSWORD` 覆盖 |
| 端口 | `3306` | 可用环境变量 `MYSQL_PORT` 覆盖 |

初始化脚本挂载目录为 `./sql`。F 合并 `sql/empdb.sql` 后，容器 **首次创建数据卷时** 会自动执行该文件。

> 如果已经启动过容器再补充 SQL，需要重建数据卷才会重新执行初始化脚本，例如：
>
> ```bash
> docker compose down -v
> docker compose up -d mysql
> ```
>
> `docker compose down -v` 会删除 `mysql-data` 卷中的数据，请确认没有需要保留的数据再执行。

### 3.2 使用已有 MySQL

如果实验室或服务器已经提供 MySQL，只需保证存在数据库 `empdb` 和应用账号，然后通过环境变量把连接信息传给应用：

```bash
export DB_URL='jdbc:mysql://127.0.0.1:3306/empdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export DB_USERNAME='emp_user'
export DB_PASSWORD='emp123456'
```

数据库表结构和初始数据由 F 负责；E 不在部署脚本里伪造或重复定义表结构。

## 4. 构建

在项目根目录执行：

```bash
mvn clean package
```

构建成功后生成：

```text
target/demo-0.0.1-SNAPSHOT.jar
```

执行测试：

```bash
mvn test
```

CI 中使用的命令是：

```bash
mvn -B clean test
```

## 5. 运行

### 5.1 前台运行（适合调试）

先确认 MySQL 已启动、F 的数据库脚本已初始化，再执行：

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

浏览器访问：

- 登录页：`http://localhost:8080/index.html`
- 员工管理预览：`http://localhost:8080/app.html`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- 员工接口示例（POST）：`http://localhost:8080/api/emp/page`

### 5.2 后台运行脚本

三个脚本位于 `scripts/`：

```bash
chmod +x scripts/*.sh
./scripts/start.sh
./scripts/status.sh
./scripts/stop.sh
```

脚本默认值：

| 变量 | 默认值 |
|---|---|
| `JAR_FILE` | `target/demo-0.0.1-SNAPSHOT.jar` |
| `PID_FILE` | 项目根目录下的 `app.pid` |
| `LOG_FILE` | `logs/app.log` |
| `HEALTH_URL` | `http://127.0.0.1:8080/api/health` |
| `SERVER_PORT` | `8080` |
| `HEALTH_CHECK_ATTEMPTS` | `30`（启动后最多等待秒数） |

自定义示例：

```bash
SERVER_PORT=9090 DB_PASSWORD='your-password' ./scripts/start.sh
```

`start.sh` 会启动进程、写入 PID 文件，并在有 curl 时等待 `/api/health`。当前分支还没有 A 的 `/api/health` 接口，因此脚本会给出**警告**而不是把启动判定为失败；A 合并后健康检查会自动生效。

`stop.sh` 发送 `SIGTERM` 并等待最多 30 秒；`status.sh` 在服务未运行时返回非 0 退出码。

## 6. 环境变量

`src/main/resources/application.properties` 中所有关键配置都支持环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | 应用监听端口 |
| `DB_URL` | 本地 `empdb` 连接串 | JDBC URL |
| `DB_USERNAME` | `emp_user` | 数据库账号 |
| `DB_PASSWORD` | `emp123456` | 数据库密码 |

默认值来自项目总文档中的本地演示账号，仅用于课堂环境；如果部署到可访问的网络，请改用环境变量提供自己的密码，不要把真实密码写进仓库。

## 7. Linux 部署

### 7.1 目录建议

```text
/opt/emp-management/
├─ demo-0.0.1-SNAPSHOT.jar
├─ logs/
├─ scripts/
└─ app.pid          # 运行时生成
```

### 7.2 手动部署

```bash
sudo mkdir -p /opt/emp-management/{logs,scripts}
sudo cp target/demo-0.0.1-SNAPSHOT.jar /opt/emp-management/
sudo cp scripts/*.sh /opt/emp-management/scripts/
sudo chmod +x /opt/emp-management/scripts/*.sh
cd /opt/emp-management
DB_URL='jdbc:mysql://127.0.0.1:3306/empdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true' \
DB_USERNAME='emp_user' \
DB_PASSWORD='emp123456' \
./scripts/start.sh
```

### 7.3 systemd 示例

以下内容为示例 unit 文件，路径和账号需要按实际服务器修改：

```ini
[Unit]
Description=Enterprise HR Management System
After=network.target mysql.service
Wants=network-online.target

[Service]
Type=simple
User=empapp
Group=empapp
WorkingDirectory=/opt/emp-management
Environment=DB_URL=jdbc:mysql://127.0.0.1:3306/empdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
Environment=DB_USERNAME=emp_user
Environment=DB_PASSWORD=emp123456
ExecStart=/usr/bin/java -jar /opt/emp-management/demo-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=5
SuccessExitStatus=143

[Install]
WantedBy=multi-user.target
```

保存为 `/etc/systemd/system/emp-management.service` 后：

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now emp-management
sudo systemctl status emp-management
sudo journalctl -u emp-management -f
```

> 如果使用 systemd 管理，就不要同时用 `scripts/start.sh` 启动同一端口，避免重复实例。

### 7.4 防火墙

如果服务器启用了防火墙，需要放行应用端口（默认 8080）：

```bash
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --reload
```

具体命令取决于发行版和防火墙工具；云服务器还需要检查安全组。

## 8. 验证

### 8.1 服务进程与健康检查

```bash
./scripts/status.sh
curl -i http://127.0.0.1:8080/api/health
```

当前分支没有 `/api/health`。由于 B 分支留下的临时 `GlobalExceptionHandler` 会兜底处理找不到的请求，实际返回可能是 HTTP 200 + `code=500`；脚本会识别 `code=500` 并给出警告。A 合并后应返回统一响应体。

### 8.2 员工接口验证

在 F 的 `sql/empdb.sql` 已初始化后可以执行：

```bash
curl -sS -X POST http://127.0.0.1:8080/api/emp/page \
  -H 'Content-Type: application/json' \
  -d '{"pageNum":1,"pageSize":8}'
```

预期返回 `code=0`、`count=14`、`data.list` 长度 8。当前分支的验证结果以本地实际执行记录为准；如果没有数据库脚本，这一步应记录为“待联调”，不能写成已通过。

### 8.3 页面验证

1. 打开 `http://localhost:8080/app.html`；
2. 检查员工列表是否加载、筛选、分页、新增、编辑、删除、批量删除是否可用；
3. 若 A 尚未合并，页面顶部会显示“预览模式”提示；
4. A 合并后，访问员工接口若返回 401，应自动跳转回登录页。

## 9. 远程接口测试

- 本地 Swagger UI：`http://localhost:8080/swagger-ui.html`；
- Apifox 导入 `docs/openapi.json` 后即可看到当前已实现的员工接口；
- 远程测试前请确认服务器安全组、防火墙、数据库账号权限和端口映射。

## 10. 常见问题

### 10.1 应用启动报数据库连接失败

检查 MySQL 是否启动、`empdb` 是否存在、`emp_user` 是否有权限，以及 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 是否与数据库实际配置一致。

### 10.2 员工接口报 `Table 'empdb.emp' doesn't exist`

说明 F 的 `sql/empdb.sql` 还没有合并或还没有执行。等待 F 合并并重新初始化数据库，或把 F 提供的 SQL 导入 `empdb`。

### 10.3 `/api/health` 返回 404 或 `code=500`

当前分支没有 A 的健康检查 Controller，这是已知状态；由于临时异常处理器的存在，可能表现为 HTTP 200 + `code=500`。A 合并后建议重新执行 `curl -i /api/health` 验证。

### 10.4 部门下拉只有 4 个初始部门

当前分支没有 C 的 `/api/dept/list` 接口，前端使用项目总文档中的初始部门作为临时兜底。C 合并后，接口返回真实部门列表时会自动使用真实数据。

### 10.5 登录页无法登录

当前分支没有 A 的 `/api/auth/login`。可以先使用登录页的“员工管理预览”入口；A 合并后登录功能才会真实可用。
