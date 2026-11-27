
package buildpulse.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import buildpulse.entity.company;
import buildpulse.repository.companyRepository;

@Service
public class CompanyService {

    private final companyRepository companyRepository;
    private final OwnerService ownerService;

    public CompanyService(
            companyRepository companyRepository,
            OwnerService ownerService) {

        this.companyRepository = companyRepository;
        this.ownerService = ownerService;
    }

    @Transactional
    public company registerCompany(
            company company,
            String ownerName,
            String ownerEmail,
            String ownerPassword) {

        if (companyRepository.existsByEmail(
                company.getEmail())) {

            throw new RuntimeException(
                "Company email already exists!"
            );
        }

        String workspaceId;

        do {
            workspaceId = "BP-" +
                    UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (
            companyRepository.existsByWorkspaceId(workspaceId)
        );

        company.setWorkspaceId(workspaceId);

        company savedCompany =
                companyRepository.save(company);

        ownerService.createOwner(
                ownerName,
                ownerEmail,
                ownerPassword,
                savedCompany
        );

        return savedCompany;
    }
}