package com.eclat.petal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Eclat Petal API")
                        .description("Eclat Petal 쇼핑몰 API 문서")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Eclat Petal")
                                .email("info@eclatpetal.com")));
    }
}
