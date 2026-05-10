package com.tmdt.pharmacyservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RefreshScope
@RestController
@RequestMapping("/api/v1")
public class BillController {

    @Value("${pharmacy.vat-rate:8}")
    private double vatRate;

    
    @PostMapping("/bill")
    public ResponseEntity<Map<String, Object>> calculateBill(
            @RequestBody Map<String, Double> request) {

        Double totalMedicine = request.get("totalMedicine");

        if (totalMedicine == null || totalMedicine < 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "totalMedicine phai la so duong")
            );
        }

        double vatAmount  = totalMedicine * vatRate / 100.0;
        double grandTotal = totalMedicine + vatAmount;

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalMedicine", totalMedicine);
        response.put("vatRate",       vatRate + "%");
        response.put("vatAmount",     vatAmount);
        response.put("grandTotal",    grandTotal);
        response.put("note",          "Gia tri thue VAT duoc lay tu Config Server (co the refresh khong restart)");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/bill/vat-rate")
    public ResponseEntity<Map<String, Object>> getCurrentVatRate() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("pharmacy.vat-rate", vatRate);
        response.put("unit", "%");
        response.put("message", "Thay doi tren Git + POST /actuator/refresh de cap nhat");
        return ResponseEntity.ok(response);
    }
}
