package com.tmdt.pharmacyservice;

import com.tmdt.pharmacyservice.config.PharmacyProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class PharmacyServiceApplication implements CommandLineRunner {

    @Value("${app.branch-name:Chua cau hinh}")
    private String branchName;

    @Value("${app.hotline:N/A}")
    private String hotline;

    @Value("${app.address:N/A}")
    private String address;

    @Value("${app.open-hours:N/A}")
    private String openHours;

    @Value("${spring.datasource.url:Chua cau hinh}")
    private String datasourceUrl;

    @Autowired
    private PharmacyProperties pharmacyProperties;

    public static void main(String[] args) {
        SpringApplication.run(PharmacyServiceApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║         THONG TIN CHI NHANH HIEU THUOC               ║");
        System.out.println("║         (Lay tu Config Server - Git Repo)            ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf( "║  Ten chi nhanh : %-35s ║%n", branchName);
        System.out.printf( "║  Hotline       : %-35s ║%n", hotline);
        System.out.printf( "║  Dia chi       : %-35s ║%n", address);
        System.out.printf( "║  Gio mo cua    : %-35s ║%n", openHours);
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf( "║  Database URL  : %-35s ║%n",
                datasourceUrl.length() > 35 ? datasourceUrl.substring(0, 32) + "..." : datasourceUrl);
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();

        // Kiểm tra qua PharmacyProperties (@ConfigurationProperties)
        System.out.println("[PharmacyProperties] branch-name = " + pharmacyProperties.getBranchName());
        System.out.println("[PharmacyProperties] hotline     = " + pharmacyProperties.getHotline());
        System.out.println();
    }
}
