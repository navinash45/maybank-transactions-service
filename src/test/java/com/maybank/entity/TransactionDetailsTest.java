package com.maybank.entity;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDetailsTest {

	@Test
	void testBuilderAndGettersSetters() {
		TransactionDetails entity = TransactionDetails.builder().customerId("CUST123").accountNumber("ACC456")
				.description("Test description").trxAmount(new BigDecimal("100.50"))
				.trxDateTime(LocalDateTime.of(2025, 8, 10, 15, 30)).build();
		assertThat(entity.getCustomerId()).isEqualTo("CUST123");
		assertThat(entity.getAccountNumber()).isEqualTo("ACC456");
		assertThat(entity.getDescription()).isEqualTo("Test description");
		assertThat(entity.getTrxAmount()).isEqualByComparingTo("100.50");
		assertThat(entity.getTrxDateTime()).isEqualTo(LocalDateTime.of(2025, 8, 10, 15, 30));
	}

	@Test
	void testPrePersistSetsCreatedAndUpdatedAt() {
		TransactionDetails entity = new TransactionDetails();
		entity.prePersist();
		assertThat(entity.getCreatedAt()).isNotNull();
		assertThat(entity.getUpdatedAt()).isNotNull();
		assertThat(entity.getCreatedAt()).isEqualTo(entity.getUpdatedAt());
	}

	@Test
	void testPreUpdateSetsUpdatedAt() throws InterruptedException {
		TransactionDetails entity = new TransactionDetails();
		entity.prePersist();
		LocalDateTime createdAt = entity.getCreatedAt();
		Thread.sleep(10);
		entity.preUpdate();
		LocalDateTime updatedAt = entity.getUpdatedAt();
		assertThat(updatedAt).isNotNull();
		assertThat(updatedAt).isAfter(createdAt);
	}

	@Test
	void testToStringContainsFields() {
		TransactionDetails entity = TransactionDetails.builder().customerId("CUST123").accountNumber("ACC456")
				.description("Desc").trxAmount(new BigDecimal("99.99")).trxDateTime(LocalDateTime.now()).build();
		String toString = entity.toString();
		assertThat(toString).contains("customerId=CUST123");
		assertThat(toString).contains("accountNumber=ACC456");
		assertThat(toString).contains("description=Desc");
		assertThat(toString).contains("trxAmount=99.99");
	}
}
