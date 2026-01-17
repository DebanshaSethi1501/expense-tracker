package com.trumio.project.expense_tracker_app.Controller;

import com.trumio.project.expense_tracker_app.DTO.NotificationDTO;
import com.trumio.project.expense_tracker_app.Service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing user notifications
 */
@RestController
@RequestMapping("/auth/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService service;

    /**
     * Endpoint: GET /auth/api/notifications/{userId}
     * Get all notifications for a user
     *
     * @param userId User ID
     * @return List of all notifications
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<NotificationDTO>> getAllNotifications(
            @PathVariable Long userId) {

        List<NotificationDTO> notifications = service.getUserNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Endpoint: GET /auth/api/notifications/{userId}/unread
     * Get only unread notifications for a user
     *
     * @param userId User ID
     * @return List of unread notifications
     */
    @GetMapping("/{userId}/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(
            @PathVariable Long userId) {

        List<NotificationDTO> notifications = service.getUnreadNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Endpoint: GET /auth/api/notifications/{userId}/unread-count
     * Get count of unread notifications
     *
     * @param userId User ID
     * @return Count of unread notifications
     */
    @GetMapping("/{userId}/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @PathVariable Long userId) {

        long count = service.getUnreadCount(userId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    /**
     * Endpoint: PUT /api/notifications/{notificationId}/mark-read
     * Mark a specific notification as read
     *
     * @param notificationId Notification ID
     * @return Success message
     */
    @PutMapping("/{notificationId}/mark-read")
    public ResponseEntity<String> markAsRead(
            @PathVariable Long notificationId) {

        service.markAsRead(notificationId);
        return ResponseEntity.ok("Notification marked as read");
    }

    /**
     * Endpoint: PUT /api/notifications/{userId}/mark-all-read
     * Mark all notifications as read for a user
     *
     * @param userId User ID
     * @return Success message
     */
    @PutMapping("/{userId}/mark-all-read")
    public ResponseEntity<String> markAllAsRead(
            @PathVariable Long userId) {

        service.markAllAsRead(userId);
        return ResponseEntity.ok("All notifications marked as read");
    }

    /**
     * Endpoint: DELETE /api/notifications/{notificationId}
     * Delete a notification
     *
     * @param notificationId Notification ID
     * @return Success message
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId) {

        service.deleteNotification(notificationId);
        return ResponseEntity.ok("Notification deleted successfully");
    }

    /**
     * Endpoint: POST /api/notifications/{userId}/generate-payment-notifications
     * Manually trigger payment notification generation (useful for testing)
     *
     * @param userId User ID
     * @return Success message
     */
    @PostMapping("/{userId}/generate-payment-notifications")
    public ResponseEntity<String> generatePaymentNotifications(
            @PathVariable Long userId) {

        service.generatePaymentNotifications(userId);
        return ResponseEntity.ok("Payment notifications generated successfully");
    }
}