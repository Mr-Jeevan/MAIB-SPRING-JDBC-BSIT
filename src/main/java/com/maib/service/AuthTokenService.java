package com.maib.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.maib.repository.AuthTokenRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthTokenService {

	private final AuthTokenRepository authTokenRepository;

	@Transactional
	public void saveToken(Long userId, String rawToken, String tokenType, Instant expiresAt) {
		String hash = sha256(rawToken);
		try {
			authTokenRepository.insert(userId, hash, tokenType, expiresAt, false);
		} catch (DuplicateKeyException e) {
			log.debug("Token hash already stored for userId={}", userId);
		}
	}

	public boolean isTokenActive(String rawToken) {
		String hash = sha256(rawToken);
		return authTokenRepository.findByTokenHash(hash)
				.map(t -> !t.isRevoked() && t.getExpiresAt().isAfter(Instant.now())).orElse(false);
	}

	@Transactional
	public void revokeToken(String rawToken) {
		authTokenRepository.revokeByTokenHash(sha256(rawToken));
	}

	@Transactional
	public int purgeExpiredTokens() {
		return authTokenRepository.deleteExpiredOrRevoked(Instant.now());
	}

	private String sha256(String value) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 unavailable", e);
		}
	}
}