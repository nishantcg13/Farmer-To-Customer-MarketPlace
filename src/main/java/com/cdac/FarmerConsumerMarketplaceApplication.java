package com.cdac;

import com.cdac.entity.Role;
import com.cdac.entity.User;
import com.cdac.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableScheduling
public class FarmerConsumerMarketplaceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FarmerConsumerMarketplaceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedDefaultAdmin(UserRepository userRepository) {
        return args -> {
            if (!userRepository.existsByEmail("admin@gmail.com")) {
                User admin = new User();
                admin.setName("Admin");
                admin.setEmail("admin@gmail.com");
                admin.setPassword(new BCryptPasswordEncoder().encode("admin123"));
                admin.setMobileNumber("9999999999");
                admin.setRole(Role.ADMIN);
                admin.setAccountEnabled(true);
                userRepository.save(admin);
            }
        };
    }

    @Bean
    public WebMvcConfigurer uploadsResourceConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations("file:uploads/");
            }
        };
    }
}
