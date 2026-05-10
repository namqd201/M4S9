package com.tmdt.pharmacyservice.client;

import com.tmdt.pharmacyservice.cache.LocalInventoryCache;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client gọi sang warehouse-service (Kho tổng) để kiểm tra hàng tồn.
 *
 * Circuit Breaker "warehouseCB" (cấu hình trên Git repo):
 *   - failure-rate-threshold=50  → mở mạch khi 50% lần gọi thất bại
 *   - wait-duration-in-open-state=20s → chờ 20s ở OPEN trước khi thử lại
 *
 * Khi mạch OPEN → checkWarehouseFallback() được gọi:
 *   → Trả thông báo thân thiện + dữ liệu từ LocalInventoryCache
 *   → Người dùng vẫn tiếp tục bán hàng được, không nhận lỗi 500
 */
@Component
public class WarehouseClient {

    private static final Logger log = LoggerFactory.getLogger(WarehouseClient.class);

    private final RestTemplate restTemplate;
    private final LocalInventoryCache localCache;

    @Value("${warehouse.service.url:http://localhost:9090}")
    private String warehouseServiceUrl;

    public WarehouseClient(RestTemplate restTemplate, LocalInventoryCache localCache) {
        this.restTemplate = restTemplate;
        this.localCache   = localCache;
    }

    /**
     * Kiểm tra tồn kho — gọi warehouse-service qua Circuit Breaker.
     *
     * Khi CLOSED: gọi thật → cập nhật local cache → trả kết quả
     * Khi OPEN:   không gọi warehouse → checkWarehouseFallback() ngay lập tức
     */
    @CircuitBreaker(name = "warehouseCB", fallbackMethod = "checkWarehouseFallback")
    public Map<String, Object> checkStock(String medicineCode) {
        String url = warehouseServiceUrl + "/api/warehouse/stock/" + medicineCode;
        log.info("[WarehouseClient] Goi warehouse-service: {}", url);

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        // Cập nhật local cache mỗi khi gọi thành công
        if (response != null) {
            localCache.updateFromWarehouse(medicineCode, response);
        }

        return response;
    }

    /**
     * Fallback — được gọi khi:
     *   1. Circuit Breaker ở trạng thái OPEN (mạch ngắt)
     *   2. warehouse-service trả lỗi / timeout
     *
     * Thay vì báo "System Error", trả về:
     *   - Thông báo hướng dẫn cụ thể cho nhân viên bán hàng
     *   - Dữ liệu tồn kho cục bộ (local cache) để tiếp tục giao dịch
     *
     * Chữ ký bắt buộc: giống checkStock() + thêm Exception ở cuối.
     */
    public Map<String, Object> checkWarehouseFallback(String medicineCode, Exception e) {
        log.warn("[CircuitBreaker] warehouseCB - Fallback cho '{}'. Ly do: {}",
                medicineCode, e.getMessage());

        // Lấy dữ liệu tồn kho cục bộ tại chi nhánh
        Map<String, Object> localStock = localCache.getStock(medicineCode);

        // Xây dựng response thân thiện — không để lộ lỗi kỹ thuật
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("medicineCode",  medicineCode);
        response.put("available",     localStock.get("available"));
        response.put("quantity",      localStock.get("quantity"));
        response.put("unit",          localStock.getOrDefault("unit", "hop"));

        // Thông báo hướng dẫn cụ thể cho nhân viên
        response.put("notice",
                "Khong the ket noi kho tong. He thong se su dung du lieu ton kho cuc bo de tiep tuc giao dich.");
        response.put("instruction",
                localStock.get("available") != null && (boolean) localStock.get("available")
                        ? "Co the ban hang. Vui long cap nhat so luong thu cong sau khi he thong phuc hoi."
                        : "Thuoc nay hien het hang tai chi nhanh. Lien he kho tong de xac nhan.");
        response.put("dataSource",    "local-cache");
        response.put("cachedAt",      localStock.get("cachedAt"));
        response.put("fallback",      true);

        return response;
    }
}
