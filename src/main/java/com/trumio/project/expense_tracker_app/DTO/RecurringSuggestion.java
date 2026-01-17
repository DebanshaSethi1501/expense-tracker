package com.trumio.project.expense_tracker_app.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO to represent a recurring expense suggestion
 * This is sent to the frontend when a pattern is detected
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecurringSuggestion {

    // Unique identifier for this suggestion
    private String suggestionId;

    // Description of the recurring expense (e.g., "Netflix")
    private String description;

    // Average amount detected
    private Double amount;

    // Category of the expense
    private String category;

    // Detected frequency in days (e.g., 30 for monthly)
    private Integer frequencyDays;

    // List of expense IDs that match this pattern
    private List<Long> matchingExpenseIds;

    // Dates of matching expenses for reference
    private List<LocalDate> matchingDates;

    // Confidence score (0-100) - how sure we are this is recurring
    private Integer confidenceScore;

    // Suggested next due date
    private LocalDate suggestedNextDueDate;
}