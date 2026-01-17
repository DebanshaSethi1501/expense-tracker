package com.trumio.project.expense_tracker_app.Service;

import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Repository.PaymentObligationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service for managing payment obligations
 */
@Service
public class PaymentObligationService {

    @Autowired
    private PaymentObligationRepository repository;

    /**
     * Create a new payment obligation
     */
    public PaymentObligation createPaymentObligation(PaymentObligation obligation) {
        return repository.save(obligation);
    }

    /**
     * Get all payment obligations for a user
     */
    public List<PaymentObligation> getUserPayments(Long userId) {
        return repository.findByUserId(userId);
    }

    /**
     * Get overdue payments for a user
     */
    public List<PaymentObligation> getOverduePayments(Long userId) {
        return repository.findOverduePayments(userId, LocalDate.now());
    }

    /**
     * Get upcoming payments (next 7 days)
     */
    public List<PaymentObligation> getUpcomingPayments(Long userId) {
        return repository.findUpcomingPayments(
                userId,
                LocalDate.now(),
                LocalDate.now().plusDays(7)
        );
    }

    /**
     * Mark a payment as paid
     */
    @Transactional
    public PaymentObligation markAsPaid(Long paymentId) {
        PaymentObligation payment = repository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaid(true);
        PaymentObligation saved = repository.save(payment);

        // If it's recurring, generate the next occurrence
        if (payment.getIsRecurring() && payment.getRecurringFrequencyDays() != null) {
            generateNextRecurringPayment(payment);
        }

        return saved;
    }

    /**
     * Generate next recurring payment
     */
    private void generateNextRecurringPayment(PaymentObligation original) {
        PaymentObligation nextPayment = new PaymentObligation();
        nextPayment.setTitle(original.getTitle());
        nextPayment.setAmount(original.getAmount());
        nextPayment.setCategory(original.getCategory());
        nextPayment.setUser(original.getUser());
        nextPayment.setIsRecurring(true);
        nextPayment.setRecurringFrequencyDays(original.getRecurringFrequencyDays());
        nextPayment.setPaid(false);

        // Set next due date
        LocalDate nextDueDate = original.getDueDate()
                .plusDays(original.getRecurringFrequencyDays());
        nextPayment.setDueDate(nextDueDate);
        nextPayment.setLastGeneratedDate(LocalDate.now());

        repository.save(nextPayment);
    }

    /**
     * Update a payment obligation
     */
    public PaymentObligation updatePayment(Long paymentId, PaymentObligation updated) {
        PaymentObligation existing = repository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        existing.setTitle(updated.getTitle());
        existing.setAmount(updated.getAmount());
        existing.setDueDate(updated.getDueDate());
        existing.setCategory(updated.getCategory());

        return repository.save(existing);
    }

    /**
     * Delete a payment obligation
     */
    public void deletePayment(Long paymentId) {
        repository.deleteById(paymentId);
    }
}