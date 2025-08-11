package com.maybank.controller;

import com.maybank.dto.TransactionDTO;
import com.maybank.dto.UpdateDescriptionRequest;
import com.maybank.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

	private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

	@GetMapping
	@Operation(summary = "Search transactions with pagination")
	public ResponseEntity<?> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(required = false) String customerId, @RequestParam(required = false) String accountNumber,
			@RequestParam(required = false) String description, @RequestParam(required = false) String sortBy,
			@RequestParam(required = false) String sortDirection) {
		Page<TransactionDTO> customerDTOs = transactionService.findCustomersMatchingCriteria(customerId, accountNumber,
				description, page, sortBy, sortDirection);
		return ResponseEntity.ok(customerDTOs);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Retrieve Transaction by ID")
	public ResponseEntity<TransactionDTO> getOne(@PathVariable Long id) {
		return ResponseEntity.ok(transactionService.getById(id));
	}

	@PutMapping("/{id}/description")
	@Operation(summary = "Update description by ID")
	public ResponseEntity<TransactionDTO> update(@PathVariable Long id, @RequestBody UpdateDescriptionRequest req) {
		TransactionDTO updated = transactionService.updateDescription(id, req);
		return ResponseEntity.ok(updated);
	}

}
