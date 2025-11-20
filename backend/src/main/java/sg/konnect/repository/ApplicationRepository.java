package sg.konnect.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.Application;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    
    Optional<Application> findByJobIdAndJobSeekerId(UUID jobId, UUID jobSeekerId);
    
    Page<Application> findByJobSeekerId(UUID jobSeekerId, Pageable pageable);
    
    Page<Application> findByJobId(UUID jobId, Pageable pageable);
    
    Page<Application> findByJobIdAndStatus(UUID jobId, Application.ApplicationStatus status, Pageable pageable);
    
    Boolean existsByJobIdAndJobSeekerId(UUID jobId, UUID jobSeekerId);
    
    Long countByJobId(UUID jobId);
    
    Long countByJobSeekerIdAndStatus(UUID jobSeekerId, Application.ApplicationStatus status);
}

