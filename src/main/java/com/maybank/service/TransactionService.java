package com.maybank.service;

import com.maybank.dto.TransactionDTO;
import com.maybank.dto.UpdateDescriptionRequest;
import com.maybank.entity.TransactionDetails;
import com.maybank.exception.ConcurrentModifiedException;
import com.maybank.exception.DataNotFoundException;
import com.maybank.mapper.TransactionDTOMapper;
import com.maybank.repository.TransactionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TransactionService {

	private final TransactionRepository transactionRepository;

	@Value("${customer.pagination.size}")
	private int pageSize;

	@Value("${customer.default.sortBy}")
	private String defaultSortByColumn;

	public TransactionService(TransactionRepository transactionRepository) {
		this.transactionRepository = transactionRepository;
	}

	@Cacheable(value = "transactionsearchResults", key = "T(java.util.Objects).hash(#customerId, #accountNumber, #description, #page, #sortBy, #sortDirection)")
	@Retryable(retryFor = { org.springframework.dao.TransientDataAccessException.class,
			org.springframework.dao.RecoverableDataAccessException.class,
			java.net.SocketTimeoutException.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
	public Page<TransactionDTO> findCustomersMatchingCriteria(String customerId, String accountNumber,
			String description, int page, String sortBy, String sortDirection) {
		Sort.Direction direction = Sort.Direction.ASC;
		if (StringUtils.hasText(sortDirection)) {
			direction = sortDirection.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
		}
		Pageable pageable = PageRequest.of(page, pageSize,
				Sort.by(direction, StringUtils.hasText(sortBy) ? sortBy : defaultSortByColumn));
		Page<TransactionDetails> entities = transactionRepository
				.findAll(buildSpecification(customerId, accountNumber, description), pageable);
		if (entities.isEmpty()) {
			throw new DataNotFoundException("No customers found matching the given criteria.");
		}
		return entities.map(TransactionDTOMapper::toDTO);
	}

	@Cacheable(value = "transactionById", key = "#id")
	@Retryable(retryFor = { org.springframework.dao.TransientDataAccessException.class,
			org.springframework.dao.RecoverableDataAccessException.class,
			java.net.SocketTimeoutException.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
	public TransactionDTO getById(Long id) {
		return transactionRepository.findById(id).map(TransactionDTOMapper::toDTO)
				.orElseThrow(() -> new DataNotFoundException("Customer ID not found: " + id));
	}

	@Transactional
	@CacheEvict(value = { "transactionById", "customerPages" }, allEntries = true)
	@Retryable(retryFor = { org.springframework.dao.TransientDataAccessException.class,
			org.springframework.dao.RecoverableDataAccessException.class,
			java.net.SocketTimeoutException.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
	public TransactionDTO updateDescription(Long id, UpdateDescriptionRequest updateDescRequest) {
		TransactionDetails entity = transactionRepository.findById(id)
				.orElseThrow(() -> new DataNotFoundException("Customer ID not found: " + id));
		if (updateDescRequest.version != null && entity.getVersion() != null
				&& !entity.getVersion().equals(updateDescRequest.version)) {
			throw new ConcurrentModifiedException("E-TAG Version mismatch for customer:" + id);
		}
		entity.setDescription(updateDescRequest.description);
		try {
			TransactionDetails saved = transactionRepository.save(entity);
			return TransactionDTOMapper.toDTO(saved);
		} catch (OptimisticLockingFailureException ex) {
			throw new ConcurrentModifiedException("Concurrent update detected for customer: " + id);
		}
	}

	private Specification<TransactionDetails> buildSpecification(String customerId, String accountNumber,
			String description) {

		return (root, query, cb) -> {
			var predicates = cb.conjunction();

			if (StringUtils.hasText(customerId)) {
				predicates = cb.and(predicates, cb.equal(root.get("customerId"), customerId.trim()));
			}

			if (StringUtils.hasText(accountNumber)) {
				predicates = cb.and(predicates, cb.equal(root.get("accountNumber"), accountNumber.trim()));
			}

			if (StringUtils.hasText(description)) {
				predicates = cb.and(predicates,
						cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase().trim() + "%"));
			}

			return predicates;
		};
	}
}
