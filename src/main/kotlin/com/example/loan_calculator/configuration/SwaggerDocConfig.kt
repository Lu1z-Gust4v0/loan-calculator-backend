package com.example.loan_calculator.configuration

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class SwaggerDocConfig {
    @Bean
    fun springOpenAPI(): OpenAPI = OpenAPI().info(
        Info().title("Loan Calculator API")
            .version("1.0.0")
            .description("Loan Calculator Service Documentation")
    )
}