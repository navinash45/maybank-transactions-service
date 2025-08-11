package com.maybank.config;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Component
public class CustomerTransactionManagementMetrics {
	private final Counter transactionsImportedCount;
	private final Counter transactionsDuplicatesSkipped;

	public CustomerTransactionManagementMetrics(MeterRegistry registry) {
		this.transactionsImportedCount = Counter.builder(
				"transactions_imported_count")
				.description("Number of transactions imported per batch run").register(registry);

		this.transactionsDuplicatesSkipped = Counter.builder("transactions_duplicates_skipped")
				.description("Number of duplicates filtered at processor").register(registry);
	}

	public void incrementProcessed(int count) {
		transactionsImportedCount.increment(count);
	}

	public void incrementDuplicatesSkipped() {
		transactionsDuplicatesSkipped.increment();
	}
}
