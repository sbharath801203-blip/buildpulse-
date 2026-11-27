package buildpulse.service;

import buildpulse.entity.project;
import buildpulse.entity.company;
import buildpulse.repository.projectRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class projectService {

    private final projectRepository projectRepository;

    public projectService(projectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<project> getProjects(Long companyId) {
        return projectRepository.findByCompany_Id(companyId);
    }

    public project addProject(project project, company company) {

        long count = projectRepository.countByCompany_Id(
            company.getId()
        );

        if (count >= 4) {
            throw new IllegalStateException(
                "Maximum 4 projects allowed."
            );
        }

        project.setCompany(company);

        return projectRepository.save(project);
    }

    @Transactional
    public project updateProject(
            Long projectId,
            Long companyId,
            project updatedProject) {

        project existing = projectRepository.findById(projectId)
            .orElseThrow(() ->
                new IllegalArgumentException("Project not found.")
            );

        if (!existing.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException(
                "Unauthorized project access."
            );
        }

        existing.setProjectName(updatedProject.getProjectName());
        existing.setLocation(updatedProject.getLocation());
        existing.setStartDate(updatedProject.getStartDate());
        existing.setStatus(updatedProject.getStatus());

        return projectRepository.save(existing);
    }

    public void deleteProject(Long projectId, Long companyId) {

        project existing = projectRepository.findById(projectId)
            .orElseThrow(() ->
                new IllegalArgumentException("Project not found.")
            );

        if (!existing.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException(
                "Unauthorized project access."
            );
        }

        projectRepository.delete(existing);
    }
}