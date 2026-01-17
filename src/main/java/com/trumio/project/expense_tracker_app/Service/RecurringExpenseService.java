package com.trumio.project.expense_tracker_app.Service;

import com.trumio.project.expense_tracker_app.DTO.RecurringSuggestion;
import com.trumio.project.expense_tracker_app.Entity.Expense;
import com.trumio.project.expense_tracker_app.Entity.Notification;
import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Repository.ExpenseRepository;
import com.trumio.project.expense_tracker_app.Repository.NotificationRepository;
import com.trumio.project.expense_tracker_app.Repository.PaymentObligationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for detecting and managing recurring expenses
 */
@Service
public class RecurringExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private PaymentObligationRepository paymentObligationRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Analyzes recent expenses and detects recurring patterns
     *
     * @param userId The user ID to analyze expenses for
     * @return List of detected recurring expense suggestions
     */
    public List<RecurringSuggestion> detectRecurringExpenses(Long userId) {

        // Get expenses from the last 90 days
        LocalDate startDate = LocalDate.now().minusDays(90);
        List<Expense> recentExpenses = expenseRepository.findByUserId(userId).stream() // converting to stream for functional processing
                .filter(e -> e.getDate() != null && e.getDate().isAfter(startDate))
                .filter(e -> !e.getConvertedToRecurring()) //excludes all recurring ones
                .collect(Collectors.toList());

        // Group expenses by similar description (ignoring case)
        Map<String, List<Expense>> groupedByDescription = recentExpenses.stream()
                .filter(e -> e.getDescription() != null && !e.getDescription().isEmpty())
                .collect(Collectors.groupingBy(
                        e -> extractKeyword(e.getDescription()) // saving the key(rent/netflix) paired to value (expense1,2)
                ));

        List<RecurringSuggestion> suggestions = new ArrayList<>();

        // Analyze each group for recurring patterns
        for (Map.Entry<String, List<Expense>> entry : groupedByDescription.entrySet()) { // iterates over each key
            List<Expense> expenseGroup = entry.getValue();

            // Need at least 2 expenses to detect a pattern
            if (expenseGroup.size() >= 2) {
                RecurringSuggestion suggestion = analyzeExpenseGroup(expenseGroup);
                if (suggestion != null) {
                    suggestions.add(suggestion);
                }
            }
        }

        return suggestions;
    }

    /**
     * Extracts the core keyword from an expense description
     * E.g., "Netflix Subscription" -> "netflix"
     */
    private String extractKeyword(String description) {
        // Remove common words and get the main keyword
        return description.toLowerCase()
                .replaceAll("subscription|payment|bill|monthly|yearly", "")
                .trim()
                .split("\\s+")[0];
    }

    /**
     * Analyzes a group of similar expenses to detect recurring patterns
     */
    private RecurringSuggestion analyzeExpenseGroup(List<Expense> expenses) {

        // Sort by date
        expenses.sort(Comparator.comparing(Expense::getDate));

        // Calculate average amount
        double avgAmount = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .average()
                .orElse(0.0);

        // Calculate day differences between consecutive expenses
        List<Long> dayDifferences = new ArrayList<>();
        for (int i = 1; i < expenses.size(); i++) {
            long days = ChronoUnit.DAYS.between(
                    expenses.get(i - 1).getDate(),
                    expenses.get(i).getDate()
            );
            dayDifferences.add(days);
        }

        // Check if differences are consistent (within tolerance)
        if (dayDifferences.isEmpty()) {
            return null;
        }

        double avgDayDiff = dayDifferences.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);

        // Calculate standard deviation to check consistency
        double variance = dayDifferences.stream()
                .mapToDouble(d -> Math.pow(d - avgDayDiff, 2))
                .average()
                .orElse(0.0);
        double stdDev = Math.sqrt(variance);

        // If standard deviation is less than 5 days, it's likely recurring
        // Also check if average is reasonable (between 7 and 365 days)
        if (stdDev < 5 && avgDayDiff >= 7 && avgDayDiff <= 365) {

            RecurringSuggestion suggestion = new RecurringSuggestion();
            suggestion.setSuggestionId(UUID.randomUUID().toString());
            suggestion.setDescription(expenses.get(0).getDescription());
            suggestion.setAmount(Math.round(avgAmount * 100.0) / 100.0); // Round to 2 decimals
            suggestion.setCategory(expenses.get(0).getCategory());
            suggestion.setFrequencyDays((int) Math.round(avgDayDiff));

            suggestion.setMatchingExpenseIds(
                    expenses.stream().map(Expense::getId).collect(Collectors.toList())
            );
            suggestion.setMatchingDates(
                    expenses.stream().map(Expense::getDate).collect(Collectors.toList())
            );

            // Calculate confidence score (0-100)
            int confidenceScore = calculateConfidenceScore(expenses.size(), stdDev);
            suggestion.setConfidenceScore(confidenceScore);

            // Suggest next due date
            LocalDate lastDate = expenses.get(expenses.size() - 1).getDate();
            LocalDate nextDueDate = lastDate.plusDays((long) avgDayDiff);
            suggestion.setSuggestedNextDueDate(nextDueDate);

            return suggestion;
        }

        return null;
    }

    /**
     * Calculates confidence score based on number of occurrences and consistency
     */
    private int calculateConfidenceScore(int occurrences, double stdDev) {
        int baseScore = Math.min(occurrences * 20, 60); // Max 60 from occurrences
        int consistencyScore = (int) Math.max(0, 40 - (stdDev * 10)); // Max 40 from consistency
        return Math.min(100, baseScore + consistencyScore);
    }

    /**
     * Converts a recurring suggestion to a PaymentObligation
     *
     * @param userId User ID
     * @param suggestionId The suggestion ID to convert
     * @param expenseIds List of expense IDs related to this suggestion
     * @return The created PaymentObligation
     */
    @Transactional
    public PaymentObligation convertToRecurringPayment(
            Long userId,
            String suggestionId,
            List<Long> expenseIds,
            Integer frequencyDays,
            LocalDate nextDueDate,
            Double amount,
            String description,
            String category) {

        // Create new recurring payment obligation
        PaymentObligation obligation = new PaymentObligation();
        obligation.setTitle(description);
        obligation.setAmount(amount);
        obligation.setDueDate(nextDueDate);
        obligation.setCategory(category);
        obligation.setPaid(false);
        obligation.setIsRecurring(true);
        obligation.setRecurringFrequencyDays(frequencyDays);
        obligation.setLastGeneratedDate(LocalDate.now());

        // Set user
        com.trumio.project.expense_tracker_app.Entity.User user =
                new com.trumio.project.expense_tracker_app.Entity.User();
        user.setId(userId);
        obligation.setUser(user);

        // Save payment obligation
        PaymentObligation saved = paymentObligationRepository.save(obligation);

        // Mark related expenses as converted
        if (expenseIds != null && !expenseIds.isEmpty()) {
            List<Expense> expenses = expenseRepository.findAllById(expenseIds);
            expenses.forEach(e -> e.setConvertedToRecurring(true));
            expenseRepository.saveAll(expenses);
        }

        // Create notification about the new recurring payment
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(
                "✅ Recurring payment created: " + description + " - ₹" + amount +
                        " every " + frequencyDays + " days. Next due: " + nextDueDate
        );
        notification.setNotificationType("RECURRING_CREATED");
        notification.setPaymentObligationId(saved.getId());
        notificationRepository.save(notification);

        return saved;
    }

    /**
     * Dismisses a recurring suggestion (marks related expenses as reviewed)
     */
    @Transactional
    public void dismissSuggestion(List<Long> expenseIds) {
        if (expenseIds != null && !expenseIds.isEmpty()) {
            List<Expense> expenses = expenseRepository.findAllById(expenseIds);
            // Mark as converted to prevent future suggestions
            expenses.forEach(e -> e.setConvertedToRecurring(true));
            expenseRepository.saveAll(expenses);
        }
    }
}