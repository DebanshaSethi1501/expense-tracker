package com.trumio.project.expense_tracker_app.Service;

import com.trumio.project.expense_tracker_app.DTO.BudgetSummaryDTO;
import com.trumio.project.expense_tracker_app.Entity.Budget;
import com.trumio.project.expense_tracker_app.Entity.Expense;
import com.trumio.project.expense_tracker_app.Repository.BudgetRepository;
import com.trumio.project.expense_tracker_app.Repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing budgets and calculating summaries
 */
@Service
public class BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    /**
     * Set or update monthly budget
     */
    @Transactional
    public Budget setBudget(Budget budget) {
        // Check if budget already exists for this user and month
        Optional<Budget> existing = budgetRepository
                .findByUserIdAndMonth(budget.getUser().getId(), budget.getMonth());

        if (existing.isPresent()) {
            // Update existing budget
            Budget existingBudget = existing.get();
            existingBudget.setMonthlyBudget(budget.getMonthlyBudget());
            return budgetRepository.save(existingBudget);
        } else {
            // Create new budget
            return budgetRepository.save(budget);
        }
    }

    /**
     * Get budget summary for current month
     */
    public BudgetSummaryDTO getCurrentMonthSummary(Long userId) {
        YearMonth currentMonth = YearMonth.now();
        return getMonthSummary(userId, currentMonth);
    }

    /**
     * Get budget summary for specific month
     */
    public BudgetSummaryDTO getMonthSummary(Long userId, YearMonth month) {
        BudgetSummaryDTO summary = new BudgetSummaryDTO();
        summary.setMonth(month);

        // Get budget for the month
        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndMonth(userId, month);

        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            summary.setBudgetId(budget.getId());
            summary.setTotalBudget(budget.getMonthlyBudget());
            summary.setBudgetSet(true);
        } else {
            summary.setTotalBudget(0.0);
            summary.setBudgetSet(false);
        }

        // Calculate total expenses for the month
        List<Expense> expenses = expenseRepository.findByUserId(userId);

        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();

        double totalExpenses = expenses.stream()
                .filter(e -> e.getDate() != null)
                .filter(e -> !e.getDate().isBefore(monthStart) && !e.getDate().isAfter(monthEnd))
                .mapToDouble(Expense::getAmount)
                .sum();

        summary.setTotalExpenses(totalExpenses);

        // Calculate remaining budget
        double remaining = summary.getTotalBudget() - totalExpenses;
        summary.setRemainingBudget(remaining);

        // Calculate percentage used
        if (summary.getTotalBudget() > 0) {
            double percentage = (totalExpenses / summary.getTotalBudget()) * 100;
            summary.setPercentageUsed(Math.round(percentage * 100.0) / 100.0);
        } else {
            summary.setPercentageUsed(0.0);
        }

        // Determine status
        if (!summary.getBudgetSet()) {
            summary.setStatus("NOT_SET");
        } else if (remaining < 0) {
            summary.setStatus("EXCEEDED");
        } else if (summary.getPercentageUsed() > 80) {
            summary.setStatus("WARNING");
        } else {
            summary.setStatus("SAFE");
        }

        return summary;
    }
}