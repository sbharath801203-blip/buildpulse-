package buildpulse.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import buildpulse.entity.project;
import buildpulse.repository.projectRepository;
import buildpulse.repository.expenseRepository;
import buildpulse.repository.employeeRepository;
import buildpulse.repository.siteRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final projectRepository projectRepository;
    private final expenseRepository expenseRepository;
    private final employeeRepository employeeRepository;
    private final siteRepository siteRepository;

    public AnalyticsController(
            projectRepository projectRepository,
            expenseRepository expenseRepository,
            employeeRepository employeeRepository,
            siteRepository siteRepository) {

        this.projectRepository = projectRepository;
        this.expenseRepository = expenseRepository;
        this.employeeRepository = employeeRepository;
        this.siteRepository = siteRepository;
    }

    @GetMapping
    public Map<String, Object> getAnalytics(HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        // PROJECT DETAILS
        List<project> projects =
                projectRepository.findByCompany_Id(companyId);

        long totalProjects =
                projectRepository.countByCompany_Id(companyId);

        long activeProjects = projects.stream()
                .filter(p -> "Active".equalsIgnoreCase(p.getStatus()))
                .count();

        long completedProjects = projects.stream()
                .filter(p -> "Completed".equalsIgnoreCase(p.getStatus()))
                .count();

        // EXPENSE DETAILS
        BigDecimal totalExpenses =
                expenseRepository.getTotalExpenses(companyId);

        if (totalExpenses == null) {
            totalExpenses = BigDecimal.ZERO;
        }

        List<Object[]> breakdown =
                expenseRepository.getExpenseBreakdown(companyId);

        List<Map<String, Object>> expenseBreakdown =
                new ArrayList<>();

        for (Object[] item : breakdown) {

            Map<String, Object> category = new HashMap<>();

            category.put("category", item[0]);
            category.put("amount", item[1]);

            expenseBreakdown.add(category);
        }

        // EMPLOYEE DETAILS
        long totalEmployees =
                employeeRepository.countByCompany_Id(companyId);

        long activeEmployees =
                employeeRepository.countByCompany_IdAndStatusIgnoreCase(
                        companyId, "Active"
                );

        // SITE DETAILS
        long totalSites =
                siteRepository.countByCompany_Id(companyId);

        Double averageProgress =
                siteRepository.getAverageProgress(companyId);

        if (averageProgress == null) {
            averageProgress = 0.0;
        }

        // PROJECT PERFORMANCE
        List<Map<String, Object>> projectPerformance =
                new ArrayList<>();

        for (project p : projects) {

            Map<String, Object> projectData = new HashMap<>();

            projectData.put("projectName", p.getProjectName());
            projectData.put("location", p.getLocation());
            projectData.put("status", p.getStatus());
            projectData.put("startDate", p.getStartDate());

            projectPerformance.add(projectData);
        }

        // FINAL RESPONSE
        Map<String, Object> response = new HashMap<>();

        response.put("totalProjects", totalProjects);
        response.put("activeProjects", activeProjects);
        response.put("completedProjects", completedProjects);

        response.put("totalExpenses", totalExpenses);
        response.put("expenseBreakdown", expenseBreakdown);

        response.put("totalEmployees", totalEmployees);
        response.put("activeEmployees", activeEmployees);

        response.put("totalSites", totalSites);
        response.put("averageProgress", averageProgress);

        response.put("projects", projectPerformance);
        response.put("projectPerformance", projectPerformance);

        return response;
    }
}