package com.maib.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.maib.dto.ChangePasswordRequestDTO;
import com.maib.dto.UpdateUserRequestDTO;
import com.maib.dto.UserResponseDTO;
import com.maib.exception.AccountStatusException;
import com.maib.exception.DuplicateResourceException;
import com.maib.exception.InvalidCredentialsException;
import com.maib.exception.ResourceNotFoundException;
import com.maib.model.User;
import com.maib.model.UserStatus;
import com.maib.repository.UserRepository;
import com.maib.security.AesEncryptionUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final AesEncryptionUtil aesEncryptionUtil;

	public UserResponseDTO getUserProfile(String username) {
		User user = findActiveOrExistingUser(username);
		return mapToUserResponseDTO(user);
	}

	@Transactional
	public UserResponseDTO updateProfile(String username, UpdateUserRequestDTO request) {
		User user = findActiveUser(username);

		if (userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())) {
			throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already in use");
		}
		if (userRepository.existsByMobileAndIdNot(request.getMobile(), user.getId())) {
			throw new DuplicateResourceException("Mobile number '" + request.getMobile() + "' is already in use");
		}

		userRepository.updateProfile(user.getId(), request.getFullName(), request.getEmail(), request.getMobile());

		User updatedUser = userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

		log.info("Profile updated | username={}", username);
		return mapToUserResponseDTO(updatedUser);
	}

	@Transactional
	public void changePassword(String username, ChangePasswordRequestDTO request) {
		User user = findActiveUser(username);

		// 1. Decrypt current stored password with AES-256 and verify oldPassword
		String currentDecryptedPassword = aesEncryptionUtil.decrypt(user.getPassword());
		if (!currentDecryptedPassword.equals(request.getOldPassword())) {
			throw new InvalidCredentialsException("Old password is incorrect");
		}

		// 2. Prevent reusing the exact same password
		if (request.getOldPassword().equals(request.getNewPassword())) {
			throw new IllegalArgumentException("New password must be different from old password");
		}

		// 3. Encrypt new password using AES-256 and update DB
		String newEncryptedPassword = aesEncryptionUtil.encrypt(request.getNewPassword());
		userRepository.updatePassword(user.getId(), newEncryptedPassword);

		log.info("Password changed successfully | username={}", username);
	}

	@Transactional
	public UserResponseDTO deactivateAccount(String username) {
		User user = findActiveOrExistingUser(username);

		if (user.getStatus() == UserStatus.INACTIVE) {
			throw new AccountStatusException("Account is already INACTIVE");
		}

		userRepository.updateStatus(user.getId(), UserStatus.INACTIVE.name());

		User deactivatedUser = userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

		log.info("Account soft-deleted (set to INACTIVE) | username={}", username);
		return mapToUserResponseDTO(deactivatedUser);
	}

	public List<UserResponseDTO> getAllUsers() {
		return userRepository.findAll().stream().map(this::mapToUserResponseDTO).toList();
	}

	private User findActiveOrExistingUser(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
	}

	private User findActiveUser(String username) {
		User user = findActiveOrExistingUser(username);
		if (user.getStatus() != UserStatus.ACTIVE) {
			throw new AccountStatusException("Account is " + user.getStatus() + ". Action not permitted.");
		}
		return user;
	}

	private UserResponseDTO mapToUserResponseDTO(User user) {
		return UserResponseDTO.builder().id(user.getId()).accountNumber(user.getAccountNumber())
				.fullName(user.getFullName()).username(user.getUsername()).email(user.getEmail())
				.mobile(user.getMobile()).role(user.getRole()).status(user.getStatus()).balance(user.getBalance())
				.createdAt(user.getCreatedAt()).build();
	}
}