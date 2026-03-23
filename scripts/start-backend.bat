@echo off
chcp 65001 >nul
echo ========================================
echo 启动后端服务
echo ========================================
echo.

REM 检查 Java 环境
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Java，请先安装 JDK 17
    pause
    exit /b 1
)

echo 启动后端服务...
cd /d %~dp0..\server
mvn spring-boot:run
