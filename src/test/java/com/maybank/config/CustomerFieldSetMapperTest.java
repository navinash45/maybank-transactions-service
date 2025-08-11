package com.maybank.config;

import com.maybank.entity.TransactionDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.file.transform.FieldSet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerFieldSetMapperTest {

	private CustomerFieldSetMapper mapper;
	private FieldSet fieldSet;

	@BeforeEach
	void setup() {
		mapper = new CustomerFieldSetMapper();
		fieldSet = mock(FieldSet.class);
	}

	@Test
	void testMapFieldSet() {
		when(fieldSet.readString("accountNumber")).thenReturn("1234567890");
		when(fieldSet.readBigDecimal("trxAmount")).thenReturn(new BigDecimal("150.75"));
		when(fieldSet.readString("description")).thenReturn("Payment");
		when(fieldSet.readString("trxDate")).thenReturn("2025-08-11");
		when(fieldSet.readString("trxTime")).thenReturn("14:30:00");
		when(fieldSet.readLong("customerId")).thenReturn(98765L);
		TransactionDetails transaction = mapper.mapFieldSet(fieldSet);
		assertNotNull(transaction);
		assertEquals("1234567890", transaction.getAccountNumber());
		assertEquals(new BigDecimal("150.75"), transaction.getTrxAmount());
		assertEquals("Payment", transaction.getDescription());
		assertEquals(LocalDateTime.of(2025, 8, 11, 14, 30, 0), transaction.getTrxDateTime());
		assertEquals("98765", transaction.getCustomerId());
	}
}
