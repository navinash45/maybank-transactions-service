package com.maybank.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

public class CustomerTransactionManagementMetricsTest {

	private MeterRegistry meterRegistry;
	private Counter importedCounter;
	private Counter duplicatesSkippedCounter;
	private CustomerTransactionManagementMetrics metrics;

	@BeforeEach
	void setup() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		meterRegistry = mock(MeterRegistry.class);
		importedCounter = mock(Counter.class);
		duplicatesSkippedCounter = mock(Counter.class);
		Counter.Builder importedBuilder = mock(Counter.Builder.class);
		when(importedBuilder.description(anyString())).thenReturn(importedBuilder);
		when(importedBuilder.register(meterRegistry)).thenReturn(importedCounter);
		Counter.Builder duplicatesBuilder = mock(Counter.Builder.class);
		when(duplicatesBuilder.description(anyString())).thenReturn(duplicatesBuilder);
		when(duplicatesBuilder.register(meterRegistry)).thenReturn(duplicatesSkippedCounter);
		when(meterRegistry.counter("transactions_imported_count")).thenReturn(importedCounter);
		when(meterRegistry.counter("transactions_duplicates_skipped")).thenReturn(duplicatesSkippedCounter);
		metrics = new CustomerTransactionManagementMetrics(meterRegistry);
		Field imported = CustomerTransactionManagementMetrics.class.getDeclaredField("transactionsImportedCount");
		imported.setAccessible(true);
		imported.set(metrics, importedCounter);

		Field duplicates = CustomerTransactionManagementMetrics.class.getDeclaredField("transactionsDuplicatesSkipped");
		duplicates.setAccessible(true);
		duplicates.set(metrics, duplicatesSkippedCounter);
	}

	@Test
	void testIncrementProcessed() {
		metrics.incrementProcessed(3);
		verify(importedCounter).increment(3);
	}

	@Test
	void testIncrementDuplicatesSkipped() {
		metrics.incrementDuplicatesSkipped();
		verify(duplicatesSkippedCounter).increment();
	}

}
