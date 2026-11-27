package buildpulse.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import buildpulse.entity.employee;

public interface employeeRepository
        extends JpaRepository<employee, Long> {

    // Find all employees of a company
    List<employee> findByCompany_Id(Long companyId);

    // Find employee by ID and company
    Optional<employee> findByIdAndCompany_Id(
            Long id,
            Long companyId
    );

    // Total employees count
    long countByCompany_Id(Long companyId);

    // Active employees count
    long countByCompany_IdAndStatusIgnoreCase(
            Long companyId,
            String status
    );
}