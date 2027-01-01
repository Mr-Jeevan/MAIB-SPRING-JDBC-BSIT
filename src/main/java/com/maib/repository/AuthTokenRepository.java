package com.maib.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.maib.model.AuthToken;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AuthTokenRepository {

	private static final String SQL_INSERT = """
			INSERT INTO auth_tokens (user_id, token_hash, token_type, expires_at, revoked)
			VALUES (?, ?, ?, ?, ?)
			""";

	private static final String SQL_FIND_BY_HASH = """
			SELECT id, user_id, token_hash, token_type, expires_at, revoked, created_at
			FROM auth_tokens
			WHERE token_hash = ?
			""";

	private static final String SQL_REVOKE_BY_HASH = """
			UPDATE auth_tokens
			SET revoked = 1
			WHERE token_hash = ?
			""";

	private static final String SQL_REVOKE_ALL_BY_USER = """
			UPDATE auth_tokens
			SET revoked = 1
			WHERE user_id = ? AND revoked = 0
			""";

	private static final String SQL_DELETE_EXPIRED_OR_REVOKED = """
			DELETE FROM auth_tokens
			WHERE expires_at < ? OR revoked = 1
			""";

	private static final String SQL_DELETE_EXPIRED_OR_REVOKED_BATCH = """
			DELETE FROM auth_tokens
			WHERE expires_at < ? OR revoked = 1
			LIMIT ?
			""";

	private final JdbcTemplate jdbcTemplate;

	private static final RowMapper<AuthToken> ROW_MAPPER = AuthTokenRepository::mapRow;

	public int insert(Integer userId, String tokenHash, String tokenType, Instant expiresAt, boolean revoked) {
		return jdbcTemplate.update(SQL_INSERT, userId, tokenHash, tokenType, Timestamp.from(expiresAt),
				revoked ? 1 : 0);
	}

	public Optional<AuthToken> findByTokenHash(String tokenHash) {
		return jdbcTemplate.query(SQL_FIND_BY_HASH, ROW_MAPPER, tokenHash).stream().findFirst();
	}

	public int revokeByTokenHash(String tokenHash) {
		return jdbcTemplate.update(SQL_REVOKE_BY_HASH, tokenHash);
	}

	public int revokeAllByUserId(Integer userId) {
		return jdbcTemplate.update(SQL_REVOKE_ALL_BY_USER, userId);
	}

	public int deleteExpiredOrRevoked(Instant cutoff) {
		return jdbcTemplate.update(SQL_DELETE_EXPIRED_OR_REVOKED, Timestamp.from(cutoff));
	}

	public int deleteExpiredOrRevokedBatch(Instant cutoff, int limit) {
		return jdbcTemplate.update(SQL_DELETE_EXPIRED_OR_REVOKED_BATCH, Timestamp.from(cutoff), limit);
	}

	private static AuthToken mapRow(ResultSet rs, int rowNum) throws SQLException {
		AuthToken token = new AuthToken();
		token.setId(rs.getLong("id"));
		token.setUserId(rs.getInt("user_id"));
		token.setTokenHash(rs.getString("token_hash"));
		token.setTokenType(rs.getString("token_type"));

		Timestamp expires = rs.getTimestamp("expires_at");
		if (expires != null) {
			token.setExpiresAt(expires.toInstant());
		}

		token.setRevoked(rs.getInt("revoked") == 1);

		Timestamp created = rs.getTimestamp("created_at");
		if (created != null) {
			token.setCreatedAt(created.toInstant());
		}
		return token;
	}
}