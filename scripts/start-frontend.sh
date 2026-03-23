#!/bin/bash

echo "========================================"
echo "启动前端服务（后端已运行）"
echo "========================================"
echo ""

# 检查 Node.js 环境
if ! command -v node &> /dev/null; then
    echo "[错误] 未找到 Node.js，请先安装 Node.js"
    exit 1
fi

echo "[提示] 请确保后端服务已启动在 http://localhost:8080"
echo ""

cd "$(dirname "$0")/../frontend"
npm run dev
