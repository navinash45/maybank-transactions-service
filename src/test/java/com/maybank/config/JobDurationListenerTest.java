package com.maybank.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.batch.core.JobExecution;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class JobDurationListenerTest {

	private MeterRegistry meterRegistry;
	private Timer timer;
	private Timer.Builder timerBuilder;
	private JobDurationListener listener;

	@BeforeEach
	void setup() {
		meterRegistry = mock(MeterRegistry.class);
		timer = mock(Timer.class);
		timerBuilder = mock(Timer.Builder.class);
		when(timerBuilder.description(anyString())).thenReturn(timerBuilder);
		when(timerBuilder.tag(anyString(), anyString())).thenReturn(timerBuilder);
		when(timerBuilder.register(meterRegistry)).thenReturn(timer);
		listener = new JobDurationListener(meterRegistry) {
			@Override
			protected Timer.Builder createTimerBuilder(MeterRegistry registry) {
				return timerBuilder;
			}
		};
	}

	@Test
	void testJobDurationRecorded() throws InterruptedException {
		JobExecution jobExecution = new JobExecution(1L);
		listener.beforeJob(jobExecution);
		Thread.sleep(50);
		listener.afterJob(jobExecution);
		ArgumentCaptor<Long> durationCaptor = ArgumentCaptor.forClass(Long.class);
		ArgumentCaptor<TimeUnit> timeUnitCaptor = ArgumentCaptor.forClass(TimeUnit.class);
		verify(timer).record(durationCaptor.capture(), timeUnitCaptor.capture());
		long recordedDuration = durationCaptor.getValue();
		TimeUnit timeUnit = timeUnitCaptor.getValue();
		assertTrue(recordedDuration > 0, "Duration should be positive");
		assertTrue(timeUnit == TimeUnit.MILLISECONDS, "TimeUnit should be MILLISECONDS");
	}
}
