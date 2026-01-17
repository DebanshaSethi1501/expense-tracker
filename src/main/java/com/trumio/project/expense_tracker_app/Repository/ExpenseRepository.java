package com.trumio.project.expense_tracker_app.Repository;

import com.trumio.project.expense_tracker_app.Entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Find all expenses for a specific user
    List<Expense> findByUserId(Long userId);

    /**
     * Find similar expenses by description pattern for recurring detection
     * Searches for expenses with similar descriptions within the last 90 days
     */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId " +
            "AND LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "AND e.date >= :startDate " +
            "AND e.convertedToRecurring = false " +
            "ORDER BY e.date DESC")
    List<Expense> findSimilarExpensesByDescription(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("startDate") LocalDate startDate
    );

    /**
     * Find expenses by category and amount range for pattern matching
     */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId " +
            "AND e.category = :category " +
            "AND e.amount BETWEEN :minAmount AND :maxAmount " +
            "AND e.date >= :startDate " +
            "AND e.convertedToRecurring = false " +
            "ORDER BY e.date DESC")
    List<Expense> findSimilarExpensesByCategoryAndAmount(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("minAmount") Double minAmount,
            @Param("maxAmount") Double maxAmount,
            @Param("startDate") LocalDate startDate
    );
}