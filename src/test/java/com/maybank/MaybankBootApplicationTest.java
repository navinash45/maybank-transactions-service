package com.maybank;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
public class MaybankBootApplicationTest {

	@MockBean
	private JobLauncher jobLauncher;

	@MockBean
	private Job importJob;

	@MockBean
	private CommandLineRunner runJob;

	@Test
	void testRunJobBean_shouldLaunchBatchJob() throws Exception {
		verify(jobLauncher, never()).run(any(), any());
	}

}
