package com.maib.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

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

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);

			// validates if the token is not modified
			if (jwtUtil.validateToken(token)) {
				String username = jwtUtil.extractUsername(token);
				String role = jwtUtil.extractRole(token);

				log.info("validated token for the user:{}", username);

				// sets the userdetails to the authentication object of the spring security
				// SecurityContextHolder is a holder of the aunthenticated user
				if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					// SimpleGrantedAuthority represents the permision
					SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username,
							null, Collections.singletonList(authority));
					// WebAuthenticationDetailsSource is used to add clients ipaddress and session
					// id only if availbale.
					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					// here i set the details to this SecurityContextHolder
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}
			} else {
				log.warn("Invalid token{}", request.getRequestURI());
			}
		}

		filterChain.doFilter(request, response);
	}
}