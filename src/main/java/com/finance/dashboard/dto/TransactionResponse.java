package com.finance.dashboard.dto;

import com.finance.dashboard.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    /**
     * Unique identifier of the transaction
     */
    private Long id;
    /**
     * Amount of the transaction
     */
    private BigDecimal amount;
    /**
     * Type - INCOME or EXPENSE
     */
    private TransactionType type;
    /**
     * Category of the transaction
     */
    private String category;
    /**
     * Date of the transaction
     */
    private LocalDate date;
    /**
     * Optional notes
     */
    private String notes;
    /**
     * Timestamp when transaction was created
     */
    private LocalDateTime createdAt;
    /**
     * ID of the user who owns this transaction
     */
    private Long userId;
}
