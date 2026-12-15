package com.maib.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.maib.model.User;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserRepository {

	private final JdbcTemplate jdbcTemplate;

	private final RowMapper<User> userRowMapper = new BeanPropertyRowMapper<>(User.class);

	public int save(User user) {
		String sql = """
				INSERT INTO users (account_number, full_name, username, email, mobile, password, role, balance)
				VALUES (?, ?, ?, ?, ?, ?, ?, ?)
				""";

		return jdbcTemplate.update(sql, user.getAccountNumber(), user.getFullName(), user.getUsername(),
				user.getEmail(), user.getMobile(), user.getPassword(), user.getRole(), user.getBalance());
	}

	public Optional<User> findByUsername(String username) {
		String sql = "SELECT * FROM users WHERE username = ?";

		try {
			User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByEmail(String email) {
		String sql = "SELECT * FROM users WHERE email = ?";

		try {
			User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByMobile(String mobile) {
		String sql = "SELECT * FROM users WHERE mobile = ?";

		try {
			User user = jdbcTemplate.queryForObject(sql, userRowMapper, mobile);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Optional<User> findByAccountNumber(String accountNumber) {
		String sql = "SELECT * FROM users WHERE account_number = ?";
		try {
			User user = jdbcTemplate.queryForObject(sql, userRowMapper, accountNumber);
			return Optional.ofNullable(user);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public List<User> findAll() {
		String sql = "SELECT * FROM users ORDER BY created_at DESC";
		return jdbcTemplate.query(sql, userRowMapper);
	}

	public int updateBalance(Integer userId, java.math.BigDecimal newBalance) {
		String sql = "UPDATE users SET balance = ? WHERE id = ?";
		return jdbcTemplate.update(sql, newBalance, userId);
	}

}