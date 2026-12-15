package com.maib.logging;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		long startTime = System.currentTimeMillis();
		String method = request.getMethod();
		String uri = request.getRequestURI();

		log.info("REQUEST_RECEIVED | method={} | uri={}", method, uri);

		try {
			filterChain.doFilter(request, response);
		} finally {
			long durationMs = System.currentTimeMillis() - startTime;
			int status = response.getStatus();
			String outcome = (status >= 200 && status < 400) ? "SUCCESS" : "ERROR";

			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			String user = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
					? auth.getName()
					: "ANONYMOUS";

			log.info("OUTCOME={} | method={} | uri={} | status={} | user={} | durationMs={}", outcome, method, uri,
					status, user, durationMs);
		}
	}
}