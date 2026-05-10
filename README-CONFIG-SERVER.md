# Hướng Dẫn Chạy Config Server + Pharmacy Service

## Kiến trúc tổng quan

```
[Git Repo cục bộ]  ←──  [Config Server :8888]  ←──  [pharmacy-service :8080]
~/pharmacy-config-repo        (đọc config)              (client lấy config)
```

## Bước 1: Khởi tạo Git Repo cấu hình

Chạy **một lần duy nhất** để tạo Git repo cục bộ:

**Windows (CMD/PowerShell):**
```bat
cd config-repo
setup-config-repo.bat
```

**Linux/macOS:**
```bash
cd config-repo
chmod +x setup-config-repo.sh
./setup-config-repo.sh
```

Repo sẽ được tạo tại `~/pharmacy-config-repo` với file `pharmacy-service.properties`.

---

## Bước 2: Khởi động Config Server (Port 8888)

```bash
cd config-server
./gradlew bootRun
```

Kiểm tra Config Server đã chạy:
```
GET http://localhost:8888/pharmacy-service/default
```

Kết quả mong đợi: JSON chứa các properties từ Git repo.

---

## Bước 3: Khởi động pharmacy-service (Port 8080)

```bash
cd pharmacy-service
./gradlew bootRun
```

Khi khởi động, console sẽ in:
```
╔══════════════════════════════════════════════════════╗
║         THONG TIN CHI NHANH HIEU THUOC               ║
╠══════════════════════════════════════════════════════╣
║  Ten chi nhanh : Nha Thuoc So 1                      ║
║  Hotline       : 19001234                            ║
║  Dia chi       : 123 Nguyen Trai, Quan 1, TP.HCM     ║
║  Gio mo cua    : 07:00 - 22:00                       ║
╠══════════════════════════════════════════════════════╣
║  Database URL  : jdbc:mysql://localhost:3306/...     ║
╚══════════════════════════════════════════════════════╝
```

Xem thông tin qua REST API:
```
GET http://localhost:8080/api/pharmacy/info
```

---

## Cập nhật cấu hình không cần restart

1. Sửa file `~/pharmacy-config-repo/pharmacy-service.properties`
2. Commit thay đổi:
   ```bash
   cd ~/pharmacy-config-repo
   git add .
   git commit -m "update: thay doi thong tin chi nhanh"
   ```
3. Gọi refresh endpoint:
   ```
   POST http://localhost:8080/actuator/refresh
   ```

---

## Cấu trúc thư mục

```
.
├── config-repo/                    # Nguồn file cấu hình (copy vào Git repo)
│   ├── pharmacy-service.properties # File cấu hình chính
│   ├── setup-config-repo.bat       # Script khởi tạo repo (Windows)
│   └── setup-config-repo.sh        # Script khởi tạo repo (Linux/macOS)
│
├── config-server/                  # Spring Cloud Config Server (port 8888)
│   └── src/main/resources/
│       └── application.properties  # Trỏ tới Git repo
│
└── pharmacy-service/               # Config Client (port 8080)
    └── src/main/resources/
        └── application.properties  # Trỏ tới Config Server
```
