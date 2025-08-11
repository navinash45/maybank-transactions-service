package com.maybank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "customer_transactions_info", indexes = { @Index(name = "idx_tx_customer", columnList = "customerId"),
		@Index(name = "idx_tx_account", columnList = "accountNumber"),
		@Index(name = "idx_tx_description", columnList = "description") }, uniqueConstraints = @UniqueConstraint(columnNames = {
				"accountNumber", "customerId", "trxDateTime", "trxAmount", "description" }))
public class TransactionDetails {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String customerId;
	private String accountNumber;

	@Column(columnDefinition = "TEXT")
	private String description;

	private BigDecimal trxAmount;

	private LocalDateTime trxDateTime;

//	private LocalTime trxTime;
//	private LocalTime trxDate;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	@Version
	private Integer version;

	@PrePersist
	public void prePersist() {
		createdAt = updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	public void preUpdate() {
		updatedAt = LocalDateTime.now();
	}

}
