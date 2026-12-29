@echo off
title 智汇人力管理系统 - 启动器
cd /d "%~dp0backend"

echo ==========================================
echo   智汇人力管理系统（HRMS）启动器
echo ==========================================
echo.

netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if %errorlevel%==0 (
    echo [提示] 系统已经在运行中，正在打开浏览器...
    start http://localhost:8080
    pause
    exit /b
)

echo 正在启动后端服务，请稍候（首次启动约 30~60 秒）...
echo 启动完成后会自动打开浏览器，也可以手动访问 http://localhost:8080
echo.

rem 后台延时 50 秒后自动打开浏览器（隐藏窗口，不干扰主流程）
start /min powershell -NoProfile -WindowStyle Hidden -Command "Start-Sleep -Seconds 50; Start-Process 'http://localhost:8080'"

call mvn spring-boot:run

echo.
echo 系统已停止。按任意键关闭窗口。
pause >nul