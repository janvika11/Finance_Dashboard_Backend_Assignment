package com.finance.dashboard.repository;

import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Transaction database operations.
 * Includes filtering, pagination and dashboard summary queries.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Finds all non deleted transactions for a specific user with pagination.
     */
    Page<Transaction> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);

    /**
     * Finds transactions filtered by type for a specific user.
     */
    List<Transaction> findByUserIdAndTypeAndDeletedFalse(Long userId, TransactionType type);

    /**
     * Finds transactions filtered by category for a specific user.
     */
    List<Transaction> findByUserIdAndCategoryAndDeletedFalse(Long userId, String category);

    /**
     * Finds transactions within a date range for a specific user.
     */
    List<Transaction> findByUserIdAndDateBetweenAndDeletedFalse(
            Long userId, LocalDate start, LocalDate end);

    /**
     * Calculates total amount for a specific user and transaction type.
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.type = :type AND t.deleted = false")
    BigDecimal sumAmountByUserIdAndType(Long userId, TransactionType type);

    /**
     * Gets total amount grouped by category for a specific user.
     */
    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.deleted = false GROUP BY t.category")
    List<Object[]> sumAmountGroupedByCategory(Long userId);

    /**
     * PostgreSQL: aggregate income and expense per calendar month (YYYY-MM).
     * Returns rows: [ monthLabel, incomeSum, expenseSum ].
     */
    @Query(value = """
            SELECT TO_CHAR(t.date, 'YYYY-MM') AS ym,
                   COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0)
            FROM transactions t
            WHERE t.user_id = :userId AND t.deleted = false
            GROUP BY TO_CHAR(t.date, 'YYYY-MM')
            ORDER BY ym DESC
            LIMIT 12
            """, nativeQuery = true)
    List<Object[]> getMonthlyAggregatesByUserId(@Param("userId") Long userId);
}