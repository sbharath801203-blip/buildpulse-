package buildpulse.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import buildpulse.entity.company;
import buildpulse.service.CompanyService;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class TempController {

    private final CompanyService companyService;

    public TempController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerCompany(
            @RequestBody RegisterRequest request) {

        try {
            company newCompany = new company();

            newCompany.setCompanyName(request.getCompanyName());
            newCompany.setEmail(request.getCompanyEmail());
            newCompany.setPhone(request.getPhone());

            company savedCompany =
                    companyService.registerCompany(
                            newCompany,
                            request.getOwnerName(),
                            request.getOwnerEmail(),
                            request.getPassword()
                    );

            Map<String, Object> response = new HashMap<>();

            response.put("success", true);
            response.put("message", "Company registered successfully!");
            response.put("companyId", savedCompany.getId());
            response.put("companyName", savedCompany.getCompanyName());
            response.put("workspaceId", savedCompany.getWorkspaceId());
            response.put("ownerEmail", request.getOwnerEmail());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            e.printStackTrace();

            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());

            return ResponseEntity.badRequest().body(error);
        }
    }

    public static class RegisterRequest {

        private String companyName;
        private String companyEmail;
        private String phone;
        private String ownerName;
        private String ownerEmail;
        private String password;

        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }

        public String getCompanyEmail() { return companyEmail; }
        public void setCompanyEmail(String companyEmail) { this.companyEmail = companyEmail; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getOwnerName() { return ownerName; }
        public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

        public String getOwnerEmail() { return ownerEmail; }
        public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}