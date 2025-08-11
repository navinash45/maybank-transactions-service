package com.maybank.config;

import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;

import com.maybank.entity.TransactionDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class CustomerFieldSetMapper implements FieldSetMapper<TransactionDetails> {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

	@Override
	public TransactionDetails mapFieldSet(FieldSet fieldSet) {
		TransactionDetails customer = new TransactionDetails();
		customer.setAccountNumber(fieldSet.readString("accountNumber"));
		customer.setTrxAmount(fieldSet.readBigDecimal("trxAmount"));
		customer.setDescription(fieldSet.readString("description"));
		LocalDate date = LocalDate.parse(fieldSet.readString("trxDate"), DATE_FORMATTER);
		LocalTime time = LocalTime.parse(fieldSet.readString("trxTime"), TIME_FORMATTER);
		customer.setTrxDateTime(LocalDateTime.of(date, time));
//		customer.setTrxDate(LocalDate.parse(fieldSet.readString("trxDate")));
//		customer.setTrxTime(LocalTime.parse(fieldSet.readString("trxTime")));
		customer.setCustomerId(String.valueOf(fieldSet.readLong("customerId")));
		return customer;
	}
}
