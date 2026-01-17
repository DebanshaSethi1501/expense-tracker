package com.trumio.project.expense_tracker_app.Scheduler;

import com.trumio.project.expense_tracker_app.Entity.Notification;
import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Repository.NotificationRepository;
import com.trumio.project.expense_tracker_app.Repository.PaymentObligationRepository;
import com.trumio.project.expense_tracker_app.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Scheduled task to check for overdue payments and generate notifications
 * Runs daily at 9 AM
 */
@Component
@EnableScheduling
public class DueNotificationScheduler {

    @Autowired
    private PaymentObligationRepository obligationRepo;

    @Autowired
    private NotificationRepository notificationRepo;

    @Autowired
    private UserRepository userRepo;

    /**
     * Scheduled task: Runs every day at 9:00 AM
     * Checks all payment obligations and creates notifications for:
     * - Overdue payments
     * - Payments due in next 3 days
     */
    @Scheduled(cron = "0 0 9 * * ?") // 9 AM every day
    public void checkDuePayments() {

        System.out.println("Running scheduled task: Checking due payments at " + LocalDate.now());

        // Get all unpaid payment obligations
        List<PaymentObligation> allObligations = obligationRepo.findAll();

        for (PaymentObligation payment : allObligations) {

            // Skip if already paid
            if (payment.isPaid()) {
                continue;
            }

            LocalDate today = LocalDate.now();
            LocalDate dueDate = payment.getDueDate();

            // Check if overdue
            if (dueDate.isBefore(today)) {
                createOverdueNotification(payment, today);
            }
            // Check if due soon (within next 3 days)
            else if (!dueDate.isAfter(today.plusDays(3))) {
                createUpcomingNotification(payment, today);
            }
        }

        System.out.println("Scheduled task completed: Due payment notifications generated");
    }

    /**
     * Creates an overdue payment notification
     */
    private void createOverdueNotification(PaymentObligation payment, LocalDate today) {

        long daysOverdue = ChronoUnit.DAYS.between(payment.getDueDate(), today);

        // Check if we already created a notification for this payment today
        boolean alreadyNotified = notificationRepo.findByUserIdOrderByCreatedAtDesc(payment.getUser().getId())
                .stream()
                .anyMatch(n ->
                        n.getPaymentObligationId() != null &&
                                n.getPaymentObligationId().equals(payment.getId()) &&
                                n.getCreatedAt().toLocalDate().equals(today) &&
                                "OVERDUE".equals(n.getNotificationType())
                );

        if (!alreadyNotified) {
            Notification notification = new Notification();
            notification.setUser(payment.getUser());
            notification.setMessage(
                    "⚠️ OVERDUE: " + payment.getTitle() + " - ₹" + payment.getAmount() +
                            " is overdue by " + daysOverdue + " days!"
            );
            notification.setNotificationType("OVERDUE");
            notification.setPaymentObligationId(payment.getId());
            notification.setRead(false);


            notificationRepo.save(notification);

            System.out.println("Created overdue notification for: " + payment.getTitle());
        }
    }

    /**
     * Creates an upcoming payment notification
     */
    private void createUpcomingNotification(PaymentObligation payment, LocalDate today) {

        long daysUntilDue = ChronoUnit.DAYS.between(today, payment.getDueDate());

        // Check if we already created a notification for this payment today
        boolean alreadyNotified = notificationRepo.findByUserIdOrderByCreatedAtDesc(payment.getUser().getId())
                .stream()
                .anyMatch(n ->
                        n.getPaymentObligationId() != null &&
                                n.getPaymentObligationId().equals(payment.getId()) &&
                                n.getCreatedAt().toLocalDate().equals(today) &&
                                "UPCOMING".equals(n.getNotificationType())
                );

        if (!alreadyNotified) {
            Notification notification = new Notification();
            notification.setUser(payment.getUser());

            String message;
            if (daysUntilDue == 0) {
                message = "📅 DUE TODAY: " + payment.getTitle() + " - ₹" + payment.getAmount();
            } else {
                message = "📅 Upcoming: " + payment.getTitle() + " - ₹" + payment.getAmount() +
                        " due in " + daysUntilDue + " days";
            }

            notification.setMessage(message);
            notification.setNotificationType("UPCOMING");
            notification.setPaymentObligationId(payment.getId());
            notification.setRead(false);

            notificationRepo.save(notification);

            System.out.println("Created upcoming notification for: " + payment.getTitle());
        }
    }
}