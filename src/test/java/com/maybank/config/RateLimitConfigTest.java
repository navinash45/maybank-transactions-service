package com.maybank.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class RateLimitConfigTest {
	@Test
	void testRateLimitingFilterRegistration() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				RateLimitConfig.class)) {
			FilterRegistrationBean<?> registrationBean = context.getBean("rateLimitingFilterConfig",
					FilterRegistrationBean.class);
			assertThat(registrationBean).isNotNull();
			assertThat(registrationBean.getFilter()).isInstanceOf(RateLimitingFilter.class);
			assertThat(registrationBean.getUrlPatterns()).isNotNull();
			assertThat(registrationBean.getUrlPatterns()).containsExactly("/api/v1/transactions/*");
		}
	}
}
