package com.maybank.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.maybank.dto.TransactionDTO;
import com.maybank.entity.TransactionDetails;

import org.junit.jupiter.api.Test;

public class TransactionDTOMapperTest {

	@Test
	void toDTO_shouldReturnNull_whenEntityIsNull() {
		TransactionDTO dto = TransactionDTOMapper.toDTO(null);
		assertNull(dto);
	}

	@Test
	void toDTO_shouldMapAllFieldsCorrectly() {
		TransactionDetails entity = new TransactionDetails();
		entity.setId(1L);
		entity.setAccountNumber("ACC123");
		entity.setCustomerId("CUST001");
		entity.setDescription("Test Description");
		entity.setTrxAmount(new BigDecimal("100.50"));
		entity.setTrxDateTime(LocalDateTime.of(2025, 8, 10, 12, 30));
		entity.setCreatedAt(LocalDateTime.of(2025, 8, 1, 10, 0));
		entity.setUpdatedAt(LocalDateTime.of(2025, 8, 5, 15, 0));
		entity.setVersion(2);

		TransactionDTO dto = TransactionDTOMapper.toDTO(entity);

		assertNotNull(dto);
		assertEquals(entity.getId(), dto.getId());
		assertEquals(entity.getAccountNumber(), dto.getAccountNumber());
		assertEquals(entity.getCustomerId(), dto.getCustomerId());
		assertEquals(entity.getDescription(), dto.getDescription());
		assertEquals(entity.getTrxAmount(), dto.getTrxAmount());
		assertEquals(entity.getTrxDateTime(), dto.getTrxDateTime());
		assertEquals(entity.getCreatedAt(), dto.getCreatedAt());
		assertEquals(entity.getUpdatedAt(), dto.getUpdatedAt());
		assertEquals(entity.getVersion(), dto.getVersion());
	}
}
