package sg.konnect.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.Job;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID>, JpaSpecificationExecutor<Job> {
    
    Optional<Job> findBySlug(String slug);
    
    Page<Job> findByStatus(Job.JobStatus status, Pageable pageable);
    
    Page<Job> findByCompanyId(UUID companyId, Pageable pageable);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status " +
           "AND (LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Job> searchByKeyword(@Param("keyword") String keyword, 
                               @Param("status") Job.JobStatus status, 
                               Pageable pageable);
    
    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' " +
           "AND j.location LIKE %:location% " +
           "ORDER BY j.publishedAt DESC")
    Page<Job> findActiveJobsByLocation(@Param("location") String location, Pageable pageable);
    
    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' " +
           "AND j.isFeatured = true " +
           "ORDER BY j.publishedAt DESC")
    Page<Job> findFeaturedJobs(Pageable pageable);
}

