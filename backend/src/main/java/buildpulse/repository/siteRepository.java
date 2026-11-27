package buildpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import buildpulse.entity.site;

public interface siteRepository extends JpaRepository<site, Long> {

    // Get all sites for a company
    List<site> findByCompany_Id(Long companyId);

    // Total sites
    long countByCompany_Id(Long companyId);

    // Count sites by status
    long countByCompany_IdAndStatus(
            Long companyId,
            String status
    );

    // Average site progress
    @Query("SELECT AVG(s.progress) FROM site s WHERE s.company.id = :companyId")
    Double getAverageProgress(
            @Param("companyId") Long companyId
    );
}