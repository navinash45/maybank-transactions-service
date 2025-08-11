package com.maybank.exception;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ConcurrentModifiedExceptionTest {

	@Test
	void testExceptionMessage() {
		String errorMsg = "Data was concurrently modified";
		ConcurrentModifiedException exception = new ConcurrentModifiedException(errorMsg);

		assertThat(exception).isInstanceOf(RuntimeException.class);
		assertThat(exception.getMessage()).isEqualTo(errorMsg);
	}
}
