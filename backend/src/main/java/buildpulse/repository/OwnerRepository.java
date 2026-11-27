package buildpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import buildpulse.entity.Owner;

import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Owner> findByEmailAndCompany_WorkspaceId(
            String email,
            String workspaceId
    );
}