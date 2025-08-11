package com.maybank.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.maybank.dto.TransactionDTO;
import com.maybank.dto.UpdateDescriptionRequest;
import com.maybank.entity.TransactionDetails;
import com.maybank.exception.ConcurrentModifiedException;
import com.maybank.exception.DataNotFoundException;
import com.maybank.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TransactionServiceTest {
	@Mock
	private TransactionRepository transactionRepository;

	@InjectMocks
	private TransactionService transactionService;

	@BeforeEach
	void setup() throws Exception {
		MockitoAnnotations.openMocks(this);
		setField(transactionService, "pageSize", 20);
		setField(transactionService, "defaultSortByColumn", "id");
	}

	private TransactionDetails buildCustomerEntity(Long id, Integer version) {
		TransactionDetails entity = new TransactionDetails();
		entity.setId(id);
		entity.setCustomerId("cust" + id);
		entity.setAccountNumber("acc" + id);
		entity.setDescription("desc");
		entity.setTrxAmount(BigDecimal.TEN);
		entity.setTrxDateTime(LocalDateTime.now());
		entity.setVersion(version);
		return entity;
	}

	@Test
	void findCustomersMatchingCriteria_returnsPage_whenFound() {
		TransactionDetails entity = buildCustomerEntity(1L, 1);
		Page<TransactionDetails> page = new PageImpl<>(List.of(entity));
		when(transactionRepository.findAll(ArgumentMatchers.<Specification<TransactionDetails>>any(), any(Pageable.class)))
				.thenReturn(page);
		Page<TransactionDTO> result = transactionService.findCustomersMatchingCriteria("cust1", "acc1", "desc", 0, "id",
				"asc");

		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(1);
		verify(transactionRepository).findAll(ArgumentMatchers.<Specification<TransactionDetails>>any(), any(Pageable.class));
	}

	@Test
	void findCustomersMatchingCriteria_throws_whenNotFound() {
		Page<TransactionDetails> emptyPage = Page.empty();
		when(transactionRepository.findAll(ArgumentMatchers.<Specification<TransactionDetails>>any(), any(Pageable.class)))
				.thenReturn(emptyPage);

		assertThatThrownBy(() -> transactionService.findCustomersMatchingCriteria(null, null, null, 0, null, null))
				.isInstanceOf(DataNotFoundException.class).hasMessageContaining("No customers found");
	}

	@Test
	void getById_returnsCustomerDTO_whenFound() {
		TransactionDetails entity = buildCustomerEntity(1L, 1);
		when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));

		TransactionDTO dto = transactionService.getById(1L);

		assertThat(dto).isNotNull();
		assertThat(dto.getId()).isEqualTo(1L);
	}

	@Test
	void getById_throws_whenNotFound() {
		when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> transactionService.getById(99L)).isInstanceOf(DataNotFoundException.class)
				.hasMessageContaining("Customer ID not found");
	}

	@Test
	void updateDescription_updatesAndReturnsDTO_whenVersionMatches() {
		TransactionDetails entity = buildCustomerEntity(1L, 5);
		when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(transactionRepository.save(any(TransactionDetails.class))).thenAnswer(i -> i.getArgument(0));

		UpdateDescriptionRequest req = new UpdateDescriptionRequest();
		req.description = "new desc";
		req.version = 5;

		TransactionDTO updated = transactionService.updateDescription(1L, req);

		assertThat(updated).isNotNull();
		assertThat(updated.getDescription()).isEqualTo("new desc");
	}

	@Test
	void updateDescription_throws_whenVersionMismatch() {
		TransactionDetails entity = buildCustomerEntity(1L, 3);
		when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));

		UpdateDescriptionRequest req = new UpdateDescriptionRequest();
		req.description = "new desc";
		req.version = 5; // mismatched version

		assertThatThrownBy(() -> transactionService.updateDescription(1L, req))
				.isInstanceOf(ConcurrentModifiedException.class).hasMessageContaining("Version mismatch");
	}

	@Test
	void updateDescription_throws_whenConcurrentUpdate() {
		TransactionDetails entity = buildCustomerEntity(1L, 5);
		when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(transactionRepository.save(any())).thenThrow(OptimisticLockingFailureException.class);

		UpdateDescriptionRequest req = new UpdateDescriptionRequest();
		req.description = "new desc";
		req.version = 5;

		assertThatThrownBy(() -> transactionService.updateDescription(1L, req))
				.isInstanceOf(ConcurrentModifiedException.class).hasMessageContaining("Concurrent update detected");
	}

	private void setField(Object target, String fieldName, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}
}
