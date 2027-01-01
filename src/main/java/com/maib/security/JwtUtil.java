package com.maib.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JwtUtil {

	@Value("${maib.security.jwt-secret}")
	private String jwtSecret;

	@Value("${maib.security.jwt-expiration-ms}")
	private long jwtExpirationMs;
	// this is created with hs256 where the byte format of the secret key is used
	private SecretKey signingKey;

	@PostConstruct
	public void init() {
		byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("JWT secret must be at least 32 bytes for HS256");
		}
		this.signingKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(String username, String role) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + jwtExpirationMs); // learn this

		return Jwts.builder().subject(username).claim("role", role).issuedAt(now).expiration(expiryDate)
				.signWith(signingKey).compact();
	}

	public String extractUsername(String token) {
		return parseClaims(token).getSubject();
	}

	public String extractRole(String token) {
		return parseClaims(token).get("role", String.class);
	}

	public Date extractExpiration(String token) {
		return parseClaims(token).getExpiration();
	}

	public Instant getExpirationInstant(String token) {
		Date expiration = extractExpiration(token);
		return expiration != null ? expiration.toInstant() : Instant.now().plusMillis(jwtExpirationMs);
	}

	public boolean validateToken(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	private Claims parseClaims(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
	}
}