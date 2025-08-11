package com.maybank.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

public class TransactionDTOTest {
	@Test
	void testGetterSetter() {
		TransactionDTO dto = new TransactionDTO();
		dto.setId(100L);
		dto.setCustomerId("CUST123");
		dto.setAccountNumber("ACC456");
		dto.setDescription("Test description");
		dto.setTrxAmount(new BigDecimal("123.45"));
		dto.setTrxDateTime(LocalDateTime.of(2025, 8, 10, 14, 30));
		dto.setCreatedAt(LocalDateTime.now());
		dto.setUpdatedAt(LocalDateTime.now());
		dto.setVersion(1);

		assertThat(dto.getId()).isEqualTo(100L);
		assertThat(dto.getCustomerId()).isEqualTo("CUST123");
		assertThat(dto.getAccountNumber()).isEqualTo("ACC456");
		assertThat(dto.getDescription()).isEqualTo("Test description");
		assertThat(dto.getTrxAmount()).isEqualByComparingTo("123.45");
		assertThat(dto.getTrxDateTime()).isEqualTo(LocalDateTime.of(2025, 8, 10, 14, 30));
		assertThat(dto.getVersion()).isEqualTo(1);
	}

	@Test
	void testBuilder() {
		TransactionDTO dto = TransactionDTO.builder().id(200L).customerId("CUST789").accountNumber("ACC987")
				.description("Built with builder").trxAmount(new BigDecimal("678.90"))
				.trxDateTime(LocalDateTime.of(2025, 8, 11, 9, 15)).version(2).build();

		assertThat(dto.getId()).isEqualTo(200L);
		assertThat(dto.getCustomerId()).isEqualTo("CUST789");
		assertThat(dto.getAccountNumber()).isEqualTo("ACC987");
		assertThat(dto.getDescription()).isEqualTo("Built with builder");
		assertThat(dto.getTrxAmount()).isEqualByComparingTo("678.90");
		assertThat(dto.getTrxDateTime()).isEqualTo(LocalDateTime.of(2025, 8, 11, 9, 15));
		assertThat(dto.getVersion()).isEqualTo(2);
	}
}
