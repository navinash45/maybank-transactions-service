package com.maybank.config;

import jakarta.persistence.EntityManagerFactory;

import org.springframework.batch.core.ItemWriteListener;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.maybank.entity.TransactionDetails;
import com.maybank.repository.TransactionRepository;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

	private final EntityManagerFactory emf;

	public BatchConfig(EntityManagerFactory emf) {
		this.emf = emf;
	}

	@Autowired
	private TransactionRepository transactionRepository;

	@Autowired
	private CustomerTransactionManagementMetrics batchMetrics;

	@Autowired
	private JobDurationListener jobDurationListener;

	@Bean
	public FlatFileItemReader<TransactionDetails> reader() {
		FlatFileItemReader<TransactionDetails> reader = new FlatFileItemReader<>();
		reader.setResource(new ClassPathResource("data/dataSource.txt"));
		reader.setLinesToSkip(1);
		reader.setLineMapper(lineMapper());
		return reader;
	}

	@Bean
	public LineMapper<TransactionDetails> lineMapper() {
		DefaultLineMapper<TransactionDetails> lm = new DefaultLineMapper<>();
		DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer("|");
		tokenizer.setNames("accountNumber", "trxAmount", "description", "trxDate", "trxTime", "customerId");
		lm.setFieldSetMapper(new CustomerFieldSetMapper());
		lm.setLineTokenizer(tokenizer);
		return lm;
	}

	@Bean
	public JpaItemWriter<TransactionDetails> writer() {
		JpaItemWriter<TransactionDetails> writer = new JpaItemWriter<>();
		writer.setEntityManagerFactory(emf);
		return writer;
	}

	@Bean
	public TaskExecutor taskExecutor() {
		ThreadPoolTaskExecutor tx = new ThreadPoolTaskExecutor();
		tx.setCorePoolSize(8);
		tx.setMaxPoolSize(16);
		tx.setQueueCapacity(100);
		tx.initialize();
		return tx;
	}

	@Bean
	public Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("step1", jobRepository)
				.<TransactionDetails, TransactionDetails>chunk(1000, transactionManager).reader(reader())
				.processor(duplicateFilteringProcessor(transactionRepository, batchMetrics)).writer(writer())
				.listener(new ItemWriteListener<TransactionDetails>() {
					@Override
					public void beforeWrite(Chunk<? extends TransactionDetails> items) {
					}

					@Override
					public void afterWrite(Chunk<? extends TransactionDetails> items) {
						batchMetrics.incrementProcessed(items.size());
					}

					@Override
					public void onWriteError(Exception exception, Chunk<? extends TransactionDetails> items) {
					}
				}).faultTolerant().skip(DataIntegrityViolationException.class)
				.skip(org.hibernate.exception.ConstraintViolationException.class)
				// .skip(org.h2.jdbc.JdbcSQLIntegrityConstraintViolationException.class)
				.skip(org.springframework.dao.DuplicateKeyException.class).skipLimit(Integer.MAX_VALUE)
				.listener(new SkipListener<TransactionDetails, TransactionDetails>() {
					@Override
					public void onSkipInRead(Throwable t) {
					}

					@Override
					public void onSkipInWrite(TransactionDetails item, Throwable t) {
						batchMetrics.incrementDuplicatesSkipped();
						System.out.println("Skipping item due to exception: " + t.getClass().getName());
					}

					@Override
					public void onSkipInProcess(TransactionDetails item, Throwable t) {
					}
				}).taskExecutor(taskExecutor()).build();
	}

	@Bean
	public Job importJob(JobRepository jobRepository, Step step1) {
		return new JobBuilder("importJob", jobRepository).listener(jobDurationListener)
				.incrementer(new RunIdIncrementer()).start(step1).build();
	}

	// Duplicate filtering processor
	@Bean
	public ItemProcessor<TransactionDetails, TransactionDetails> duplicateFilteringProcessor(TransactionRepository repo,
			CustomerTransactionManagementMetrics metrics) {
		return item -> {
			boolean exists = repo.existsByAccountNumberAndCustomerIdAndTrxDateTimeAndTrxAmountAndDescription(
					item.getAccountNumber(), item.getCustomerId(), item.getTrxDateTime(), item.getTrxAmount(),
					item.getDescription());
			if (exists) {
				metrics.incrementDuplicatesSkipped();
				return null;
			}
			return item;
		};
	}
}
