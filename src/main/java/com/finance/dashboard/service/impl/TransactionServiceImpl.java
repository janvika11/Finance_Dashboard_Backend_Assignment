package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of TransactionService.
 * Handles all transaction business logic.
 */
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    /**
     * Helper method to find user by email.
     * Throws exception if user not found.
     * @param email user email
     * @return User entity
     */
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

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
     * Creates a new transaction for the logged in user.
     * @param request transaction details
     * @param userEmail email of logged in user
     * @return saved transaction as response DTO
     */
    @Override
    public TransactionResponse createTransaction(
            TransactionRequest request, String userEmail) {
        User user = getUserByEmail(userEmail);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .notes(request.getNotes())
                .deleted(false)
                .user(user)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return mapToResponse(saved);
    }

    /**
     * Returns paginated list of transactions for logged in user.
     * @param userEmail email of logged in user
     * @param pageable pagination details
     * @return page of transaction response DTOs
     */
    @Override
    public Page<TransactionResponse> getTransactions(
            String userEmail, Pageable pageable) {
        User user = getUserByEmail(userEmail);
        return transactionRepository
                .findByUserIdAndDeletedFalse(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    /**
     * Returns a single transaction by ID.
     * Only returns if transaction belongs to logged in user.
     * @param id transaction ID
     * @param userEmail email of logged in user
     * @return transaction response DTO
     */
    @Override
    public TransactionResponse getTransactionById(Long id, String userEmail) {
        User user = getUserByEmail(userEmail);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        return mapToResponse(transaction);
    }

    /**
     * Updates an existing transaction.
     * Only allows update if transaction belongs to logged in user.
     * @param id transaction ID
     * @param request updated details
     * @param userEmail email of logged in user
     * @return updated transaction response DTO
     */
    @Override
    public TransactionResponse updateTransaction(
            Long id, TransactionRequest request, String userEmail) {
        User user = getUserByEmail(userEmail);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        transaction.setCategory(request.getCategory());
        transaction.setDate(request.getDate());
        transaction.setNotes(request.getNotes());

        Transaction updated = transactionRepository.save(transaction);
        return mapToResponse(updated);
    }

    /**
     * Soft deletes a transaction by setting deleted flag to true.
     * @param id transaction ID
     * @param userEmail email of logged in user
     */
    @Override
    public void deleteTransaction(Long id, String userEmail) {
        User user = getUserByEmail(userEmail);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        transaction.setDeleted(true);
        transactionRepository.save(transaction);
    }

    /**
     * Filters transactions by type, category or date range.
     * @param userEmail email of logged in user
     * @param type optional transaction type filter
     * @param category optional category filter
     * @param startDate optional start date
     * @param endDate optional end date
     * @return filtered list of transaction response DTOs
     */
    @Override
    public List<TransactionResponse> filterTransactions(
            String userEmail,
            String type,
            String category,
            String startDate,
            String endDate) {
        User user = getUserByEmail(userEmail);

        if (type != null) {
            return transactionRepository
                    .findByUserIdAndTypeAndDeletedFalse(
                            user.getId(),
                            TransactionType.valueOf(type.toUpperCase()))
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        if (category != null) {
            return transactionRepository
                    .findByUserIdAndCategoryAndDeletedFalse(
                            user.getId(), category)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        if (startDate != null && endDate != null) {
            return transactionRepository
                    .findByUserIdAndDateBetweenAndDeletedFalse(
                            user.getId(),
                            LocalDate.parse(startDate),
                            LocalDate.parse(endDate))
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        return transactionRepository
                .findByUserIdAndDeletedFalse(
                        user.getId(), Pageable.unpaged())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}