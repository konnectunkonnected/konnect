package sg.konnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.JobView;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface JobViewRepository extends JpaRepository<JobView, UUID> {
    
    /**
     * Count total views for a job
     */
    long countByJobId(UUID jobId);
    
    /**
     * Count unique users who viewed a job
     */
    @Query("SELECT COUNT(DISTINCT jv.user.id) FROM JobView jv WHERE jv.job.id = :jobId AND jv.user IS NOT NULL")
    long countUniqueViewersByJobId(@Param("jobId") UUID jobId);
    
    /**
     * Count views for a job within a time period
     */
    long countByJobIdAndCreatedAtBetween(UUID jobId, LocalDateTime start, LocalDateTime end);
    
    /**
     * Find jobs viewed by a user
     */
    @Query("SELECT DISTINCT jv.job.id FROM JobView jv WHERE jv.user.id = :userId ORDER BY jv.createdAt DESC")
    List<UUID> findJobsViewedByUser(@Param("userId") UUID userId);
    
    /**
     * Get view conversion rate (views that led to apply clicks)
     */
    @Query("SELECT " +
           "CAST(COUNT(CASE WHEN jv.clickedApply = true THEN 1 END) AS double) / " +
           "CAST(COUNT(*) AS double) * 100 " +
           "FROM JobView jv WHERE jv.job.id = :jobId")
    Double getApplyConversionRate(@Param("jobId") UUID jobId);
    
    /**
     * Get average view duration for a job
     */
    @Query("SELECT AVG(jv.viewDurationSeconds) FROM JobView jv " +
           "WHERE jv.job.id = :jobId AND jv.viewDurationSeconds IS NOT NULL")
    Double getAverageViewDuration(@Param("jobId") UUID jobId);
    
    /**
     * Get device type breakdown for a job
     */
    @Query("SELECT jv.deviceType, COUNT(jv) FROM JobView jv " +
           "WHERE jv.job.id = :jobId " +
           "GROUP BY jv.deviceType")
    List<Object[]> getDeviceTypeBreakdown(@Param("jobId") UUID jobId);
    
    /**
     * Find trending jobs (most viewed in last 24 hours)
     */
    @Query("SELECT jv.job.id, COUNT(jv) as viewCount " +
           "FROM JobView jv " +
           "WHERE jv.createdAt >= :since " +
           "GROUP BY jv.job.id " +
           "ORDER BY viewCount DESC")
    List<Object[]> findTrendingJobs(@Param("since") LocalDateTime since);
    
    /**
     * Get user's viewing patterns
     */
    @Query("SELECT jv.job.category, COUNT(jv) " +
           "FROM JobView jv " +
           "WHERE jv.user.id = :userId " +
           "GROUP BY jv.job.category " +
           "ORDER BY COUNT(jv) DESC")
    List<Object[]> getUserViewingPatterns(@Param("userId") UUID userId);
}

