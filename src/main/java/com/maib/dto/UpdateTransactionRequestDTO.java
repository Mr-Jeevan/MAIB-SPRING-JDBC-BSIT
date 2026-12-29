package com.maib.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateTransactionRequestDTO {

	@Size(max = 255, message = "Remarks must not exceed 255 characters")
	private String remarks;

	@Size(max = 100, message = "Purpose must not exceed 100 characters")
	private String purpose;
}