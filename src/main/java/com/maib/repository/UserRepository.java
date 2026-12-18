package com.maib.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.maib.model.User;
import com.maib.model.UserStatus;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserRepository {

	private static final String SQL_INSERT_USER = """
			INSERT INTO users ( account_number, full_name, username,email,mobile,password,role, status,balance	) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
			""";

	private static final String SQL_SELECT_BY_USERNAME = """
			SELECT * FROM users WHERE username = ?
			""";

	private static final String SQL_SELECT_BY_EMAIL = """
			SELECT * FROM users WHERE email = ?
			""";

	private static final String SQL_SELECT_BY_MOBILE = """
			SELECT * FROM users WHERE mobile = ?
			""";

	private static final String SQL_SELECT_BY_ACCOUNT_NUMBER = """
			SELECT * FROM users WHERE account_number = ?
			""";

	private static final String SQL_SELECT_ALL = """
			SELECT * FROM users ORDER BY created_at DESC
			""";

	private static final String SQL_UPDATE_BALANCE = """
			UPDATE users SET balance = ? WHERE id = ?
			""";

	private static final String SQL_UPDATE_PROFILE = """
			UPDATE users SET full_name = ?, email = ?, mobile = ? WHERE id = ?
			""";

	private static final String SQL_UPDATE_PASSWORD = """
			UPDATE users
			SET password = ?
			WHERE id = ?
			""";

	private static final String SQL_UPDATE_STATUS = """
			UPDATE users
			SET status = ?
			WHERE id = ?
			""";

	private static final String SQL_EXISTS_BY_EMAIL_AND_ID_NOT = """
			SELECT COUNT(*)
			FROM users
			WHERE email = ?
			  AND id <> ?
			""";

	private static final String SQL_EXISTS_BY_MOBILE_AND_ID_NOT = """
			SELECT COUNT(*)
			FROM users
			WHERE mobile = ?
			  AND id <> ?
			""";

	private final JdbcTemplate jdbcTemplate;

	private final RowMapper<User> userRowMapper = new BeanPropertyRowMapper<>(User.class);

	public int save(User user) {
		String statusValue = (user.getStatus() != null) ? user.getStatus().name() : UserStatus.ACTIVE.name();

		return jdbcTemplate.update(SQL_INSERT_USER, user.getAccountNumber(), user.getFullName(), user.getUsername(),
				user.getEmail(), user.getMobile(), user.getPassword(), user.getRole(), statusValue, user.getBalance());
	}

	public Optional<User> findByUsername(String username) {
		try {
			User user = jdbcTemplate.queryForObject(SQL_SELECT_BY_USERNAME, userRowMapper, username);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByEmail(String email) {
		try {
			User user = jdbcTemplate.queryForObject(SQL_SELECT_BY_EMAIL, userRowMapper, email);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByMobile(String mobile) {
		try {
			User user = jdbcTemplate.queryForObject(SQL_SELECT_BY_MOBILE, userRowMapper, mobile);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByAccountNumber(String accountNumber) {
		try {
			User user = jdbcTemplate.queryForObject(SQL_SELECT_BY_ACCOUNT_NUMBER, userRowMapper, accountNumber);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public List<User> findAll() {
		return jdbcTemplate.query(SQL_SELECT_ALL, userRowMapper);
	}

	public int updateBalance(Integer userId, BigDecimal newBalance) {
		return jdbcTemplate.update(SQL_UPDATE_BALANCE, newBalance, userId);
	}

	public int updateProfile(Integer userId, String fullName, String email, String mobile) {
		return jdbcTemplate.update(SQL_UPDATE_PROFILE, fullName, email, mobile, userId);
	}

	public int updatePassword(Integer userId, String encryptedPassword) {
		return jdbcTemplate.update(SQL_UPDATE_PASSWORD, encryptedPassword, userId);
	}

	public int updateStatus(Integer userId, UserStatus status) {
		return jdbcTemplate.update(SQL_UPDATE_STATUS, status.name(), userId);
	}

	public boolean existsByEmailAndIdNot(String email, Integer userId) {
		Integer count = jdbcTemplate.queryForObject(SQL_EXISTS_BY_EMAIL_AND_ID_NOT, Integer.class, email, userId);
		return count != null && count > 0;
	}

	public boolean existsByMobileAndIdNot(String mobile, Integer userId) {
		Integer count = jdbcTemplate.queryForObject(SQL_EXISTS_BY_MOBILE_AND_ID_NOT, Integer.class, mobile, userId);
		return count != null && count > 0;
	}
}