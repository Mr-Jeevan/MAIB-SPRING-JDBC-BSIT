package com.maib.model;

import java.time.Instant;

import lombok.Data;

@Data
public class AuthToken {
	private Long id;
	private Integer userId;
	private String tokenHash;
	private String tokenType;
	private Instant expiresAt;
	private boolean revoked;
	private Instant createdAt;
}