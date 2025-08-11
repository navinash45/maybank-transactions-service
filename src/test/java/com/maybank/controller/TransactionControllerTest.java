package com.maybank.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import com.maybank.dto.TransactionDTO;
import com.maybank.dto.UpdateDescriptionRequest;
import com.maybank.service.TransactionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

public class TransactionControllerTest {

	@Mock
	private TransactionService transactionService;

	private TransactionController controller;

	private MockMvc mockMvc;

	private ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
		controller = new TransactionController(transactionService);
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	void testList() throws Exception {
		TransactionDTO dto = new TransactionDTO();

		Page<TransactionDTO> page = new PageImpl<>(List.of(dto));

		when(transactionService.findCustomersMatchingCriteria(any(), any(), any(), anyInt(), any(), any()))
				.thenReturn(page);

		mockMvc.perform(get("/api/v1/transactions").param("page", "0").param("size", "20")).andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());

		verify(transactionService).findCustomersMatchingCriteria(any(), any(), any(), eq(0), any(), any());
	}

	@Test
	void testGetOne() throws Exception {
		TransactionDTO dto = new TransactionDTO();
		dto.setCustomerId("123");
		when(transactionService.getById(1L)).thenReturn(dto);
		mockMvc.perform(get("/api/v1/transactions/1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.customerId").value("123"));

		verify(transactionService).getById(1L);
	}

	@Test
	void testUpdate() throws Exception {
		UpdateDescriptionRequest req = new UpdateDescriptionRequest();
		req.setDescription("Desc Test123");

		TransactionDTO updatedDto = new TransactionDTO();
		updatedDto.setDescription("Desc Test123");

		when(transactionService.updateDescription(eq(1L), any(UpdateDescriptionRequest.class))).thenReturn(updatedDto);

		mockMvc.perform(put("/api/v1/transactions/1/description").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req))).andExpect(status().isOk())
				.andExpect(jsonPath("$.description").value("Desc Test123"));

		verify(transactionService).updateDescription(eq(1L), any(UpdateDescriptionRequest.class));
	}
}
