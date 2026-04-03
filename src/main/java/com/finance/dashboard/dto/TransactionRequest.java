package com.finance.dashboard.dto;

import com.finance.dashboard.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for creating or updating a transaction.
 * Contains all fields required to save a transaction.
 */
@Data
public class TransactionRequest {
    @NotNull(message="Amount is required")
    @DecimalMin(value="0.01",message="AMount must be greater than zero")
    private BigDecimal amount;
    /**
     * Type of transaction - INCOME or EXPENSE.
     */
    @NotNull(message = "Type is required")
    private TransactionType type;
    /**
     * Category of the transaction eg Food, Salary, Rent.
     */
    @NotBlank(message = "Category is required")
    private String category;
    /**
     * Date of the transaction.
     */
    @NotNull(message = "Date is required")
    private LocalDate date;

    /**
     * Optional notes or description.
     */
    private String notes;
}
