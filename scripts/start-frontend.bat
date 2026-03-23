@echo off
chcp 65001 >nul
echo ========================================
echo 启动前端服务（后端已运行）
echo ========================================
echo.

REM 检查 Node.js 环境
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

echo [提示] 请确保后端服务已启动在 http://localhost:8080
echo.
echo 启动前端服务...
cd /d %~dp0..\frontend
npm run dev
