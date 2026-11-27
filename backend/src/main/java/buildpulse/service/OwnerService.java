package buildpulse.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import buildpulse.entity.Owner;
import buildpulse.entity.company;
import buildpulse.repository.OwnerRepository;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public Owner createOwner(
            String ownerName,
            String email,
            String password,
            company company) {

        if (ownerRepository.existsByEmail(email)) {
            throw new RuntimeException(
                "Owner email already exists!"
            );
        }

        Owner owner = new Owner();

        owner.setOwnerName(ownerName);
        owner.setEmail(email);
        owner.setPassword(
            passwordEncoder.encode(password)
        );

        owner.setRole("OWNER");
        owner.setCompany(company);

        return ownerRepository.save(owner);
    }
}