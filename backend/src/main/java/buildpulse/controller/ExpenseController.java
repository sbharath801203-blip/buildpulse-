package buildpulse.controller;

import buildpulse.entity.expense;
import buildpulse.entity.company;
import buildpulse.repository.expenseRepository;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final expenseRepository expenseRepo;
    private final EntityManager entityManager;

    public ExpenseController(
            expenseRepository expenseRepo,
            EntityManager entityManager) {
        this.expenseRepo = expenseRepo;
        this.entityManager = entityManager;
    }

    // ADD EXPENSE
    @PostMapping
    public ResponseEntity<?> addExpense(
            @RequestBody ExpenseRequest request,
            HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        if (request.expenseDate == null
                || request.siteName == null
                || request.siteName.isBlank()
                || request.category == null
                || request.description == null
                || request.description.isBlank()
                || request.amount == null
                || request.paymentMethod == null) {

            return ResponseEntity.badRequest()
                    .body("Please fill all required expense details");
        }

        List<String> allowedCategories = Arrays.asList(
                "Labour", "Material", "Equipment",
                "Transport", "Other"
        );

        List<String> allowedPayments = Arrays.asList(
                "Cash", "UPI", "Bank Transfer", "Card"
        );

        if (!allowedCategories.contains(request.category)
                || !allowedPayments.contains(request.paymentMethod)
                || request.amount.compareTo(BigDecimal.ZERO) <= 0) {

            return ResponseEntity.badRequest()
                    .body("Invalid expense category, payment method or amount");
        }

        company currentCompany =
                entityManager.find(company.class, companyId);

        if (currentCompany == null) {
            return ResponseEntity.badRequest()
                    .body("Company not found");
        }

        expense item = new expense();

        item.setExpenseDate(request.expenseDate);
        item.setSiteName(request.siteName.trim());
        item.setCategory(request.category);
        item.setDescription(request.description.trim());
        item.setAmount(request.amount);
        item.setPaymentMethod(request.paymentMethod);
        item.setNotes(request.notes == null ? "" : request.notes.trim());
        item.setCompany(currentCompany);

        expense saved = expenseRepo.save(item);

        return ResponseEntity.ok(toResponse(saved));
    }

    // GET ALL EXPENSES
    @GetMapping
    public ResponseEntity<?> getExpenses(HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        List<expense> expenses =
                expenseRepo.findByCompany_IdOrderByExpenseDateDescIdDesc(
                        companyId
                );

        List<ExpenseResponse> result = new ArrayList<>();

        for (expense item : expenses) {
            result.add(toResponse(item));
        }

        return ResponseEntity.ok(result);
    }

    // DELETE EXPENSE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Long id,
            HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        Optional<expense> optional =
                expenseRepo.findByIdAndCompany_Id(id, companyId);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        expenseRepo.delete(optional.get());

        return ResponseEntity.ok(
                Map.of("message", "Expense deleted successfully")
        );
    }

    // RESPONSE CONVERSION
    private ExpenseResponse toResponse(expense item) {

        ExpenseResponse response = new ExpenseResponse();

        response.id = item.getId();
        response.expenseDate = item.getExpenseDate();
        response.siteName = item.getSiteName();
        response.category = item.getCategory();
        response.description = item.getDescription();
        response.amount = item.getAmount();
        response.paymentMethod = item.getPaymentMethod();
        response.notes = item.getNotes();

        return response;
    }

    public static class ExpenseRequest {
        public LocalDate expenseDate;
        public String siteName;
        public String category;
        public String description;
        public BigDecimal amount;
        public String paymentMethod;
        public String notes;
    }

    public static class ExpenseResponse {
        public Long id;
        public LocalDate expenseDate;
        public String siteName;
        public String category;
        public String description;
        public BigDecimal amount;
        public String paymentMethod;
        public String notes;
    }
}