package buildpulse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import buildpulse.dto.LoginRequest;
import buildpulse.entity.Owner;
import buildpulse.service.LoginService;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        try {

            Owner owner = loginService.login(
                    request.getWorkspaceId(),
                    request.getEmail(),
                    request.getPassword()
            );

            Long companyId = owner.getCompanyId();
            String workspaceId = owner.getWorkspaceId();

            session.setAttribute("ownerId", owner.getId());
            session.setAttribute("ownerName", owner.getOwnerName());
            session.setAttribute("email", owner.getEmail());
            session.setAttribute("role", owner.getRole());
            session.setAttribute("workspaceId", workspaceId);
            session.setAttribute("companyId", companyId);

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "Login successful!",
                            "ownerId", owner.getId(),
                            "ownerName", owner.getOwnerName(),
                            "email", owner.getEmail(),
                            "role", owner.getRole(),
                            "workspaceId", workspaceId,
                            "companyId", companyId
                    )
            );

        } catch (Exception e) {

            // Print actual error in backend terminal
            e.printStackTrace();

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage() == null
                                    ? "Login failed"
                                    : e.getMessage()
                    )
            );
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful!")
        );
    }
}