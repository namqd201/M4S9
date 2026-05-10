package com.tmdt.pharmacyservice.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kho tồn kho cục bộ (Local Cache) tại chi nhánh.
 *
 * Mục đích: khi kho tổng (warehouse-service) không phản hồi và
 * Circuit Breaker chuyển OPEN, hệ thống vẫn dùng dữ liệu này
 * để tiếp tục giao dịch bán hàng — không bị gián đoạn.
 *
 * Dữ liệu được cập nhật mỗi khi gọi kho tổng thành công (CLOSED state).
 */
@Component
public class LocalInventoryCache {

    private static final Logger log = LoggerFactory.getLogger(LocalInventoryCache.class);

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ConcurrentHashMap<String, Map<String, Object>> cache =
            new ConcurrentHashMap<>();

    public LocalInventoryCache() {
        // Dữ liệu mặc định ban đầu — đại diện tồn kho tại chi nhánh
        initDefaultStock();
    }

    /**
     * Lấy dữ liệu tồn kho cục bộ theo mã thuốc.
     * Nếu không có trong cache → trả về dữ liệu mặc định (cho phép bán có giới hạn).
     */
    public Map<String, Object> getStock(String medicineCode) {
        return cache.getOrDefault(medicineCode, buildDefaultEntry(medicineCode));
    }

    //Cập nhật cache từ dữ liệu kho tổng 

    public void updateFromWarehouse(String medicineCode, Map<String, Object> warehouseData) {
        Map<String, Object> entry = new LinkedHashMap<>(warehouseData);
        entry.put("cachedAt",   LocalDateTime.now().format(FORMATTER));
        entry.put("cacheSource", "warehouse-service");
        cache.put(medicineCode, entry);
        log.info("[LocalCache] Cap nhat ton kho cuc bo: {} = {} hop",
                medicineCode, warehouseData.get("quantity"));
    }

    //Xem toàn bộ cache hiện tại (dùng cho endpoint quản trị).
    public Map<String, Map<String, Object>> getAllStock() {
        return new LinkedHashMap<>(cache);
    }

    private void initDefaultStock() {
        // Dữ liệu tồn kho mặc định tại chi nhánh (seed data)
        String now = LocalDateTime.now().format(FORMATTER);

        cache.put("PARACETAMOL-500", buildEntry("PARACETAMOL-500", true,  80,  now));
        cache.put("AMOXICILLIN-250", buildEntry("AMOXICILLIN-250", true,  45,  now));
        cache.put("VITAMIN-C-1000",  buildEntry("VITAMIN-C-1000",  true,  120, now));
        cache.put("IBUPROFEN-400",   buildEntry("IBUPROFEN-400",   true,  30,  now));
        cache.put("OMEPRAZOLE-20",   buildEntry("OMEPRAZOLE-20",   false, 0,   now));

        log.info("[LocalCache] Khoi tao du lieu ton kho cuc bo: {} loai thuoc", cache.size());
    }

    private Map<String, Object> buildEntry(String code, boolean available,
                                            int quantity, String cachedAt) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("medicineCode",  code);
        entry.put("available",     available);
        entry.put("quantity",      quantity);
        entry.put("unit",          "hop");
        entry.put("cachedAt",      cachedAt);
        entry.put("cacheSource",   "local-init");
        return entry;
    }

    private Map<String, Object> buildDefaultEntry(String medicineCode) {
        // Thuốc chưa có trong cache → cho phép bán tối đa 10 hộp dự phòng
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("medicineCode",  medicineCode);
        entry.put("available",     true);
        entry.put("quantity",      10);
        entry.put("unit",          "hop");
        entry.put("cachedAt",      LocalDateTime.now().format(FORMATTER));
        entry.put("cacheSource",   "default-fallback");
        return entry;
    }
}
