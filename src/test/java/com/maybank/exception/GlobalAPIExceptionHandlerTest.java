package com.maybank.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

public class GlobalAPIExceptionHandlerTest {

	private GlobalAPIExceptionHandler exceptionHandler;
	@SuppressWarnings("unused")
	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		exceptionHandler = new GlobalAPIExceptionHandler();
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController()).setControllerAdvice(exceptionHandler).build();
	}

	@Test
	void handleNotFound_shouldReturn404() {
		DataNotFoundException ex = new DataNotFoundException("Data not found");
		ResponseEntity<String> response = exceptionHandler.handleNotFound(ex);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(response.getBody()).isEqualTo("Data not found");
	}

	@Test
	void handleConflict_shouldReturn409_forConcurrentModifiedException() {
		ConcurrentModifiedException ex = new ConcurrentModifiedException("Conflict detected");
		ResponseEntity<String> response = exceptionHandler.handleConflict(ex);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(response.getBody()).isEqualTo("Conflict detected");
	}

	@Test
	void handleOlf_shouldReturn409_forOptimisticLockingFailureException() {
		OptimisticLockingFailureException ex = new OptimisticLockingFailureException("Version mismatch");
		ResponseEntity<String> response = exceptionHandler.handleOlf(ex);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(response.getBody()).contains("Optimistic lock error: Version mismatch");
	}

	private static class TestController {

		@SuppressWarnings("unused")
		public void throwDataNotFound() {
			throw new DataNotFoundException("Data not found");
		}

		@SuppressWarnings("unused")
		public void throwConcurrentModified() {
			throw new ConcurrentModifiedException("Conflict detected");
		}

		@SuppressWarnings("unused")
		public void throwOptimisticLock() {
			throw new OptimisticLockingFailureException("Version mismatch");
		}
	}
}
