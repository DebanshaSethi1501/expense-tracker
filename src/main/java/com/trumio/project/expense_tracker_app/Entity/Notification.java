package com.trumio.project.expense_tracker_app.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
public class Notification {

    @Id
    @GeneratedValue
    private Long id;

    private String message;

    @Column(name="is_read",nullable = false)
    private boolean isRead = false;

    @ManyToOne
    private User user;

    // New fields for better notification tracking
    private LocalDateTime createdAt = LocalDateTime.now();

    // Type: OVERDUE, UPCOMING, RECURRING_SUGGESTION
    private String notificationType;

    // Reference to the related payment obligation (if applicable)
    private Long paymentObligationId;


}