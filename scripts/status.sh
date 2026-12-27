#!/usr/bin/env bash
#
# 查看服务运行状态。
#
set -euo pipefail

APP_HOME="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PID_FILE="${PID_FILE:-$APP_HOME/app.pid}"
HEALTH_URL="${HEALTH_URL:-http://127.0.0.1:${SERVER_PORT:-8080}/api/health}"

if [[ ! -f "$PID_FILE" ]]; then
    echo "服务未运行（未找到 PID 文件：$PID_FILE）。"
    exit 1
fi

APP_PID="$(cat "$PID_FILE" 2>/dev/null || true)"
if [[ -z "${APP_PID}" ]] || ! kill -0 "$APP_PID" 2>/dev/null; then
    echo "服务未运行（PID 文件存在，但进程 ${APP_PID:-未知} 不存在）。"
    exit 1
fi

echo "服务正在运行，PID ${APP_PID}。"
if command -v curl >/dev/null 2>&1; then
    HEALTH_BODY="$(curl -fsS --max-time 3 "$HEALTH_URL" 2>/dev/null || true)"
    if [[ -z "$HEALTH_BODY" ]]; then
        if curl -fsS --max-time 3 "$HEALTH_URL" >/dev/null 2>&1; then
            echo "健康检查通过：$HEALTH_URL"
        else
            echo "健康检查暂未通过：$HEALTH_URL（若 A 的 /api/health 尚未合并，这是预期现象）。"
        fi
    elif grep -Eq '"code"[[:space:]]*:[[:space:]]*(1|500)' <<<"$HEALTH_BODY"; then
        echo "健康检查未通过：$HEALTH_URL（A 的 /api/health 尚未合并或服务仍在初始化）。"
    elif grep -Eq '"code"[[:space:]]*:[[:space:]]*0' <<<"$HEALTH_BODY" \
        || grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"' <<<"$HEALTH_BODY"; then
        echo "健康检查通过：$HEALTH_URL"
    else
        echo "健康检查返回了非预期内容：$HEALTH_URL"
    fi
fi
