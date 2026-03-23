#!/bin/bash

echo "========================================"
echo "检查服务状态"
echo "========================================"
echo ""

echo "[检查后端服务...]"
if curl -s http://localhost:8080/doc.html > /dev/null 2>&1; then
    echo "[✓] 后端服务运行中: http://localhost:8080"
    echo "    API 文档: http://localhost:8080/doc.html"
else
    echo "[×] 后端服务未运行"
    echo "    请运行: ./scripts/start-backend.sh"
fi
echo ""

echo "[检查前端服务...]"
if curl -s http://localhost:3000 > /dev/null 2>&1; then
    echo "[✓] 前端服务运行中: http://localhost:3000"
else
    echo "[×] 前端服务未运行"
    echo "    请运行: ./scripts/start-frontend.sh"
fi
echo ""

echo "========================================"
