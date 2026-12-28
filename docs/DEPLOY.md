# 企业人事管理系统部署文档

> 维护人：E（前端、测试、配置与部署）
> 适用分支：`feature/frontend-ops`
> 当前基线：`develop` 已合并 A/B/C/D/F 全部模块，`sql/empdb.sql` 已提供，17 个接口和四个前端页面均可运行。

## 1. 环境要求

| 软件 | 版本 | 用途 |
|---|---|---|
| JDK | 17 或更高（CI 使用 JDK 21） | 编译和运行 jar |
| Maven | 3.9+ | 构建和测试 |
| MySQL | 8.4（推荐用 Docker Compose 启动） | 业务数据库 `empdb` |
| Docker / Docker Compose | 可选 | 启动 MySQL |
| curl | 可选 | 健康检查与接口验证 |

## 2. 部署组成

```text
浏览器
  │ HTTP
  ▼
Spring Boot 单体应用（默认 8080）
  │ JDBC
  ▼
MySQL 8.4（empdb）
```

- 数据库：`sql/empdb.sql` 创建 `dept`、`emp`、`sys_user` 三张表、4 个部门、14 名员工和演示账号 `admin / 123456`。
- 应用账号：`emp_user / emp123456`（本地演示默认值，可用环境变量覆盖）。
- 应用登录态：token 保存在服务端内存，重启应用后需要重新登录。
- 前端：静态文件位于 `src/main/resources/static/`，随 jar 一起发布。

## 3. 启动 MySQL

### 3.1 Docker Compose（推荐）

在项目根目录执行：

```bash
docker compose up -d mysql
docker compose ps
docker compose logs -f mysql
```

`docker-compose.yml` 的关键配置：

| 配置 | 默认值 | 说明 |
|---|---|---|
| 镜像 | `mysql:8.4` | 项目指定版本 |
| 容器名 | `empdb-mysql` | 固定容器名，便于查看日志 |
| 数据库 | `empdb` | 由 `MYSQL_DATABASE` 创建 |
| 应用账号 | `emp_user` | 由 `MYSQL_USER` 创建 |
| 应用密码 | `emp123456` | 可用 `MYSQL_PASSWORD` 覆盖 |
| root 密码 | `root123456` | 可用 `MYSQL_ROOT_PASSWORD` 覆盖 |
| 端口 | `3306` | 可用 `MYSQL_PORT` 覆盖 |
| 初始化目录 | `./sql` | 挂载到 `/docker-entrypoint-initdb.d`，首次创建数据卷时执行 `empdb.sql` |

> `sql/empdb.sql` 会 `DROP TABLE` 后重建表。仅用于课程演示库；如果数据库里已有需要保留的数据，请先备份，或按 `docs/项目总说明.md` 的数据库章节做增量迁移。

> 如果已经启动过容器，修改 `sql/empdb.sql` 后不会自动重跑。需要重建数据卷：
>
> ```bash
> docker compose down -v
> docker compose up -d mysql
> ```
>
> `docker compose down -v` 会删除 `mysql-data` 卷中的数据，请确认后再执行。

### 3.2 使用已有 MySQL

如果服务器或实验室已有 MySQL，请保证：

1. 存在数据库 `empdb`；
2. 已执行 `sql/empdb.sql` 初始化表和数据；
3. 应用账号有 `dept`、`emp` 的增删改查权限和 `sys_user` 的查询权限。

然后通过环境变量传入连接信息：

```bash
export DB_URL='jdbc:mysql://127.0.0.1:3306/empdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export DB_USERNAME='emp_user'
export DB_PASSWORD='emp123456'
```

## 4. 构建

在项目根目录执行：

```bash
mvn clean package
```

生成：

```text
target/demo-0.0.1-SNAPSHOT.jar
```

执行测试：

```bash
mvn -B clean test
```

CI 中使用的命令是 `mvn -B clean test`。当前共 67 个单元测试，不依赖 MySQL。

## 5. 运行

### 5.1 前台运行（调试）

确保 MySQL 已启动并执行过 `sql/empdb.sql`：

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

访问：

- 登录页：`http://localhost:8080/index.html`
- 后台主界面：`http://localhost:8080/app.html`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- 健康检查：`http://localhost:8080/api/health`

演示账号：`admin / 123456`。

### 5.2 后台运行脚本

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
| `HEALTH_CHECK_ATTEMPTS` | 启动后最多等待秒数，默认 30 |

`start.sh` 会启动进程、写入 PID 文件，并在有 curl 时检查 `/api/health`。健康检查会验证响应体中的 `code=0` 或 `status=UP`，避免把“HTTP 200 但业务失败”误判为成功。

自定义示例：

```bash
SERVER_PORT=9090 DB_PASSWORD='your-password' ./scripts/start.sh
```

`stop.sh` 发送 `SIGTERM` 并最多等待 30 秒；`status.sh` 在服务未运行时返回非 0 退出码。

## 6. 环境变量

`src/main/resources/application.properties` 中的关键配置支持环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | 应用监听端口 |
| `DB_URL` | 本地 `empdb` 连接串 | JDBC URL |
| `DB_USERNAME` | `emp_user` | 数据库账号 |
| `DB_PASSWORD` | `emp123456` | 数据库密码 |

默认值来自项目演示环境，仅用于课程本地环境；如果部署到可访问的网络，请改用环境变量提供自己的密码，不要提交真实密码。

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

如果 MySQL 也在同一台机器上，需要先完成第 3 节的数据库初始化。

### 7.3 systemd 示例

以下为示例 unit 文件，路径、用户和密码请按服务器实际情况修改：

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

如果使用 systemd 管理，不要同时用 `scripts/start.sh` 启动同一端口。

### 7.4 防火墙

如果启用了防火墙，需要放行应用端口（默认 8080）：

```bash
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --reload
```

具体命令取决于发行版和防火墙工具；云服务器还需要检查安全组。

## 8. 验证

### 8.1 健康检查

```bash
curl -sS http://127.0.0.1:8080/api/health
```

期望返回：

```json
{"code":0,"flag":true,"message":"服务正常","data":"UP","count":null}
```

### 8.2 登录并获取 token

```bash
TOKEN=$(curl -sS -X POST http://127.0.0.1:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['data']['token'])")
echo "$TOKEN"
```

### 8.3 员工接口

```bash
curl -sS -X POST http://127.0.0.1:8080/api/emp/page \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"pageNum":1,"pageSize":8}'
```

期望 `code=0`、`count=14`、`data.list` 长度 8。

### 8.4 部门与统计接口

```bash
curl -sS http://127.0.0.1:8080/api/dept/list -H "Authorization: Bearer $TOKEN"
curl -sS http://127.0.0.1:8080/api/stat/overview -H "Authorization: Bearer $TOKEN"
curl -sS http://127.0.0.1:8080/api/stat/dept -H "Authorization: Bearer $TOKEN"
```

期望部门列表 4 条，统计总览员工 14、部门 4、平均工资 13071.43、工资总额 183000.00；运营部人数 0、薪资字段为 `null`。

### 8.5 未登录验证

```bash
curl -i -X POST http://127.0.0.1:8080/api/emp/page \
  -H 'Content-Type: application/json' -d '{}'
```

期望 HTTP 401，响应体 `code=401`。

## 9. 远程接口测试

- 本地 Swagger UI：`http://localhost:8080/swagger-ui.html`；
- Apifox 导入 `docs/openapi.json` 后可以看到全部 17 个接口；
- 远程测试前请确认服务器安全组、防火墙、数据库账号权限和端口映射；
- 不要将真实 token 写入示例、日志或仓库。

## 10. 常见问题

### 10.1 应用启动报数据库连接失败

检查 MySQL 是否启动、`empdb` 是否存在、`emp_user` 是否有权限，以及 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 是否与数据库实际配置一致。

### 10.2 员工/部门接口报 `Table 'empdb.emp' doesn't exist`

说明 `sql/empdb.sql` 还没有执行。用 Docker Compose 首次启动 MySQL，或把 `sql/empdb.sql` 导入 `empdb`。

### 10.3 接口返回 401

检查请求头是否为 `Authorization: Bearer <token>`；token 是否已过期（默认 12 小时）；应用是否刚重启（token 存在内存中，重启后会全部失效）；是否已经调用退出接口。

### 10.4 登录返回“用户名或密码错误”

确认使用 `admin / 123456` 且已执行包含初始数据的 `sql/empdb.sql`。如果修改过数据库里的 `sys_user`，需要重新初始化或更新 BCrypt 密码哈希。

### 10.5 部门删除失败

部门下还有员工时后端会拒绝删除并返回“该部门下还有 N 名员工，不能删除”。先调整员工所属部门或删除员工，再删除部门。

### 10.6 启动脚本一直等到健康检查超时

先确认应用是否真正启动成功（查看 `logs/app.log` 和端口），再确认 `HEALTH_URL` 是否正确。健康检查要求返回 JSON 中 `code=0` 或 `status=UP`。

### 10.7 页面刷新后登录失效

token 存在浏览器 `localStorage`，但服务端 token 存在内存中。应用重启后旧 token 失效，重新登录即可。
