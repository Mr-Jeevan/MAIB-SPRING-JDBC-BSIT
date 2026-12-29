package com.maib.service;

import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.maib.dto.DepositWithdrawRequestDTO;
import com.maib.dto.TransferRequestDTO;
import com.maib.dto.UpdateTransactionRequestDTO;
import com.maib.exception.InsufficientBalanceException;
import com.maib.exception.ResourceNotFoundException;
import com.maib.model.Transaction;
import com.maib.model.User;
import com.maib.repository.TransactionRepository;
import com.maib.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

	private final UserRepository userRepository;
	private final TransactionRepository transactionRepository;

	@Transactional
	public Transaction deposit(String username, DepositWithdrawRequestDTO request) {
		User user = getAuthenticatedUser(username);

		BigDecimal newBalance = user.getBalance().add(request.getAmount());

		userRepository.updateBalance(user.getId(), newBalance);

		String refNumber = generateReferenceNumber("DEP");

		String channel = (request.getChannel() != null && !request.getChannel().isBlank()) ? request.getChannel()
				: "ONLINE";

		Transaction tx = Transaction.builder().userId(user.getId()).accountNumber(user.getAccountNumber())
				.transactionType("DEPOSIT").amount(request.getAmount()).balanceAfter(newBalance)
				.remarks(request.getRemarks()).referenceNumber(refNumber).channel(channel)
				.description("Deposit of " + request.getAmount()).status("success").build();

		transactionRepository.save(tx);
		log.info("Deposit completed | amount={} ", request.getAmount());
		return tx;

	}

	@Transactional
	public Transaction withdraw(String username, DepositWithdrawRequestDTO request) {
		User user = getAuthenticatedUser(username);

		if (user.getBalance().compareTo(request.getAmount()) < 0) {
			throw new InsufficientBalanceException(
					"Insufficient balance. Available: " + user.getBalance() + ", Requested: " + request.getAmount());
		}

		BigDecimal newBalance = user.getBalance().subtract(request.getAmount());
		userRepository.updateBalance(user.getId(), newBalance);

		String refNumber = generateReferenceNumber("WDR");
		String channel = (request.getChannel() != null && !request.getChannel().isBlank()) ? request.getChannel()
				: "ONLINE";

		Transaction tx = Transaction.builder().userId(user.getId()).accountNumber(user.getAccountNumber())
				.transactionType("WITHDRAW").amount(request.getAmount()).balanceAfter(newBalance)
				.remarks(request.getRemarks()).referenceNumber(refNumber).channel(channel)
				.description("Withdrawal of " + request.getAmount()).status("SUCCESS").build();

		transactionRepository.save(tx);
		log.info("Withdrawal completed | account={} | amount={} | ref={}", user.getAccountNumber(), request.getAmount(),
				refNumber);
		return tx;
	}

	@Transactional
	public Transaction transfer(String username, TransferRequestDTO request) {
		User sender = getAuthenticatedUser(username);

		// block self transfer
		if (sender.getAccountNumber().equalsIgnoreCase(request.getBeneficiaryAccountNumber().trim())) {
			throw new IllegalArgumentException("Cannot transfer money to your own account");
		}

		// find and autofill ben details
		User beneficiary = userRepository.findByAccountNumber(request.getBeneficiaryAccountNumber().trim())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Beneficiary account not found: " + request.getBeneficiaryAccountNumber()));

		// user balance check
		if (sender.getBalance().compareTo(request.getAmount()) < 0) {
			throw new InsufficientBalanceException(
					"Insufficient balance for transfer. Available: " + sender.getBalance());
		}

		BigDecimal senderNewBalance = sender.getBalance().subtract(request.getAmount());
		BigDecimal beneficiaryNewBalance = beneficiary.getBalance().add(request.getAmount());

		// this update is atomic cos of @transactional
		userRepository.updateBalance(sender.getId(), senderNewBalance);
		userRepository.updateBalance(beneficiary.getId(), beneficiaryNewBalance);

		String baseRef = generateReferenceNumber("TRF");
		String channel = (request.getChannel() != null && !request.getChannel().isBlank()) ? request.getChannel()
				: "ONLINE";

		// 1. Sender Debit Record
		Transaction debitTx = Transaction.builder().userId(sender.getId()).beneficiaryUserId(beneficiary.getId())
				.accountNumber(sender.getAccountNumber()).senderAddress(request.getSenderAddress())
				.beneficiaryAccountNumber(beneficiary.getAccountNumber()).beneficiaryName(beneficiary.getFullName())

				.beneficiaryAddress(request.getBeneficiaryAddress()).transactionType("TRANSFER_DEBIT")
				.amount(request.getAmount()).balanceAfter(senderNewBalance).purpose(request.getPurpose())
				.remarks(request.getRemarks()).referenceNumber(baseRef + "-DR").channel(channel)
				.description(
						"Transferred to " + beneficiary.getFullName() + " (" + beneficiary.getAccountNumber() + ")")
				.status("SUCCESS").build();

		// 2. Beneficiary Credit Record
		Transaction creditTx = Transaction.builder().userId(beneficiary.getId()).beneficiaryUserId(sender.getId())
				.accountNumber(beneficiary.getAccountNumber()).senderAddress(request.getSenderAddress())
				.beneficiaryAccountNumber(sender.getAccountNumber()).beneficiaryName(sender.getFullName())
				.beneficiaryAddress(request.getBeneficiaryAddress()).transactionType("TRANSFER_CREDIT")
				.amount(request.getAmount()).balanceAfter(beneficiaryNewBalance).purpose(request.getPurpose())
				.remarks(request.getRemarks()).referenceNumber(baseRef + "-CR").channel(channel)
				.description("Received from " + sender.getFullName() + " (" + sender.getAccountNumber() + ")")
				.status("SUCCESS").build();

		transactionRepository.save(debitTx);
		transactionRepository.save(creditTx);

		log.info("Transfer completed | from={} | to={} | amount={} | ref={}", sender.getAccountNumber(),
				beneficiary.getAccountNumber(), request.getAmount(), baseRef);

		return debitTx;
	}

	@Transactional
	public Transaction updateTransaction(Integer txId, UpdateTransactionRequestDTO request,
			Authentication authentication) throws AccessDeniedException {
		Transaction tx = transactionRepository.findById(txId)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

		User currentUser = getCurrentUser(authentication);
		validateOwnershipOrAdmin(tx, currentUser, authentication);

		if ("DELETED".equalsIgnoreCase(tx.getStatus())) {
			throw new IllegalStateException("Cannot update a deleted transaction");
		}

		String newRemarks = (request.getRemarks() != null) ? request.getRemarks() : tx.getRemarks();
		String newPurpose = (request.getPurpose() != null) ? request.getPurpose() : tx.getPurpose();

		transactionRepository.updateMetadata(txId, newRemarks, newPurpose);
		return transactionRepository.findById(txId)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
	}

	@Transactional
	public void deleteTransaction(Integer txId, Authentication authentication) throws AccessDeniedException {
		Transaction tx = transactionRepository.findById(txId)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

		User currentUser = getCurrentUser(authentication);
		validateOwnershipOrAdmin(tx, currentUser, authentication);

		if ("DELETED".equalsIgnoreCase(tx.getStatus())) {
			throw new IllegalStateException("Transaction is already deleted");
		}

		transactionRepository.softDeleteById(txId);
	}

	private User getCurrentUser(Authentication authentication) {
		String username = authentication.getName();
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private void validateOwnershipOrAdmin(Transaction tx, User currentUser, Authentication authentication)
			throws AccessDeniedException {
		boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

		boolean isOwner = currentUser.getId().equals(tx.getUserId());

		if (!isAdmin && !isOwner) {
			throw new AccessDeniedException("You do not have permission to modify this transaction");
		}
	}

	public List<Transaction> getHistory(String username) {
		User user = getAuthenticatedUser(username);
		return transactionRepository.findByUserId(user.getId());
	}

	public List<Transaction> getAllTransactions() {
		return transactionRepository.findAll();
	}

	private User getAuthenticatedUser(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
	}

	private String generateReferenceNumber(String prefix) {
		String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
		return prefix + "-" + datePart + "-" + randomPart;
	}
}