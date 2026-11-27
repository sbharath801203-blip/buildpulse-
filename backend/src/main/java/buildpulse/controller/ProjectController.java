package buildpulse.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import buildpulse.entity.company;
import buildpulse.entity.project;
import buildpulse.repository.companyRepository;
import buildpulse.repository.projectRepository;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final projectRepository projectRepository;
    private final companyRepository companyRepository;

    public ProjectController(
            projectRepository projectRepository,
            companyRepository companyRepository) {

        this.projectRepository = projectRepository;
        this.companyRepository = companyRepository;
    }

    // SAVE PROJECT
    @PostMapping
    @Transactional
    public ResponseEntity<?> saveProject(
            @RequestBody ProjectRequest request,
            HttpSession session) {

        try {
            Long companyId = (Long) session.getAttribute("companyId");

            if (companyId == null) {
                return ResponseEntity.status(401).body(
                    Map.of("success", false,
                           "message", "Please login again")
                );
            }

            if (request.getProjectName() == null ||
                request.getProjectName().isBlank() ||
                request.getLocation() == null ||
                request.getLocation().isBlank() ||
                request.getStartDate() == null ||
                request.getStatus() == null ||
                request.getStatus().isBlank()) {

                return ResponseEntity.badRequest().body(
                    Map.of("success", false,
                           "message", "All project details are required")
                );
            }

            company selectedCompany = companyRepository
                .findById(companyId)
                .orElseThrow(() ->
                    new RuntimeException("Company not found")
                );

            long count = projectRepository.countByCompany_Id(companyId);

            if (count >= 4) {
                return ResponseEntity.badRequest().body(
                    Map.of("success", false,
                           "message", "Maximum 4 projects allowed")
                );
            }

            project newProject = new project();

            newProject.setProjectName(request.getProjectName().trim());
            newProject.setLocation(request.getLocation().trim());
            newProject.setStartDate(LocalDate.parse(request.getStartDate()));
            newProject.setStatus(request.getStatus().trim());
            newProject.setCompany(selectedCompany);

            project savedProject = projectRepository.save(newProject);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Project saved successfully",
                "projectId", savedProject.getId(),
                "projectName", savedProject.getProjectName()
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.badRequest().body(
                Map.of(
                    "success", false,
                    "message", e.getMessage() == null
                        ? "Project save failed"
                        : e.getMessage()
                )
            );
        }
    }

    // GET LOGGED-IN COMPANY PROJECTS ONLY
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<?> getProjects(HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body(
                Map.of("success", false,
                       "message", "Please login again")
            );
        }

        List<ProjectResponse> projects = projectRepository
            .findByCompany_Id(companyId)
            .stream()
            .map(p -> new ProjectResponse(
                p.getId(),
                p.getProjectName(),
                p.getLocation(),
                p.getStartDate().toString(),
                p.getStatus()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(projects);
    }

    // RESPONSE
    public static class ProjectResponse {
        private Long id;
        private String projectName;
        private String location;
        private String startDate;
        private String status;

        public ProjectResponse(Long id, String projectName,
                String location, String startDate, String status) {
            this.id = id;
            this.projectName = projectName;
            this.location = location;
            this.startDate = startDate;
            this.status = status;
        }

        public Long getId() { return id; }
        public String getProjectName() { return projectName; }
        public String getLocation() { return location; }
        public String getStartDate() { return startDate; }
        public String getStatus() { return status; }
    }

    // REQUEST
    public static class ProjectRequest {
        private String projectName;
        private String location;
        private String startDate;
        private String status;

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public String getLocation() { return location; }
        public void setLocation(String location) {
            this.location = location;
        }

        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) {
            this.status = status;
        }
    }
}