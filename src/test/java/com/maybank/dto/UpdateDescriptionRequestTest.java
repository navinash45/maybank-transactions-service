package com.maybank.dto;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class UpdateDescriptionRequestTest {

	@Test
	void testBuilderAndGettersSetters() {
		UpdateDescriptionRequest req = UpdateDescriptionRequest.builder().description("Builder description Test").version(2)
				.build();
		assertEquals("Builder description Test", req.getDescription());
		assertEquals(2, req.getVersion());
		req.setDescription("Setter description Test");
		req.setVersion(3);
		assertEquals("Setter description Test", req.getDescription());
		assertEquals(3, req.getVersion());
		String str = req.toString();
		assertTrue(str.contains("Setter description Test"));
		assertTrue(str.contains("3"));
	}
}
