@echo off
chcp 65001 >nul
echo ========================================
echo 检查服务状态
echo ========================================
echo.

echo [检查后端服务...]
curl -s http://localhost:8080/doc.html >nul 2>&1
if %errorlevel% equ 0 (
    echo [✓] 后端服务运行中: http://localhost:8080
    echo     API 文档: http://localhost:8080/doc.html
) else (
    echo [×] 后端服务未运行
    echo     请运行: scripts\start-backend.bat
)
echo.

echo [检查前端服务...]
curl -s http://localhost:3000 >nul 2>&1
if %errorlevel% equ 0 (
    echo [✓] 前端服务运行中: http://localhost:3000
) else (
    echo [×] 前端服务未运行
    echo     请运行: scripts\start-frontend.bat
)
echo.

echo ========================================
pause
