package com.maib.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.maib.dto.DepositWithdrawRequestDTO;
import com.maib.dto.TransferRequestDTO;
import com.maib.model.Transaction;
import com.maib.response.ApiResponse;
import com.maib.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/maib/transactions")
@RequiredArgsConstructor
public class TransactionController {

	private final TransactionService transactionService;

	@PostMapping("/deposit")
	public ResponseEntity<ApiResponse<Transaction>> deposit(Authentication authentication,
			@Valid @RequestBody DepositWithdrawRequestDTO request) {
		Transaction tx = transactionService.deposit(authentication.getName(), request);
		return ResponseEntity.ok(ApiResponse.success("Deposit successful", tx));
	}

	@PostMapping("/withdraw")
	public ResponseEntity<ApiResponse<Transaction>> withdraw(Authentication authentication,
			@Valid @RequestBody DepositWithdrawRequestDTO request) {
		Transaction tx = transactionService.withdraw(authentication.getName(), request);
		return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", tx));
	}

	@PostMapping("/transfer")
	public ResponseEntity<ApiResponse<Transaction>> transfer(Authentication authentication,
			@Valid @RequestBody TransferRequestDTO request) {
		Transaction tx = transactionService.transfer(authentication.getName(), request);
		return ResponseEntity.ok(ApiResponse.success("Money transfer successful", tx));
	}

	@GetMapping("/history")
	public ResponseEntity<ApiResponse<List<Transaction>>> getHistory(Authentication authentication) {
		List<Transaction> history = transactionService.getHistory(authentication.getName());
		return ResponseEntity.ok(ApiResponse.success("Transaction history fetched successfully", history));
	}
}