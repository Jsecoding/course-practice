#!/usr/bin/env bash
#
# 停止由 scripts/start.sh 启动的服务。
#
set -euo pipefail

APP_HOME="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PID_FILE="${PID_FILE:-$APP_HOME/app.pid}"

if [[ ! -f "$PID_FILE" ]]; then
    echo "服务未运行（未找到 PID 文件：$PID_FILE）。"
    exit 0
fi

APP_PID="$(cat "$PID_FILE" 2>/dev/null || true)"
if [[ -z "${APP_PID}" ]]; then
    echo "PID 文件内容为空，正在清理：$PID_FILE"
    rm -f "$PID_FILE"
    exit 0
fi

if ! kill -0 "$APP_PID" 2>/dev/null; then
    echo "进程 ${APP_PID} 已不存在，正在清理 PID 文件。"
    rm -f "$PID_FILE"
    exit 0
fi

echo "正在停止服务（PID ${APP_PID}）…"
kill "$APP_PID"

for _ in $(seq 1 30); do
    if ! kill -0 "$APP_PID" 2>/dev/null; then
        rm -f "$PID_FILE"
        echo "服务已停止。"
        exit 0
    fi
    sleep 1
done

echo "停止超时：进程 ${APP_PID} 仍在运行，可执行 kill -TERM ${APP_PID} 后再检查。" >&2
exit 1
