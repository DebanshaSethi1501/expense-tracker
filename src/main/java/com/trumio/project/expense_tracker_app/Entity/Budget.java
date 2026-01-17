package com.trumio.project.expense_tracker_app.Entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.YearMonth;

@Entity
@Table(name = "budgets")
@Data
public class Budget {

    @Id
    @GeneratedValue
    private Long id;

    private Double monthlyBudget;

    private YearMonth month;

    @ManyToOne
    private User user;
}

