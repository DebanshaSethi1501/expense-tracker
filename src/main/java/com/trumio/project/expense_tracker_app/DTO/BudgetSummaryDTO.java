package com.trumio.project.expense_tracker_app.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;

/**
 * DTO to represent budget summary with expenses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetSummaryDTO {

    private Long budgetId;

    private YearMonth month;

    // Total budget set for the month
    private Double totalBudget;

    // Total expenses for the month
    private Double totalExpenses;

    // Remaining budget (budget - expenses)
    private Double remainingBudget;

    // Percentage of budget used
    private Double percentageUsed;

    // Status: SAFE, WARNING, EXCEEDED
    private String status;

    // Whether budget was set for this month
    private Boolean budgetSet;
}
