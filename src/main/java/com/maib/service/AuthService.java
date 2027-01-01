package com.maib.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.maib.dto.LoginRequestDTO;
import com.maib.dto.LoginResponseDTO;
import com.maib.dto.RegisterRequestDTO;
import com.maib.dto.UserResponseDTO;
import com.maib.exception.AccountStatusException;
import com.maib.exception.DuplicateResourceException;
import com.maib.exception.InvalidCredentialsException;
import com.maib.model.User;
import com.maib.model.UserStatus;
import com.maib.repository.UserRepository;
import com.maib.security.AesEncryptionUtil;
import com.maib.security.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

	private final JwtUtil jwtUtil;
	private final UserRepository userRepository;
	private final AesEncryptionUtil aesEncryptionUtil;
	private final AuthTokenService authTokenService;
	private static final SecureRandom RANDOM = new SecureRandom();

	@Transactional
	public UserResponseDTO register(RegisterRequestDTO request) {
		// 1 Validate uniqueness (never log passwords!)
		if (userRepository.findByUsername(request.getUsername()).isPresent()) {
			throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
		}
		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
		}
		if (userRepository.findByMobile(request.getMobile()).isPresent()) {
			throw new DuplicateResourceException("Mobile number '" + request.getMobile() + "' is already registered");
		}

		// 2 Generate unique 14-char Account Number (e.g., MAIB1049283746)
		String accountNumber = generateUniqueAccountNumber();

		// 3 Encrypt password using AES-256 (Trainer Requirement)
		String encryptedPassword = aesEncryptionUtil.encrypt(request.getPassword());

		// 4 Build User entity with default USER role & 0.00 balance
		User newUser = User.builder().accountNumber(accountNumber).fullName(request.getFullName())
				.username(request.getUsername()).email(request.getEmail()).mobile(request.getMobile())
				.password(encryptedPassword).role("USER").balance(BigDecimal.ZERO).build();

		// 5. Persist to MySQL
		userRepository.save(newUser);

		// 6 Fetch saved user so DB-generated id & createdAt are populated
		User savedUser = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new RuntimeException("Failed to retrieve newly registered user"));

		log.info("User registered successfully | username={} | accountNumber={}", savedUser.getUsername(),
				savedUser.getAccountNumber());

		// 7 Map Model -> UserResponseDTO (hides encrypted password)
		return mapToUserResponseDTO(savedUser);
	}

	@Transactional
	public LoginResponseDTO login(LoginRequestDTO request) {
		User user = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

		// checks if the account is active if not returns exception
		if (user.getStatus() != null && user.getStatus() != UserStatus.ACTIVE) {
			throw new AccountStatusException("Account is " + user.getStatus() + ". Please contact support.");
		}

		String decryptedPassword = aesEncryptionUtil.decrypt(user.getPassword());

		if (!decryptedPassword.equals(request.getPassword())) {
			throw new InvalidCredentialsException("Invalid username or password");
		}

		String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
		Instant expiresAt = jwtUtil.getExpirationInstant(token);
		authTokenService.saveToken(user.getId(), token, "ACCESS", expiresAt);

		log.info("User authenticated and generated token | username={} | role={}", user.getUsername(), user.getRole());

		// 5. Return JWT + safe user metadata
		return LoginResponseDTO.builder().token(token).tokenType("Bearer").username(user.getUsername())
				.accountNumber(user.getAccountNumber()).role(user.getRole()).build();
	}

	private String generateUniqueAccountNumber() {
		String accountNumber;
		do {
			long number = 1_000_000_000L + (long) (RANDOM.nextDouble() * 9_000_000_000L);
			accountNumber = "MAIB" + number;
		} while (userRepository.findByAccountNumber(accountNumber).isPresent());
		return accountNumber;
	}

	private UserResponseDTO mapToUserResponseDTO(User user) {
		return UserResponseDTO.builder().id(user.getId()).accountNumber(user.getAccountNumber())
				.fullName(user.getFullName()).username(user.getUsername()).email(user.getEmail())
				.mobile(user.getMobile()).role(user.getRole()).balance(user.getBalance()).createdAt(user.getCreatedAt())
				.build();
	}
}