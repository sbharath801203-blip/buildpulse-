package buildpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import buildpulse.entity.project;

@Repository
public interface projectRepository
        extends JpaRepository<project, Long> {

    List<project> findByCompany_Id(Long companyId);

    long countByCompany_Id(Long companyId);
}