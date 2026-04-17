package com.transactionservice.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** OpenAPI / Swagger UI configuration. */
@Configuration
class OpenApiConfig {

    @Bean
    fun openAPI(): OpenAPI = OpenAPI().info(
        Info()
            .title("Transaction Service API")
            .version("1.0.0")
            .description("REST API for managing financial transactions")
            .contact(Contact().name("Engineering Team"))
    )
}
