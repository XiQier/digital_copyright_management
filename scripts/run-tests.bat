@echo off
chcp 65001 >nul
echo ========================================
echo 运行自动化测试
echo ========================================
echo.

REM 检查 Node.js 环境
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

echo [提示] 请确保前后端服务已启动
echo 后端: http://localhost:8080
echo 前端: http://localhost:3000
echo.
echo 按任意键继续，或按 Ctrl+C 取消...
pause >nul

cd /d %~dp0..\e2e-tests

echo.
echo [1/2] 安装依赖（如果需要）...
if not exist "node_modules" (
    call npm install
)

echo.
echo [2/2] 运行测试...
call npm test

echo.
echo ========================================
echo 测试完成！
echo ========================================
pause
