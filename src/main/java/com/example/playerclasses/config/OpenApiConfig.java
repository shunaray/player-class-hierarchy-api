package com.example.playerclasses.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for OpenAPI (Swagger) documentation.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Player Class Hierarchy API")
                        .version("1.0.0")
                        .description("""
                                A production-ready REST API for managing hierarchical player class data.
                                
                                Features:
                                - Efficient O(n) hierarchy building algorithm
                                - Transaction management for data consistency
                                - Comprehensive validation and error handling
                                - Custom AOP-based logging
                                """));
    }
}
