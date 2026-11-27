package buildpulse.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import buildpulse.entity.dailyReport;

public interface dailyReportRepository
        extends JpaRepository<dailyReport, Long> {

    List<dailyReport> findByCompany_Id(Long companyId);
}