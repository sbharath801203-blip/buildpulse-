package buildpulse.controller;

import buildpulse.entity.material;
import buildpulse.entity.company;
import buildpulse.repository.materialRepository;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final materialRepository materialRepo;
    private final EntityManager entityManager;

    public MaterialController(
            materialRepository materialRepo,
            EntityManager entityManager) {
        this.materialRepo = materialRepo;
        this.entityManager = entityManager;
    }

    // ADD MATERIAL
    @PostMapping
    public ResponseEntity<?> addMaterial(
            @RequestBody MaterialRequest request,
            HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        if (request.name == null || request.name.isBlank()
                || request.site == null || request.site.isBlank()
                || request.category == null || request.category.isBlank()
                || request.unit == null || request.unit.isBlank()
                || request.quantity == null
                || request.used == null
                || request.cost == null
                || request.alertLevel == null) {
            return ResponseEntity.badRequest()
                    .body("Please fill all material details");
        }

        if (request.quantity.compareTo(BigDecimal.ZERO) <= 0
                || request.used.compareTo(BigDecimal.ZERO) < 0
                || request.used.compareTo(request.quantity) > 0
                || request.cost.compareTo(BigDecimal.ZERO) < 0
                || request.alertLevel.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest()
                    .body("Invalid material quantity or cost");
        }

        company currentCompany =
                entityManager.find(company.class, companyId);

        if (currentCompany == null) {
            return ResponseEntity.badRequest()
                    .body("Company not found");
        }

        material item = new material();

        item.setName(request.name.trim());
        item.setSite(request.site.trim());
        item.setCategory(request.category);
        item.setQuantity(request.quantity);
        item.setUsed(request.used);
        item.setUnit(request.unit);
        item.setCost(request.cost);
        item.setAlertLevel(request.alertLevel);
        item.setCompany(currentCompany);

        material saved = materialRepo.save(item);

        return ResponseEntity.ok(toResponse(saved));
    }

    // GET MATERIALS
    @GetMapping
    public ResponseEntity<?> getMaterials(HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        List<material> materials =
                materialRepo.findByCompany_Id(companyId);

        List<MaterialResponse> result = new ArrayList<>();

        for (material item : materials) {
            result.add(toResponse(item));
        }

        return ResponseEntity.ok(result);
    }

    // DELETE MATERIAL
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMaterial(
            @PathVariable Long id,
            HttpSession session) {

        Long companyId =
                (Long) session.getAttribute("companyId");

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login");
        }

        Optional<material> optional =
                materialRepo.findByIdAndCompany_Id(id, companyId);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        materialRepo.delete(optional.get());

        return ResponseEntity.ok(
                Map.of("message", "Material deleted successfully"));
    }

    private MaterialResponse toResponse(material item) {

        MaterialResponse response = new MaterialResponse();

        response.id = item.getId();
        response.name = item.getName();
        response.site = item.getSite();
        response.category = item.getCategory();
        response.quantity = item.getQuantity();
        response.used = item.getUsed();
        response.remaining =
                item.getQuantity().subtract(item.getUsed());
        response.unit = item.getUnit();
        response.cost = item.getCost();
        response.alertLevel = item.getAlertLevel();

        return response;
    }

    public static class MaterialRequest {
        public String name;
        public String site;
        public String category;
        public BigDecimal quantity;
        public BigDecimal used;
        public String unit;
        public BigDecimal cost;
        public BigDecimal alertLevel;
    }

    public static class MaterialResponse {
        public Long id;
        public String name;
        public String site;
        public String category;
        public BigDecimal quantity;
        public BigDecimal used;
        public BigDecimal remaining;
        public String unit;
        public BigDecimal cost;
        public BigDecimal alertLevel;
    }
}