package com.finance.dashboard;

import com.finance.dashboard.dto.DashboardSummaryResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DashboardService.
 * Tests summary calculations and correct totals.
 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    /**
     * Tests that dashboard summary returns correct
     * income, expenses and net balance.
     */
    @Test
    void getDashboardSummary_ShouldReturnCorrectTotals() {
        User user = User.builder()
                .id(1L)
                .name("Janvika")
                .email("janvika@gmail.com")
                .role(Role.ANALYST)
                .active(true)
                .build();

        Transaction transaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("5000.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .notes("Monthly salary")
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();

        when(userRepository.findByEmail("janvika@gmail.com"))
                .thenReturn(Optional.of(user));
        when(transactionRepository.sumAmountByUserIdAndType(
                1L, TransactionType.INCOME))
                .thenReturn(new BigDecimal("5000.00"));
        when(transactionRepository.sumAmountByUserIdAndType(
                1L, TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("2000.00"));
        when(transactionRepository.sumAmountGroupedByCategory(1L))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.getMonthlyAggregatesByUserId(1L))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.findByUserIdAndDeletedFalse(
                eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(transaction)));

        DashboardSummaryResponse response = dashboardService
                .getDashboardSummary("janvika@gmail.com");

        assertNotNull(response);
        assertEquals(new BigDecimal("5000.00"), response.getTotalIncome());
        assertEquals(new BigDecimal("2000.00"), response.getTotalExpenses());
        assertEquals(new BigDecimal("3000.00"), response.getNetBalance());
    }

    /**
     * Tests that dashboard handles zero transactions correctly.
     * Verifies no null pointer exceptions when no data exists.
     */
    @Test
    void getDashboardSummary_ShouldHandleNoTransactions() {
        User user = User.builder()
                .id(1L)
                .email("janvika@gmail.com")
                .role(Role.ANALYST)
                .active(true)
                .build();

        when(userRepository.findByEmail("janvika@gmail.com"))
                .thenReturn(Optional.of(user));
        when(transactionRepository.sumAmountByUserIdAndType(
                any(), any()))
                .thenReturn(null);
        when(transactionRepository.sumAmountGroupedByCategory(any()))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.getMonthlyAggregatesByUserId(any()))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.findByUserIdAndDeletedFalse(
                any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        DashboardSummaryResponse response = dashboardService
                .getDashboardSummary("janvika@gmail.com");

        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.getTotalIncome());
        assertEquals(BigDecimal.ZERO, response.getTotalExpenses());
        assertEquals(BigDecimal.ZERO, response.getNetBalance());
    }
}