package com.trumio.project.expense_tracker_app.Repository;

import com.trumio.project.expense_tracker_app.Entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /**
     * Find budget for a specific user and month
     */
    Optional<Budget> findByUserIdAndMonth(Long userId, YearMonth month);
}
