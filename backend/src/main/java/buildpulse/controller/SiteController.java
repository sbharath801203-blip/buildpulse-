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
import buildpulse.entity.site;
import buildpulse.repository.companyRepository;
import buildpulse.repository.siteRepository;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    private final siteRepository siteRepository;
    private final companyRepository companyRepository;

    public SiteController(
            siteRepository siteRepository,
            companyRepository companyRepository) {
        this.siteRepository = siteRepository;
        this.companyRepository = companyRepository;
    }

    // SAVE SITE
    @PostMapping
    @Transactional
    public ResponseEntity<?> saveSite(
            @RequestBody SiteRequest request,
            HttpSession session) {

        try {
            Long companyId = (Long) session.getAttribute("companyId");

            if (companyId == null) {
                return ResponseEntity.status(401).body(
                    Map.of("success", false,
                           "message", "Please login again")
                );
            }

            if (request.getSiteName() == null ||
                request.getSiteName().isBlank() ||
                request.getLocation() == null ||
                request.getLocation().isBlank() ||
                request.getManager() == null ||
                request.getManager().isBlank() ||
                request.getStartDate() == null ||
                request.getStatus() == null ||
                request.getStatus().isBlank() ||
                request.getProgress() == null ||
                request.getProgress() < 0 ||
                request.getProgress() > 100) {

                return ResponseEntity.badRequest().body(
                    Map.of("success", false,
                           "message", "Enter valid site details")
                );
            }

            company selectedCompany = companyRepository
                .findById(companyId)
                .orElseThrow(() ->
                    new RuntimeException("Company not found")
                );

            site newSite = new site();

            newSite.setSiteName(request.getSiteName().trim());
            newSite.setLocation(request.getLocation().trim());
            newSite.setManager(request.getManager().trim());
            newSite.setStartDate(LocalDate.parse(request.getStartDate()));
            newSite.setStatus(request.getStatus().trim());
            newSite.setProgress(request.getProgress());
            newSite.setCompany(selectedCompany);

            site savedSite = siteRepository.save(newSite);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Site saved successfully",
                "siteId", savedSite.getId()
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.badRequest().body(
                Map.of("success", false,
                       "message", e.getMessage() == null
                           ? "Site save failed" : e.getMessage())
            );
        }
    }

    // GET LOGGED-IN COMPANY SITES
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<?> getSites(HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body(
                Map.of("success", false,
                       "message", "Please login again")
            );
        }

        List<SiteResponse> sites = siteRepository
            .findByCompany_Id(companyId)
            .stream()
            .map(s -> new SiteResponse(
                s.getId(),
                s.getSiteName(),
                s.getLocation(),
                s.getManager(),
                s.getStartDate().toString(),
                s.getStatus(),
                s.getProgress()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(sites);
    }

    // UPDATE SITE
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateSite(
            @PathVariable Long id,
            @RequestBody SiteRequest request,
            HttpSession session) {

        try {
            Long companyId = (Long) session.getAttribute("companyId");

            if (companyId == null) {
                return ResponseEntity.status(401).body(
                    Map.of("success", false,
                           "message", "Please login again")
                );
            }

            site existingSite = siteRepository
                .findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Site not found")
                );

            if (!existingSite.getCompany().getId().equals(companyId)) {
                return ResponseEntity.status(403).body(
                    Map.of("success", false,
                           "message", "Access denied")
                );
            }

            if (request.getSiteName() == null ||
                request.getSiteName().isBlank() ||
                request.getLocation() == null ||
                request.getLocation().isBlank() ||
                request.getManager() == null ||
                request.getManager().isBlank() ||
                request.getStartDate() == null ||
                request.getStatus() == null ||
                request.getStatus().isBlank() ||
                request.getProgress() == null ||
                request.getProgress() < 0 ||
                request.getProgress() > 100) {

                return ResponseEntity.badRequest().body(
                    Map.of("success", false,
                           "message", "Enter valid site details")
                );
            }

            existingSite.setSiteName(request.getSiteName().trim());
            existingSite.setLocation(request.getLocation().trim());
            existingSite.setManager(request.getManager().trim());
            existingSite.setStartDate(LocalDate.parse(request.getStartDate()));
            existingSite.setStatus(request.getStatus().trim());
            existingSite.setProgress(request.getProgress());

            siteRepository.save(existingSite);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Site updated successfully"
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.badRequest().body(
                Map.of("success", false,
                       "message", e.getMessage() == null
                           ? "Site update failed" : e.getMessage())
            );
        }
    }

    // DELETE SITE
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteSite(
            @PathVariable Long id,
            HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body(
                Map.of("success", false,
                       "message", "Please login again")
            );
        }

        site existingSite = siteRepository
            .findById(id)
            .orElse(null);

        if (existingSite == null) {
            return ResponseEntity.notFound().build();
        }

        if (!existingSite.getCompany().getId().equals(companyId)) {
            return ResponseEntity.status(403).body(
                Map.of("success", false,
                       "message", "Access denied")
            );
        }

        siteRepository.delete(existingSite);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Site deleted successfully"
        ));
    }

    // SITE COUNTS
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body(
                Map.of("success", false,
                       "message", "Please login again")
            );
        }

        return ResponseEntity.ok(Map.of(
            "totalSites", siteRepository.countByCompany_Id(companyId),
            "activeSites", siteRepository.countByCompany_IdAndStatus(
                companyId, "Active"),
            "completedSites", siteRepository.countByCompany_IdAndStatus(
                companyId, "Completed")
        ));
    }

    // RESPONSE
    public static class SiteResponse {
        private Long id;
        private String siteName;
        private String location;
        private String manager;
        private String startDate;
        private String status;
        private Integer progress;

        public SiteResponse(Long id, String siteName, String location,
                String manager, String startDate, String status,
                Integer progress) {
            this.id = id;
            this.siteName = siteName;
            this.location = location;
            this.manager = manager;
            this.startDate = startDate;
            this.status = status;
            this.progress = progress;
        }

        public Long getId() { return id; }
        public String getSiteName() { return siteName; }
        public String getLocation() { return location; }
        public String getManager() { return manager; }
        public String getStartDate() { return startDate; }
        public String getStatus() { return status; }
        public Integer getProgress() { return progress; }
    }

    // REQUEST
    public static class SiteRequest {
        private String siteName;
        private String location;
        private String manager;
        private String startDate;
        private String status;
        private Integer progress;

        public String getSiteName() { return siteName; }
        public void setSiteName(String siteName) {
            this.siteName = siteName;
        }

        public String getLocation() { return location; }
        public void setLocation(String location) {
            this.location = location;
        }

        public String getManager() { return manager; }
        public void setManager(String manager) {
            this.manager = manager;
        }

        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) {
            this.status = status;
        }

        public Integer getProgress() { return progress; }
        public void setProgress(Integer progress) {
            this.progress = progress;
        }
    }
}