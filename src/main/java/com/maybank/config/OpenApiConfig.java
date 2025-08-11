package com.maybank.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI customOpenAPI() {
		return new OpenAPI().info(new Info().title("Maybank Customer Management API").version("1.0").description(
				"Comprehensive API documentation for Maybank's customer update batch processing and real-time services. "
						+ "This documentation covers endpoints for retrieving, updating, and managing customer records efficiently and securely."));
	}
}
