package com.maib.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.maib.model.Transaction;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TransactionRepository {

	private final JdbcTemplate jdbcTemplate;

	private final RowMapper<Transaction> transactionRowMapper = new BeanPropertyRowMapper<>(Transaction.class);

	private static final String SQL_FIND_BY_ID = """
			SELECT *
			FROM transactions
			WHERE id = ?
			""";

	private static final String SQL_UPDATE_METADATA = """
			UPDATE transactions
			SET remarks = ?,
			    purpose = ?
			WHERE id = ?
			""";

	private static final String SQL_SOFT_DELETE = """
			UPDATE transactions
			SET status = 'DELETED'
			WHERE id = ?
			""";

	public int save(Transaction tx) {
		String sql = """
				INSERT INTO transactions (
				    user_id, beneficiary_user_id, account_number, sender_address,
				    beneficiary_account_number, beneficiary_name, beneficiary_address,
				    transaction_type, amount, balance_after, purpose, remarks,
				    reference_number, channel, description, status
				) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";
		return jdbcTemplate.update(sql, tx.getUserId(), tx.getBeneficiaryUserId(), tx.getAccountNumber(),
				tx.getSenderAddress(), tx.getBeneficiaryAccountNumber(), tx.getBeneficiaryName(),
				tx.getBeneficiaryAddress(), tx.getTransactionType(), tx.getAmount(), tx.getBalanceAfter(),
				tx.getPurpose(), tx.getRemarks(), tx.getReferenceNumber(), tx.getChannel(), tx.getDescription(),
				tx.getStatus());
	}

	public List<Transaction> findByUserId(Integer userId) {
		String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC, transaction_id DESC";
		return jdbcTemplate.query(sql, transactionRowMapper, userId);
	}

	public List<Transaction> findAll() {
		String sql = "SELECT * FROM transactions ORDER BY created_at DESC, transaction_id DESC";
		return jdbcTemplate.query(sql, transactionRowMapper);
	}

	public Optional<Transaction> findById(Integer id) {
		try {
			Transaction tx = jdbcTemplate.queryForObject(SQL_FIND_BY_ID, transactionRowMapper, id);
			return Optional.ofNullable(tx);
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public int updateMetadata(Integer id, String remarks, String purpose) {
		return jdbcTemplate.update(SQL_UPDATE_METADATA, remarks, purpose, id);
	}

	public int softDeleteById(Integer id) {
		return jdbcTemplate.update(SQL_SOFT_DELETE, id);
	}
}