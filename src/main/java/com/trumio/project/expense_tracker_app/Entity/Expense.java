package com.trumio.project.expense_tracker_app.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Data
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double amount;

    private String category;

    private String description;

    private LocalDate date;

    @ManyToOne
    private User user;

    // New field to track if this expense was converted to recurring payment
    private Boolean convertedToRecurring = false;


}