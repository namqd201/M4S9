package com.tmdt.pharmacyservice.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class AppConfig {

    /**
     * RestTemplate với timeout ngắn để Circuit Breaker phát hiện lỗi nhanh.
     * - connectTimeout: 2s — thời gian chờ kết nối tới warehouse-service
     * - readTimeout:    3s — thời gian chờ nhận response
     *
     * Nếu warehouse-service không phản hồi trong 3s → exception →
     * Circuit Breaker ghi nhận lỗi → sau ngưỡng 50% → mở mạch (OPEN)
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(3))
                .build();
    }
}
