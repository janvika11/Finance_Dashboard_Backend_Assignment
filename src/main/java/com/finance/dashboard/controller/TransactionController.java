package com.finance.dashboard.controller;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for transaction endpoints.
 * Handles CRUD operations and filtering for transactions.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Creates a new transaction for logged in user.
     * @param request transaction details
     * @param userDetails logged in user details
     * @return created transaction
     */
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.createTransaction(
                        request, userDetails.getUsername()));
    }

    /**
     * Returns paginated list of transactions for logged in user.
     * @param userDetails logged in user details
     * @param pageable pagination details
     * @return page of transactions
     */
    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(
                transactionService.getTransactions(
                        userDetails.getUsername(), pageable));
    }

    /**
     * Returns a single transaction by ID.
     * @param id transaction ID
     * @param userDetails logged in user details
     * @return transaction response
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.getTransactionById(
                        id, userDetails.getUsername()));
    }

    /**
     * Updates an existing transaction.
     * @param id transaction ID
     * @param request updated transaction details
     * @param userDetails logged in user details
     * @return updated transaction response
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.updateTransaction(
                        id, request, userDetails.getUsername()));
    }

    /**
     * Soft deletes a transaction.
     * @param id transaction ID
     * @param userDetails logged in user details
     * @return empty response with 200 status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        transactionService.deleteTransaction(id, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }

    /**
     * Filters transactions by type, category or date range.
     * @param userDetails logged in user details
     * @param type optional type filter
     * @param category optional category filter
     * @param startDate optional start date
     * @param endDate optional end date
     * @return filtered list of transactions
     */
    @GetMapping("/filter")
    public ResponseEntity<List<TransactionResponse>> filterTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(
                transactionService.filterTransactions(
                        userDetails.getUsername(),
                        type, category, startDate, endDate));
    }
}
