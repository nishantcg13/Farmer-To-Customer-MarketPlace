package com.cdac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FarmerConsumerMarketplaceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmerConsumerMarketplaceApplication.class, args);
    }
}
