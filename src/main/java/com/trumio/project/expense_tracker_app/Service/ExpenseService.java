package com.trumio.project.expense_tracker_app.Service;

import com.trumio.project.expense_tracker_app.Entity.Expense;
import com.trumio.project.expense_tracker_app.Repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseRepository repo;

    public Expense addExpense(Expense expense) {
        return repo.save(expense);
    }

    public List<Expense> getExpenses(Long userId) {
        return repo.findByUserId(userId);
    }
    public void deleteExpense(Long expenseId) {
        Expense expense = repo.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        repo.delete(expense);
    }

    public Expense updateExpense(Long expenseId, Expense updated) {
        Expense existing = repo.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        existing.setAmount(updated.getAmount());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setDate(updated.getDate());

        // DO NOT TOUCH USER (keep existing)
        // existing.setUser(existing.getUser());

        return repo.save(existing);
    }

}
