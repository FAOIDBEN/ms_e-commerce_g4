package com.groupeisi.m2gl.ms_e_commerce_g4.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Ecommerce Payment API")
                .description("API REST pour les paiements entre clients et marchands")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Support Technique")
                    .email("support@ecommerce.sn")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8082")
                    .description("Serveur de développement"),
                new Server()
                    .url("http://ecommerce-service:8082")
                    .description("Serveur de production")
            ));
    }
}