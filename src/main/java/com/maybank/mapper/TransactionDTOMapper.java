package com.maybank.mapper;

import org.apache.commons.lang3.ObjectUtils;

import com.maybank.dto.TransactionDTO;
import com.maybank.entity.TransactionDetails;

public class TransactionDTOMapper {
	public static TransactionDTO toDTO(TransactionDetails e) {
		if (ObjectUtils.isEmpty(e))
			return null;
		return TransactionDTO.builder().accountNumber(e.getAccountNumber()).customerId(e.getCustomerId())
				.createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).description(e.getDescription())
				.trxAmount(e.getTrxAmount()).trxDateTime(e.getTrxDateTime()).version(e.getVersion()).id(e.getId())
				.build();
	}

}
