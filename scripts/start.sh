#!/usr/bin/env bash
#
# 后台启动 Spring Boot jar。
# 用法：./scripts/start.sh
# 可通过环境变量覆盖：JAR_FILE、JAVA_OPTS、SERVER_PORT、PID_FILE、LOG_FILE、HEALTH_URL。
#
set -euo pipefail

APP_HOME="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR_FILE="${JAR_FILE:-$APP_HOME/target/demo-0.0.1-SNAPSHOT.jar}"
PID_FILE="${PID_FILE:-$APP_HOME/app.pid}"
LOG_DIR="${LOG_DIR:-$APP_HOME/logs}"
LOG_FILE="${LOG_FILE:-$LOG_DIR/app.log}"
HEALTH_URL="${HEALTH_URL:-http://127.0.0.1:${SERVER_PORT:-8080}/api/health}"
HEALTH_CHECK_ATTEMPTS="${HEALTH_CHECK_ATTEMPTS:-30}"

if ! command -v java >/dev/null 2>&1; then
    echo "启动失败：未找到 java，请先安装 JDK 17 或更高版本。" >&2
    exit 1
fi

if [[ ! -f "$JAR_FILE" ]]; then
    echo "启动失败：未找到 $JAR_FILE" >&2
    echo "请先在项目根目录执行：mvn clean package" >&2
    exit 1
fi

if [[ -f "$PID_FILE" ]]; then
    OLD_PID="$(cat "$PID_FILE" 2>/dev/null || true)"
    if [[ -n "${OLD_PID}" ]] && kill -0 "${OLD_PID}" 2>/dev/null; then
        echo "服务已在运行（PID ${OLD_PID}），无需重复启动。"
        exit 0
    fi
    echo "发现失效的 PID 文件，正在清理：$PID_FILE"
    rm -f "$PID_FILE"
fi

mkdir -p "$LOG_DIR"

JAVA_ARGS=()
if [[ -n "${JAVA_OPTS:-}" ]]; then
    # 允许 JAVA_OPTS 中写多个参数，例如 JAVA_OPTS="-Xms256m -Xmx512m"
    read -r -a JAVA_ARGS <<< "${JAVA_OPTS}"
fi

nohup java "${JAVA_ARGS[@]}" -jar "$JAR_FILE" >>"$LOG_FILE" 2>&1 &
APP_PID=$!
echo "$APP_PID" > "$PID_FILE"

sleep 1
if ! kill -0 "$APP_PID" 2>/dev/null; then
    echo "启动失败：进程已退出，请查看日志 $LOG_FILE" >&2
    tail -n 30 "$LOG_FILE" 2>/dev/null || true
    rm -f "$PID_FILE"
    exit 1
fi

echo "服务已启动，PID ${APP_PID}，日志：$LOG_FILE"

if command -v curl >/dev/null 2>&1; then
    health_check() {
        local body
        body="$(curl -fsS --max-time 2 "$HEALTH_URL" 2>/dev/null)" || return 1
        if [[ -z "$body" ]]; then
            return 0
        fi
        if grep -Eq '"code"[[:space:]]*:[[:space:]]*0' <<<"$body"; then
            return 0
        fi
        if grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"' <<<"$body"; then
            return 0
        fi
        if grep -Eq '"code"[[:space:]]*:[[:space:]]*(1|500)' <<<"$body"; then
            return 1
        fi
        return 0
    }

    for _ in $(seq 1 "$HEALTH_CHECK_ATTEMPTS"); do
        if health_check; then
            echo "健康检查通过：$HEALTH_URL"
            exit 0
        fi
        sleep 1
    done
    echo "提示：服务进程仍在运行，但健康检查暂未通过（$HEALTH_URL）。" >&2
    echo "      当前分支尚未合并 A 的 /api/health 接口，合并后可使用该检查；请查看日志确认启动情况。" >&2
fi
