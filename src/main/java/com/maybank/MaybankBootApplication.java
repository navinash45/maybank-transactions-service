package com.maybank;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.JobParametersBuilder;

@SpringBootApplication
@Configuration
@EnableCaching
public class MaybankBootApplication {
	public static void main(String[] args) {
		SpringApplication.run(MaybankBootApplication.class, args);
	}

	@Bean
	@ConditionalOnBean(JobLauncher.class)
	public CommandLineRunner runJob(JobLauncher jobLauncher, Job importJob) {
		return args -> {
			jobLauncher.run(importJob,
					new JobParametersBuilder().addLong("run.id", System.currentTimeMillis()).toJobParameters());
		};
	}
}
