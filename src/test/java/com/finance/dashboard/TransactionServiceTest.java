package com.finance.dashboard;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransactionService.
 * Tests transaction creation and access control.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    /**
     * Tests that a transaction is created successfully.
     * Verifies response contains correct data.
     */
    @Test
    void createTransaction_ShouldReturnResponse_WhenValidRequest() {
        User user = User.builder()
                .id(1L)
                .name("Janvika")
                .email("janvika@gmail.com")
                .role(Role.ANALYST)
                .active(true)
                .build();

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("5000.00"));
        request.setType(TransactionType.INCOME);
        request.setCategory("Salary");
        request.setDate(LocalDate.now());
        request.setNotes("Monthly salary");

        Transaction savedTransaction = Transaction.builder()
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

        when(userRepository.findByEmail(any()))
                .thenReturn(Optional.of(user));
        when(transactionRepository.save(any()))
                .thenReturn(savedTransaction);

        TransactionResponse response = transactionService
                .createTransaction(request, "janvika@gmail.com");

        assertNotNull(response);
        assertEquals(new BigDecimal("5000.00"), response.getAmount());
        assertEquals(TransactionType.INCOME, response.getType());
        assertEquals("Salary", response.getCategory());
        verify(transactionRepository, times(1)).save(any());
    }

    /**
     * Tests that access is denied when user tries to
     * access another user's transaction.
     */
    @Test
    void getTransactionById_ShouldThrowException_WhenWrongUser() {
        User owner = User.builder()
                .id(1L)
                .email("owner@gmail.com")
                .role(Role.ANALYST)
                .build();

        User otherUser = User.builder()
                .id(2L)
                .email("other@gmail.com")
                .role(Role.ANALYST)
                .build();

        Transaction transaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("5000.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .deleted(false)
                .user(owner)
                .build();

        when(userRepository.findByEmail("other@gmail.com"))
                .thenReturn(Optional.of(otherUser));
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(transaction));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> transactionService
                        .getTransactionById(1L, "other@gmail.com")
        );

        assertEquals("Access denied", exception.getMessage());
    }

    /**
     * Tests that soft delete sets deleted flag to true.
     * Verifies transaction is not permanently deleted.
     */
    @Test
    void deleteTransaction_ShouldSetDeletedTrue_NotRemoveFromDB() {
        User user = User.builder()
                .id(1L)
                .email("janvika@gmail.com")
                .role(Role.ANALYST)
                .build();

        Transaction transaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("5000.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .deleted(false)
                .user(user)
                .build();

        when(userRepository.findByEmail("janvika@gmail.com"))
                .thenReturn(Optional.of(user));
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any()))
                .thenReturn(transaction);

        transactionService.deleteTransaction(1L, "janvika@gmail.com");

        assertTrue(transaction.isDeleted());
        verify(transactionRepository, times(1)).save(transaction);
        verify(transactionRepository, never()).deleteById(any());
    }
}
