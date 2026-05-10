package com.tmdt.pharmacyservice.controller;

import com.tmdt.pharmacyservice.cache.LocalInventoryCache;
import com.tmdt.pharmacyservice.client.WarehouseClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller kiểm tra tồn kho thuốc.
 *
 * Luồng xử lý:
 *   1. Gọi warehouse-service qua Circuit Breaker (warehouseCB)
 *   2. Nếu kho tổng OK  → trả dữ liệu thật + cập nhật local cache
 *   3. Nếu mạch OPEN    → checkWarehouseFallback() trả dữ liệu local cache
 *                          kèm thông báo hướng dẫn nhân viên bán hàng
 */
@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final WarehouseClient warehouseClient;
    private final LocalInventoryCache localCache;

    public InventoryController(WarehouseClient warehouseClient,
                                LocalInventoryCache localCache) {
        this.warehouseClient = warehouseClient;
        this.localCache      = localCache;
    }

    /**
     * GET /api/v1/inventory/check/{medicineCode}
     *
     * Kiểm tra tồn kho — tự động dùng fallback khi kho tổng không phản hồi.
     *
     * Response khi kho tổng OK:
     * {
     *   "medicineCode": "PARACETAMOL-500",
     *   "available": true,
     *   "quantity": 150
     * }
     *
     * Response khi Circuit Breaker OPEN (fallback):
     * {
     *   "medicineCode": "PARACETAMOL-500",
     *   "available": true,
     *   "quantity": 80,
     *   "notice": "Khong the ket noi kho tong. He thong se su dung du lieu ton kho cuc bo...",
     *   "instruction": "Co the ban hang. Vui long cap nhat so luong thu cong...",
     *   "dataSource": "local-cache",
     *   "fallback": true
     * }
     */
    @GetMapping("/check/{medicineCode}")
    public ResponseEntity<Map<String, Object>> checkStock(
            @PathVariable String medicineCode) {

        Map<String, Object> result = warehouseClient.checkStock(medicineCode);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/inventory/local-cache
     *
     * Xem toàn bộ dữ liệu tồn kho cục bộ hiện tại.
     * Dùng để kiểm tra cache đang có gì khi kho tổng không phản hồi.
     */
    @GetMapping("/local-cache")
    public ResponseEntity<Map<String, Map<String, Object>>> getLocalCache() {
        return ResponseEntity.ok(localCache.getAllStock());
    }
}
