
package com.maib.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.maib.model.User;
import com.maib.model.UserStatus;
import com.maib.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final UserRepository userRepo;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {

			String token = authHeader.substring(7);

			try {

				if (jwtUtil.validateToken(token)) {

					String username = jwtUtil.extractUsername(token);
					String role = jwtUtil.extractRole(token);

					if (username == null || role == null) {
						throw new IllegalArgumentException("Invalid JWT");
					}

					User user = userRepo.findByUsername(username)
							.orElseThrow(() -> new IllegalArgumentException("User not found"));

					if (user.getStatus() != UserStatus.ACTIVE) {
						throw new IllegalStateException("Account is not active");
					}

					if (SecurityContextHolder.getContext().getAuthentication() == null) {
						SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

						// Create the Authentication object
						UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
								username, null, Collections.singletonList(authority));

						// Add request details to the Authentication object
						authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

						// Store authentication in SecurityContextHolder
						SecurityContextHolder.getContext().setAuthentication(authToken);

						log.info("JWT authentication successful | username={}", username);
					}

				} else {
					log.warn("Invalid JWT | uri={}", request.getRequestURI());
				}

			} catch (Exception e) {

				// Clear authentication if token validation fails
				SecurityContextHolder.clearContext();

				log.warn("JWT authentication failed | uri={} | reason={}", request.getRequestURI(), e.getMessage());
			}
		}

		// Continue to the next filter
		filterChain.doFilter(request, response);
	}
}
