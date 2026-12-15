package com.maib.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositWithdrawRequestDTO {

	@NotNull(message = "Amount is required")
	@DecimalMin(value = "1.00", message = "Amount must be at least 1.00")
	private BigDecimal amount;

	private String remarks;
	private String channel; // e.g., ATM, BRANCH, ONLINE
}