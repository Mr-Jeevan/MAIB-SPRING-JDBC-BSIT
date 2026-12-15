package com.maib.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

import com.maib.model.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
	private Integer id;
	private String accountNumber;
	private String fullName;
	private String username;
	private String email;
	private String mobile;
	private String role;
	private UserStatus status;
	private BigDecimal balance;
	private Timestamp createdAt;
}