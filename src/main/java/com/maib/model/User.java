package com.maib.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
	private Integer id;
	private String accountNumber;
	private String fullName;
	private String username;
	private String email;
	private String mobile;
	private String password;
	private String role;
	private UserStatus status;
	private BigDecimal balance;
	private Timestamp createdAt;
}