package com.maib.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.maib.dto.ChangePasswordRequestDTO;
import com.maib.dto.UpdateUserRequestDTO;
import com.maib.dto.UserResponseDTO;
import com.maib.response.ApiResponse;
import com.maib.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/maib/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDTO>> getMyProfile(Authentication authentication) {
		UserResponseDTO profile = userService.getUserProfile(authentication.getName());
		return ResponseEntity.ok(ApiResponse.success("User profile fetched successfully", profile));
	}

	@PutMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDTO>> updateProfile(Authentication authentication,
			@Valid @RequestBody UpdateUserRequestDTO request) {
		UserResponseDTO updated = userService.updateProfile(authentication.getName(), request);
		return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
	}

	@PutMapping("/me/password")
	public ResponseEntity<ApiResponse<Void>> changePassword(Authentication authentication,
			@Valid @RequestBody ChangePasswordRequestDTO request) {
		userService.changePassword(authentication.getName(), request);
		return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
	}

	@DeleteMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDTO>> deactivateAccount(Authentication authentication) {
		UserResponseDTO deactivated = userService.deactivateAccount(authentication.getName());
		return ResponseEntity.ok(ApiResponse.success("Account deactivated successfully", deactivated));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
		List<UserResponseDTO> users = userService.getAllUsers();
		return ResponseEntity.ok(ApiResponse.success("All users fetched successfully", users));
	}
}