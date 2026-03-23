#!/bin/bash

echo "========================================"
echo "启动前后端开发环境"
echo "========================================"
echo ""

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo "[错误] 未找到 Java，请先安装 JDK 17"
    exit 1
fi

# 检查 Node.js 环境
if ! command -v node &> /dev/null; then
    echo "[错误] 未找到 Node.js，请先安装 Node.js"
    exit 1
fi

echo "[提示] 如果后端服务未启动，请先启动后端服务"
echo "后端目录: server"
echo "启动命令: cd server && mvn spring-boot:run"
echo ""

echo "[1/2] 检查后端服务..."
if curl -s http://localhost:8080/doc.html > /dev/null 2>&1; then
    echo "[成功] 后端服务已运行在 http://localhost:8080"
else
    echo "[警告] 后端服务可能未启动，正在启动后端服务..."
    cd "$(dirname "$0")/../server"
    mvn spring-boot:run &
    BACKEND_PID=$!
    cd - > /dev/null
    sleep 10
fi

echo ""
echo "[2/2] 启动前端服务..."
cd "$(dirname "$0")/../frontend"
npm run dev &
FRONTEND_PID=$!
cd - > /dev/null

echo ""
echo "========================================"
echo "启动完成！"
echo "后端服务: http://localhost:8080"
echo "前端服务: http://localhost:3000"
echo "API 文档: http://localhost:8080/doc.html"
echo "========================================"
echo ""
echo "按 Ctrl+C 停止所有服务"

# 等待用户中断
trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" INT TERM
wait
