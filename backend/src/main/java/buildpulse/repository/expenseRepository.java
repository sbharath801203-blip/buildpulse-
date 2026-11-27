package buildpulse.repository;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import buildpulse.entity.expense;

public interface expenseRepository
        extends JpaRepository<expense, Long> {

    // Find company expenses
    List<expense> findByCompany_IdOrderByExpenseDateDescIdDesc(
            Long companyId
    );

    // Find expense by ID and company
    Optional<expense> findByIdAndCompany_Id(
            Long id,
            Long companyId
    );

    // Calculate total expenses
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM expense e WHERE e.company.id = :companyId")
    BigDecimal getTotalExpenses(
            @Param("companyId") Long companyId
    );

    // Expense category breakdown
    @Query("SELECT e.category, SUM(e.amount) FROM expense e WHERE e.company.id = :companyId GROUP BY e.category")
    List<Object[]> getExpenseBreakdown(
            @Param("companyId") Long companyId
    );
}