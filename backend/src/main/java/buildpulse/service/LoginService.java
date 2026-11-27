package buildpulse.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import buildpulse.entity.Owner;
import buildpulse.repository.OwnerRepository;

@Service
public class LoginService {

    private final OwnerRepository ownerRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Transactional(readOnly = true)
    public Owner login(String workspaceId, String email, String password) {

        Owner owner = ownerRepository
                .findByEmailAndCompany_WorkspaceId(email, workspaceId)
                .orElseThrow(() ->
                        new RuntimeException("Invalid Workspace ID or Email!")
                );

        if (owner.getPassword() == null ||
                !passwordEncoder.matches(password, owner.getPassword())) {
            throw new RuntimeException("Invalid password!");
        }

        // Get company details while database session is active
        Long companyId = owner.getCompany().getId();
        String actualWorkspaceId = owner.getCompany().getWorkspaceId();

        // Set transient values
        owner.setCompanyId(companyId);
        owner.setWorkspaceId(actualWorkspaceId);

        return owner;
    }
}