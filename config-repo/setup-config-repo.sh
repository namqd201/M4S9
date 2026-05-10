#!/bin/bash
# Script khởi tạo Git repo cục bộ cho Config Server
# Chạy script này MỘT LẦN trước khi khởi động Config Server

REPO_DIR="$HOME/pharmacy-config-repo"

echo "=== Tạo Git repo tại: $REPO_DIR ==="

# Tạo thư mục repo
mkdir -p "$REPO_DIR"
cd "$REPO_DIR"

# Khởi tạo git repo
git init
git checkout -b main

# Copy file cấu hình vào repo
cp "$(dirname "$0")/pharmacy-service.properties" .

# Commit lần đầu
git add pharmacy-service.properties
git commit -m "feat: add pharmacy-service configuration"

echo ""
echo "=== Hoàn tất! Repo đã được tạo tại: $REPO_DIR ==="
echo "=== Config Server sẽ đọc cấu hình từ repo này ==="
