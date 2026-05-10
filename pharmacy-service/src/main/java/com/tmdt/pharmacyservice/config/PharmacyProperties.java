package com.tmdt.pharmacyservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Bind toàn bộ thông số chi nhánh từ Config Server (prefix: app)
 * Các giá trị này được lấy từ pharmacy-service.properties trên Git repo
 */
@Component
@ConfigurationProperties(prefix = "app")
public class PharmacyProperties {

    private String branchName;
    private String hotline;
    private String address;
    private String openHours;

    // Getters & Setters
    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getHotline() {
        return hotline;
    }

    public void setHotline(String hotline) {
        this.hotline = hotline;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getOpenHours() {
        return openHours;
    }

    public void setOpenHours(String openHours) {
        this.openHours = openHours;
    }
}
