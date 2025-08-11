/*package com.maybank.repository;

import com.maybank.entity.TransactionDetails;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CustomerRepositoryTest {

	@MockBean
	private JobLauncher jobLauncher;

	@MockBean
	private Job importJob;

	@Autowired
	private TransactionRepository transactionRepository;

	@Test
	void testSaveAndFindCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST001").accountNumber("ACC12345")
				.description("Test Description").trxAmount(new BigDecimal("100.50")).trxDateTime(LocalDateTime.now())
				.build();

		TransactionDetails saved = transactionRepository.save(customer);

		assertThat(saved.getId()).isNotNull();

		Optional<TransactionDetails> found = transactionRepository.findById(saved.getId());

		assertThat(found).isPresent();
		assertThat(found.get().getCustomerId()).isEqualTo("CUST001");
		assertThat(found.get().getAccountNumber()).isEqualTo("ACC12345");
	}

	@Test
	void testUpdateCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST002").accountNumber("ACC67890")
				.description("Initial Description").trxAmount(new BigDecimal("250.75")).trxDateTime(LocalDateTime.now())
				.build();

		TransactionDetails saved = transactionRepository.save(customer);

		saved.setDescription("Updated Description");
		TransactionDetails updated = transactionRepository.save(saved);

		assertThat(updated.getDescription()).isEqualTo("Updated Description");
	}

	@Test
	void testDeleteCustomerEntity() {
		TransactionDetails customer = TransactionDetails.builder().customerId("CUST003").accountNumber("ACC00011").build();

		TransactionDetails saved = transactionRepository.save(customer);
		Long id = saved.getId();

		transactionRepository.deleteById(id);

		Optional<TransactionDetails> deleted = transactionRepository.findById(id);
		assertThat(deleted).isNotPresent();
	}
}*/