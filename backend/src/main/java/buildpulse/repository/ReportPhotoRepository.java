package buildpulse.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import buildpulse.entity.ReportPhoto;

public interface ReportPhotoRepository
        extends JpaRepository<ReportPhoto, Long> {

    List<ReportPhoto> findByReport_Id(Long reportId);
}