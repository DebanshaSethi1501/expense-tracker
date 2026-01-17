package com.trumio.project.expense_tracker_app.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO to represent notification data sent to frontend
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    private Long id;

    private String message;

    private boolean read;

    private LocalDateTime createdAt;

    private String notificationType;

    // Number of days overdue (if applicable)
    private Long daysOverdue;

    // Related payment obligation details (if applicable)
    private Long paymentObligationId;
    private String paymentTitle;
    private Double paymentAmount;
}