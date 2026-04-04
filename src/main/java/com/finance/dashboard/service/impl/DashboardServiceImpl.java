package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.DashboardSummaryResponse;
import com.finance.dashboard.dto.MonthlyTrendDto;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of DashboardService.
 * Handles all dashboard summary and analytics logic.
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    /**
     * Converts Transaction entity to TransactionResponse DTO.
     * @param transaction Transaction entity
     * @return TransactionResponse DTO
     */
    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .category(transaction.getCategory())
                .date(transaction.getDate())
                .notes(transaction.getNotes())
                .createdAt(transaction.getCreatedAt())
                .userId(transaction.getUser().getId())
                .build();
    }

    /**
     * Returns complete dashboard summary for logged in user.
     * Calculates totals, category breakdown and recent transactions.
     * @param userEmail email of logged in user
     * @return DashboardSummaryResponse with all summary data
     */
    @Override
    public DashboardSummaryResponse getDashboardSummary(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Calculate total income
        BigDecimal totalIncome = transactionRepository
                .sumAmountByUserIdAndType(user.getId(), TransactionType.INCOME);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;

        // Calculate total expenses
        BigDecimal totalExpenses = transactionRepository
                .sumAmountByUserIdAndType(user.getId(), TransactionType.EXPENSE);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        // Calculate net balance
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        // Get category breakdown
        Map<String, BigDecimal> categoryBreakdown = new HashMap<>();
        List<Object[]> categoryData = transactionRepository
                .sumAmountGroupedByCategory(user.getId());
        for (Object[] row : categoryData) {
            String category = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            categoryBreakdown.put(category, amount);
        }

        // Get 5 most recent transactions
        List<TransactionResponse> recentTransactions = transactionRepository
                .findByUserIdAndDeletedFalse(
                        user.getId(),
                        PageRequest.of(0, 5, Sort.by("createdAt").descending()))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        List<MonthlyTrendDto> monthlyTrends = buildMonthlyTrends(user.getId());

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryBreakdown(categoryBreakdown)
                .recentTransactions(recentTransactions)
                .monthlyTrends(monthlyTrends)
                .build();
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(value.toString());
    }

    private List<MonthlyTrendDto> buildMonthlyTrends(Long userId) {
        List<Object[]> rows = transactionRepository.getMonthlyAggregatesByUserId(userId);
        List<MonthlyTrendDto> trends = new ArrayList<>();
        for (Object[] row : rows) {
            String month = (String) row[0];
            BigDecimal income = toBigDecimal(row[1]);
            BigDecimal expenses = toBigDecimal(row[2]);
            trends.add(MonthlyTrendDto.builder()
                    .month(month)
                    .income(income)
                    .expenses(expenses)
                    .netBalance(income.subtract(expenses))
                    .build());
        }
        return trends;
    }
}