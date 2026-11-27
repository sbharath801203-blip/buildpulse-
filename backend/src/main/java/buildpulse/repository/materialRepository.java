package buildpulse.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import buildpulse.entity.material;

public interface materialRepository
        extends JpaRepository<material, Long> {

    List<material> findByCompany_Id(Long companyId);

    Optional<material> findByIdAndCompany_Id(
            Long id, Long companyId);
}