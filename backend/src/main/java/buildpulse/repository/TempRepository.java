package buildpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import buildpulse.entity.company;
import java.util.Optional;

public interface TempRepository extends JpaRepository<company, Long> {

    Optional<company> findByEmail(String email);

    Optional<company> findByWorkspaceId(String workspaceId);

    boolean existsByEmail(String email);

    boolean existsByWorkspaceId(String workspaceId);
}