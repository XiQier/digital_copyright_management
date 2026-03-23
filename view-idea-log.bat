@echo off
chcp 65001 >nul
echo ========================================
echo IDEA 日志查看工具
echo ========================================
echo.

set "LOG_DIR=%USERPROFILE%\.IntelliJIdea"

if not exist "%LOG_DIR%" (
    echo 未找到 IDEA 日志目录: %LOG_DIR%
    echo.
    echo 可能的原因:
    echo 1. IDEA 从未运行过
    echo 2. 使用了不同的用户目录
    echo.
    echo 尝试查找所有可能的 IDEA 目录...
    echo.
    pause
    exit /b 1
)

echo 找到 IDEA 配置目录: %LOG_DIR%
echo.

echo 可用的 IDEA 版本:
for /d %%d in ("%LOG_DIR%\*") do (
    set "dirname=%%~nd"
    echo   - !dirname!
)
echo.

set /p VERSION="请输入 IDEA 版本号 (例如: 2023.1，直接回车查看所有版本): "

if "%VERSION%"=="" (
    echo.
    echo 查找所有版本的日志文件...
    echo.
    for /d %%d in ("%LOG_DIR%\*") do (
        set "dirname=%%~nd"
        set "logfile=%LOG_DIR%\!dirname!\log\idea.log"
        if exist "!logfile!" (
            echo ========================================
            echo 版本: !dirname!
            echo 日志文件: !logfile!
            echo ========================================
            echo.
            echo 最后 30 行日志:
            echo ----------------------------------------
            powershell "Get-Content '!logfile!' -Tail 30 -ErrorAction SilentlyContinue"
            echo.
        )
    )
    echo.
    echo 是否打开最新的日志文件? (Y/N)
    set /p OPEN="> "
    if /i "%OPEN%"=="Y" (
        for /f "delims=" %%f in ('dir /b /s /o-d "%LOG_DIR%\*\log\idea.log" 2^>nul ^| findstr /v "idea.log.1 idea.log.2"') do (
            notepad "%%f"
            goto :end
        )
    )
    goto :end
)

set "LOG_FILE=%LOG_DIR%\%VERSION%\log\idea.log"

if not exist "%LOG_FILE%" (
    echo 未找到日志文件: %LOG_FILE%
    echo.
    echo 请检查版本号是否正确
    pause
    exit /b 1
)

echo.
echo ========================================
echo 日志文件: %LOG_FILE%
echo ========================================
echo.
echo 最后 50 行日志:
echo ----------------------------------------
powershell "Get-Content '%LOG_FILE%' -Tail 50"
echo.
echo ========================================
echo.
echo 搜索错误信息 (ERROR, Exception, OutOfMemory):
echo ----------------------------------------
findstr /i /c:"ERROR" /c:"Exception" /c:"OutOfMemory" /c:"FATAL" "%LOG_FILE%" 2>nul | more
echo.
echo ========================================
echo.
echo 是否打开完整的日志文件? (Y/N)
set /p OPEN="> "
if /i "%OPEN%"=="Y" (
    notepad "%LOG_FILE%"
)

:end
pause
