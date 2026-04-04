package com.finance.dashboard.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

/**
 * DTO for dashboard summary response.
 * Contains aggregated financial data for the dashboard.
 */
@Data
@Builder
public class DashboardSummaryResponse {

    /**
     * Total income amount for the user.
     */
    private BigDecimal totalIncome;

    /**
     * Total expense amount for the user.
     */
    private BigDecimal totalExpenses;

    /**
     * Net balance - total income minus total expenses.
     */
    private BigDecimal netBalance;

    /**
     * Total amount grouped by category.
     * Key = category name, Value = total amount.
     */
    private Map<String, BigDecimal> categoryBreakdown;

    /**
     * List of 5 most recent transactions.
     */
    private List<TransactionResponse> recentTransactions;

    /**
     * Per-month income, expenses, and net (most recent months first, up to 12).
     */
    private List<MonthlyTrendDto> monthlyTrends;
}