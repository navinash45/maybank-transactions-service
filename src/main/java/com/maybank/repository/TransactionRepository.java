package com.maybank.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.maybank.entity.TransactionDetails;

public interface TransactionRepository
		extends JpaRepository<TransactionDetails, Long>, JpaSpecificationExecutor<TransactionDetails> {

	boolean existsByAccountNumberAndCustomerIdAndTrxDateTimeAndTrxAmountAndDescription(String accountNumber,
			String customerId, LocalDateTime trxDateTime, BigDecimal trxAmount, String description);
}
