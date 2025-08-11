package com.maybank.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.maybank.entity.TransactionDetails;

@DataJpaTest
public class TransactionRepositoryTestWithJPA {
	@Autowired
	private TransactionRepository customerRepository;

	@Test
	void testSaveAndFindCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST001").accountNumber("ACC12345")
				.description("Test Description").trxAmount(new BigDecimal("100.50")).trxDateTime(LocalDateTime.now())
				.build();

		TransactionDetails saved = customerRepository.save(customer);

		assertThat(saved.getId()).isNotNull();

		Optional<TransactionDetails> found = customerRepository.findById(saved.getId());

		assertThat(found).isPresent();
		assertThat(found.get().getCustomerId()).isEqualTo("CUST001");
		assertThat(found.get().getAccountNumber()).isEqualTo("ACC12345");
	}

	@Test
	void testUpdateCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST002").accountNumber("ACC67890")
				.description("Initial Description").trxAmount(new BigDecimal("250.75")).trxDateTime(LocalDateTime.now())
				.build();

		TransactionDetails saved = customerRepository.save(customer);

		saved.setDescription("Updated Description");
		TransactionDetails updated = customerRepository.save(saved);

		assertThat(updated.getDescription()).isEqualTo("Updated Description");
	}

	@Test
	void testDeleteCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST003").accountNumber("ACC00011")
				.build();

		TransactionDetails saved = customerRepository.save(customer);
		Long id = saved.getId();

		customerRepository.deleteById(id);

		Optional<TransactionDetails> deleted = customerRepository.findById(id);
		assertThat(deleted).isNotPresent();
	}
}
