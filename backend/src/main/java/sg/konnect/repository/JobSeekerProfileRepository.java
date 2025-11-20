package sg.konnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.JobSeekerProfile;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, UUID> {
    
    Optional<JobSeekerProfile> findByUserId(UUID userId);
}

