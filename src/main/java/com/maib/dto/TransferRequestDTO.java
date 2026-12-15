package com.maib.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestDTO {

	@NotBlank(message = "Beneficiary account number is required")
	private String beneficiaryAccountNumber;

	@NotBlank(message = "Sender address is required")
	private String senderAddress;

	@NotBlank(message = "Beneficiary address is required")
	private String beneficiaryAddress;

	@NotNull(message = "Transfer amount is required")
	@DecimalMin(value = "1.00", message = "Transfer amount must be at least 1.00")
	private BigDecimal amount;

	private String purpose;
	private String remarks;
	private String channel;
}
