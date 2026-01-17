package com.trumio.project.expense_tracker_app.Controller;

import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Service.PaymentObligationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing payment obligations
 */
@RestController
@RequestMapping("/auth/api/payment-obligations")
public class PaymentObligationController {

    @Autowired
    private PaymentObligationService service;

    /**
     * Endpoint: POST /api/payment-obligations
     * Create a new payment obligation
     *
     * Request Body Example:
     * {
     *   "title": "Rent",
     *   "amount": 15000.0,
     *   "dueDate": "2026-02-01",
     *   "category": "Housing",
     *   "paid": false,
     *   "user": { "id": 1 }
     * }
     *
     * @param obligation Payment obligation details
     * @return Created payment obligation
     */
    @PostMapping
    public ResponseEntity<PaymentObligation> createPayment(
            @RequestBody PaymentObligation obligation) {

        PaymentObligation created = service.createPaymentObligation(obligation);
        return ResponseEntity.ok(created);
    }

    /**
     * Endpoint: GET /api/payment-obligations/user/{userId}
     * Get all payment obligations for a user
     *
     * @param userId User ID
     * @return List of all payment obligations
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentObligation>> getUserPayments(
            @PathVariable Long userId) {

        List<PaymentObligation> payments = service.getUserPayments(userId);
        return ResponseEntity.ok(payments);
    }

    /**
     * Endpoint: GET /api/payment-obligations/user/{userId}/overdue
     * Get overdue payments for a user
     *
     * @param userId User ID
     * @return List of overdue payment obligations
     */
    @GetMapping("/user/{userId}/overdue")
    public ResponseEntity<List<PaymentObligation>> getOverduePayments(
            @PathVariable Long userId) {

        List<PaymentObligation> payments = service.getOverduePayments(userId);
        return ResponseEntity.ok(payments);
    }

    /**
     * Endpoint: GET /api/payment-obligations/user/{userId}/upcoming
     * Get upcoming payments (next 7 days) for a user
     *
     * @param userId User ID
     * @return List of upcoming payment obligations
     */
    @GetMapping("/user/{userId}/upcoming")
    public ResponseEntity<List<PaymentObligation>> getUpcomingPayments(
            @PathVariable Long userId) {

        List<PaymentObligation> payments = service.getUpcomingPayments(userId);
        return ResponseEntity.ok(payments);
    }

    /**
     * Endpoint: PUT /api/payment-obligations/{paymentId}/mark-paid
     * Mark a payment as paid
     *
     * @param paymentId Payment ID
     * @return Updated payment obligation
     */
    @PutMapping("/{paymentId}/mark-paid")
    public ResponseEntity<PaymentObligation> markAsPaid(
            @PathVariable Long paymentId) {

        PaymentObligation updated = service.markAsPaid(paymentId);
        return ResponseEntity.ok(updated);
    }

    /**
     * Endpoint: PUT /api/payment-obligations/{paymentId}
     * Update a payment obligation
     *
     * @param paymentId Payment ID
     * @param obligation Updated payment details
     * @return Updated payment obligation
     */
    @PutMapping("/{paymentId}")
    public ResponseEntity<PaymentObligation> updatePayment(
            @PathVariable Long paymentId,
            @RequestBody PaymentObligation obligation) {

        PaymentObligation updated = service.updatePayment(paymentId, obligation);
        return ResponseEntity.ok(updated);
    }

    /**
     * Endpoint: DELETE /api/payment-obligations/{paymentId}
     * Delete a payment obligation
     *
     * @param paymentId Payment ID
     * @return Success message
     */
    @DeleteMapping("/{paymentId}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long paymentId) {

        service.deletePayment(paymentId);
        return ResponseEntity.ok("Payment obligation deleted successfully");
    }
}