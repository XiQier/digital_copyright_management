#!/bin/bash

echo "========================================"
echo "启动后端服务"
echo "========================================"
echo ""

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo "[错误] 未找到 Java，请先安装 JDK 17"
    exit 1
fi

cd "$(dirname "$0")/../server"
mvn spring-boot:run
