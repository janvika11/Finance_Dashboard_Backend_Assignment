package com.finance.dashboard.service;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
/**
 * Service interface for transaction operations.
 * Defines contract for all transaction related functionality.
 */

public interface TransactionService {
    /**
     * Creates a new transaction for the logged-in user.
     * @param request transaction details
     * @param userEmail email of logged-in user
     * @return saved transaction as response DTO
     */
    TransactionResponse createTransaction(TransactionRequest request, String userEmail);


    /**
     * Returns paginated list of transactions for logged-in user.
     * @param userEmail email of logged-in user
     * @param pageable pagination details
     * @return page of transactions
     */
    Page<TransactionResponse> getTransactions(String userEmail, Pageable pageable);


    /**
     * Returns a single transaction by ID.
     * @param id transaction ID
     * @param userEmail email of logged-in user
     * @return transaction response DTO
     */
    TransactionResponse getTransactionById(Long id, String userEmail);


    /**
     * Updates an existing transaction.
     * @param id transaction ID to update
     * @param request updated transaction details
     * @param userEmail email of logged-in user
     * @return updated transaction response DTO
     */
    TransactionResponse updateTransaction(Long id, TransactionRequest request, String userEmail);

    /**
     * Soft deletes a transaction by setting deleted flag to true.
     * @param id transaction ID to delete
     * @param userEmail email of logged-in user
     */
    void deleteTransaction(Long id, String userEmail);


    /**
     * Filters transactions by type, category or date range.
     * @param userEmail email of logged-in user
     * @param type optional transaction type filter
     * @param category optional category filter
     * @param startDate optional start date filter
     * @param endDate optional end date filter
     * @return filtered list of transactions
     */
    List<TransactionResponse> filterTransactions(
            String userEmail,
            String type,
            String category,
            String startDate,
            String endDate
    );

}
