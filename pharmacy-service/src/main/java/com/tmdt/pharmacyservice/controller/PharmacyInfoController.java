package com.tmdt.pharmacyservice.controller;

import com.tmdt.pharmacyservice.config.PharmacyProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RefreshScope
@RestController
@RequestMapping("/api/pharmacy")
public class PharmacyInfoController {

    @Value("${app.branch-name:Chua cau hinh}")
    private String branchName;

    @Value("${app.hotline:N/A}")
    private String hotline;

    @Value("${app.address:N/A}")
    private String address;

    @Value("${app.open-hours:N/A}")
    private String openHours;

    private final PharmacyProperties pharmacyProperties;

    public PharmacyInfoController(PharmacyProperties pharmacyProperties) {
        this.pharmacyProperties = pharmacyProperties;
    }


    @GetMapping("/info")
    public Map<String, String> getPharmacyInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("tenChiNhanh", branchName);
        info.put("hotline", hotline);
        info.put("diaChi", address);
        info.put("gioMoCua", openHours);
        info.put("nguon", "Spring Cloud Config Server (Git Repo)");
        return info;
    }
}
