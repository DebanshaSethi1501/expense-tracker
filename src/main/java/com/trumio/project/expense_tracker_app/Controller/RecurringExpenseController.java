package com.trumio.project.expense_tracker_app.Controller;
import com.trumio.project.expense_tracker_app.DTO.RecurringSuggestion;
import com.trumio.project.expense_tracker_app.Entity.PaymentObligation;
import com.trumio.project.expense_tracker_app.Service.RecurringExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
/**

 REST Controller for handling recurring expense detection and management
 */
@RestController
@RequestMapping("/auth/api/recurring-expenses")
public class RecurringExpenseController {
    @Autowired
    private RecurringExpenseService service;
    /**

     Endpoint: GET /api/recurring-expenses/detect/{userId}
     Analyzes expenses and returns detected recurring patterns

     @param userId User ID to analyze
     @return List of recurring expense suggestions
     */
    @GetMapping("/detect/{userId}")
    public ResponseEntity<List<RecurringSuggestion>> detectRecurringPatterns(
            @PathVariable Long userId) {
        List<RecurringSuggestion> suggestions = service.detectRecurringExpenses(userId);
        return ResponseEntity.ok(suggestions);
    }

    /**

     Endpoint: POST /api/recurring-expenses/accept
     Accepts a recurring suggestion and converts it to a payment obligation

     Request Body Example:
     {
     "userId": 1,
     "suggestionId": "uuid-here",
     "expenseIds": [1, 2, 3],
     "frequencyDays": 30,
     "nextDueDate": "2026-02-14",
     "amount": 499.0,
     "description": "Netflix Subscription",
     "category": "Entertainment"
     }

     @param request Map containing acceptance details
     @return Created PaymentObligation
     */
    @PostMapping("/accept")
    public ResponseEntity<PaymentObligation> acceptRecurringSuggestion(
            @RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        String suggestionId = request.get("suggestionId").toString();
        @SuppressWarnings("unchecked")
        List<Integer> expenseIdsInt = (List<Integer>) request.get("expenseIds");
        List<Long> expenseIds = expenseIdsInt.stream()
                .map(Integer::longValue)
                .toList();
        Integer frequencyDays = Integer.valueOf(request.get("frequencyDays").toString());
        LocalDate nextDueDate = LocalDate.parse(request.get("nextDueDate").toString());
        Double amount = Double.valueOf(request.get("amount").toString());
        String description = request.get("description").toString();
        String category = request.get("category").toString();
        PaymentObligation created = service.convertToRecurringPayment(
                userId,
                suggestionId,
                expenseIds,
                frequencyDays,
                nextDueDate,
                amount,
                description,
                category
        );
        return ResponseEntity.ok(created);
    }

    /**

     Endpoint: POST /api/recurring-expenses/dismiss
     Dismisses a recurring suggestion

     Request Body Example:
     {
     "expenseIds": [1, 2, 3]
     }

     @param request Map containing expense IDs to dismiss
     @return Success message
     */
    @PostMapping("/dismiss")
    public ResponseEntity<String> dismissRecurringSuggestion(
            @RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Integer> expenseIdsInt = (List<Integer>) request.get("expenseIds");
        List<Long> expenseIds = expenseIdsInt.stream()
                .map(Integer::longValue)
                .toList();
        service.dismissSuggestion(expenseIds);
        return ResponseEntity.ok("Suggestion dismissed successfully");
    }
}