@echo off
chcp 65001 >nul
echo ========================================
echo 启动前后端开发环境
echo ========================================
echo.

REM 检查 Java 环境
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Java，请先安装 JDK 17
    pause
    exit /b 1
)

REM 检查 Node.js 环境
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

echo [提示] 如果后端服务未启动，请先启动后端服务
echo 后端目录: server
echo 启动命令: cd server && mvn spring-boot:run
echo.
echo [1/2] 检查后端服务...
curl -s http://localhost:8080/doc.html >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 后端服务可能未启动，正在启动后端服务...
    start "后端服务" cmd /k "cd /d %~dp0..\server && mvn spring-boot:run"
    timeout /t 10 /nobreak >nul
) else (
    echo [成功] 后端服务已运行在 http://localhost:8080
)

echo.
echo [2/2] 启动前端服务...
start "前端服务" cmd /k "cd /d %~dp0..\frontend && npm run dev"

echo.
echo ========================================
echo 启动完成！
echo 后端服务: http://localhost:8080
echo 前端服务: http://localhost:3000
echo API 文档: http://localhost:8080/doc.html
echo ========================================
echo.
echo 按任意键关闭此窗口（不会停止服务）...
pause >nul
