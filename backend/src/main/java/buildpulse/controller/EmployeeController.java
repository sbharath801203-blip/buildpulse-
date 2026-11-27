package buildpulse.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import buildpulse.entity.company;
import buildpulse.entity.employee;
import buildpulse.repository.companyRepository;
import buildpulse.repository.employeeRepository;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final employeeRepository employeeRepository;
    private final companyRepository companyRepository;

    public EmployeeController(
            employeeRepository employeeRepository,
            companyRepository companyRepository) {
        this.employeeRepository = employeeRepository;
        this.companyRepository = companyRepository;
    }

    private Long getCompanyId(HttpSession session) {
        Object id = session.getAttribute("companyId");

        if (id instanceof Number) {
            return ((Number) id).longValue();
        }

        return null;
    }

    // ADD EMPLOYEE
    @PostMapping
    public ResponseEntity<?> addEmployee(
            @RequestBody EmployeeRequest request,
            HttpSession session) {

        Long companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (!isValid(request)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Please enter all valid employee details"));
        }

        company company = companyRepository.findById(companyId).orElse(null);

        if (company == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Company not found"));
        }

        employee emp = new employee();
        updateEmployee(emp, request);
        emp.setCompany(company);

        employee saved = employeeRepository.save(emp);

        return ResponseEntity.ok(toResponse(saved));
    }

    // GET ALL EMPLOYEES
    @GetMapping
    public ResponseEntity<?> getEmployees(HttpSession session) {

        Long companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        List<Map<String, Object>> result =
                employeeRepository.findByCompany_Id(companyId)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(result);
    }

    // UPDATE EMPLOYEE
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable Long id,
            @RequestBody EmployeeRequest request,
            HttpSession session) {

        Long companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (!isValid(request)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Please enter all valid employee details"));
        }

        employee emp = employeeRepository.findById(id).orElse(null);

        if (emp == null || emp.getCompany() == null
                || !companyId.equals(emp.getCompany().getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee not found"));
        }

        updateEmployee(emp, request);

        employee saved = employeeRepository.save(emp);

        return ResponseEntity.ok(toResponse(saved));
    }

    // DELETE EMPLOYEE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(
            @PathVariable Long id,
            HttpSession session) {

        Long companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        employee emp = employeeRepository.findById(id).orElse(null);

        if (emp == null || emp.getCompany() == null
                || !companyId.equals(emp.getCompany().getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee not found"));
        }

        employeeRepository.delete(emp);

        return ResponseEntity.ok(
                Map.of("message", "Employee deleted successfully"));
    }

    // EMPLOYEE STATISTICS
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(HttpSession session) {

        Long companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        Map<String, Long> stats = new HashMap<>();

        stats.put("totalEmployees",
                employeeRepository.countByCompany_Id(companyId));

        stats.put("activeEmployees",
                employeeRepository.countByCompany_IdAndStatusIgnoreCase(
                        companyId, "Active"));

        stats.put("inactiveEmployees",
                employeeRepository.countByCompany_IdAndStatusIgnoreCase(
                        companyId, "Inactive"));

        return ResponseEntity.ok(stats);
    }

    // VALIDATION
    private boolean isValid(EmployeeRequest request) {
        try {
            return request != null
                    && notBlank(request.employeeName)
                    && request.phone != null
                    && request.phone.matches("\\d{10}")
                    && notBlank(request.email)
                    && request.email.matches(
                            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
                    && notBlank(request.role)
                    && notBlank(request.site)
                    && request.joiningDate != null
                    && !request.joiningDate.isBlank()
                    && !LocalDate.parse(request.joiningDate)
                            .isAfter(LocalDate.now())
                    && request.salary != null
                    && request.salary.compareTo(BigDecimal.ZERO) >= 0
                    && ("Active".equals(request.status)
                            || "Inactive".equals(request.status));
        } catch (Exception e) {
            return false;
        }
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    // UPDATE EMPLOYEE DETAILS
    private void updateEmployee(
            employee emp, EmployeeRequest request) {

        emp.setEmployeeName(request.employeeName.trim());
        emp.setPhone(request.phone.trim());
        emp.setEmail(request.email.trim());
        emp.setRole(request.role.trim());
        emp.setSite(request.site.trim());
        emp.setJoiningDate(LocalDate.parse(request.joiningDate));
        emp.setSalary(request.salary);
        emp.setStatus(request.status);
    }

    // EMPLOYEE RESPONSE
    private Map<String, Object> toResponse(employee emp) {

        Map<String, Object> data = new HashMap<>();

        data.put("id", emp.getId());
        data.put("employeeName", emp.getEmployeeName());
        data.put("phone", emp.getPhone());
        data.put("email", emp.getEmail());
        data.put("role", emp.getRole());
        data.put("site", emp.getSite());
        data.put("joiningDate", emp.getJoiningDate().toString());
        data.put("salary", emp.getSalary());
        data.put("status", emp.getStatus());

        return data;
    }

    // REQUEST DTO
    public static class EmployeeRequest {
        public String employeeName;
        public String phone;
        public String email;
        public String role;
        public String site;
        public String joiningDate;
        public BigDecimal salary;
        public String status;
    }
}