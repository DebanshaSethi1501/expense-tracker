package com.trumio.project.expense_tracker_app.Controller;


import com.trumio.project.expense_tracker_app.DTO.BudgetSummaryDTO;
import com.trumio.project.expense_tracker_app.Entity.Budget;
import com.trumio.project.expense_tracker_app.Service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

/**
 * REST Controller for managing budgets
 */
@RestController
@RequestMapping("/auth/api/budgets")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    /**
     * Endpoint: POST /auth/api/budgets
     * Set or update monthly budget for a user
     *
     * Request Body Example:
     * {
     *   "monthlyBudget": 50000.0,
     *   "month": "2026-01",
     *   "user": { "id": 1 }
     * }
     */
    @PostMapping
    public ResponseEntity<Budget> setBudget(@RequestBody Budget budget) {
        Budget saved = budgetService.setBudget(budget);
        return ResponseEntity.ok(saved);
    }

    /**
     * Endpoint: GET /auth/api/budgets/{userId}/current
     * Get current month's budget summary
     */
    @GetMapping("/{userId}/current")
    public ResponseEntity<BudgetSummaryDTO> getCurrentBudgetSummary(
            @PathVariable Long userId) {
        BudgetSummaryDTO summary = budgetService.getCurrentMonthSummary(userId);
        return ResponseEntity.ok(summary);
    }

    /**
     * Endpoint: GET /auth/api/budgets/{userId}/{yearMonth}
     * Get budget summary for specific month
     *
     * Example: /auth/api/budgets/1/2026-01
     */
    @GetMapping("/{userId}/{yearMonth}")
    public ResponseEntity<BudgetSummaryDTO> getBudgetSummary(
            @PathVariable Long userId,
            @PathVariable String yearMonth) {

        YearMonth ym = YearMonth.parse(yearMonth);
        BudgetSummaryDTO summary = budgetService.getMonthSummary(userId, ym);
        return ResponseEntity.ok(summary);
    }


}
