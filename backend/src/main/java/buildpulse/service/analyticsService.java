package buildpulse.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import buildpulse.entity.project;
import buildpulse.entity.expense;

import buildpulse.repository.projectRepository;
import buildpulse.repository.expenseRepository;
import buildpulse.repository.employeeRepository;

@Service
public class analyticsService {

    private final projectRepository projectRepository;
    private final expenseRepository expenseRepository;
    private final employeeRepository employeeRepository;

    public analyticsService(
            projectRepository projectRepository,
            expenseRepository expenseRepository,
            employeeRepository employeeRepository) {

        this.projectRepository = projectRepository;
        this.expenseRepository = expenseRepository;
        this.employeeRepository = employeeRepository;
    }

    public Map<String, Object> getAnalytics(Long companyId) {

        // 1. Get company projects
        List<project> projects =
                projectRepository.findByCompany_Id(companyId);

        long totalProjects = projects.size();

        long activeProjects = projects.stream()
                .filter(p -> "Active".equalsIgnoreCase(p.getStatus()))
                .count();

        long completedProjects = projects.stream()
                .filter(p -> "Completed".equalsIgnoreCase(p.getStatus()))
                .count();


        // 2. Get company expenses
        List<expense> expenses =
                expenseRepository
                .findByCompany_IdOrderByExpenseDateDescIdDesc(companyId);

        BigDecimal totalExpenses = BigDecimal.ZERO;

        Map<String, BigDecimal> expenseBreakdown =
                new HashMap<>();

        Map<String, BigDecimal> spentBySite =
                new HashMap<>();

        for (expense item : expenses) {

            BigDecimal amount = item.getAmount();

            if (amount == null) {
                amount = BigDecimal.ZERO;
            }

            // Total expense
            totalExpenses = totalExpenses.add(amount);

            // Category breakdown
            String category = item.getCategory();

            if (category == null || category.isBlank()) {
                category = "Other";
            }

            BigDecimal oldAmount = expenseBreakdown.getOrDefault(
                    category, BigDecimal.ZERO
            );

            expenseBreakdown.put(
                    category,
                    oldAmount.add(amount)
            );

            // Site-wise expense
            String siteName = item.getSiteName();

            if (siteName != null) {

                BigDecimal oldSpent = spentBySite.getOrDefault(
                        siteName, BigDecimal.ZERO
                );

                spentBySite.put(
                        siteName,
                        oldSpent.add(amount)
                );
            }
        }


        // 3. Get employee count
        long totalEmployees =
                employeeRepository.countByCompany_Id(companyId);


        // 4. Prepare project details for frontend
        List<Map<String, Object>> projectData =
                new ArrayList<>();

        for (project p : projects) {

            Map<String, Object> projectInfo =
                    new HashMap<>();

            projectInfo.put("id", p.getId());

            projectInfo.put("projectName", p.getProjectName());

            projectInfo.put("location", p.getLocation());

            projectInfo.put("status", p.getStatus());

            // Current project entity has no progress or budget fields
            projectInfo.put("progress", 0);

            projectInfo.put("budget", BigDecimal.ZERO);

            // Match expense site name with project name
            BigDecimal spent = spentBySite.getOrDefault(
                    p.getProjectName(), BigDecimal.ZERO
            );

            projectInfo.put("spent", spent);

            projectData.add(projectInfo);
        }


        // 5. Calculate average progress
        // Progress field is not yet available in project entity
        double averageProgress = 0;


        // 6. Send analytics response
        Map<String, Object> response = new HashMap<>();

        response.put("totalProjects", totalProjects);

        response.put("activeProjects", activeProjects);

        response.put("completedProjects", completedProjects);

        response.put("averageProgress", averageProgress);

        response.put("totalExpenses", totalExpenses);

        response.put("expenseBreakdown", expenseBreakdown);

        response.put("totalEmployees", totalEmployees);

        response.put("projects", projectData);

        return response;
    }
}