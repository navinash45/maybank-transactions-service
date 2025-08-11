package com.maybank.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RateLimitingFilterTest {
	private RateLimitingFilter filter;
	private HttpServletRequest request;
	private HttpServletResponse response;
	private FilterChain filterChain;
	private StringWriter responseWriter;

	@BeforeEach
	void setUp() throws IOException {
		filter = new RateLimitingFilter();
		request = mock(HttpServletRequest.class);
		response = mock(HttpServletResponse.class);
		filterChain = mock(FilterChain.class);
		responseWriter = new StringWriter();
		when(request.getRequestURI()).thenReturn("/api/v1/transactions/123/description");
		PrintWriter printWriter = new PrintWriter(responseWriter);
		when(response.getWriter()).thenReturn(printWriter);
	}

	@Test
	void allowsRequestsUnderLimit() throws IOException, ServletException {
		when(request.getRemoteAddr()).thenReturn("192.168.0.1");
		for (int i = 0; i < 5; i++) {
			filter.doFilter(request, response, filterChain);
		}
		verify(filterChain, times(5)).doFilter(request, response);
		verify(response, never()).setStatus(429);
		assertEquals("", responseWriter.toString());
	}

	@Test
	void blocksRequestsOverLimit() throws IOException, ServletException {
		when(request.getRemoteAddr()).thenReturn("10.0.0.1");

		for (int i = 0; i < 5; i++) {
			filter.doFilter(request, response, filterChain);
		}
		filter.doFilter(request, response, filterChain);
		verify(filterChain, times(5)).doFilter(request, response);
		verify(response).setStatus(429);
		response.getWriter().flush();
		String responseBody = responseWriter.toString();
		assertTrue(responseBody.contains("Too many requests"));
	}
}
