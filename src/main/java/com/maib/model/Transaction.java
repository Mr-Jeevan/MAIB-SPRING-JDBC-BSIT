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
public class Transaction {
	private Long transactionId;
	private Integer userId;
	private Integer beneficiaryUserId;
	private String accountNumber;
	private String senderAddress;
	private String beneficiaryAccountNumber;
	private String beneficiaryName;
	private String beneficiaryAddress;
	private String transactionType; // DEPOSIT, WITHDRAW, TRANSFER_DEBIT, TRANSFER_CREDIT
	private BigDecimal amount;
	private BigDecimal balanceAfter;
	private String purpose;
	private String remarks;
	private String referenceNumber;
	private String channel;
	private String description;
	private Timestamp createdAt;
	private Timestamp updatedAt;
	private String status;
}