package com.tmdt.warehouseservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Mock warehouse-service để test Circuit Breaker.
 *
 * Dùng endpoint /api/warehouse/simulate/down và /up
 * để bật/tắt giả lập sự cố — không cần tắt server thật.
 */
@RestController
@RequestMapping("/api/warehouse")
public class StockController {

    private static final Logger log = LoggerFactory.getLogger(StockController.class);

    // true = đang "sập"
    private final AtomicBoolean simulateDown = new AtomicBoolean(false);

    //Trả về thông tin tồn kho (hoặc lỗi 503 nếu đang sập)

    @GetMapping("/stock/{medicineCode}")
    public ResponseEntity<Map<String, Object>> getStock(
            @PathVariable String medicineCode) {

        if (simulateDown.get()) {
            log.warn("[WarehouseService] Dang gia lap su co - tra ve 503");
            return ResponseEntity.status(503)
                    .body(Map.of("error", "Warehouse service unavailable (simulated)"));
        }

        log.info("[WarehouseService] Kiem tra ton kho: {}", medicineCode);

        Map<String, Object> stock = new LinkedHashMap<>();
        stock.put("medicineCode", medicineCode);
        stock.put("available",    true);
        stock.put("quantity",     150);
        stock.put("unit",         "hop");
        stock.put("warehouse",    "Kho Trung Tam - Q.Binh Thanh");
        stock.put("lastUpdated",  "2026-05-11T08:00:00");

        return ResponseEntity.ok(stock);
    }


    @PostMapping("/simulate/down")
    public Map<String, String> simulateDown() {
        simulateDown.set(true);
        log.warn("[WarehouseService] === GIA LAP SAP BAT DAU ===");
        return Map.of("status", "DOWN", "message", "Warehouse dang gia lap su co");
    }

    /**
     * POST /api/warehouse/simulate/up
     * Tắt giả lập — warehouse-service "phục hồi"
     * Circuit Breaker sẽ chuyển HALF-OPEN → CLOSED sau khi gọi thành công
     */
    @PostMapping("/simulate/up")
    public Map<String, String> simulateUp() {
        simulateDown.set(false);
        log.info("[WarehouseService] === GIA LAP PHUC HOI ===");
        return Map.of("status", "UP", "message", "Warehouse da phuc hoi");
    }

    /**
     * GET /api/warehouse/simulate/status
     * Xem trạng thái giả lập hiện tại
     */
    @GetMapping("/simulate/status")
    public Map<String, Object> simulateStatus() {
        return Map.of(
                "simulateDown", simulateDown.get(),
                "message", simulateDown.get()
                        ? "Dang gia lap su co (503)"
                        : "Hoat dong binh thuong"
        );
    }
}
