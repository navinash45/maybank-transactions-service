package com.maybank.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OpenApiConfigTest {

	@Test
	void testCustomOpenAPI() {
		OpenApiConfig config = new OpenApiConfig();

		OpenAPI openAPI = config.customOpenAPI();
		assertNotNull(openAPI, "OpenAPI bean should not be null");

		Info info = openAPI.getInfo();
		assertNotNull(info, "Info object should not be null");
		assertEquals("Maybank Customer Management API", info.getTitle());
		assertEquals("1.0", info.getVersion());
		assertTrue(info.getDescription().contains("Maybank's customer update batch processing"),
				"Description should contain relevant details");
	}
}
