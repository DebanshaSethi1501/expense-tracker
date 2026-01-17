package com.trumio.project.expense_tracker_app.Controller;

import com.trumio.project.expense_tracker_app.DTO.BudgetSummaryDTO;
import com.trumio.project.expense_tracker_app.Entity.Expense;
import com.trumio.project.expense_tracker_app.Service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService service;

    @PostMapping
    public Expense add(@RequestBody Expense expense) {
        return service.addExpense(expense);
    }

    @GetMapping("/{userId}")
    public List<Expense> get(@PathVariable Long userId) {
        return service.getExpenses(userId);
    }

    @DeleteMapping("/{expenseId}")
    public void delete(@PathVariable Long expenseId){
        service.deleteExpense(expenseId);
    }

    @PutMapping("/{expenseId}")
    public Expense update(@PathVariable Long expenseId,
                          @RequestBody Expense expense){
        return service.updateExpense(expenseId,expense);
    }

}
