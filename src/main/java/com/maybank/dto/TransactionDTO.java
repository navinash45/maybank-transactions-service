package com.maybank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@Data
@Setter
@Getter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {
	private Long id;
	private String customerId;
	private String accountNumber;
	private String description;
	private BigDecimal trxAmount;
//	private LocalDate trxDate;
//	private LocalTime trxTime;
	private LocalDateTime trxDateTime;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Integer version;
}
