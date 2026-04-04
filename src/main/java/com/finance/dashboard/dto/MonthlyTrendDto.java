package com.finance.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Income / expense totals for one calendar month (YYYY-MM).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendDto {

    private String month;
    private BigDecimal income;
    private BigDecimal expenses;
    private BigDecimal netBalance;
}
