package com.buildsmart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class BuildSmartApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuildSmartApplication.class, args);
        System.out.println("BuildSmart HR Module Started!");
        System.out.println("API: http://localhost:8080/api/hr");
        System.out.println("Dashboard: http://localhost:8080/hr-dashboard.html");
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins("*");
            }
        };
    }
}