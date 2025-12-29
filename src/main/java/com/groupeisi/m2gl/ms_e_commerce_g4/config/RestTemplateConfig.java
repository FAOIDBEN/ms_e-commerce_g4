package com.groupeisi.m2gl.ms_e_commerce_g4.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {
    
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
            .setConnectTimeout(Duration.ofSeconds(5))    // Timeout connexion
            .setReadTimeout(Duration.ofSeconds(10))      // Timeout lecture
            .build();
    }
}