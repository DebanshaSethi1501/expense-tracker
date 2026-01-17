package com.trumio.project.expense_tracker_app.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class PaymentObligation {

    @Id
    @GeneratedValue
    private Long id;

    private String title;

    private Double amount;

    private LocalDate dueDate;

    private String category;

    private boolean paid;

    @ManyToOne
    private User user;

    // New fields for recurring payment support
    private Boolean isRecurring = false;

    // Frequency in days (e.g., 30 for monthly, 7 for weekly)
    private Integer recurringFrequencyDays;

    // Last date when this recurring payment was auto-generated
    private LocalDate lastGeneratedDate;
}