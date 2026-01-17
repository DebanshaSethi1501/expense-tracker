package com.trumio.project.expense_tracker_app.Repository;

import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentObligationRepository extends JpaRepository<PaymentObligation, Long> {

    /**
     * Find all payment obligations for a specific user
     */
    List<PaymentObligation> findByUserId(Long userId);

    /**
     * Find unpaid payment obligations that are overdue
     */
    @Query("SELECT p FROM PaymentObligation p WHERE p.user.id = :userId " +
            "AND p.paid = false AND p.dueDate < :currentDate")
    List<PaymentObligation> findOverduePayments(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate
    );

    /**
     * Find unpaid payment obligations due soon (within next N days)
     */
    @Query("SELECT p FROM PaymentObligation p WHERE p.user.id = :userId " +
            "AND p.paid = false " +
            "AND p.dueDate BETWEEN :currentDate AND :upcomingDate")
    List<PaymentObligation> findUpcomingPayments(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate,
            @Param("upcomingDate") LocalDate upcomingDate
    );

    /**
     * Find all recurring payment obligations that need to be regenerated
     */
    @Query("SELECT p FROM PaymentObligation p WHERE p.isRecurring = true " +
            "AND p.paid = true " +
            "AND (p.lastGeneratedDate IS NULL OR p.lastGeneratedDate < :thresholdDate)")
    List<PaymentObligation> findRecurringPaymentsToRegenerate(
            @Param("thresholdDate") LocalDate thresholdDate
    );
}