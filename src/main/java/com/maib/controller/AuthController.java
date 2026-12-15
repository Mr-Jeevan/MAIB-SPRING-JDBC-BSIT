package com.maib.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.maib.dto.LoginRequestDTO;
import com.maib.dto.LoginResponseDTO;
import com.maib.dto.RegisterRequestDTO;
import com.maib.dto.UserResponseDTO;
import com.maib.response.ApiResponse;
import com.maib.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/maib/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<UserResponseDTO>> register(@Valid @RequestBody RegisterRequestDTO request) {

		log.info("REQUEST_RECEIVED | POST /api/maib/auth/register | username={}", request.getUsername());

		UserResponseDTO createdUser = authService.register(request);

		log.info("OUTCOME=SUCCESS | POST /api/maib/auth/register | accountNumber={}", createdUser.getAccountNumber());

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.success("User registered successfully", createdUser));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponseDTO>> login(@Valid @RequestBody LoginRequestDTO request) {

		log.info("REQUEST_RECEIVED | POST /api/maib/auth/login | username={}", request.getUsername());

		LoginResponseDTO loginResponse = authService.login(request);

		log.info("OUTCOME=SUCCESS | POST /api/maib/auth/login | username={}", loginResponse.getUsername());

		return ResponseEntity.ok(ApiResponse.success("Login successful", loginResponse));
	}

	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<Void>> logout(org.springframework.security.core.Authentication authentication) {
		String username = (authentication != null) ? authentication.getName() : "unknown";
		log.info("REQUEST_RECEIVED | POST /api/maib/auth/logout | username={}", username);

		org.springframework.security.core.context.SecurityContextHolder.clearContext();

		log.info("OUTCOME=SUCCESS | POST /api/maib/auth/logout | username={}", username);
		return ResponseEntity.ok(ApiResponse.success("Logged out successfully. Please discard your JWT token.", null));
	}
}