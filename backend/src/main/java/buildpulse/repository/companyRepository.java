package buildpulse.repository;

import buildpulse.entity.company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface companyRepository
        extends JpaRepository<company, Long> {

    Optional<company> findByEmail(String email);

    Optional<company> findByWorkspaceId(String workspaceId);

    boolean existsByEmail(String email);

    boolean existsByWorkspaceId(String workspaceId);
}