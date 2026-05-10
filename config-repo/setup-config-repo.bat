@echo off
REM Script khởi tạo Git repo cục bộ cho Config Server (Windows)
REM Chạy script này MỘT LẦN trước khi khởi động Config Server

SET REPO_DIR=%USERPROFILE%\pharmacy-config-repo

echo === Tao Git repo tai: %REPO_DIR% ===

REM Tạo thư mục repo
mkdir "%REPO_DIR%"
cd /d "%REPO_DIR%"

REM Khởi tạo git repo
git init
git checkout -b main

REM Copy file cấu hình vào repo
copy "%~dp0pharmacy-service.properties" .

REM Commit lần đầu
git add pharmacy-service.properties
git commit -m "feat: add pharmacy-service configuration"

echo.
echo === Hoan tat! Repo da duoc tao tai: %REPO_DIR% ===
echo === Config Server se doc cau hinh tu repo nay ===
pause
