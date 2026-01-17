package com.trumio.project.expense_tracker_app.Service;

import com.trumio.project.expense_tracker_app.DTO.NotificationDTO;
import com.trumio.project.expense_tracker_app.Entity.Notification;
import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Repository.NotificationRepository;
import com.trumio.project.expense_tracker_app.Repository.PaymentObligationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing user notifications
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PaymentObligationRepository paymentObligationRepository;

    /**
     * Get all notifications for a user
     *
     * @param userId User ID
     * @return List of notification DTOs
     */
    public List<NotificationDTO> getUserNotifications(Long userId) {
        List<Notification> notifications =
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get only unread notifications for a user
     */
    public List<NotificationDTO> getUnreadNotifications(Long userId) {
        List<Notification> notifications =
                notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get count of unread notifications
     */
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    /**
     * Mark a notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications =
                notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        unreadNotifications.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unreadNotifications);
    }

    /**
     * Delete a notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    /**
     * Generate notifications for overdue and upcoming payments
     * This is typically called by a scheduler
     */
    @Transactional
    public void generatePaymentNotifications(Long userId) {

        // Check for overdue payments
        List<PaymentObligation> overduePayments =
                paymentObligationRepository.findOverduePayments(userId, LocalDate.now());

        for (PaymentObligation payment : overduePayments) {
            // Check if notification already exists for this payment
            boolean notificationExists = notificationRepository
                    .findByUserIdOrderByCreatedAtDesc(userId).stream()
                    .anyMatch(n -> n.getPaymentObligationId() != null &&
                            n.getPaymentObligationId().equals(payment.getId()) &&
                            "OVERDUE".equals(n.getNotificationType()));

            if (!notificationExists) {
                long daysOverdue = ChronoUnit.DAYS.between(payment.getDueDate(), LocalDate.now());

                Notification notification = new Notification();
                notification.setUser(payment.getUser());
                notification.setMessage(
                        "⚠️ OVERDUE: " + payment.getTitle() + " - ₹" + payment.getAmount() +
                                " was due " + daysOverdue + " days ago!"
                );
                notification.setNotificationType("OVERDUE");
                notification.setPaymentObligationId(payment.getId());
                notificationRepository.save(notification);
            }
        }

        // Check for upcoming payments (next 3 days)
        List<PaymentObligation> upcomingPayments =
                paymentObligationRepository.findUpcomingPayments(
                        userId,
                        LocalDate.now(),
                        LocalDate.now().plusDays(3)
                );

        for (PaymentObligation payment : upcomingPayments) {
            // Check if notification already exists
            boolean notificationExists = notificationRepository
                    .findByUserIdOrderByCreatedAtDesc(userId).stream()
                    .anyMatch(n -> n.getPaymentObligationId() != null &&
                            n.getPaymentObligationId().equals(payment.getId()) &&
                            "UPCOMING".equals(n.getNotificationType()));

            if (!notificationExists) {
                long daysUntilDue = ChronoUnit.DAYS.between(LocalDate.now(), payment.getDueDate());

                Notification notification = new Notification();
                notification.setUser(payment.getUser());
                notification.setMessage(
                        "📅 Upcoming: " + payment.getTitle() + " - ₹" + payment.getAmount() +
                                " due in " + daysUntilDue + " days"
                );
                notification.setNotificationType("UPCOMING");
                notification.setPaymentObligationId(payment.getId());
                notificationRepository.save(notification);
            }
        }
    }

    /**
     * Convert Notification entity to DTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setRead(notification.isRead());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setNotificationType(notification.getNotificationType());
        dto.setPaymentObligationId(notification.getPaymentObligationId());

        // If there's a related payment, fetch days overdue
        if (notification.getPaymentObligationId() != null) {
            paymentObligationRepository.findById(notification.getPaymentObligationId())
                    .ifPresent(payment -> {
                        dto.setPaymentTitle(payment.getTitle());
                        dto.setPaymentAmount(payment.getAmount());

                        if (!payment.isPaid() && payment.getDueDate().isBefore(LocalDate.now())) {
                            long days = ChronoUnit.DAYS.between(payment.getDueDate(), LocalDate.now());
                            dto.setDaysOverdue(days);
                        }
                    });
        }

        return dto;
    }
}