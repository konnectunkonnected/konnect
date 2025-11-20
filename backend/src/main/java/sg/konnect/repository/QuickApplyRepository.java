package sg.konnect.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.QuickApply;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuickApplyRepository extends JpaRepository<QuickApply, UUID> {
    
    /**
     * Find quick apply by user and job
     */
    Optional<QuickApply> findByUserIdAndJobId(UUID userId, UUID jobId);
    
    /**
     * Check if user has already quick applied to a job
     */
    boolean existsByUserIdAndJobId(UUID userId, UUID jobId);
    
    /**
     * Find all quick applies for a job
     */
    Page<QuickApply> findByJobId(UUID jobId, Pageable pageable);
    
    /**
     * Find all quick applies by a user
     */
    List<QuickApply> findByUserIdOrderByCreatedAtDesc(UUID userId);
    
    /**
     * Find quick applies by status for a job
     */
    List<QuickApply> findByJobIdAndStatus(UUID jobId, QuickApply.QuickApplyStatus status);
    
    /**
     * Find unviewed quick applies for jobs posted by an employer
     */
    @Query("SELECT qa FROM QuickApply qa " +
           "WHERE qa.job.postedBy.id = :employerId " +
           "AND qa.viewedByEmployer = false " +
           "ORDER BY qa.createdAt DESC")
    List<QuickApply> findUnviewedByEmployer(@Param("employerId") UUID employerId);
    
    /**
     * Count quick applies for a job
     */
    long countByJobId(UUID jobId);
    
    /**
     * Count quick applies by status for a job
     */
    long countByJobIdAndStatus(UUID jobId, QuickApply.QuickApplyStatus status);
    
    /**
     * Find recent quick applies for employer's jobs
     */
    @Query("SELECT qa FROM QuickApply qa " +
           "WHERE qa.job.postedBy.id = :employerId " +
           "AND qa.createdAt >= :since " +
           "ORDER BY qa.createdAt DESC")
    List<QuickApply> findRecentByEmployer(@Param("employerId") UUID employerId, 
                                          @Param("since") LocalDateTime since);
    
    /**
     * Find quick applies that need follow-up
     */
    @Query("SELECT qa FROM QuickApply qa " +
           "WHERE qa.job.postedBy.id = :employerId " +
           "AND qa.status = 'SUBMITTED' " +
           "AND qa.createdAt <= :beforeDate " +
           "ORDER BY qa.createdAt ASC")
    List<QuickApply> findPendingFollowUp(@Param("employerId") UUID employerId,
                                         @Param("beforeDate") LocalDateTime beforeDate);
}

