package buildpulse.controller;

import buildpulse.entity.company;
import buildpulse.entity.site;
import buildpulse.entity.dailyReport;
import buildpulse.entity.ReportPhoto;
import buildpulse.repository.dailyReportRepository;
import buildpulse.repository.ReportPhotoRepository;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/daily-reports")
public class dailyReportController {

    private final dailyReportRepository reportRepo;
    private final ReportPhotoRepository photoRepo;
    private final EntityManager entityManager;

    private final Path uploadFolder =
            Paths.get("uploads", "report-photos").toAbsolutePath().normalize();

    public dailyReportController(
            dailyReportRepository reportRepo,
            ReportPhotoRepository photoRepo,
            EntityManager entityManager) {

        this.reportRepo = reportRepo;
        this.photoRepo = photoRepo;
        this.entityManager = entityManager;
    }

    // SAVE DAILY REPORT + PHOTOS
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<?> saveReport(
            @RequestParam String reportDate,
            @RequestParam Long siteId,
            @RequestParam String engineerName,
            @RequestParam String workType,
            @RequestParam Integer workers,
            @RequestParam(required = false) Integer progress,
            @RequestParam(required = false) String quantity,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String labourCost,
            @RequestParam(required = false) String materialCost,
            @RequestParam(required = false) String otherCost,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) List<MultipartFile> photos,
            HttpSession session) {

        try {
            Long companyId = (Long) session.getAttribute("companyId");

            if (companyId == null) {
                return ResponseEntity.status(401).body("Please login");
            }

            company currentCompany =
                    entityManager.find(company.class, companyId);

            site selectedSite =
                    entityManager.find(site.class, siteId);

            if (currentCompany == null || selectedSite == null) {
                return ResponseEntity.badRequest().body("Invalid company or site");
            }

            if (selectedSite.getCompany() == null ||
                    !companyId.equals(selectedSite.getCompany().getId())) {
                return ResponseEntity.status(403)
                        .body("You cannot submit a report for this site");
            }

            if (engineerName == null || engineerName.isBlank()
                    || workType == null || workType.isBlank()
                    || workers == null || workers < 0) {
                return ResponseEntity.badRequest()
                        .body("Please enter valid report details");
            }

            dailyReport report = new dailyReport();

            report.setReportDate(LocalDate.parse(reportDate));
            report.setSite(selectedSite);
            report.setCompany(currentCompany);
            report.setEngineerName(engineerName.trim());
            report.setWorkType(workType);
            report.setWorkers(workers);
            report.setProgress(progress == null ? 0 : progress);
            report.setQuantity(new BigDecimal(
                    quantity == null || quantity.isBlank() ? "0" : quantity));
            report.setUnit(unit);
            report.setLabourCost(new BigDecimal(
                    labourCost == null || labourCost.isBlank() ? "0" : labourCost));
            report.setMaterialCost(new BigDecimal(
                    materialCost == null || materialCost.isBlank() ? "0" : materialCost));
            report.setOtherCost(new BigDecimal(
                    otherCost == null || otherCost.isBlank() ? "0" : otherCost));
            report.setDescription(description);

            dailyReport savedReport = reportRepo.save(report);

            // SAVE PHOTOS
            if (photos != null) {

                Files.createDirectories(uploadFolder);

                for (MultipartFile file : photos) {

                    if (file == null || file.isEmpty()) {
                        continue;
                    }

                    if (file.getContentType() == null ||
                            !file.getContentType().startsWith("image/")) {
                        return ResponseEntity.badRequest()
                                .body("Only image files are allowed");
                    }

                    if (file.getSize() > 5 * 1024 * 1024) {
                        return ResponseEntity.badRequest()
                                .body("Each image must be below 5 MB");
                    }

                    String originalName = file.getOriginalFilename();
                    String extension = "";

                    if (originalName != null && originalName.contains(".")) {
                        extension = originalName.substring(
                                originalName.lastIndexOf("."));
                    }

                    String storedName = UUID.randomUUID() + extension;
                    Path destination = uploadFolder.resolve(storedName);

                    file.transferTo(destination);

                    ReportPhoto photo = new ReportPhoto();
                    photo.setReport(savedReport);
                    photo.setFileName(originalName);
                    photo.setFilePath(destination.toString());
                    photo.setContentType(file.getContentType());

                    photoRepo.save(photo);
                }
            }

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Daily report saved successfully",
                            "reportId", savedReport.getId()
                    )
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body("Report save failed: " + e.getMessage());
        }
    }

    // GET COMPANY REPORTS
    @GetMapping
    @Transactional
    public ResponseEntity<?> getReports(HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body("Please login");
        }

        List<dailyReport> reports =
                reportRepo.findByCompany_Id(companyId);

        List<Map<String, Object>> result = new ArrayList<>();

        for (dailyReport report : reports) {

            Map<String, Object> item = new HashMap<>();

            item.put("id", report.getId());
            item.put("reportDate", report.getReportDate());
            item.put("siteName", report.getSite().getSiteName());
            item.put("workType", report.getWorkType());
            item.put("workers", report.getWorkers());
            item.put("progress", report.getProgress());

            List<Map<String, Object>> photoList = new ArrayList<>();

            for (ReportPhoto photo :
                    photoRepo.findByReport_Id(report.getId())) {

                photoList.add(Map.of(
                        "id", photo.getId(),
                        "url", "/api/daily-reports/photos/" + photo.getId()
                ));
            }

            item.put("photos", photoList);
            result.add(item);
        }

        return ResponseEntity.ok(result);
    }

    // VIEW A SAVED PHOTO
    @GetMapping("/photos/{photoId}")
    @Transactional
    public ResponseEntity<?> getPhoto(
            @PathVariable Long photoId,
            HttpSession session) {

        Long companyId = (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401).body("Please login");
        }

        Optional<ReportPhoto> optionalPhoto =
                photoRepo.findById(photoId);

        if (optionalPhoto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ReportPhoto photo = optionalPhoto.get();

        if (photo.getReport() == null ||
                photo.getReport().getCompany() == null ||
                !companyId.equals(photo.getReport().getCompany().getId())) {
            return ResponseEntity.status(403).build();
        }

        try {
            Path filePath = Paths.get(photo.getFilePath()).normalize();

            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = Files.readAllBytes(filePath);

            MediaType contentType =
                    MediaType.parseMediaType(photo.getContentType());

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(imageBytes);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}