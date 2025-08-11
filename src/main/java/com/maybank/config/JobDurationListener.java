package com.maybank.config;

import io.micrometer.core.instrument.Timer;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.MeterRegistry;

@Component
public class JobDurationListener implements JobExecutionListener {

	private long startTime;
	private final Timer jobDurationTimer;

	public JobDurationListener(MeterRegistry meterRegistry) {
		this.jobDurationTimer = createTimerBuilder(meterRegistry).description("Duration of batch job in seconds")
				.tag("job", "importJob").register(meterRegistry);
	}

	@Override
	public void beforeJob(JobExecution jobExecution) {
		startTime = System.currentTimeMillis();
	}

	@Override
	public void afterJob(JobExecution jobExecution) {
		long durationMillis = System.currentTimeMillis() - startTime;
		double durationSeconds = durationMillis / 1000.0;
		jobDurationTimer.record(durationMillis, java.util.concurrent.TimeUnit.MILLISECONDS);
		System.out.println("Job Duration: " + durationSeconds + " seconds");
	}

	protected Timer.Builder createTimerBuilder(MeterRegistry meterRegistry) {
		return Timer.builder("batch_job_duration_seconds");
	}
}
