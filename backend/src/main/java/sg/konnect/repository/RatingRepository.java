package sg.konnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sg.konnect.entity.Rating;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RatingRepository extends JpaRepository<Rating, UUID> {
    
    /**
     * Find all ratings for a specific user (as rated person)
     */
    List<Rating> findByRatedUserId(UUID userId);
    
    /**
     * Find all ratings given by a specific user
     */
    List<Rating> findByRaterId(UUID userId);
    
    /**
     * Find rating for a specific application
     */
    Optional<Rating> findByApplicationId(UUID applicationId);
    
    /**
     * Find ratings by type for a user
     */
    List<Rating> findByRatedUserIdAndRatingType(UUID userId, Rating.RatingType ratingType);
    
    /**
     * Calculate average overall rating for a user
     */
    @Query("SELECT AVG(r.overallRating) FROM Rating r WHERE r.ratedUser.id = :userId AND r.isVerified = true")
    Double calculateAverageRating(@Param("userId") UUID userId);
    
    /**
     * Calculate average rating by type for a user
     */
    @Query("SELECT AVG(r.overallRating) FROM Rating r WHERE r.ratedUser.id = :userId AND r.ratingType = :type AND r.isVerified = true")
    Double calculateAverageRatingByType(@Param("userId") UUID userId, @Param("type") Rating.RatingType type);
    
    /**
     * Count total ratings for a user
     */
    long countByRatedUserIdAndIsVerifiedTrue(UUID userId);
    
    /**
     * Find top rated users (workers)
     */
    @Query("SELECT r.ratedUser.id, AVG(r.overallRating) as avgRating " +
           "FROM Rating r " +
           "WHERE r.ratingType = 'EMPLOYER_TO_WORKER' AND r.isVerified = true " +
           "GROUP BY r.ratedUser.id " +
           "HAVING COUNT(r) >= :minRatings " +
           "ORDER BY avgRating DESC")
    List<Object[]> findTopRatedWorkers(@Param("minRatings") int minRatings);
    
    /**
     * Find top rated employers
     */
    @Query("SELECT r.ratedUser.id, AVG(r.overallRating) as avgRating " +
           "FROM Rating r " +
           "WHERE r.ratingType = 'WORKER_TO_EMPLOYER' AND r.isVerified = true " +
           "GROUP BY r.ratedUser.id " +
           "HAVING COUNT(r) >= :minRatings " +
           "ORDER BY avgRating DESC")
    List<Object[]> findTopRatedEmployers(@Param("minRatings") int minRatings);
    
    /**
     * Get average ratings breakdown for a worker
     */
    @Query("SELECT AVG(r.punctuality), AVG(r.workQuality), AVG(r.communication), " +
           "AVG(r.reliability), AVG(r.professionalism) " +
           "FROM Rating r " +
           "WHERE r.ratedUser.id = :userId AND r.ratingType = 'EMPLOYER_TO_WORKER' AND r.isVerified = true")
    Object[] getWorkerRatingBreakdown(@Param("userId") UUID userId);
    
    /**
     * Get average ratings breakdown for an employer
     */
    @Query("SELECT AVG(r.paymentOnTime), AVG(r.workEnvironment), " +
           "AVG(r.jobDescriptionAccuracy), AVG(r.communication) " +
           "FROM Rating r " +
           "WHERE r.ratedUser.id = :userId AND r.ratingType = 'WORKER_TO_EMPLOYER' AND r.isVerified = true")
    Object[] getEmployerRatingBreakdown(@Param("userId") UUID userId);
}

